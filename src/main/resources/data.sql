-- Smart Project Planner - testdata
-- Rækkefølgen er vigtig: forældre (project) skal indsættes før børn (subproject osv.).
-- OBS: Kommentarer i SQL skrives med -- (ikke //).

INSERT INTO project (id, name, description, start_date, end_date, status)
VALUES
    (1, 'Webshop', 'Udvikling af en ny webshop', '2026-12-01', '2026-12-16', 'IN_PROGRESS'),
    (2, 'Booking System', 'Udvikling af et bookingsystem', '2026-12-01', '2026-12-16', 'NOT_STARTED');


INSERT INTO subproject (id, project_id, name, description, start_date, end_date)
VALUES
    (1, 1, 'Backend', 'Udvikling af backend', '2026-12-01', '2026-12-10'),
    (2, 1, 'Frontend', 'Udvikling af brugergrænseflade', '2026-12-01', '2026-12-12'),
    (3, 2, 'Database', 'Design og oprettelse af database', '2026-12-01', '2026-12-08');


INSERT INTO task (id, subproject_id, name, description, estimated_hours, start_date, end_date, status)
VALUES
    (1, 1, 'Login System', 'Implementering af login', 10.00, '2026-12-01', '2026-12-05', 'IN_PROGRESS'),
    (2, 1, 'Product Management', 'CRUD for produkter', 16.00, '2026-12-04', '2026-12-10', 'NOT_STARTED'),
    (3, 2, 'Homepage', 'Design af forsiden', 8.00, '2026-12-01', '2026-12-05', 'DONE'),
    (4, 2, 'Navigation', 'Udvikling af navigation', 4.00, '2026-12-06', '2026-12-09', 'NOT_STARTED'),
    (5, 3, 'Database Design', 'Oprettelse af databasetabeller', 12.00, '2026-12-01', '2026-12-08', 'NOT_STARTED');


INSERT INTO subtask (id, task_id, name, estimated_hours, status)
VALUES
    (1, 1, 'Create Controller', 3.00, 'DONE'),
    (2, 1, 'Validate User', 5.00, 'IN_PROGRESS'),
    (3, 1, 'Test Login', 2.00, 'NOT_STARTED'),
    (4, 5, 'Create ER Diagram', 4.00, 'NOT_STARTED'),
    (5, 5, 'Create SQL Script', 8.00, 'NOT_STARTED');


-- Testbrugere. Alle har adgangskoden 1234 (kun testdata).
INSERT INTO employee (id, name, email, daily_capacity, password, role, hourly_rate)
VALUES
    (1, 'Thomas Jensen', 'thomas@example.com', 7.40, '1234', 'PROJECT_MANAGER', 750.00),
    (2, 'Sara Hansen', 'sara@example.com', 7.40, '1234', 'EMPLOYEE', 550.00),
    (3, 'Adam Nielsen', 'adam@example.com', 6.00, '1234', 'EMPLOYEE', 500.00),
    (4, 'Maria Olsen', 'maria@example.com', 4.00, '1234', 'ADMIN', 800.00);


INSERT INTO skill (id, name)
VALUES
    (1, 'Java'),
    (2, 'SQL'),
    (3, 'HTML'),
    (4, 'CSS'),
    (5, 'Testing');


INSERT INTO assignment (task_id, employee_id, assigned_hours)
VALUES
    (1, 1, 6.00),
    (1, 2, 4.00),
    (2, 1, 16.00),
    (3, 3, 8.00),
    (4, 3, 4.00),
    (5, 2, 8.00),
    (5, 4, 4.00);


INSERT INTO employee_skill (employee_id, skill_id)
VALUES
    (1, 1),
    (1, 2),
    (2, 1),
    (2, 2),
    (3, 3),
    (3, 4),
    (4, 2),
    (4, 5);