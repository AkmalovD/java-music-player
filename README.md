# Music Player - Java/JavaFX Implementation

## Overview
This is a complete rewrite of the C++ console music player to Java with JavaFX GUI and client-server architecture.

## Architecture

### Client-Server Model
- **Server**: Hosts music library, handles multiple client connections, streams audio files
- **Client**: JavaFX GUI application that connects to server, manages playlists, plays music

### Core Components

#### Server Side
1. **MusicServer** - Main server application with TCP socket server
2. **ClientHandler** - Handles individual client connections (multi-threaded)
3. **MusicLibrary** - Dynamic array of tracks (like C++ Arraymethod)
4. **Track** - Music track model with metadata

#### Client Side
1. **MusicPlayerApp** - JavaFX GUI application
2. **MusicPlayerController** - Manages playback, queue, and stack
3. **NetworkClient** - Communicates with server via sockets
4. **TrackQueue** - FIFO queue for standard playlist (like C++ Queue)
5. **TrackStack** - LIFO stack for "Play Next" priority (like C++ Stack)

## Features

### Original C++ Features (Preserved)
- ✅ Music library management
- ✅ Standard queue (FIFO) for playlist
- ✅ Priority stack (LIFO) for "Play Next"
- ✅ Add tracks to queue or stack
- ✅ Remove tracks by index
- ✅ Play tracks sequentially
- ✅ Display current status

### New JavaFX Features
- ✅ Modern graphical user interface
- ✅ Client-server networking
- ✅ Audio streaming over network
- ✅ Real-time playback with progress bar
- ✅ Volume control
- ✅ Play/Pause/Stop controls
- ✅ Visual queue and stack management
- ✅ Multi-client support

## Protocol

### Commands (Client → Server)
- `LIST_TRACKS` - Request list of all tracks
- `GET_TRACK|<id>` - Get track metadata by ID
- `STREAM|<id>` - Download audio file
- `DISCONNECT` - Close connection

### Responses (Server → Client)
- `OK|<data>` - Success with optional data
- `ERROR|<message>` - Error message
- `END` - End of data transmission

## Directory Structure
```
MusicPlayer/
├── server/
│   └── src/
│       └── com/musicplayer/
│           ├── server/
│           │   ├── MusicServer.java
│           │   └── ClientHandler.java
│           └── models/
│               ├── Track.java
│               ├── MusicLibrary.java
│               ├── TrackQueue.java
│               └── TrackStack.java
├── client/
│   └── src/
│       ├── com/musicplayer/client/
│       │   ├── MusicPlayerApp.java
│       │   ├── MusicPlayerController.java
│       │   └── NetworkClient.java
│       └── style.css
├── shared/
│   └── src/
│       └── com/musicplayer/protocol/
│           └── Protocol.java
└── resources/
    └── music/
        └── (place .mp3 files here)
```

## Setup Instructions

### Prerequisites
- Java JDK 11 or higher
- JavaFX SDK (or use JavaFX Maven/Gradle dependencies)

### Running the Server

1. Navigate to server directory:
```bash
cd MusicPlayer/server
```

2. Compile:
```bash
javac -d bin src/com/musicplayer/**/*.java
```

3. Run:
```bash
java -cp bin com.musicplayer.server.MusicServer
```

The server will start on port 8888 and initialize with sample tracks.

### Running the Client

1. Navigate to client directory:
```bash
cd MusicPlayer/client
```

2. Compile (with JavaFX):
```bash
javac --module-path "PATH_TO_JAVAFX/lib" --add-modules javafx.controls,javafx.media -d bin src/com/musicplayer/**/*.java
```

3. Run:
```bash
java --module-path "PATH_TO_JAVAFX/lib" --add-modules javafx.controls,javafx.media -cp bin com.musicplayer.client.MusicPlayerApp
```

The client will automatically connect to localhost:8888.

### Adding Music Files

1. Place your .mp3 files in `resources/music/` directory
2. Edit `MusicServer.java` and update the `initializeLibrary()` method:

```java
library.addTrack(new Track(0, "Artist - Song Name", duration_in_seconds, "resources/music/filename.mp3"));
```

3. Restart the server

## Usage

### Server Commands
- `list` - Display all tracks in library
- `status` - Show server status
- `quit` - Stop server

### Client GUI
1. **Connect** - Connects to server (automatic on startup)
2. **Library** - Browse available tracks
3. **Add to Queue** - Add track to standard FIFO playlist
4. **Play Next** - Add track to priority LIFO stack
5. **Play Now** - Download and play immediately
6. **Controls** - Play, pause, stop, volume, progress

### Playback Priority
1. Tracks in "Play Next" stack (LIFO - last added plays first)
2. Tracks in standard queue (FIFO - first added plays first)

## Data Structures

### C++ → Java Mapping

| C++ | Java | Purpose |
|-----|------|---------|
| `Arraymethod` | `MusicLibrary` | Dynamic array for library |
| `Queue` | `TrackQueue` | FIFO playlist queue |
| `PlayNextStack` | `TrackStack` | LIFO priority stack |
| `Song` struct | `Track` class | Music metadata |

### Queue (FIFO)
```
Add: [Track1] → [Track2] → [Track3]
Play: Track1 (first in, first out)
```

### Stack (LIFO)
```
Add: [Track3]
     [Track2]
     [Track1]
Play: Track3 (last in, first out)
```

## Example Workflow

1. Start server
2. Start client (connects automatically)
3. Client loads library from server
4. Select a song from library
5. Click "Add to Queue" (goes to end of queue)
6. Select another song
7. Click "Play Next" (goes to top of stack, plays before queue)
8. Click "Play" button to start playback
9. Tracks play automatically: Stack first, then Queue

## Technical Details

### Networking
- **Protocol**: TCP/IP sockets
- **Port**: 8888 (configurable)
- **Threading**: One thread per client connection
- **Data Format**: Text-based protocol with pipe (|) separators

### Audio Playback
- **Framework**: JavaFX Media API
- **Formats**: MP3, WAV (depends on JavaFX support)
- **Features**: Play, pause, stop, seek, volume control
- **Streaming**: Files downloaded to temp/ folder before playback

### Multi-threading
- Server: Main thread + one thread per client
- Client: Main JavaFX thread + background threads for network I/O

## Troubleshooting

### "Connection refused"
- Make sure server is running first
- Check if port 8888 is available
- Verify firewall settings

### "Audio file not found"
- Place .mp3 files in `resources/music/` directory
- Check file paths in server initialization
- Ensure file names match exactly

### JavaFX not found
- Install JavaFX SDK
- Add JavaFX to module path when running
- Or use Maven/Gradle with JavaFX dependencies

## Future Enhancements

Possible improvements:
- [ ] Playlist persistence (save/load)
- [ ] SQLite database for tracks
- [ ] Search and filter functionality
- [ ] Album artwork display
- [ ] Shuffle and repeat modes
- [ ] User authentication
- [ ] Favorites/ratings system
- [ ] Real-time streaming (without full download)

## Credits

Original C++ project: Console Music Player with Queue and Stack
Java/JavaFX conversion: Complete rewrite with client-server architecture

## License

Educational project - free to use and modify.
