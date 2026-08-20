// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Task 2 - client side

package omanstaff.client;

/**
 * Starting point of the client side.
 *
 * Task 2 asks for a main class that creates a Thread object and starts it, so
 * this class stays deliberately small. All of the real work sits in
 * ClientThread, and main only puts it on a thread and waits for it to finish.
 */
public class ClientMain {

    public static void main(String[] args) {

        ClientThread work = new ClientThread();
        Thread clientThread = new Thread(work);

        // start() hands the run() method to a new thread. Calling run()
        // directly would execute it on the main thread instead, and the
        // program would no longer be multithreaded.
        clientThread.start();

        try {
            // join() holds main here until the client thread has finished, so
            // the closing message is printed after the report and not in the
            // middle of it.
            clientThread.join();
        } catch (InterruptedException e) {
            System.out.println("The client thread was interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }

        System.out.println("Client finished.");
    }
}
