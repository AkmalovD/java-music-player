package com.musicplayer.server;

import com.musicplayer.models.*;
import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Music Streaming Server
 * Handles multiple client connections and serves music library
 */
public class MusicServer {
    private static final int PORT = 8888;
    private MusicLibrary library;
    private ServerSocket serverSocket;
    private boolean isRunning;
    
    public MusicServer() {
        this.library = new MusicLibrary();
        this.isRunning = false;
        initializeLibrary();
    }
    
    /**
     * Initialize library with sample tracks
     */
    private void initializeLibrary() {
        // Add sample tracks (matching the C++ project)
        library.addTrack(new Track(0, "Linkin Park - Numb", 187, "resources/music/linkin_park_numb.mp3"));
        library.addTrack(new Track(0, "Daft Punk - Get Lucky", 248, "resources/music/daft_punk_get_lucky.mp3"));
        library.addTrack(new Track(0, "Queen - Bohemian Rhapsody", 354, "resources/music/queen_bohemian_rhapsody.mp3"));
        library.addTrack(new Track(0, "Metallica - Enter Sandman", 331, "resources/music/metallica_enter_sandman.mp3"));
        library.addTrack(new Track(0, "Eminem - Lose Yourself", 326, "resources/music/eminem_lose_yourself.mp3"));
        library.addTrack(new Track(0, "Hans Zimmer - Time", 274, "resources/music/hans_zimmer_time.mp3"));
        
        System.out.println("[Server] Library initialized with " + library.size() + " tracks.");
    }
    
    /**
     * Start the server
     */
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            isRunning = true;
            
            System.out.println("========================================");
            System.out.println("   MUSIC STREAMING SERVER v1.0");
            System.out.println("========================================");
            System.out.println("Server started on port: " + PORT);
            System.out.println("Waiting for clients...");
            System.out.println("Type 'quit' to shutdown server");
            System.out.println("========================================\n");
            
            // Start console command thread
            Thread consoleThread = new Thread(this::handleConsoleCommands);
            consoleThread.setDaemon(true);
            consoleThread.start();
            
            // Accept client connections
            while (isRunning) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    ClientHandler handler = new ClientHandler(clientSocket, library);
                    Thread clientThread = new Thread(handler);
                    clientThread.start();
                } catch (SocketException e) {
                    if (!isRunning) {
                        break; // Server was stopped intentionally
                    }
                    throw e;
                }
            }
            
        } catch (IOException e) {
            System.err.println("[Server] Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            stop();
        }
    }
    
    /**
     * Handle console commands
     */
    private void handleConsoleCommands() {
        Scanner scanner = new Scanner(System.in);
        
        while (isRunning) {
            String command = scanner.nextLine().trim().toLowerCase();
            
            switch (command) {
                case "quit":
                case "exit":
                case "stop":
                    System.out.println("[Server] Shutting down...");
                    stop();
                    System.exit(0);
                    break;
                    
                case "list":
                    library.display();
                    break;
                    
                case "status":
                    System.out.println("[Server] Status: Running");
                    System.out.println("[Server] Port: " + PORT);
                    System.out.println("[Server] Tracks: " + library.size());
                    break;
                    
                case "help":
                    System.out.println("\nAvailable commands:");
                    System.out.println("  list   - Show all tracks in library");
                    System.out.println("  status - Show server status");
                    System.out.println("  quit   - Stop server");
                    System.out.println();
                    break;
                    
                default:
                    if (!command.isEmpty()) {
                        System.out.println("[Server] Unknown command: " + command);
                        System.out.println("Type 'help' for available commands.");
                    }
            }
        }
    }
    
    /**
     * Stop the server
     */
    public void stop() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                System.out.println("[Server] Server stopped.");
            }
        } catch (IOException e) {
            System.err.println("[Server] Error stopping server: " + e.getMessage());
        }
    }
    
    /**
     * Main entry point
     */
    public static void main(String[] args) {
        MusicServer server = new MusicServer();
        server.start();
    }
}
