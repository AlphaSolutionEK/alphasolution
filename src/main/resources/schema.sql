-- Smart Project Planner - oprettelse af database

-- Tabellerne slettes i omvendt rækkefølge, så fremmednøglerne ikke blokerer.
DROP TABLE IF EXISTS employee_skill;
DROP TABLE IF EXISTS assignment;
DROP TABLE IF EXISTS skill;
DROP TABLE IF EXISTS employee;
DROP TABLE IF EXISTS subtask;
DROP TABLE IF EXISTS task;
DROP TABLE IF EXISTS subproject;
DROP TABLE IF EXISTS project;

CREATE TABLE project (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         name VARCHAR(100) NOT NULL,
                         description TEXT,
                         start_date DATE NOT NULL,
                         end_date DATE NOT NULL,
                         status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',

                         CHECK (end_date >= start_date),
                         CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'DONE'))
);

CREATE TABLE subproject (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            project_id INT NOT NULL,
                            name VARCHAR(100) NOT NULL,
                            description TEXT,
                            start_date DATE NOT NULL,
                            end_date DATE NOT NULL,

                            FOREIGN KEY (project_id) REFERENCES project(id)
                                ON DELETE CASCADE,

                            CHECK (end_date >= start_date)
);

CREATE TABLE task (
                      id INT AUTO_INCREMENT PRIMARY KEY,
                      subproject_id INT NOT NULL,
                      name VARCHAR(100) NOT NULL,
                      description TEXT,
                      estimated_hours DECIMAL(8,2) NOT NULL,
                      start_date DATE NOT NULL,
                      end_date DATE NOT NULL,
                      status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',

                      FOREIGN KEY (subproject_id) REFERENCES subproject(id)
                          ON DELETE CASCADE,

                      CHECK (estimated_hours >= 0),
                      CHECK (end_date >= start_date),
                      CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'DONE'))
);

CREATE TABLE subtask (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         task_id INT NOT NULL,
                         name VARCHAR(100) NOT NULL,
                         estimated_hours DECIMAL(8,2) NOT NULL,
                         status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',

                         FOREIGN KEY (task_id) REFERENCES task(id)
                             ON DELETE CASCADE,

                         CHECK (estimated_hours >= 0),
                         CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'DONE'))
);

CREATE TABLE employee (
                          id INT AUTO_INCREMENT PRIMARY KEY,
                          name VARCHAR(100) NOT NULL,
                          email VARCHAR(100) NOT NULL UNIQUE,
                          daily_capacity DECIMAL(4,2) NOT NULL DEFAULT 7.40,
                          password VARCHAR(100) NOT NULL,
                          role VARCHAR(20) NOT NULL DEFAULT 'EMPLOYEE',
                          hourly_rate DECIMAL(8,2) NOT NULL DEFAULT 500.00,

                          CHECK (hourly_rate >= 0),

                          CHECK (role IN ('ADMIN', 'PROJECT_MANAGER', 'EMPLOYEE')),

                          CHECK (daily_capacity >= 0 AND daily_capacity <= 24)
);

CREATE TABLE skill (
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(50) NOT NULL UNIQUE
);

-- Koblingstabel: hvilke medarbejdere arbejder på hvilke opgaver, og hvor mange timer.
CREATE TABLE assignment (
                            task_id INT NOT NULL,
                            employee_id INT NOT NULL,
                            assigned_hours DECIMAL(8,2) NOT NULL,

                            PRIMARY KEY (task_id, employee_id),
                            FOREIGN KEY (task_id) REFERENCES task(id)
                                ON DELETE CASCADE,
                            FOREIGN KEY (employee_id) REFERENCES employee(id)
                                ON DELETE CASCADE,

                            CHECK (assigned_hours >= 0)
);

-- Koblingstabel: hvilke kompetencer hver medarbejder har.
CREATE TABLE employee_skill (
                                employee_id INT NOT NULL,
                                skill_id INT NOT NULL,

                                PRIMARY KEY (employee_id, skill_id),
                                FOREIGN KEY (employee_id) REFERENCES employee(id)
                                    ON DELETE CASCADE,
                                FOREIGN KEY (skill_id) REFERENCES skill(id)
                                    ON DELETE CASCADE
);
