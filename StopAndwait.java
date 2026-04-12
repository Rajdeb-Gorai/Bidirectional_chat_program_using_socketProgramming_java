import java.util.*;
import java.net.*;
import java.io.*;

//------------------ sender class -----------------------------
class Sender extends Thread{ // Thread class for multithreading
    private PrintWriter send; // class for sending data
    private Scanner sc; // class for Scanning keyboard input
    private Random rand; // class for random generator

    public Sender(PrintWriter send){ // constructor
        this.send = send;
        this.sc = new Scanner(System.in); // creating scanner object
        this.rand = new Random(); // creating object for random generator
    }

    public void run(){ // thread for sender class so that it can run simultaneously with the reciever (uses separate thread)
        try{ // for exception handling
            while(true){ // for being continuously scanning
                String msg = sc.nextLine(); // reads the input from keyboard
                System.out.println(); // creates space in the terminal

                int size = msg.length(); // later used to separate the frames (here frames are size of one character)
                int i = 1; // for iteration purpose

                while(i <= size){ // loop till all characters end in the input string
                    boolean choice = rand.nextBoolean(); // generates random boolean (true/false) for simulation
                    System.out.println("Frame " + i + " sent..."); // simulates/shows that the recent frame is being sent
                    if(choice){ // uses choice as boolean (50-50 chance)
                        send.println(msg.charAt(i-1)); // picks the character as string in the position of i
                        System.out.println("ACK Recieved for frame " + i); // simulates that ack for frame is recieved
                        i = i+1; // updates the value for next character in the input string
                    }
                    else{ // if false then simulates that the ack is not recieved             
                        System.out.println("ACK not recieved for frame " + i + "\nRetransmitting frame " + i + "...");
                    }
                }
                send.println("///"); // this is the signal that this is the end of transmission
                System.out.println("Full message Transmitted\n");


                if(msg.equals("EXIT")){ // exiting conditon of the thread, if peer wants to exit from the chat
                    System.out.println("Chat has ended...");
                    break; // break the loop of reading input 
                }
            }
        }
        catch(Exception e){
            System.out.println("Connection closed...");
        }
    }
}

//----------------------------- reciever class ----------------
class Reciever extends Thread{
    private BufferedReader recieve; // class for recieving data

    public Reciever(BufferedReader recieve){ // constructor
        this.recieve = recieve;
    }

    public void run(){ // thread for start recieving data so it can simultaneously run with the sender thread
        try{
            while(true){ // for continuous scanning that is something coming from the other side, running on different thread
                ArrayList<String> characters = new ArrayList<>(); // creating dynamic list, because we do not know how much frames are going to come from the other side
                int i = 1; // for iteration purpose
                System.out.println(); // to create space in the terminal

                while(true){ // loop for continuous recieving frames from other side, gets characters/frames one by one
                    String fragments = recieve.readLine(); // recieves character/frames one by one
                    if(fragments.equals("///")){ // stopping condition for recieving the frames
                        break;
                    }
                    characters.add(fragments); // inserts frames to the dynamic array
                    System.out.println("Ack " + i + " sent successfully "); // simulates that frame is recieved successfully and ack is sent from this side
                    i++; // updating the iteration value
                }

                StringBuilder sb = new StringBuilder(); // creating class to make all the values inside of the dynamic array to string so that we can display the message
                for(String s : characters){ // iteration through each value inside the dynamic string array
                    sb.append(s); // inserting into the class
                }
                String msg = sb.toString(); // converting all the inserted data to single string

                if(msg.equals("EXIT")){ // for cloasing the thread
                    System.out.println("chat ended...");
                    break;
                }
                System.out.println("\n[peer] " + msg); // diplay the merged data
            }
        }
        catch(IOException e){
            System.out.println("Connection closed.");
        }
    }
}



//--------------------------- main class ----------------------------------------------
public class StopAndWait {
    public static void main(String[] args){

        //===========================================================================================================================================================
//=====================================================================================
        String ip = "127.0.0.1";//||||||||||||||||||||||||||||||||||||||||||||||||||||| CHANGE FOR COMMUNICATION BETWEEN DIFFERENT DEVICE (DEFAULT SET TO LOCAL HOST)
//=====================================================================================
        //===========================================================================================================================================================
        int port = 5000; // fixed port number
        //=============================================================================


        try{ // first it will try as client to connect to the wished ip, if not found any server online, it becomes the server later
            Socket pipe = new Socket(ip, port); // socket class for connecting to the ip and port, creating a pipeline from the client side to transfer data
            System.out.println("Acting as client... \nConnected to the server..."); // showing is this server or client

            BufferedReader recieve = new BufferedReader(new InputStreamReader(pipe.getInputStream())); // creating object to recieve data
            PrintWriter send = new PrintWriter(pipe.getOutputStream(), true); // creating object to send data

            new Sender(send).start(); // starting the sender thread
            new Reciever(recieve).start(); // strting the reciever thread
            // now both threads (objects) are running simultaneously
        }
        catch(IOException e){ // as client the program block failed, now it becomes the server
            try{
                ServerSocket door = new ServerSocket(port); // accessing port to this device
                System.out.println("Acting as server... \nReady to connect with client..."); // telling that it is now a server and waiting the client to get connected
                Socket pipe = door.accept(); // whenever client connects, server creates pipeline to transfer data and connects with the client pipe to share data
                System.out.println("Connected to the client..."); 
                
                
                BufferedReader recieve = new BufferedReader(new InputStreamReader(pipe.getInputStream()));  // creating object to recieve data
                PrintWriter send = new PrintWriter(pipe.getOutputStream(), true); // creating object to send data

                new Sender(send).start(); // starting the sender thread
                new Reciever(recieve).start(); // strting the reciever thread
                // now both threads (objects) are running simultaneously
            }
            catch(IOException ex){
                System.out.println("Failed to initiate the server...");
            }
        }
    }
}
