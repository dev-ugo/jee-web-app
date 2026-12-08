-- Full database schema for the school management application (InnoDB, utf8mb4).
-- Enforces referential integrity with ON UPDATE / ON DELETE cascade rules.

CREATE TABLE IF NOT EXISTS rooms (
  room_number INT NOT NULL PRIMARY KEY,
  primary_student_number VARCHAR(255) NULL,
  monthly_rent DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  capacity INT NOT NULL DEFAULT 1,
  building VARCHAR(100) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS students (
  student_number VARCHAR(255) NOT NULL PRIMARY KEY,
  room_number INT NULL,
  full_name VARCHAR(255) NOT NULL,
  age INT NOT NULL,
  address VARCHAR(1000),
  CONSTRAINT fk_students_room
    FOREIGN KEY (room_number) REFERENCES rooms(room_number)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS books (
  call_number VARCHAR(100) NOT NULL PRIMARY KEY,
  borrower_number VARCHAR(255) NULL,
  title VARCHAR(255) NOT NULL,
  author VARCHAR(255) NULL,
  loan_date DATE NULL,
  CONSTRAINT fk_books_student
    FOREIGN KEY (borrower_number) REFERENCES students(student_number)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS book_loans (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  book_call_number VARCHAR(100) NOT NULL,
  student_number VARCHAR(255) NULL,
  student_name_snapshot VARCHAR(255) NULL,
  borrowed_at DATE NOT NULL,
  returned_at DATE NULL,
  CONSTRAINT fk_book_loans_book
    FOREIGN KEY (book_call_number) REFERENCES books(call_number)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_book_loans_student
    FOREIGN KEY (student_number) REFERENCES students(student_number)
    ON UPDATE CASCADE
    ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS courses (
  code VARCHAR(50) NOT NULL PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  hours INT NOT NULL DEFAULT 30,
  credits INT NOT NULL DEFAULT 3,
  capacity INT NOT NULL DEFAULT 30,
  coordinator VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS enrollments (
  course_code VARCHAR(50) NOT NULL,
  student_number VARCHAR(255) NOT NULL,
  grade DECIMAL(4,2) NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'ENROLLED',
  enrolled_at DATE NOT NULL,
  PRIMARY KEY (course_code, student_number),
  CONSTRAINT fk_enrollments_course
    FOREIGN KEY (course_code) REFERENCES courses(code)
    ON UPDATE CASCADE
    ON DELETE CASCADE,
  CONSTRAINT fk_enrollments_student
    FOREIGN KEY (student_number) REFERENCES students(student_number)
    ON UPDATE CASCADE
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS users (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Idempotent demo seed data (does not overwrite existing records).
INSERT IGNORE INTO rooms (room_number, primary_student_number, monthly_rent, capacity, building) VALUES
  (101, 'S001', 420.00, 2, 'Building A'),
  (102, 'S003', 380.00, 1, 'Building A'),
  (201, NULL, 450.00, 2, 'Building B'),
  (202, NULL, 510.00, 3, 'Building B');

INSERT IGNORE INTO students (student_number, room_number, full_name, age, address) VALUES
  ('S001', 101, 'Alice Martin', 21, '12 School Street, 75005 Paris'),
  ('S002', 101, 'Lucas Bernard', 22, '45 Victor Hugo Avenue, 69002 Lyon'),
  ('S003', 102, 'Chloe Dupont', 20, '8 Lilac Lane, 31000 Toulouse'),
  ('S004', NULL, 'Noah Lefevre', 23, '27 Pasteur Boulevard, 44000 Nantes');

INSERT IGNORE INTO books (call_number, borrower_number, title, author, loan_date) VALUES
  ('CS-001', 'S001', 'Java EE Architecture in Practice', 'Jean-Marc Moreau', '2026-11-15'),
  ('CS-002', NULL, 'Clean Code and Refactoring', 'Robert C. Martin', NULL),
  ('DB-001', 'S002', 'Relational Database Design', 'Claire Laurent', '2026-11-20'),
  ('SEC-001', NULL, 'Web Application Security', 'Marc-Antoine Petit', NULL);

INSERT IGNORE INTO book_loans (id, book_call_number, student_number, student_name_snapshot, borrowed_at, returned_at) VALUES
  (1, 'CS-002', 'S003', 'Chloe Dupont', '2026-10-01', '2026-10-18'),
  (2, 'CS-001', 'S001', 'Alice Martin', '2026-11-15', NULL),
  (3, 'DB-001', 'S002', 'Lucas Bernard', '2026-11-20', NULL);

INSERT IGNORE INTO courses (code, title, hours, credits, capacity, coordinator) VALUES
  ('JEE-101', 'Java EE Web Development', 48, 6, 30, 'Prof. S. Fourati'),
  ('DB-201', 'Databases & Advanced SQL', 36, 4, 25, 'Dr. H. Benali'),
  ('SEC-301', 'Application & Network Security', 30, 4, 20, 'Prof. L. Garnier'),
  ('DEV-401', 'Docker, CI/CD & Production Deployment', 24, 3, 25, 'Mr. P. Roche');

INSERT IGNORE INTO enrollments (course_code, student_number, grade, status, enrolled_at) VALUES
  ('JEE-101', 'S001', 16.50, 'PASSED', '2026-09-15'),
  ('DB-201', 'S001', 15.00, 'PASSED', '2026-09-15'),
  ('JEE-101', 'S002', 13.75, 'PASSED', '2026-09-16'),
  ('SEC-301', 'S002', NULL, 'ENROLLED', '2026-09-18'),
  ('DB-201', 'S003', 8.50, 'FAILED', '2026-09-17'),
  ('DEV-401', 'S004', 17.00, 'PASSED', '2026-09-20');
