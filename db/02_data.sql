-- Fictional demo data.

INSERT INTO departments (name, location, phone) VALUES
    ('Development',         'Building A, room 301', '+380542000101'),
    ('Accounting',          'Building A, room 105', '+380542000102'),
    ('Human Resources',     'Building B, room 210', '+380542000103'),
    ('Marketing',           'Building B, room 215', NULL);

INSERT INTO employees (personnel_number, last_name, first_name, middle_name, position, hire_date, salary, department_id)
SELECT v.number, v.last_name, v.first_name, v.middle_name, v.position, v.hire_date::date, v.salary, d.id
FROM (VALUES
    ('1001', 'Kovalenko',   'Andrii',   'Petrovych',   'Head of department',   '2016-03-14', 62000.00, 'Development'),
    ('1002', 'Galagan',     'Mariia',   'Ivanivna',    'Senior developer',     '2018-09-03', 54000.00, 'Development'),
    ('1003', 'Yizhakevych', 'Oleh',     'Stepanovych', 'Developer',            '2021-02-15', 41500.00, 'Development'),
    ('1004', 'Yeremenko',   'Sofiia',   'Olehivna',    'Tester',               '2022-06-01', 33000.00, 'Development'),
    ('1005', 'Ivanenko',    'Dmytro',   'Vasylovych',  'Developer',            '2023-10-09', 36000.00, 'Development'),
    ('2001', 'Shevchuk',    'Nataliia', 'Mykolaivna',  'Chief accountant',     '2014-01-20', 48000.00, 'Accounting'),
    ('2002', 'Koval',       'Iryna',    'Serhiivna',   'Accountant',           '2019-11-11', 29500.00, 'Accounting'),
    ('2003', 'Honchar',     'Viktor',   'Andriiovych', 'Economist',            '2020-05-18', 31000.00, 'Accounting'),
    ('3001', 'Melnyk',      'Oksana',   'Yuriivna',    'HR manager',           '2015-08-10', 42000.00, 'Human Resources'),
    ('3002', 'Kovalchuk',   'Taras',    'Bohdanovych', 'HR specialist',        '2022-03-28', 27000.00, 'Human Resources'),
    ('4001', 'Bondarenko',  'Yuliia',   'Viktorivna',  'Marketing specialist', '2020-12-07', 34500.00, 'Marketing'),
    ('4002', 'Yaremenko',   'Maksym',   NULL,          'Designer',             '2024-04-22', 32000.00, 'Marketing')
) AS v (number, last_name, first_name, middle_name, position, hire_date, salary, department)
JOIN departments d ON d.name = v.department;
