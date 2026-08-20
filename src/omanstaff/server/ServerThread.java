// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Task 3 - server side

package omanstaff.server;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import omanstaff.db.DatabaseConnection;
import omanstaff.model.AppraisalResult;
import omanstaff.model.Employee;
import omanstaff.model.PerformanceScore;
import omanstaff.util.ConsoleUI;

/**
 * Handles one client from start to finish.
 *
 * ServerMain creates a new instance for every socket it accepts and runs it on
 * its own Thread. Because each object keeps its own socket and its own database
 * connection, two clients can be served at the same time without their data
 * getting mixed up.
 *
 * Runnable is used rather than extending Thread. It leaves the class free to
 * extend something else later, and it suits work that is handed to a thread
 * rather than being a thread itself.
 */
public class ServerThread implements Runnable {

    private final Socket clientSocket;
    private final int    clientNumber;

    /**
     * One query brings back the employee row and the score row together.
     * Splitting this into two statements would mean two round trips to Derby
     * for data that always belongs to the same person.
     *
     * The schema name is built from the constant in DatabaseConnection so the
     * query and the connection can never drift apart.
     *
     * The question mark is a placeholder filled in by PreparedStatement.
     * Building the SQL by joining strings would leave the query open to
     * SQL injection.
     */
    private static final String QUERY =
            "SELECT e.EMPLOYEEID, e.EMPLOYEENAME, e.DEPARTMENT, e.SALARY, e.YEARSOFSERVICE, "
          + "       p.WORKQUALITYSCORE, p.ATTENDANCESCORE, p.TEAMWORKSCORE, p.FLEXIBILITYSCORE "
          + "FROM " + DatabaseConnection.SCHEMA + ".EMPLOYEE e "
          + "JOIN " + DatabaseConnection.SCHEMA + ".PERFORMANCESCORE p "
          + "  ON e.EMPLOYEEID = p.EMPLOYEEID "
          + "WHERE e.EMPLOYEEID = ?";

    public ServerThread(Socket clientSocket, int clientNumber) {
        this.clientSocket = clientSocket;
        this.clientNumber = clientNumber;
    }

    /**
     * The work the thread carries out once it is started.
     */
    @Override
    public void run() {
        Connection connection = null;
        String threadName = Thread.currentThread().getName();

        // try-with-resources closes both streams when the block ends, whether
        // it ended normally or through an exception.
        try (DataInputStream  input  = new DataInputStream(clientSocket.getInputStream());
             DataOutputStream output = new DataOutputStream(clientSocket.getOutputStream())) {

            // The client sends nothing but the employee id, written as an int.
            int employeeId = input.readInt();
            ConsoleUI.log("Client " + clientNumber + " on " + threadName
                        + " requested employee " + employeeId);

            connection = DatabaseConnection.getConnection();
            ConsoleUI.log("Client " + clientNumber + " database connection opened");

            PreparedStatement statement = connection.prepareStatement(QUERY);
            statement.setInt(1, employeeId);

            ResultSet resultSet = statement.executeQuery();

            // Employee id is the primary key, so at most one row can come back.
            // If next() is false the id was simply not in the table.
            if (resultSet.next()) {
                Employee employee = readEmployee(resultSet);
                PerformanceScore scores = readScores(resultSet);

                AppraisalResult result = AppraisalCalculator.evaluate(employee, scores);

                ConsoleUI.log("Client " + clientNumber + " -> " + employee.getEmployeeName()
                            + " scored " + String.format("%.2f", result.getOverallScore())
                            + ", " + result.getFeedbackCategory());

                sendSuccess(output, employee, scores, result);
            } else {
                ConsoleUI.log("Client " + clientNumber + " -> no employee with id " + employeeId);
                sendFailure(output, "No employee record exists for ID " + employeeId);
            }

            resultSet.close();
            statement.close();

        } catch (SQLException e) {
            ConsoleUI.log("Client " + clientNumber + " database problem: " + e.getMessage());
        } catch (IOException e) {
            ConsoleUI.log("Client " + clientNumber + " connection problem: " + e.getMessage());
        } finally {
            // The database connection is released here so it is freed even if
            // the query threw. Task 3 asks for the connection to be closed when
            // the work is done, and this is the point where that is guaranteed.
            DatabaseConnection.close(connection);
            ConsoleUI.log("Client " + clientNumber + " database connection closed");
            closeSocket();
        }
    }

    /**
     * Copies the employee columns out of the current row.
     */
    private Employee readEmployee(ResultSet resultSet) throws SQLException {
        Employee employee = new Employee();
        employee.setEmployeeId(resultSet.getInt("EMPLOYEEID"));
        employee.setEmployeeName(resultSet.getString("EMPLOYEENAME"));
        employee.setDepartment(resultSet.getString("DEPARTMENT"));
        employee.setSalary(resultSet.getDouble("SALARY"));
        employee.setYearsOfService(resultSet.getInt("YEARSOFSERVICE"));
        return employee;
    }

    /**
     * Copies the four appraisal marks out of the same row.
     */
    private PerformanceScore readScores(ResultSet resultSet) throws SQLException {
        PerformanceScore scores = new PerformanceScore();
        scores.setEmployeeId(resultSet.getInt("EMPLOYEEID"));
        scores.setWorkQualityScore(resultSet.getDouble("WORKQUALITYSCORE"));
        scores.setAttendanceScore(resultSet.getDouble("ATTENDANCESCORE"));
        scores.setTeamworkScore(resultSet.getDouble("TEAMWORKSCORE"));
        scores.setFlexibilityScore(resultSet.getDouble("FLEXIBILITYSCORE"));
        return scores;
    }

    /**
     * Writes the reply for an id that was found.
     *
     * The first value is a flag saying whether a record came back. The client
     * reads that flag first and only then decides how many more values to
     * expect, which stops it from blocking on data that was never sent.
     *
     * The order used here has to match the order the client reads in.
     */
    private void sendSuccess(DataOutputStream output, Employee employee,
                             PerformanceScore scores, AppraisalResult result) throws IOException {
        output.writeBoolean(true);

        output.writeUTF(employee.getEmployeeName());
        output.writeUTF(employee.getDepartment());
        output.writeDouble(employee.getSalary());
        output.writeInt(employee.getYearsOfService());

        output.writeDouble(scores.getWorkQualityScore());
        output.writeDouble(scores.getAttendanceScore());
        output.writeDouble(scores.getTeamworkScore());
        output.writeDouble(scores.getFlexibilityScore());

        output.writeDouble(result.getOverallScore());
        output.writeUTF(result.getFeedbackCategory());
        output.writeDouble(result.getBonusAmount());
        output.writeUTF(result.getPromotionRecommendation());

        // flush pushes everything out of the buffer now instead of waiting for
        // the stream to close, so the client is not left waiting.
        output.flush();
    }

    /**
     * Writes the reply for an id that was not in the database.
     */
    private void sendFailure(DataOutputStream output, String message) throws IOException {
        output.writeBoolean(false);
        output.writeUTF(message);
        output.flush();
    }

    private void closeSocket() {
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
                ConsoleUI.log("Client " + clientNumber + " disconnected");
                ConsoleUI.blank();
            }
        } catch (IOException e) {
            ConsoleUI.log("Could not close socket: " + e.getMessage());
        }
    }
}
