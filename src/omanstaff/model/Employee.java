// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Task 2, 3 and 4 - supporting class

package omanstaff.model;

/**
 * Holds the details of one employee, matching the columns of the EMPLOYEE table.
 *
 * Once the server has read a row it copies the values into an object of this
 * class. Working with an object is easier than passing a ResultSet around,
 * and the ResultSet is closed as soon as the query finishes anyway.
 */
public class Employee {

    private int    employeeId;
    private String employeeName;
    private String department;

    // Salary is kept here because the bonus is worked out as a percentage of it.
    private double salary;

    // Years of service is the second input to the promotion rules.
    private int    yearsOfService;

    public Employee() {
    }

    public Employee(int employeeId, String employeeName, String department,
                    double salary, int yearsOfService) {
        this.employeeId     = employeeId;
        this.employeeName   = employeeName;
        this.department     = department;
        this.salary         = salary;
        this.yearsOfService = yearsOfService;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public int getYearsOfService() {
        return yearsOfService;
    }

    public void setYearsOfService(int yearsOfService) {
        this.yearsOfService = yearsOfService;
    }

    /**
     * Prints the employee on a single line. The Task 4 menu program relies on
     * this when it lists the collection, so the columns are padded to keep the
     * output lined up.
     *
     * Salary shows three decimals because the Omani Rial is divided into
     * 1000 baisa, and the SALARY column was created as DECIMAL(10,3).
     */
    @Override
    public String toString() {
        return String.format("ID: %-5d | Name: %-20s | Dept: %-12s | Salary: %10.3f OMR | Years: %d",
                             employeeId, employeeName, department, salary, yearsOfService);
    }
}
