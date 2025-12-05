package com.musicplayer.client;

import com.musicplayer.models.*;
import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Music Player Controller - manages playback queue and stack
 */
public class MusicPlayerController {
    private TrackQueue playQueue;
    private TrackStack playNextStack;
    private MediaPlayer mediaPlayer;
    private Track currentTrack;
    private List<PlayerListener> listeners;
    private PlaybackState state;
    
    public enum PlaybackState {
        STOPPED, PLAYING, PAUSED
    }
    
    public interface PlayerListener {
        void onTrackChanged(Track track);
        void onStateChanged(PlaybackState state);
        void onProgressUpdate(double currentTime, double totalTime);
        void onTrackEnded();
    }
    
    public MusicPlayerController() {
        this.playQueue = new TrackQueue();
        this.playNextStack = new TrackStack();
        this.listeners = new ArrayList<>();
        this.state = PlaybackState.STOPPED;
    }
    
    /**
     * Add track to standard queue
     */
    public boolean addToQueue(Track track) {
        return playQueue.enqueue(track);
    }
    
    /**
     * Add track to priority stack (play next)
     */
    public void addToPlayNext(Track track) {
        playNextStack.push(track);
    }
    
    /**
     * Play next track from queue or stack
     */
    public void playNext() {
        Track nextTrack = null;
        
        // Priority: Stack first, then Queue
        if (!playNextStack.isEmpty()) {
            nextTrack = playNextStack.pop();
        } else if (!playQueue.isEmpty()) {
            nextTrack = playQueue.dequeue();
        }
        
        if (nextTrack != null) {
            playTrack(nextTrack);
        } else {
            System.out.println("[Player] No tracks in queue.");
            notifyTrackEnded();
        }
    }
    
    /**
     * Play specific track
     */
    public void playTrack(Track track) {
        if (track == null) return;
        
        stopPlayback();
        
        File audioFile = new File(track.getFilePath());
        if (!audioFile.exists()) {
            System.err.println("[Player] Audio file not found: " + track.getFilePath());
            return;
        }
        
        try {
            Media media = new Media(audioFile.toURI().toString());
            mediaPlayer = new MediaPlayer(media);
            currentTrack = track;
            
            // Setup listeners
            mediaPlayer.setOnReady(() -> {
                System.out.println("[Player] Ready to play: " + track.getFullName());
                mediaPlayer.play();
                state = PlaybackState.PLAYING;
                notifyStateChanged();
            });
            
            mediaPlayer.setOnEndOfMedia(() -> {
                System.out.println("[Player] Track ended: " + track.getFullName());
                stopPlayback();
                notifyTrackEnded();
                // Auto-play next track
                Platform.runLater(this::playNext);
            });
            
            mediaPlayer.setOnError(() -> {
                System.err.println("[Player] Playback error: " + 
                                   mediaPlayer.getError().getMessage());
            });
            
            // Progress update
            mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                if (mediaPlayer.getTotalDuration() != null) {
                    notifyProgressUpdate(
                        newTime.toSeconds(),
                        mediaPlayer.getTotalDuration().toSeconds()
                    );
                }
            });
            
            notifyTrackChanged(track);
            
        } catch (Exception e) {
            System.err.println("[Player] Error loading track: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Pause playback
     */
    public void pausePlayback() {
        if (mediaPlayer != null && state == PlaybackState.PLAYING) {
            mediaPlayer.pause();
            state = PlaybackState.PAUSED;
            notifyStateChanged();
        }
    }
    
    /**
     * Resume playback
     */
    public void resumePlayback() {
        if (mediaPlayer != null && state == PlaybackState.PAUSED) {
            mediaPlayer.play();
            state = PlaybackState.PLAYING;
            notifyStateChanged();
        }
    }
    
    /**
     * Stop playback
     */
    public void stopPlayback() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        currentTrack = null;
        state = PlaybackState.STOPPED;
        notifyStateChanged();
    }
    
    /**
     * Seek to position
     */
    public void seek(double seconds) {
        if (mediaPlayer != null) {
            mediaPlayer.seek(Duration.seconds(seconds));
        }
    }
    
    /**
     * Set volume (0.0 to 1.0)
     */
    public void setVolume(double volume) {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(Math.max(0.0, Math.min(1.0, volume)));
        }
    }
    
    // Getters
    public Track getCurrentTrack() { return currentTrack; }
    public PlaybackState getState() { return state; }
    public TrackQueue getPlayQueue() { return playQueue; }
    public TrackStack getPlayNextStack() { return playNextStack; }
    
    // Listener management
    public void addListener(PlayerListener listener) {
        listeners.add(listener);
    }
    
    public void removeListener(PlayerListener listener) {
        listeners.remove(listener);
    }
    
    private void notifyTrackChanged(Track track) {
        for (PlayerListener listener : listeners) {
            Platform.runLater(() -> listener.onTrackChanged(track));
        }
    }
    
    private void notifyStateChanged() {
        for (PlayerListener listener : listeners) {
            Platform.runLater(() -> listener.onStateChanged(state));
        }
    }
    
    private void notifyProgressUpdate(double current, double total) {
        for (PlayerListener listener : listeners) {
            Platform.runLater(() -> listener.onProgressUpdate(current, total));
        }
    }
    
    private void notifyTrackEnded() {
        for (PlayerListener listener : listeners) {
            Platform.runLater(() -> listener.onTrackEnded());
        }
    }
    
    /**
     * Clear all queues
     */
    public void clearAll() {
        playQueue.clear();
        playNextStack.clear();
        stopPlayback();
    }
}
