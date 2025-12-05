# Example Music Files

This directory should contain your .mp3 or .wav music files.

## File Naming Convention

The files referenced in the server code:
1. `linkin_park_numb.mp3`
2. `daft_punk_get_lucky.mp3`
3. `queen_bohemian_rhapsody.mp3`
4. `metallica_enter_sandman.mp3`
5. `eminem_lose_yourself.mp3`
6. `hans_zimmer_time.mp3`

## Adding Your Own Music

1. Place your .mp3 files in this directory
2. Open `server/src/com/musicplayer/server/MusicServer.java`
3. Edit the `initializeLibrary()` method:

```java
private void initializeLibrary() {
    library.addTrack(new Track(0, "Artist - Song Name", duration_seconds, "resources/music/filename.mp3"));
    // Add more tracks...
}
```

4. Recompile and restart the server

## Testing Without Real Files

For testing the application without music files:
- Create empty files with correct names (they won't play but UI will work)
- Or modify the server code to use placeholder paths
- The networking and queue/stack management will still function

## Supported Formats

JavaFX MediaPlayer supports:
- MP3 (MPEG-1 Audio Layer 3)
- WAV (Waveform Audio File Format)
- AAC (Advanced Audio Coding) - platform dependent

Note: Format support may vary by operating system and JavaFX version.

## Legal Notice

Only use music files that you have the legal right to use, store, and stream.
This application is for educational purposes.
