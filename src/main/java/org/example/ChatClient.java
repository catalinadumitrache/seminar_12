package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {

    private static final String HOST = "localhost";
    private static final int PORT = 5001;

    public static void main(String[] args) {

        try (
                Socket socket = new Socket(HOST, PORT);
                BufferedReader serverIn = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter serverOut = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in))
        ) {

            System.out.println(serverIn.readLine());

            System.out.print("Name: ");
            String name = userInput.readLine();
            serverOut.println(name);

            String welcomeMessage = serverIn.readLine();
            System.out.println(welcomeMessage);

            System.out.println("Write your messages below. Type /exit to leave.");
            System.out.println();

            Thread receiverThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String serverMessage;

                        while ((serverMessage = serverIn.readLine()) != null) {
                            System.out.println(serverMessage);
                        }

                    } catch (IOException e) {
                        System.out.println("Disconnected from server.");
                    }
                }
            });

            receiverThread.setDaemon(true);
            receiverThread.start();

            String message;

            while ((message = userInput.readLine()) != null) {
                serverOut.println(message);

                if (message.equalsIgnoreCase("/exit") || message.equalsIgnoreCase("exit")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Could not connect to server.");
        }
    }
}