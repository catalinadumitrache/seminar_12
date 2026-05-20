package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ChatServer {

    private static final int PORT = 5001;
    private static final int MAX_CLIENTS = 2;

    private static final List<ClientHandler> clients = new ArrayList<ClientHandler>();

    public static void main(String[] args) {

        System.out.println("Chat server started on port " + PORT);
        System.out.println("Waiting for clients...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            while (true) {
                Socket socket = serverSocket.accept();

                synchronized (clients) {
                    if (clients.size() >= MAX_CLIENTS) {
                        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                        out.println("Server: chat is full. Only 2 clients are allowed.");
                        socket.close();
                    } else {
                        ClientHandler clientHandler = new ClientHandler(socket);
                        clients.add(clientHandler);
                        clientHandler.start();
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private static ClientHandler getOtherClient(ClientHandler currentClient) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                if (client != currentClient) {
                    return client;
                }
            }
        }

        return null;
    }

    private static void removeClient(ClientHandler clientHandler) {
        synchronized (clients) {
            clients.remove(clientHandler);
        }
    }

    private static class ClientHandler extends Thread {

        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String name;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {

            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                out.println("Server: enter your name.");

                name = in.readLine();

                if (name == null || name.trim().isEmpty()) {
                    name = "Unknown";
                }

                System.out.println(name + " connected.");

                out.println("Server: welcome, " + name + ". Type /exit to leave.");

                String message;

                while ((message = in.readLine()) != null) {

                    if (message.equalsIgnoreCase("/exit") || message.equalsIgnoreCase("exit")) {
                        System.out.println(name + " left the chat.");
                        break;
                    }

                    ClientHandler otherClient = getOtherClient(this);

                    if (otherClient == null) {
                        out.println("Server: no other client is connected yet.");
                        System.out.println(name + " tried to send: " + message + " | but no other client is connected.");
                    } else {
                        otherClient.sendMessage(name + ": " + message);

                        System.out.println(name + " -> " + otherClient.getClientName() + ": " + message);
                    }
                }

            } catch (IOException e) {
                System.out.println(name + " disconnected.");
            } finally {
                removeClient(this);
                closeSocket();
            }
        }

        public void sendMessage(String message) {
            out.println(message);
        }

        public String getClientName() {
            return name;
        }

        private void closeSocket() {
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Could not close socket.");
            }
        }
    }
}