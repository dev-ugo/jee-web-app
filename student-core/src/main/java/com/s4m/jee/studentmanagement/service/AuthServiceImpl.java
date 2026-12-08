package com.s4m.jee.studentmanagement.service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import com.s4m.jee.studentmanagement.domain.Role;
import com.s4m.jee.studentmanagement.domain.User;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.persistence.UserRepository;
import com.s4m.jee.studentmanagement.security.PasswordHasher;

/**
 * Implémentation métier de {@link AuthService} utilisant {@link PasswordHasher} (PBKDF2).
 */
public class AuthServiceImpl implements AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,50}$");
    private final UserRepository userRepository;

    /**
     * Construit le service d'authentification.
     *
     * @param userRepository le dépôt des comptes utilisateurs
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
            throw new BusinessException("Ce compte utilisateur est désactivé. Contactez un administrateur.");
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
            throw new BusinessException("L'identifiant doit contenir entre 3 et 50 caractères (lettres, chiffres, ., _, -).");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new BusinessException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        if (fullName == null || fullName.isBlank() || fullName.trim().length() > 255) {
            throw new BusinessException("Le nom complet est obligatoire (255 caractères maximum).");
        }

        String normalizedUsername = username.trim().toLowerCase();
        if (userRepository.findByUsername(normalizedUsername).isPresent()) {
            throw new BusinessException("L'identifiant « " + normalizedUsername + " » est déjà utilisé.");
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
                throw new BusinessException("Cet identifiant est déjà utilisé.");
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
                .orElseThrow(() -> new BusinessException("Compte utilisateur introuvable."));
        Role resolved = newRole != null ? newRole : Role.USER;
        if (target.isAdmin() && resolved != Role.ADMIN && userRepository.countActiveAdmins() <= 1) {
            throw new BusinessException("Impossible de rétrograder le dernier administrateur actif.");
        }
        userRepository.updateRole(userId, resolved);
    }

    @Override
    public void setUserActive(int userId, boolean active, int actingUserId) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Compte utilisateur introuvable."));
        if (!active && target.getId() == actingUserId) {
            throw new BusinessException("Vous ne pouvez pas désactiver votre propre compte administrateur.");
        }
        if (!active && target.isAdmin() && userRepository.countActiveAdmins() <= 1) {
            throw new BusinessException("Impossible de désactiver le dernier administrateur actif.");
        }
        userRepository.updateActive(userId, active);
    }

    @Override
    public void deleteUser(int userId, int actingUserId) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Compte utilisateur introuvable."));
        if (target.getId() == actingUserId) {
            throw new BusinessException("Vous ne pouvez pas supprimer votre propre compte connecté.");
        }
        if (target.isAdmin() && target.isActive() && userRepository.countActiveAdmins() <= 1) {
            throw new BusinessException("Impossible de supprimer le dernier administrateur actif.");
        }
        userRepository.deleteById(userId);
    }
}
