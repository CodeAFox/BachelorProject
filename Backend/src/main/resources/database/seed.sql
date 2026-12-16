CREATE EXTENSION IF NOT EXISTS pgcrypto;
INSERT INTO employee (name, email, position, salary, password_hash, role)
VALUES
    ('Sophia Justin', 'sophia@example.com', 'Software Engineer',
     42000.00, crypt('Sophia123', gen_salt('bf', 10)), 'employee'),

    ('Kristy Csilla', 'kristy@example.com', 'Project Manager',
     48000.00, crypt('Kristy123', gen_salt('bf', 10)), 'manager'),

    ('Salomeea Tricolici', 'salomeea@example.com', 'Test Engineer',
     15000.00, crypt('Salomeea123', gen_salt('bf', 10)), 'employee');
INSERT INTO project (name, description)
VALUES
    ('Resource Management System', 'Employee and project allocation system'),
    ('Website Redesign', 'Improvement of the company website'),
    ('Test Automation', 'Development of automated software tests');
INSERT INTO skill (name)
VALUES
    ('Java'),
    ('JavaScript'),
    ('PostgreSQL'),
    ('Software Testing'),
    ('Project Management'),
    ('Python');
INSERT INTO training (name)
VALUES
    ('Agile and Scrum'),
    ('Cybersecurity Awareness'),
    ('Software Testing Fundamentals'),
    ('Database Management');
INSERT INTO allocation (
    employee_id,
    project_id,
    start_date,
    end_date,
    allocation_percentage
)
VALUES
    (1, 1, '2026-12-01', '2027-01-31', 40),
    (1, 2, '2026-10-01', '2026-12-31', 30),
    (2, 1, '2026-12-01', '2027-01-31', 80),
    (3, 3, '2026-12-01', '2027-02-28', 100);
INSERT INTO employee_skill (employee_id, skill_id, level)
VALUES
    (1, 1, 'high'),
    (1, 2, 'medium'),
    (1, 3, 'medium'),
    (2, 5, 'high'),
    (3, 4, 'high'),
    (3, 1, 'low');
INSERT INTO employee_training (employee_id, training_id)
VALUES
    (1, 1),
    (1, 4),
    (2, 1),
    (2, 2),
    (3, 3);