-- Separate empty database for automated tests, so that they never touch the demo data.

CREATE DATABASE personnel_test;
\connect personnel_test
\ir 01_schema.sql
GRANT USAGE ON SCHEMA public TO personnel_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON departments, employees TO personnel_user;
