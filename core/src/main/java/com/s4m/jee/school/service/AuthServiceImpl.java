package com.s4m.jee.school.service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import com.s4m.jee.school.domain.Role;
import com.s4m.jee.school.domain.User;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.persistence.UserRepository;
import com.s4m.jee.school.security.PasswordHasher;

/**
 * Default implementation of {@link AuthService} backed by PBKDF2 password hashing.
 */
public class AuthServiceImpl implements AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,50}$");
    private final UserRepository userRepository;

    /**
     * Creates an authentication service backed by the supplied repository.
     *
     * @param userRepository the user repository
     */
    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> authenticate(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            return Optional.empty();
        }
        Optional<User> found = userRepository.findByUsername(username.trim().toLowerCase());
        if (found.isEmpty()) {
            return Optional.empty();
        }
        User user = found.get();
        if (!user.isActive()) {
            throw new BusinessException("This account is disabled. Contact an administrator.");
        }
        if (!PasswordHasher.verify(rawPassword, user.getPasswordHash())) {
            return Optional.empty();
        }
        return Optional.of(user.withoutPasswordHash());
    }

    @Override
    public void registerStandardUser(String username, String rawPassword, String fullName) {
        createUser(username, rawPassword, fullName, Role.USER);
    }

    @Override
    public void createUser(String username, String rawPassword, String fullName, Role role) {
        if (username == null || !USERNAME_PATTERN.matcher(username.trim()).matches()) {
            throw new BusinessException("Username must be 3 to 50 characters (letters, digits, ., _, -).");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new BusinessException("Password must be at least 6 characters long.");
        }
        if (fullName == null || fullName.isBlank() || fullName.trim().length() > 255) {
            throw new BusinessException("Full name is required (max 255 characters).");
        }

        String normalizedUsername = username.trim().toLowerCase();
        if (userRepository.findByUsername(normalizedUsername).isPresent()) {
            throw new BusinessException("Username \"" + normalizedUsername + "\" is already taken.");
        }

        User user = new User(
                0,
                normalizedUsername,
                PasswordHasher.hash(rawPassword),
                fullName.trim(),
                role != null ? role : Role.USER,
                true,
                null);
        try {
            userRepository.create(user);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("This username is already taken.");
            }
            throw ex;
        }
    }

    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll().stream()
                .map(User::withoutPasswordHash)
                .toList();
    }

    @Override
    public void updateUserRole(int userId, Role newRole) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User account not found."));
        Role resolved = newRole != null ? newRole : Role.USER;
        if (target.isAdmin() && resolved != Role.ADMIN && userRepository.countActiveAdmins() <= 1) {
            throw new BusinessException("Cannot demote the last active administrator.");
        }
        userRepository.updateRole(userId, resolved);
    }

    @Override
    public void setUserActive(int userId, boolean active, int actingUserId) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User account not found."));
        if (!active && target.getId() == actingUserId) {
            throw new BusinessException("You cannot disable your own administrator account.");
        }
        if (!active && target.isAdmin() && userRepository.countActiveAdmins() <= 1) {
            throw new BusinessException("Cannot disable the last active administrator.");
        }
        userRepository.updateActive(userId, active);
    }

    @Override
    public void deleteUser(int userId, int actingUserId) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("User account not found."));
        if (target.getId() == actingUserId) {
            throw new BusinessException("You cannot delete your own active account.");
        }
        if (target.isAdmin() && target.isActive() && userRepository.countActiveAdmins() <= 1) {
            throw new BusinessException("Cannot delete the last active administrator.");
        }
        userRepository.deleteById(userId);
    }
}
