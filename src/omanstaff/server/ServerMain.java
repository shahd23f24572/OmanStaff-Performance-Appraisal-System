// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Task 3 - server side

package omanstaff.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import omanstaff.db.DatabaseConnection;
import omanstaff.util.ConsoleUI;

/**
 * Starting point of the server side.
 *
 * The program opens a ServerSocket, waits for clients, and gives each one its
 * own Thread so that a slow database lookup for one user does not hold up
 * anybody else. The server keeps running until the window is closed, which is
 * what lets the same session answer several client runs in a row.
 */
public class ServerMain {

    /**
     * Any free port above 1024 would work. 5572 is used here because it is the
     * last four digits of my student ID, which keeps this program clear of
     * whatever else happens to be listening on the machine. The client has to
     * be pointed at the same number.
     */
    public static final int PORT = 5572;

    public static void main(String[] args) {

        ConsoleUI.banner("Server Side (Task 3)",
                         "Database: " + DatabaseConnection.DATABASE_NAME
                       + "    User: " + DatabaseConnection.SCHEMA);

        ServerSocket serverSocket = null;
        int clientCounter = 0;

        try {
            // Binding the port can fail if another program already holds it,
            // which is why this sits inside the try block.
            serverSocket = new ServerSocket(PORT);

            System.out.println(ConsoleUI.rule('-'));
            System.out.println("  Server ready. Waiting for clients.");
            System.out.println(ConsoleUI.rule('-'));
            ConsoleUI.blank();

            while (true) {
                // accept() blocks here until a client connects. The Socket it
                // returns is the private line to that one client.
                Socket clientSocket = serverSocket.accept();
                clientCounter++;

                ConsoleUI.log("Client " + clientCounter + " connected from "
                            + clientSocket.getInetAddress().getHostAddress());

                // The Runnable holds the work, the Thread runs it. Creating the
                // thread inside the loop is what makes the server multithreaded:
                // control comes straight back to accept() while this client is
                // still being served.
                ServerThread worker = new ServerThread(clientSocket, clientCounter);
                Thread thread = new Thread(worker, "AppraisalWorker-" + clientCounter);
                thread.start();

                ConsoleUI.log("Handed client " + clientCounter + " to thread "
                            + thread.getName() + ", now listening again");
            }

        } catch (IOException e) {
            ConsoleUI.blank();
            ConsoleUI.log("Could not start on port " + PORT + ": " + e.getMessage());
            ConsoleUI.log("Another program may already be using this port.");
        } finally {
            closeServerSocket(serverSocket);
            ConsoleUI.log("Server stopped after serving " + clientCounter + " clients.");
        }
    }

    private static void closeServerSocket(ServerSocket serverSocket) {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                ConsoleUI.log("Server socket closed.");
            }
        } catch (IOException e) {
            ConsoleUI.log("Could not close the server socket: " + e.getMessage());
        }
    }
}
