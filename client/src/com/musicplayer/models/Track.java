package com.musicplayer.models;

import java.io.Serializable;

/**
 * Represents a music track with metadata
 */
public class Track implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private String title;
    private String artist;
    private int duration; // in seconds
    private String filePath;
    
    public Track(int id, String title, String artist, int duration, String filePath) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.duration = duration;
        this.filePath = filePath;
    }
    
    public Track(int id, String fullName, int duration, String filePath) {
        this.id = id;
        this.duration = duration;
        this.filePath = filePath;
        
        // Parse "Artist - Title" format
        if (fullName.contains(" - ")) {
            String[] parts = fullName.split(" - ", 2);
            this.artist = parts[0].trim();
            this.title = parts[1].trim();
        } else {
            this.artist = "Unknown";
            this.title = fullName;
        }
    }
    
    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public int getDuration() { return duration; }
    public String getFilePath() { return filePath; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setArtist(String artist) { this.artist = artist; }
    public void setDuration(int duration) { this.duration = duration; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    
    public String getFullName() {
        return artist + " - " + title;
    }
    
    public String toProtocolString() {
        return id + "|" + title + "|" + artist + "|" + duration + "|" + filePath;
    }
    
    public static Track fromProtocolString(String data) {
        String[] parts = data.split("\\|");
        if (parts.length == 5) {
            return new Track(
                Integer.parseInt(parts[0]),
                parts[1],
                parts[2],
                Integer.parseInt(parts[3]),
                parts[4]
            );
        }
        return null;
    }
    
    @Override
    public String toString() {
        return String.format("[%d] %s - %s (%ds)", id, artist, title, duration);
    }
}
