-- Schema of the personnel database: two related tables (one department - many employees).

CREATE TABLE departments (
    id       INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    location VARCHAR(100) NOT NULL,
    phone    VARCHAR(20),
    CONSTRAINT departments_name_key UNIQUE (name)
);

CREATE TABLE employees (
    id               INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    personnel_number VARCHAR(10)    NOT NULL,
    last_name        VARCHAR(50)    NOT NULL,
    first_name       VARCHAR(50)    NOT NULL,
    middle_name      VARCHAR(50),
    position         VARCHAR(100)   NOT NULL,
    hire_date        DATE           NOT NULL,
    salary           NUMERIC(10, 2) NOT NULL,
    bonus            NUMERIC(10, 2) NOT NULL DEFAULT 0,
    department_id    INTEGER        NOT NULL,
    CONSTRAINT employees_personnel_number_key UNIQUE (personnel_number),
    CONSTRAINT employees_salary_check CHECK (salary > 0),
    CONSTRAINT employees_bonus_check CHECK (bonus >= 0),
    CONSTRAINT employees_department_id_fkey FOREIGN KEY (department_id)
        REFERENCES departments (id) ON DELETE RESTRICT
);

CREATE INDEX employees_department_id_idx ON employees (department_id);
