import java.net.*;
import java.io.*;
import java.util.*;

class Sender extends Thread {
    private PrintWriter send;
    private Scanner sc;
    private Random rand;
    // Map<Integer, Character> frameMap;

    public Sender(PrintWriter send) {
        this.send = send;
        this.sc = new Scanner(System.in);
        this.rand = new Random();
        // this.frameMap = new HashMap<>();
    }

    public void run() {
        while (true) {
            String msg = sc.nextLine();
            int size = msg.length();
            Map<Integer, Character> frameMap = new HashMap<>();
            Map<Integer, Character> transmit = new HashMap<>();
            Map<Integer, Character> failed = new HashMap<>();
            Map<Integer, Character> transmitted = new HashMap<>();

            send.println(size);

            for(int i = 0; i < size; i++){ // putting each character into map so that we can track all of that
                frameMap.put(i, msg.charAt(i));
            }

            int windowSize = 4;
            int start = 0;
            int end = msg.length()-1;


            while(start < size){
                System.out.println("\nCurrent Window : [" + start + " - " + (start+windowSize) + "]");

                for(int i = start; i < start + windowSize && i < size; i++){
                    if(transmit.containsKey(i)){
                        continue;
                    }
                    transmit.put(i, frameMap.get(i));
                }

                for(int i = start; i < start+windowSize && i < size; i++){
                    if(!transmitted.containsKey(i)){
                        char ch = transmit.get(i);
                        boolean ack = rand.nextBoolean();

                        if(ack){
                            System.out.println("Transmitted frame " + i + "\nRecieved ACK for Frame " + i);
                            send.println(i);
                            send.println(ch);
                            transmit.remove(i);
                            transmitted.put(i, ch);
                        }
                        else{
                            System.out.println("Transmitted frame " + i + "\nACK not recieved...");
                            failed.put(i, ch);
                            transmit.remove(i);
                        }
                    }
                }

                transmit.putAll(failed);
                failed.clear();


                while(start < size && transmitted.containsKey(start)){
                    start++;
                }
            }

            

            if (msg.equalsIgnoreCase("exit")) {
                System.out.println("Chat ended by this side.");
                break;
            }
            send.println("///");
            send.println("///");
            System.out.println("\nFull Transmission Successfull...\n");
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
            System.out.println();
            while (true) {
                Map<Integer, String> data = new HashMap<>();
                String size = recieve.readLine();
                int n = Integer.parseInt(size);

                while(true){
                    String fragment1 = recieve.readLine();
                    String fragment2 = recieve.readLine();

                    if(fragment1.equals("///") || fragment2.equals("///")){
                        break;
                    }
                    int index = Integer.parseInt(fragment1);
                    data.put(index, fragment2);
                    System.out.println("ACK sent for frame " + index);
                }

                StringBuilder sb = new StringBuilder();
                for(int i = 0; i < n; i++){
                    if(data.containsKey(i)){
                        sb.append(data.get(i));
                    }
                    else{
                        sb.append("_"); // placeholder for missing
                    }
                    
                }

                String msg = sb.toString();

                if (msg == null || msg.equalsIgnoreCase("exit")) {
                    System.out.println("Chat ended by other side.");
                    break;
                }
                System.out.println("\nReceived: " + msg + "\n");
            }
        } catch (IOException e) {
            System.out.println("Connection closed.");
        }
    }
}

public class SelectiveRepeat {
    public static void main(String[] args) {
        int port = 5000;

        try {
            // Try to connect as CLIENT first
            Socket pipe = new Socket("127.0.0.1", port);
            System.out.println("\nActing as CLIENT... connected to server.\n");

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
                System.out.println("\nActing as SERVER... waiting for client.");
                Socket pipe = door.accept();
                System.out.println("Client connected!\n");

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



