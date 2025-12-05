package com.musicplayer.server;

import com.musicplayer.models.*;
import java.io.*;
import java.net.*;
import java.util.List;

/**
 * Client handler - processes requests from a single client
 */
public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private MusicLibrary library;
    private BufferedReader in;
    private PrintWriter out;
    private String clientName;
    
    public ClientHandler(Socket socket, MusicLibrary library) {
        this.clientSocket = socket;
        this.library = library;
        this.clientName = socket.getInetAddress().getHostAddress();
    }
    
    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            
            System.out.println("[Server] Client connected: " + clientName);
            out.println("WELCOME|Music Streaming Server v1.0");
            
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                System.out.println("[" + clientName + "] Request: " + inputLine);
                processCommand(inputLine);
            }
            
        } catch (IOException e) {
            System.out.println("[Server] Client disconnected: " + clientName);
        } finally {
            closeConnection();
        }
    }
    
    private void processCommand(String command) {
        String[] parts = command.split("\\|");
        String cmd = parts[0];
        
        try {
            switch (cmd) {
                case "LIST_TRACKS":
                    handleListTracks();
                    break;
                    
                case "GET_TRACK":
                    if (parts.length > 1) {
                        int trackId = Integer.parseInt(parts[1]);
                        handleGetTrack(trackId);
                    } else {
                        out.println("ERROR|Invalid GET_TRACK command");
                    }
                    break;
                    
                case "STREAM":
                    if (parts.length > 1) {
                        int trackId = Integer.parseInt(parts[1]);
                        handleStream(trackId);
                    } else {
                        out.println("ERROR|Invalid STREAM command");
                    }
                    break;
                    
                case "DISCONNECT":
                    out.println("OK|Goodbye");
                    closeConnection();
                    break;
                    
                default:
                    out.println("ERROR|Unknown command: " + cmd);
            }
        } catch (Exception e) {
            out.println("ERROR|" + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleListTracks() {
        List<Track> tracks = library.getAllTracks();
        out.println("OK|" + tracks.size());
        
        for (Track track : tracks) {
            out.println(track.toProtocolString());
        }
        
        out.println("END");
    }
    
    private void handleGetTrack(int trackId) {
        Track track = library.getTrackById(trackId);
        
        if (track != null) {
            out.println("OK");
            out.println(track.toProtocolString());
            out.println("END");
        } else {
            out.println("ERROR|Track not found: " + trackId);
        }
    }
    
    private void handleStream(int trackId) {
        Track track = library.getTrackById(trackId);
        
        if (track == null) {
            out.println("ERROR|Track not found: " + trackId);
            return;
        }
        
        File audioFile = new File(track.getFilePath());
        
        if (!audioFile.exists()) {
            out.println("ERROR|Audio file not found: " + track.getFilePath());
            return;
        }
        
        try {
            // Send file info
            long fileSize = audioFile.length();
            out.println("OK|" + fileSize);
            out.flush();
            
            // Send file data
            try (FileInputStream fis = new FileInputStream(audioFile);
                 OutputStream os = clientSocket.getOutputStream()) {
                
                byte[] buffer = new byte[8192];
                int bytesRead;
                long totalSent = 0;
                
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                    totalSent += bytesRead;
                }
                
                os.flush();
                System.out.println("[Server] Streamed: " + track.getFullName() + 
                                   " (" + totalSent + " bytes)");
            }
            
        } catch (IOException e) {
            System.err.println("[Server] Error streaming: " + e.getMessage());
        }
    }
    
    private void closeConnection() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (clientSocket != null) clientSocket.close();
            System.out.println("[Server] Connection closed: " + clientName);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
