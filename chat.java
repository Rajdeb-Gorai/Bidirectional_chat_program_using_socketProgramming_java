import java.util.*;
import java.net.*;
import java.io.*;


class Sender extends Thread{
    private PrintWriter send;
    private Scanner sc;
    private Random rand;

    public Sender(PrintWriter send){
        this.send = send;
        this.sc = new Scanner(System.in);
        this.rand = new Random();
    }

    public void run(){
        try{
            while(true){
                String msg = sc.nextLine();
                System.out.println();

                int size = msg.length();
                int i = 1;

                while(i <= size){
                    boolean choice = rand.nextBoolean();
                    System.out.println("Frame " + i + " sent...");
                    if(choice){
                        send.println(msg.charAt(i-1));
                        System.out.println("ACK Recieved for frame " + i);
                        i = i+1;
                    }
                    else{                       
                        System.out.println("ACK not recieved for frame " + i + "\nRetransmitting frame " + i + "...");
                    }
                }
                send.println("///");
                System.out.println("Full message Transmitted\n");


                if(msg.equals("EXIT")){
                    System.out.println("Chat has ended...");
                    break;
                }
            }
        }
        catch(Exception e){
            System.out.println("Connection closed...");
        }
    }
}

class Reciever extends Thread{
    private BufferedReader recieve;

    public Reciever(BufferedReader recieve){
        this.recieve = recieve;
    }

    public void run(){
        try{
            while(true){
                ArrayList<String> characters = new ArrayList<>();
                int i = 1;
                System.out.println();

                while(true){
                    String fragments = recieve.readLine();
                    if(fragments.equals("///")){
                        break;
                    }
                    characters.add(fragments);
                    System.out.println("Ack " + i + " sent successfully ");
                    i++;
                }

                StringBuilder sb = new StringBuilder();
                for(String s : characters){
                    sb.append(s);
                }
                String msg = sb.toString();

                if(msg.equals("EXIT")){
                    System.out.println("chat ended...");
                    break;
                }
                System.out.println("\n[peer] " + msg);
            }
        }
        catch(IOException e){
            System.out.println("Connection closed.");
        }
    }
}



public class chat {
    public static void main(String[] args){

        int port = 5000;
        try{
            Socket pipe = new Socket("127.0.0.1",port);
            System.out.println("Acting as client... \nConnected to the server...");

            BufferedReader recieve = new BufferedReader(new InputStreamReader(pipe.getInputStream()));
            PrintWriter send = new PrintWriter(pipe.getOutputStream(), true);

            new Sender(send).start();
            new Reciever(recieve).start();
        }
        catch(IOException e){
            try{
                ServerSocket door = new ServerSocket(port);
                System.out.println("Acting as server... \nReady to connect with client...");
                Socket pipe = door.accept();
                System.out.println("Connected to the client..."); 
                
                
                BufferedReader recieve = new BufferedReader(new InputStreamReader(pipe.getInputStream()));
                PrintWriter send = new PrintWriter(pipe.getOutputStream(), true);

                new Sender(send).start();
                new Reciever(recieve).start();
            }
            catch(IOException ex){
                System.out.println("Failed to initiate the server...");
            }
        }
    }
}
