import java.net.*;
import java.io.*;
import java.util.*;

class Sender extends Thread {
    private PrintWriter send;
    private Scanner sc;

    public Sender(PrintWriter send) {
        this.send = send;
        this.sc = new Scanner(System.in);
    }

    public void run() {
        while (true) {
            String msg = sc.nextLine();
            send.println(msg);

            if (msg.equalsIgnoreCase("exit")) {
                System.out.println("Chat ended by this side.");
                break;
            }
        }
    }
}

class Receiver extends Thread {
    private BufferedReader recieve;

    public Receiver(BufferedReader recieve) {
        this.recieve = recieve;
    }

    public void run() {
        try {
            while (true) {
                String msg = recieve.readLine();
                if (msg == null || msg.equalsIgnoreCase("exit")) {
                    System.out.println("Chat ended by other side.");
                    break;
                }
                System.out.println("Received: " + msg);
            }
        } catch (IOException e) {
            System.out.println("Connection closed.");
        }
    }
}

public class ChatNode {
    public static void main(String[] args) {
        int port = 5000;

        try {
            // Try to connect as CLIENT first
            Socket pipe = new Socket("127.0.0.1", port);
            System.out.println("Acting as CLIENT... connected to server.");

            BufferedReader recieve = new BufferedReader(
                new InputStreamReader(pipe.getInputStream())
            );
            PrintWriter send = new PrintWriter(pipe.getOutputStream(), true);

            new Sender(send).start();
            new Receiver(recieve).start();

        } catch (IOException e) {
            // If client connection fails, act as SERVER
            try {
                ServerSocket door = new ServerSocket(port);
                System.out.println("Acting as SERVER... waiting for client.");
                Socket pipe = door.accept();
                System.out.println("Client connected!");

                BufferedReader recieve = new BufferedReader(
                    new InputStreamReader(pipe.getInputStream())
                );
                PrintWriter send = new PrintWriter(pipe.getOutputStream(), true);

                new Sender(send).start();
                new Receiver(recieve).start();

            } catch (IOException ex) {
                System.out.println("Unable to start server.");
            }
        }
    }
}