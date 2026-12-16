CREATE TABLE employee (
    employee_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    position VARCHAR(100) NOT NULL,
    salary NUMERIC(12,2) NOT NULL CHECK (salary >= 0),
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'employee' CHECK (role IN ('manager', 'employee'))
);
CREATE TABLE project (
    project_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT
);
CREATE TABLE skill (
    skill_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);
CREATE TABLE training (
    training_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE
);
CREATE TABLE allocation (
    allocation_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id INTEGER NOT NULL,
    project_id INTEGER NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    allocation_percentage INTEGER NOT NULL,

    FOREIGN KEY (employee_id)
        REFERENCES employee(employee_id) ON DELETE CASCADE,

    FOREIGN KEY (project_id)
        REFERENCES project(project_id) ON DELETE CASCADE,

    CHECK (end_date >= start_date),
    CHECK (allocation_percentage BETWEEN 1 AND 100),
    CONSTRAINT unique_employee_project
            UNIQUE (employee_id, project_id)
);
CREATE TABLE employee_skill (
    employee_id INTEGER NOT NULL,
    skill_id INTEGER NOT NULL,
    level VARCHAR(10) NOT NULL,

    PRIMARY KEY (employee_id, skill_id),

    FOREIGN KEY (employee_id)
        REFERENCES employee(employee_id) ON DELETE CASCADE,

    FOREIGN KEY (skill_id)
        REFERENCES skill(skill_id) ON DELETE CASCADE,

    CHECK (level IN ('low', 'medium', 'high'))
);
CREATE TABLE employee_training (
    employee_id INTEGER NOT NULL,
    training_id INTEGER NOT NULL,

    PRIMARY KEY (employee_id, training_id),

    FOREIGN KEY (employee_id)
        REFERENCES employee(employee_id) ON DELETE CASCADE,

    FOREIGN KEY (training_id)
        REFERENCES training(training_id) ON DELETE CASCADE
);