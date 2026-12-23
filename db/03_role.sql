-- Login role for the application: it may work with the data but not change the schema.
-- The password is for the local demo database only.

CREATE ROLE personnel_user LOGIN PASSWORD 'personnel_demo';
GRANT USAGE ON SCHEMA public TO personnel_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON departments, employees TO personnel_user;
