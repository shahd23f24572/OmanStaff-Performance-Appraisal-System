// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Task 2 - client side

package omanstaff.client;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

import omanstaff.util.ConsoleUI;

/**
 * Everything the client does happens here.
 *
 * The thread asks for an employee id, checks it, opens a socket to the server,
 * sends the id, waits for the reply and prints it. The user interface is the
 * console, so there is no Swing or JavaFX anywhere in this class.
 */
public class ClientThread implements Runnable {

    private static final String SERVER_ADDRESS = "localhost";

    /** Must match the port ServerMain opens. */
    private static final int    SERVER_PORT    = 5572;

    /**
     * Employee ids in the database are three digit numbers starting at 101.
     * Anything outside a sensible range is rejected before a socket is opened,
     * because there is no point asking the server about an id that cannot exist.
     */
    private static final int MIN_VALID_ID = 1;
    private static final int MAX_VALID_ID = 99999;

    /** Returned by readEmployeeId when the input ended before an ID was given. */
    private static final int NO_INPUT = -1;

    @Override
    public void run() {

        Scanner keyboard = new Scanner(System.in);

        ConsoleUI.banner("Client Side (Task 2)",
                         "Connects to " + SERVER_ADDRESS + " on port " + SERVER_PORT);

        int employeeId = readEmployeeId(keyboard);

        if (employeeId == NO_INPUT) {
            return;
        }

        // try-with-resources handles the socket and both streams, so no
        // separate close is needed at the end even if something goes wrong.
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
             DataOutputStream output = new DataOutputStream(socket.getOutputStream());
             DataInputStream  input  = new DataInputStream(socket.getInputStream())) {

            output.writeInt(employeeId);
            output.flush();

            // The first thing back is a flag. Reading it before anything else
            // is what tells the client how much more data is coming.
            boolean recordFound = input.readBoolean();

            if (recordFound) {
                displayResult(employeeId, input);
            } else {
                String message = input.readUTF();
                ConsoleUI.blank();
                System.out.println(ConsoleUI.rule('-'));
                System.out.println("  The server replied: " + message);
                System.out.println(ConsoleUI.rule('-'));
            }

        } catch (IOException e) {
            ConsoleUI.blank();
            System.out.println("  Could not reach the server: " + e.getMessage());
            System.out.println("  Check that ServerMain is running before starting the client.");
        }

        ConsoleUI.blank();
        System.out.println("  Connection closed.");
    }

    /**
     * Keeps asking until a usable employee id is typed.
     *
     * hasNextInt() is checked first because nextInt() throws if the user types
     * letters, and a crash in the middle of an appraisal looks worse than a
     * polite second attempt. The bad token has to be consumed with next(),
     * otherwise the loop would read the same rubbish forever.
     */
    private int readEmployeeId(Scanner keyboard) {
        while (true) {
            System.out.print("  Enter the Employee ID: ");

            // hasNext() is checked before anything else. It is false when the
            // input has ended, which happens if the window is closed or the
            // program is run with a file piped into it. Without this check the
            // next read would throw NoSuchElementException and the program
            // would end on a stack trace instead of a message.
            if (!keyboard.hasNext()) {
                System.out.println();
                System.out.println("  No input received. Closing the client.");
                return NO_INPUT;
            }

            if (!keyboard.hasNextInt()) {
                String rubbish = keyboard.next();
                System.out.println("  \"" + rubbish + "\" is not a number. Try again.");
                continue;
            }

            int value = keyboard.nextInt();

            if (value < MIN_VALID_ID || value > MAX_VALID_ID) {
                System.out.println("  An employee ID has to be between "
                                 + MIN_VALID_ID + " and " + MAX_VALID_ID + ". Try again.");
                continue;
            }

            return value;
        }
    }

    /**
     * Reads the twelve values the server sends and lays them out on screen.
     *
     * The read order here mirrors the write order in ServerThread.sendSuccess.
     * If one side is changed the other has to change with it, because the
     * stream carries no field names, only raw values in sequence.
     */
    private void displayResult(int employeeId, DataInputStream input) throws IOException {

        String name       = input.readUTF();
        String department = input.readUTF();
        double salary     = input.readDouble();
        int    years      = input.readInt();

        double workQuality = input.readDouble();
        double attendance  = input.readDouble();
        double teamwork    = input.readDouble();
        double flexibility = input.readDouble();

        double overallScore = input.readDouble();
        String feedback     = input.readUTF();
        double bonusAmount  = input.readDouble();
        String promotion    = input.readUTF();

        ConsoleUI.blank();
        ConsoleUI.section("Employee details");
        ConsoleUI.field("Employee ID", String.valueOf(employeeId));
        ConsoleUI.field("Name", name);
        ConsoleUI.field("Department", department);
        ConsoleUI.field("Salary", String.format("%.3f OMR", salary));
        ConsoleUI.field("Years of Service", String.valueOf(years));

        ConsoleUI.section("Performance parameters");
        System.out.printf("  %-16s %5s   %5s   %11s%n",
                          "Parameter", "Weight", "Mark", "Contributes");
        ConsoleUI.parameterLine("Work Quality", workQuality, 35);
        ConsoleUI.parameterLine("Attendance",   attendance,  25);
        ConsoleUI.parameterLine("Teamwork",     teamwork,    25);
        ConsoleUI.parameterLine("Flexibility",  flexibility, 15);
        System.out.printf("  %-16s %4d%%   %5s   %11.2f%n", "TOTAL", 100, "", overallScore);

        ConsoleUI.section("Appraisal result");
        ConsoleUI.field("Overall Score", String.format("%.2f", overallScore));
        ConsoleUI.field("Feedback", feedback);
        ConsoleUI.field("Bonus Amount", String.format("%.3f OMR", bonusAmount));
        ConsoleUI.field("Recommendation", promotion);

        System.out.println(ConsoleUI.rule('='));
    }
}
