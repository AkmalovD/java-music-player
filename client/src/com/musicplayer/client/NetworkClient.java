package com.musicplayer.client;

import com.musicplayer.models.Track;
import java.io.*;
import java.net.*;
import java.util.*;

/**
 * Network client for communication with music server
 */
public class NetworkClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private String serverHost;
    private int serverPort;
    private boolean connected;
    
    public NetworkClient(String host, int port) {
        this.serverHost = host;
        this.serverPort = port;
        this.connected = false;
    }
    
    /**
     * Connect to server
     */
    public boolean connect() {
        try {
            socket = new Socket(serverHost, serverPort);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            connected = true;
            
            // Read welcome message
            String welcome = in.readLine();
            System.out.println("[Client] " + welcome);
            
            return true;
        } catch (IOException e) {
            System.err.println("[Client] Connection failed: " + e.getMessage());
            connected = false;
            return false;
        }
    }
    
    /**
     * Disconnect from server
     */
    public void disconnect() {
        try {
            if (connected) {
                out.println("DISCONNECT");
                out.flush();
            }
            
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
            
            connected = false;
            System.out.println("[Client] Disconnected from server.");
        } catch (IOException e) {
            System.err.println("[Client] Error disconnecting: " + e.getMessage());
        }
    }
    
    /**
     * Request list of all tracks from server
     */
    public List<Track> requestTrackList() {
        List<Track> tracks = new ArrayList<>();
        
        if (!connected) {
            System.err.println("[Client] Not connected to server.");
            return tracks;
        }
        
        try {
            out.println("LIST_TRACKS");
            out.flush();
            
            String response = in.readLine();
            if (response == null || !response.startsWith("OK")) {
                System.err.println("[Client] Invalid response: " + response);
                return tracks;
            }
            
            String[] parts = response.split("\\|");
            int trackCount = Integer.parseInt(parts[1]);
            
            for (int i = 0; i < trackCount; i++) {
                String trackData = in.readLine();
                Track track = Track.fromProtocolString(trackData);
                if (track != null) {
                    tracks.add(track);
                }
            }
            
            String end = in.readLine();
            if (!"END".equals(end)) {
                System.err.println("[Client] Protocol error: expected END");
            }
            
            System.out.println("[Client] Received " + tracks.size() + " tracks from server.");
            
        } catch (IOException e) {
            System.err.println("[Client] Error requesting track list: " + e.getMessage());
        }
        
        return tracks;
    }
    
    /**
     * Request and download audio file from server
     */
    public File downloadTrack(int trackId, String savePath) {
        if (!connected) {
            System.err.println("[Client] Not connected to server.");
            return null;
        }
        
        try {
            out.println("STREAM|" + trackId);
            out.flush();
            
            String response = in.readLine();
            if (response == null || !response.startsWith("OK")) {
                System.err.println("[Client] Server error: " + response);
                return null;
            }
            
            String[] parts = response.split("\\|");
            long fileSize = Long.parseLong(parts[1]);
            
            // Receive file data
            File outputFile = new File(savePath);
            outputFile.getParentFile().mkdirs();
            
            try (InputStream is = socket.getInputStream();
                 FileOutputStream fos = new FileOutputStream(outputFile)) {
                
                byte[] buffer = new byte[8192];
                long totalReceived = 0;
                int bytesRead;
                
                while (totalReceived < fileSize && 
                       (bytesRead = is.read(buffer, 0, 
                           (int) Math.min(buffer.length, fileSize - totalReceived))) != -1) {
                    fos.write(buffer, 0, bytesRead);
                    totalReceived += bytesRead;
                }
                
                System.out.println("[Client] Downloaded: " + outputFile.getName() + 
                                   " (" + totalReceived + " bytes)");
            }
            
            return outputFile;
            
        } catch (IOException e) {
            System.err.println("[Client] Error downloading track: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Check if connected to server
     */
    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }
}
