package com.s4m.jee.studentmanagement.service;

import com.s4m.jee.studentmanagement.persistence.ChambreRepository;
import com.s4m.jee.studentmanagement.persistence.InscritRepository;
import com.s4m.jee.studentmanagement.persistence.IntegrityAuditDao;
import com.s4m.jee.studentmanagement.persistence.JdbcChambreDao;
import com.s4m.jee.studentmanagement.persistence.JdbcInscritDao;
import com.s4m.jee.studentmanagement.persistence.JdbcLivreDao;
import com.s4m.jee.studentmanagement.persistence.JdbcStudentDao;
import com.s4m.jee.studentmanagement.persistence.JdbcUserDao;
import com.s4m.jee.studentmanagement.persistence.JdbcUvDao;
import com.s4m.jee.studentmanagement.persistence.LivreRepository;
import com.s4m.jee.studentmanagement.persistence.StudentRepository;
import com.s4m.jee.studentmanagement.persistence.UserRepository;
import com.s4m.jee.studentmanagement.persistence.UvRepository;

/**
 * Assemble et expose les instances de services métier via leurs interfaces afin de découpler
 * la couche web (contrôleurs) des implémentations JDBC concrètes.
 */
public final class ServiceRegistry {

    private static final StudentRepository STUDENT_REPO = new JdbcStudentDao();
    private static final ChambreRepository CHAMBRE_REPO = new JdbcChambreDao();
    private static final LivreRepository LIVRE_REPO = new JdbcLivreDao();
    private static final UvRepository UV_REPO = new JdbcUvDao();
    private static final InscritRepository INSCRIT_REPO = new JdbcInscritDao();
    private static final UserRepository USER_REPO = new JdbcUserDao();
    private static final IntegrityAuditDao AUDIT_DAO = new IntegrityAuditDao();

    private static final StudentService STUDENT_SERVICE =
            new StudentServiceImpl(STUDENT_REPO, CHAMBRE_REPO, LIVRE_REPO, INSCRIT_REPO);
    private static final ChambreService CHAMBRE_SERVICE =
            new ChambreServiceImpl(CHAMBRE_REPO, STUDENT_REPO);
    private static final LivreService LIVRE_SERVICE =
            new LivreServiceImpl(LIVRE_REPO, STUDENT_REPO);
    private static final UvService UV_SERVICE =
            new UvServiceImpl(UV_REPO, INSCRIT_REPO);
    private static final InscritService INSCRIT_SERVICE =
            new InscritServiceImpl(INSCRIT_REPO, STUDENT_REPO, UV_REPO);
    private static final AuthService AUTH_SERVICE =
            new AuthServiceImpl(USER_REPO);
    private static final DashboardService DASHBOARD_SERVICE =
            new DashboardServiceImpl(AUDIT_DAO, STUDENT_REPO, CHAMBRE_REPO, LIVRE_REPO, UV_REPO, INSCRIT_REPO);

    private ServiceRegistry() {
    }

    /**
     * Retourne le service de gestion des élèves.
     *
     * @return l'instance {@link StudentService}
     */
    public static StudentService students() {
        return STUDENT_SERVICE;
    }

    /**
     * Retourne le service de gestion des chambres.
     *
     * @return l'instance {@link ChambreService}
     */
    public static ChambreService chambres() {
        return CHAMBRE_SERVICE;
    }

    /**
     * Retourne le service de gestion des livres et de l'historique d'emprunts.
     *
     * @return l'instance {@link LivreService}
     */
    public static LivreService livres() {
        return LIVRE_SERVICE;
    }

    /**
     * Retourne le service de gestion des Unités de Valeur.
     *
     * @return l'instance {@link UvService}
     */
    public static UvService uvs() {
        return UV_SERVICE;
    }

    /**
     * Retourne le service de gestion des inscriptions aux UV.
     *
     * @return l'instance {@link InscritService}
     */
    public static InscritService inscrits() {
        return INSCRIT_SERVICE;
    }

    /**
     * Retourne le service d'authentification et de gestion des comptes.
     *
     * @return l'instance {@link AuthService}
     */
    public static AuthService auth() {
        return AUTH_SERVICE;
    }

    /**
     * Retourne le service du tableau de bord, d'audit d'intégrité et d'export CSV.
     *
     * @return l'instance {@link DashboardService}
     */
    public static DashboardService dashboard() {
        return DASHBOARD_SERVICE;
    }
}
