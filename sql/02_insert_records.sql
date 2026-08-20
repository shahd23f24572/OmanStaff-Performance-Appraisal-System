-- ---------------------------------------------------------------------------
-- Task 1: test data
-- ---------------------------------------------------------------------------

INSERT INTO SHAHD_23F24572.EMPLOYEE (EMPLOYEEID, EMPLOYEENAME, DEPARTMENT, SALARY, YEARSOFSERVICE) VALUES
    (101, 'Amna Al-Balushi',  'IT',         1200.500, 7),
    (102, 'Maryam Al-Hinai',   'HR',          950.000, 2),
    (103, 'Fatma Al-Habsi',   'Finance',     800.250, 4),
    (104, 'Zainab Al-Rashdi',   'Operations',  650.000, 6),
    (105, 'Noura Al-Zadjali',  'Marketing',   500.000, 1);

INSERT INTO SHAHD_23F24572.PERFORMANCESCORE (EMPLOYEEID, WORKQUALITYSCORE, ATTENDANCESCORE, TEAMWORKSCORE, FLEXIBILITYSCORE) VALUES
    (101, 92.0, 90.0, 88.0, 85.0),
    (102, 88.0, 85.0, 86.0, 84.0),
    (103, 80.0, 75.0, 78.0, 76.0),
    (104, 60.0, 65.0, 62.0, 60.0),
    (105, 45.0, 50.0, 42.0, 40.0);
