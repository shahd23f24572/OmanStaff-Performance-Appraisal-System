-- ---------------------------------------------------------------------------
-- A read only check that the tables hold what they should.

-- ---------------------------------------------------------------------------

SELECT * FROM SHAHD_23F24572.EMPLOYEE;

SELECT * FROM SHAHD_23F24572.PERFORMANCESCORE;

SELECT e.EMPLOYEEID, e.EMPLOYEENAME, e.DEPARTMENT, e.SALARY, e.YEARSOFSERVICE,
       p.WORKQUALITYSCORE, p.ATTENDANCESCORE, p.TEAMWORKSCORE, p.FLEXIBILITYSCORE
FROM SHAHD_23F24572.EMPLOYEE e
JOIN SHAHD_23F24572.PERFORMANCESCORE p ON e.EMPLOYEEID = p.EMPLOYEEID
ORDER BY e.EMPLOYEEID;
