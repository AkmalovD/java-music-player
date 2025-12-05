# Quick Start Guide

## Prerequisites

1. **Java JDK 11+**
   - Download: https://adoptium.net/
   - Install and ensure `java` and `javac` are in your PATH

2. **JavaFX SDK**
   - Download: https://openjfx.io/
   - Extract to a folder (e.g., `C:\javafx-sdk-21`)
   - Remember the path to the `lib` folder

## Setup Steps

### 1. Configure JavaFX Path

Edit these files and set the correct JavaFX path:
- `client/compile.bat` - Line 10: `set JAVAFX_PATH=C:\javafx-sdk-21\lib`
- `client/run.bat` - Line 10: `set JAVAFX_PATH=C:\javafx-sdk-21\lib`

### 2. Add Music Files (Optional for Testing)

Place .mp3 files in `resources/music/` folder:
```
resources/music/
├── linkin_park_numb.mp3
├── daft_punk_get_lucky.mp3
└── ... (other songs)
```

Or create empty placeholder files for testing:
```bash
cd resources\music
type nul > linkin_park_numb.mp3
type nul > daft_punk_get_lucky.mp3
```

### 3. Compile Server

```bash
cd server
compile.bat
```

### 4. Compile Client

```bash
cd client
compile.bat
```

## Running the Application

### Start Server (First!)

```bash
cd server
run.bat
```

You should see:
```
========================================
   MUSIC STREAMING SERVER v1.0
========================================
Server started on port: 8888
Waiting for clients...
```

### Start Client (Second)

```bash
cd client
run.bat
```

The JavaFX GUI will open and automatically connect to the server.

## Using the Application

1. **Library Panel** (left)
   - Shows all available tracks from server
   - Select a track and click:
     - "Play Now" - Download and play immediately
     - "Add to Queue" - Add to standard playlist
     - "Play Next" - Add to priority stack

2. **Queue Panel** (middle)
   - Shows standard FIFO playlist
   - Tracks play in order: first added, first played

3. **Stack Panel** (right)
   - Shows priority LIFO playlist
   - Tracks play in reverse: last added, first played
   - Has higher priority than queue

4. **Player Controls** (bottom)
   - Stop, Play/Pause, Next buttons
   - Progress bar and time display
   - Volume slider

## Testing Without Real Music Files

If you don't have .mp3 files, the application will still run but playback will fail. To test:

1. Run server and client
2. See library list (tracks will appear)
3. Add tracks to queue/stack (this works)
4. View queue and stack panels (this works)
5. Playing will fail with error (need real .mp3 files)

## Troubleshooting

### "javac is not recognized"
- Install Java JDK and add to PATH
- Close and reopen command prompt

### "JavaFX not found"
- Download JavaFX SDK from https://openjfx.io/
- Edit compile.bat and run.bat with correct path

### "Connection refused"
- Start server first, then client
- Check if port 8888 is available
- Make sure firewall allows Java

### "Compilation Failed"
- Check Java version: `java -version` (need 11+)
- Ensure all source files are present
- Check for typos in file paths

## Server Commands

While server is running, type:
- `list` - Show all tracks
- `status` - Show server info
- `quit` - Stop server

## Next Steps

After testing:
1. Add real .mp3 files to `resources/music/`
2. Edit `MusicServer.java` to update file paths
3. Recompile server: `compile.bat`
4. Restart server and client

Enjoy your music player! 🎵
