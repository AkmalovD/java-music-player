package com.musicplayer.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Track stack - LIFO structure for "Play Next" priority
 * Equivalent to the C++ PlayNextStack class
 */
public class TrackStack {
    private Stack<Track> stack;
    
    public TrackStack() {
        this.stack = new Stack<>();
    }
    
    /**
     * Push track to top of stack (highest priority)
     */
    public void push(Track track) {
        stack.push(track);
        System.out.println("[Stack] Added to Play Next: " + track.getFullName());
    }
    
    /**
     * Remove and return the top track
     */
    public Track pop() {
        if (isEmpty()) {
            System.out.println("[Stack] No songs in Play Next list.");
            return null;
        }
        
        return stack.pop();
    }
    
    /**
     * Get the top track without removing
     */
    public Track peek() {
        if (isEmpty()) {
            return null;
        }
        return stack.peek();
    }
    
    /**
     * Check if stack is empty
     */
    public boolean isEmpty() {
        return stack.isEmpty();
    }
    
    /**
     * Get stack size
     */
    public int size() {
        return stack.size();
    }
    
    /**
     * Remove track by index (from top)
     */
    public boolean removeByIndex(int index) {
        if (index < 0 || index >= stack.size()) {
            return false;
        }
        
        Stack<Track> tempStack = new Stack<>();
        Track removed = null;
        
        // Pop tracks before index
        for (int i = 0; i < index; i++) {
            tempStack.push(stack.pop());
        }
        
        // Remove the target track
        removed = stack.pop();
        
        // Restore the rest
        while (!stack.isEmpty()) {
            tempStack.push(stack.pop());
        }
        
        // Push back in correct order
        while (!tempStack.isEmpty()) {
            stack.push(tempStack.pop());
        }
        
        if (removed != null) {
            System.out.println("[Stack] Removed: " + removed.getFullName());
            return true;
        }
        return false;
    }
    
    /**
     * Display all tracks in stack
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("\n--- Play Next List is Empty ---");
            return;
        }
        
        System.out.println("\n--- Up Next (Priority) ---");
        int count = 1;
        // Display from top to bottom
        for (int i = stack.size() - 1; i >= 0; i--) {
            Track track = stack.get(i);
            System.out.println(count + ". " + track.getFullName());
            count++;
        }
        System.out.println("--------------------------");
    }
    
    /**
     * Get all tracks as list (top to bottom)
     */
    public List<Track> getAllTracks() {
        List<Track> list = new ArrayList<>();
        for (int i = stack.size() - 1; i >= 0; i--) {
            list.add(stack.get(i));
        }
        return list;
    }
    
    /**
     * Clear the stack
     */
    public void clear() {
        stack.clear();
    }
}
