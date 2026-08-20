// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Task 4 - utility class

package omanstaff.utility;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;

import omanstaff.model.Employee;
import omanstaff.util.ConsoleUI;

/**
 * Menu driven program for Task 4.
 *
 * The utility class used here is ArrayList from the Collections framework. It
 * stores Employee objects in memory so that records can be added, looked up,
 * removed and listed without going near the database.
 *
 * ArrayList suits the scenario because appraisal records are read far more
 * often than they are deleted, and an ArrayList reaches any position by index
 * straight away. A LinkedList would win on removals from the middle, but that
 * is not what this menu spends its time doing.
 */
public class UtilityMenuMain {

    // The utility class object required by part (i) of the task.
    private static final ArrayList<Employee> employeeList = new ArrayList<>();

    private static final Scanner keyboard = new Scanner(System.in);

    public static void main(String[] args) {

        ConsoleUI.banner("Utility Class Menu (Task 4)",
                         "Utility class used: java.util.ArrayList with Iterator");

        loadStartingRecords();

        boolean running = true;

        while (running) {
            printMenu();
            int choice = readMenuChoice();

            switch (choice) {
                case 1:
                    addEmployee();
                    break;
                case 2:
                    displayEmployee();
                    break;
                case 3:
                    removeEmployee();
                    break;
                case 4:
                    listAllEmployees();
                    break;
                case 5:
                    running = false;
                    System.out.println("  Closing the program.");
                    break;
                default:
                    System.out.println("  Pick a number between 1 and 5.");
            }
        }

        keyboard.close();
    }

    /**
     * Puts a few records in the list at startup.
     *
     * Without this the first run of the program would show an empty list, and
     * options 2 to 4 would have nothing to work on. These are the same
     * employees that are stored in the database, which makes the output easy
     * to compare against the client and server side of the assignment.
     */
    private static void loadStartingRecords() {
        employeeList.add(new Employee(101, "Amna Al-Balushi", "IT", 1200.500, 7));
        employeeList.add(new Employee(102, "Maryam Al-Hinai", "HR", 950.000, 2));
        employeeList.add(new Employee(103, "Fatma Al-Habsi", "Finance", 800.250, 4));
    }

    private static void printMenu() {
        ConsoleUI.blank();
        System.out.println(ConsoleUI.rule('='));
        System.out.println("  EMPLOYEE RECORD MANAGER" + spacesTo("  EMPLOYEE RECORD MANAGER")
                         + "records held: " + employeeList.size());
        System.out.println(ConsoleUI.rule('='));
        System.out.println("   1.  Add an employee");
        System.out.println("   2.  Display one employee");
        System.out.println("   3.  Remove an employee");
        System.out.println("   4.  List every employee");
        System.out.println("   5.  Exit");
        System.out.println(ConsoleUI.rule('-'));
        System.out.print("  Your choice: ");
    }

    /**
     * Works out the padding that pushes the record count to the right hand end
     * of the header line, so the number sits in the same column every time.
     */
    private static String spacesTo(String leftPart) {
        int gap = ConsoleUI.WIDTH - leftPart.length() - "records held: 00".length();
        StringBuilder spaces = new StringBuilder();
        for (int i = 0; i < Math.max(gap, 1); i++) {
            spaces.append(' ');
        }
        return spaces.toString();
    }

    /**
     * Reads the menu number and refuses anything that is not a number, so a
     * stray letter cannot end the program with an exception.
     */
    private static int readMenuChoice() {
        while (!keyboard.hasNextInt()) {
            String rubbish = keyboard.next();
            System.out.println("  \"" + rubbish + "\" is not a menu number.");
            System.out.print("  Your choice: ");
        }
        return keyboard.nextInt();
    }

    /**
     * Part (ii) of the task: builds an Employee from what the user types and
     * adds it to the collection.
     *
     * The id is checked against the list first. Two records with the same id
     * would make option 2 and option 3 ambiguous, since both stop at the first
     * match they find.
     */
    private static void addEmployee() {
        ConsoleUI.blank();
        ConsoleUI.section("Add a new employee");

        int id = readInt("  Employee ID      : ");

        if (findById(id) != null) {
            System.out.println("  Employee " + id + " is already in the list. Nothing was added.");
            return;
        }

        keyboard.nextLine();  // clears the newline left behind by nextInt

        System.out.print("  Employee Name    : ");
        String name = keyboard.nextLine();

        System.out.print("  Department       : ");
        String department = keyboard.nextLine();

        double salary = readDouble("  Salary (OMR)     : ");
        int years     = readInt("  Years of Service : ");

        employeeList.add(new Employee(id, name, department, salary, years));

        ConsoleUI.blank();
        System.out.println("  Added. The list now holds " + employeeList.size() + " records.");
        printTableHeader();
        printRow(employeeList.size(), employeeList.get(employeeList.size() - 1));
    }

    /**
     * Part (ii) again, the display half: finds one record by its id.
     */
    private static void displayEmployee() {
        ConsoleUI.blank();
        int id = readInt("  Employee ID to display: ");

        Employee found = findById(id);

        ConsoleUI.blank();
        if (found == null) {
            System.out.println("  No record with ID " + id + " is in the list.");
        } else {
            printTableHeader();
            printRow(employeeList.indexOf(found) + 1, found);
        }
    }

    /**
     * Part (iii): takes a record out of the collection.
     *
     * remove() is given the object rather than an index, because the user
     * knows the employee id and not the position in the list.
     */
    private static void removeEmployee() {
        ConsoleUI.blank();
        int id = readInt("  Employee ID to remove: ");

        Employee target = findById(id);

        ConsoleUI.blank();
        if (target == null) {
            System.out.println("  Nothing to remove. ID " + id + " is not in the list.");
            return;
        }

        employeeList.remove(target);
        System.out.println("  Removed " + target.getEmployeeName()
                         + ". " + employeeList.size() + " records left.");
    }

    /**
     * Part (iv): walks through the whole collection with an Iterator.
     *
     * A for-each loop would print the same thing, but the task asks for the
     * collection to be iterated, and Iterator is the interface that every
     * Collection provides for exactly that. hasNext() checks whether anything
     * is left, next() returns the current element and moves on.
     */
    private static void listAllEmployees() {
        ConsoleUI.blank();

        if (employeeList.isEmpty()) {
            System.out.println("  The list is empty.");
            return;
        }

        ConsoleUI.section("All employees (" + employeeList.size() + ")");
        printColumnTitles();

        Iterator<Employee> iterator = employeeList.iterator();
        int position = 1;

        while (iterator.hasNext()) {
            Employee current = iterator.next();
            printRow(position, current);
            position++;
        }

        System.out.println(ConsoleUI.rule('-'));
    }

    /**
     * Column titles with a rule underneath. Used where a rule has already been
     * printed above, such as straight after a section heading.
     */
    private static void printColumnTitles() {
        System.out.printf("  %-3s %-5s %-20s %-12s %10s %6s%n",
                          "No", "ID", "Name", "Department", "Salary", "Years");
        System.out.println(ConsoleUI.rule('-'));
    }

    /** Column titles with a rule above and below, for a table on its own. */
    private static void printTableHeader() {
        System.out.println(ConsoleUI.rule('-'));
        printColumnTitles();
    }

    private static void printRow(int position, Employee employee) {
        System.out.printf("  %-3d %-5d %-20s %-12s %10.3f %6d%n",
                          position,
                          employee.getEmployeeId(),
                          employee.getEmployeeName(),
                          employee.getDepartment(),
                          employee.getSalary(),
                          employee.getYearsOfService());
    }

    /**
     * Searches the list for a matching id and returns null when there is none.
     */
    private static Employee findById(int id) {
        for (Employee employee : employeeList) {
            if (employee.getEmployeeId() == id) {
                return employee;
            }
        }
        return null;
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (!keyboard.hasNextInt()) {
            String rubbish = keyboard.next();
            System.out.println("  \"" + rubbish + "\" is not a whole number.");
            System.out.print(prompt);
        }
        return keyboard.nextInt();
    }

    private static double readDouble(String prompt) {
        System.out.print(prompt);
        while (!keyboard.hasNextDouble()) {
            String rubbish = keyboard.next();
            System.out.println("  \"" + rubbish + "\" is not a number.");
            System.out.print(prompt);
        }
        return keyboard.nextDouble();
    }
}
