-- Schema complet de la base de donnees ecole (InnoDB, utf8mb4)
-- Configure l'integrite referentielle et les regles de cascade (ON UPDATE / ON DELETE).

CREATE TABLE IF NOT EXISTS chambre (
  no INT NOT NULL PRIMARY KEY,
  num VARCHAR(255) NULL,
  prix DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  capacite INT NOT NULL DEFAULT 1,
  batiment VARCHAR(100) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS eleve (
  num VARCHAR(255) NOT NULL PRIMARY KEY,
  no INT NULL,
  nom VARCHAR(255) NOT NULL,
  age INT NOT NULL,
  adresse VARCHAR(1000),
  CONSTRAINT fk_eleve_chambre
    FOREIGN KEY (no) REFERENCES chambre(no)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS livre (
  cote VARCHAR(100) NOT NULL PRIMARY KEY,
  eleve_num VARCHAR(255) NULL,
  titre VARCHAR(255) NOT NULL,
  auteur VARCHAR(255) NULL,
  datepret DATE NULL,
  CONSTRAINT fk_livre_eleve
    FOREIGN KEY (eleve_num) REFERENCES eleve(num)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS livre_historique (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  cote VARCHAR(100) NOT NULL,
  eleve_num VARCHAR(255) NULL,
  eleve_nom_snapshot VARCHAR(255) NULL,
  date_emprunt DATE NOT NULL,
  date_retour DATE NULL,
  CONSTRAINT fk_hist_livre
    FOREIGN KEY (cote) REFERENCES livre(cote)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_hist_eleve
    FOREIGN KEY (eleve_num) REFERENCES eleve(num)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS uv (
  code VARCHAR(50) NOT NULL PRIMARY KEY,
  intitule VARCHAR(255) NOT NULL,
  nbh INT NOT NULL DEFAULT 30,
  credits INT NOT NULL DEFAULT 3,
  capacite INT NOT NULL DEFAULT 30,
  coord VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS inscrit (
  code VARCHAR(50) NOT NULL,
  eleve_num VARCHAR(255) NOT NULL,
  note DECIMAL(4,2) NULL,
  statut VARCHAR(30) NOT NULL DEFAULT 'INSCRIT',
  date_inscription DATE NOT NULL,
  PRIMARY KEY (code, eleve_num),
  CONSTRAINT fk_inscrit_uv
    FOREIGN KEY (code) REFERENCES uv(code)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_inscrit_eleve
    FOREIGN KEY (eleve_num) REFERENCES eleve(num)
    ON UPDATE CASCADE
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS utilisateur (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Jeu de donnees de demonstration idempotent (aucun ecrasement de donnees existantes).
INSERT IGNORE INTO chambre (no, num, prix, capacite, batiment) VALUES
  (101, 'E001', 420.00, 2, 'Bâtiment A'),
  (102, 'E003', 380.00, 1, 'Bâtiment A'),
  (201, NULL, 450.00, 2, 'Bâtiment B'),
  (202, NULL, 510.00, 3, 'Bâtiment B');

INSERT IGNORE INTO eleve (num, no, nom, age, adresse) VALUES
  ('E001', 101, 'Alice Martin', 21, '12 Rue des Écoles, 75005 Paris'),
  ('E002', 101, 'Lucas Bernard', 22, '45 Avenue Victor Hugo, 69002 Lyon'),
  ('E003', 102, 'Chloé Dupont', 20, '8 Impasse des Lilas, 31000 Toulouse'),
  ('E004', NULL, 'Noah Lefèvre', 23, '27 Boulevard Pasteur, 44000 Nantes');

INSERT IGNORE INTO livre (cote, eleve_num, titre, auteur, datepret) VALUES
  ('INF-001', 'E001', 'Architecture Java EE en pratique', 'Jean-Marc Moreau', '2026-11-15'),
  ('INF-002', NULL, 'Clean Code et Refactoring', 'Robert C. Martin', NULL),
  ('BDD-001', 'E002', 'Conception de bases de données relationnelles', 'Claire Laurent', '2026-11-20'),
  ('SEC-001', NULL, 'Sécurité des applications web', 'Marc-Antoine Petit', NULL);

INSERT IGNORE INTO livre_historique (id, cote, eleve_num, eleve_nom_snapshot, date_emprunt, date_retour) VALUES
  (1, 'INF-002', 'E003', 'Chloé Dupont', '2026-10-01', '2026-10-18'),
  (2, 'INF-001', 'E001', 'Alice Martin', '2026-11-15', NULL),
  (3, 'BDD-001', 'E002', 'Lucas Bernard', '2026-11-20', NULL);

INSERT IGNORE INTO uv (code, intitule, nbh, credits, capacite, coord) VALUES
  ('JEE-101', 'Développement Web Java EE', 48, 6, 30, 'Prof. S. Fourati'),
  ('BDD-201', 'Bases de Données & SQL Avancé', 36, 4, 25, 'Dr. H. Benali'),
  ('SEC-301', 'Sécurité Applicative & Réseaux', 30, 4, 20, 'Prof. L. Garnier'),
  ('DEV-401', 'Docker, CI/CD & Mise en Production', 24, 3, 25, 'M. P. Roche');

INSERT IGNORE INTO inscrit (code, eleve_num, note, statut, date_inscription) VALUES
  ('JEE-101', 'E001', 16.50, 'VALIDE', '2026-09-15'),
  ('BDD-201', 'E001', 15.00, 'VALIDE', '2026-09-15'),
  ('JEE-101', 'E002', 13.75, 'VALIDE', '2026-09-16'),
  ('SEC-301', 'E002', NULL, 'INSCRIT', '2026-09-18'),
  ('BDD-201', 'E003', 8.50, 'AJOURNE', '2026-09-17'),
  ('DEV-401', 'E004', 17.00, 'VALIDE', '2026-09-20');
