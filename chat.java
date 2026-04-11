import java.util.*;
import java.net.*;
import java.io.*;


class Sender extends Thread{
    private PrintWriter send;
    private Scanner sc;

    public Sender(PrintWriter send){
        this.send = send;
        this.sc = new Scanner(System.in);
    }

    public void run(){
        try{
            while(true){
                String msg = sc.nextLine();
                send.println(msg);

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
                String msg = recieve.readLine();

                if(msg.equals("EXIT")){
                    System.out.println("chat ended...");
                    break;
                }
                System.out.println("[peer] " + msg);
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
