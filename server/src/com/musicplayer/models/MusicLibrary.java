package com.musicplayer.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Music library - dynamic array implementation
 * Equivalent to the C++ Arraymethod class
 */
public class MusicLibrary {
    private List<Track> tracks;
    private int nextId;
    
    public MusicLibrary() {
        this.tracks = new ArrayList<>();
        this.nextId = 1;
    }
    
    /**
     * Add a track to the library
     */
    public void addTrack(Track track) {
        track.setId(nextId++);
        tracks.add(track);
        System.out.println("[Library] Added: " + track.getFullName());
    }
    
    /**
     * Get track by ID
     */
    public Track getTrackById(int id) {
        for (Track track : tracks) {
            if (track.getId() == id) {
                return track;
            }
        }
        return null;
    }
    
    /**
     * Get track by index
     */
    public Track getTrackByIndex(int index) {
        if (index >= 0 && index < tracks.size()) {
            return tracks.get(index);
        }
        return null;
    }
    
    /**
     * Remove track by index
     */
    public boolean removeTrackByIndex(int index) {
        if (index >= 0 && index < tracks.size()) {
            Track removed = tracks.remove(index);
            System.out.println("[Library] Removed: " + removed.getFullName());
            return true;
        }
        return false;
    }
    
    /**
     * Get all tracks
     */
    public List<Track> getAllTracks() {
        return new ArrayList<>(tracks);
    }
    
    /**
     * Get library size
     */
    public int size() {
        return tracks.size();
    }
    
    /**
     * Display all tracks
     */
    public void display() {
        if (tracks.isEmpty()) {
            System.out.println("Library is empty.");
            return;
        }
        
        System.out.println("\n--- MUSIC LIBRARY ---");
        for (int i = 0; i < tracks.size(); i++) {
            System.out.println(i + ". " + tracks.get(i).getFullName());
        }
        System.out.println("---------------------");
    }
}
