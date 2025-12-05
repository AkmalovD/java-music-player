package com.musicplayer.models;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Track queue - FIFO structure for standard playlist
 * Equivalent to the C++ Queue class
 */
public class TrackQueue {
    private Queue<Track> queue;
    private static final int MAX_SIZE = 50;
    
    public TrackQueue() {
        this.queue = new LinkedList<>();
    }
    
    /**
     * Add track to the end of queue
     */
    public boolean enqueue(Track track) {
        if (queue.size() >= MAX_SIZE) {
            System.out.println("[Queue] Queue is full!");
            return false;
        }
        
        queue.offer(track);
        System.out.println("[Queue] Added: " + track.getFullName());
        return true;
    }
    
    /**
     * Remove and return the first track
     */
    public Track dequeue() {
        if (isEmpty()) {
            System.out.println("[Queue] Queue is empty!");
            return null;
        }
        
        Track track = queue.poll();
        return track;
    }
    
    /**
     * Get the first track without removing
     */
    public Track peek() {
        return queue.peek();
    }
    
    /**
     * Check if queue is empty
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }
    
    /**
     * Check if queue is full
     */
    public boolean isFull() {
        return queue.size() >= MAX_SIZE;
    }
    
    /**
     * Get queue size
     */
    public int size() {
        return queue.size();
    }
    
    /**
     * Remove track by index
     */
    public boolean removeByIndex(int index) {
        if (index < 0 || index >= queue.size()) {
            return false;
        }
        
        LinkedList<Track> tempList = new LinkedList<>();
        Track removed = null;
        
        // Transfer tracks before index
        for (int i = 0; i < index; i++) {
            tempList.add(queue.poll());
        }
        
        // Remove the target track
        removed = queue.poll();
        
        // Transfer remaining tracks
        while (!queue.isEmpty()) {
            tempList.add(queue.poll());
        }
        
        // Restore queue
        queue.addAll(tempList);
        
        if (removed != null) {
            System.out.println("[Queue] Removed: " + removed.getFullName());
            return true;
        }
        return false;
    }
    
    /**
     * Display all tracks in queue
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("   (Queue is empty)");
            return;
        }
        
        System.out.println("\n--- Standard Queue ---");
        int count = 1;
        for (Track track : queue) {
            System.out.println(count + ". " + track.getFullName());
            count++;
        }
        System.out.println("----------------------");
    }
    
    /**
     * Get all tracks as list
     */
    public java.util.List<Track> getAllTracks() {
        return new LinkedList<>(queue);
    }
    
    /**
     * Clear the queue
     */
    public void clear() {
        queue.clear();
    }
}
