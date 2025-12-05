# Music Player Project - File Structure

## Complete Directory Layout

```
MusicPlayer/
│
├── README.md                    # Main documentation
├── QUICKSTART.md                # Quick start guide
├── ARCHITECTURE.md              # Technical architecture
│
├── server/                      # SERVER SIDE
│   ├── compile.bat             # Compile server (Windows)
│   ├── run.bat                 # Run server (Windows)
│   ├── bin/                    # Compiled classes (created by compile.bat)
│   └── src/
│       └── com/musicplayer/
│           ├── server/
│           │   ├── MusicServer.java       # Main server class
│           │   └── ClientHandler.java     # Client connection handler
│           └── models/
│               ├── Track.java             # Music track model
│               ├── MusicLibrary.java      # Library (array-based)
│               ├── TrackQueue.java        # FIFO queue
│               └── TrackStack.java        # LIFO stack
│
├── client/                      # CLIENT SIDE
│   ├── compile.bat             # Compile client (Windows)
│   ├── run.bat                 # Run client (Windows)
│   ├── bin/                    # Compiled classes (created by compile.bat)
│   ├── temp/                   # Downloaded music cache
│   └── src/
│       ├── com/musicplayer/
│       │   ├── client/
│       │   │   ├── MusicPlayerApp.java         # Main JavaFX application
│       │   │   ├── MusicPlayerController.java  # Playback controller
│       │   │   └── NetworkClient.java          # Network communication
│       │   ├── models/         # Shared models (copied from server)
│       │   └── protocol/       # Shared protocol (copied from shared)
│       └── style.css           # JavaFX CSS styling
│
├── shared/                      # SHARED CODE
│   └── src/
│       └── com/musicplayer/
│           └── protocol/
│               └── Protocol.java          # Communication protocol
│
└── resources/                   # RESOURCES
    └── music/                   # Audio files directory
        ├── README.md
        ├── linkin_park_numb.mp3
        ├── daft_punk_get_lucky.mp3
        └── ... (other music files)
```

## File Descriptions

### Server Files

**MusicServer.java** (365 lines)
- Main server application
- Listens for client connections on port 8888
- Multi-threaded (one thread per client)
- Console interface with commands (list, status, quit)
- Initializes library with sample tracks

**ClientHandler.java** (170 lines)
- Handles individual client connections
- Processes protocol commands (LIST_TRACKS, STREAM, etc.)
- Streams audio files to clients
- Thread-safe operations

**Track.java** (75 lines)
- Data model for music tracks
- Contains: id, title, artist, duration, filePath
- Protocol serialization/deserialization
- Supports "Artist - Title" format parsing

**MusicLibrary.java** (90 lines)
- Dynamic array of tracks (ArrayList-based)
- Add, remove, get operations
- Display functionality
- Maintains track IDs

**TrackQueue.java** (130 lines)
- FIFO queue implementation (LinkedList-based)
- Standard playlist queue
- Max size: 50 tracks
- Remove by index support

**TrackStack.java** (115 lines)
- LIFO stack implementation (Stack-based)
- "Play Next" priority stack
- Push/pop operations
- Remove by index support

### Client Files

**MusicPlayerApp.java** (520 lines)
- Main JavaFX application
- Three-panel UI: Library, Queue, Stack
- Player controls: play, pause, stop, progress
- Event handlers for all UI interactions
- Network operations in background threads

**MusicPlayerController.java** (240 lines)
- Manages playback state and MediaPlayer
- Controls queue and stack
- Observer pattern for UI updates
- Auto-play next track on end
- Volume and seek controls

**NetworkClient.java** (180 lines)
- Socket communication with server
- Request track list
- Download audio files
- Connection management
- Error handling

### Shared Files

**Protocol.java** (15 lines)
- Defines protocol constants
- Command strings (LIST_TRACKS, STREAM, etc.)
- Response codes (OK, ERROR, END)
- Separators

### Resources

**style.css**
- JavaFX styling
- Button colors and hover effects
- List view customization
- Progress bar and slider styling

### Build Files

**server/compile.bat**
- Compiles server code
- Creates bin/ directory
- Error checking

**server/run.bat**
- Runs compiled server
- Checks if compiled first

**client/compile.bat**
- Compiles client code
- Copies shared models and protocol
- Requires JavaFX path configuration
- Creates temp/ directory

**client/run.bat**
- Runs compiled client
- Requires JavaFX path configuration
- Checks if compiled first

## Code Statistics

### Lines of Code (Approximate)

| Component | Files | Lines |
|-----------|-------|-------|
| Server | 6 | ~945 |
| Client | 3 | ~940 |
| Models | 4 | ~410 |
| Protocol | 1 | ~15 |
| **Total** | **14** | **~2,310** |

### Documentation

| File | Lines |
|------|-------|
| README.md | ~280 |
| QUICKSTART.md | ~180 |
| ARCHITECTURE.md | ~520 |
| Various READMEs | ~50 |
| **Total** | **~1,030** |

## Key Technologies

- **Java**: Core language (JDK 11+)
- **JavaFX**: GUI framework (controls, media)
- **Sockets**: TCP/IP networking (java.net)
- **Threading**: Multi-threaded server (java.util.concurrent)
- **Collections**: ArrayList, LinkedList, Stack (java.util)

## Dependencies

### Server
- Java SE only (no external dependencies)

### Client
- Java SE
- JavaFX SDK (javafx.controls, javafx.media)

### Both
- No Maven/Gradle required (can be added)
- No external libraries
- Self-contained project

## How Files Work Together

### Server Startup Flow
1. `MusicServer.main()` starts
2. `initializeLibrary()` loads tracks into `MusicLibrary`
3. Server socket opens on port 8888
4. For each client: new `ClientHandler` thread
5. `ClientHandler` processes protocol commands
6. Uses `Track` and `MusicLibrary` to respond

### Client Startup Flow
1. `MusicPlayerApp.start()` launches JavaFX
2. Creates `MusicPlayerController` and `NetworkClient`
3. Auto-connects to server (localhost:8888)
4. `NetworkClient.requestTrackList()` fetches library
5. Populates UI with tracks
6. User interactions trigger controller methods
7. `MusicPlayerController` manages playback

### Playing a Track Flow
1. User clicks "Play Now" in `MusicPlayerApp`
2. Background thread starts
3. `NetworkClient.downloadTrack()` called
4. Sends `STREAM|trackId` command
5. `ClientHandler` on server reads audio file
6. Streams bytes to client
7. Client saves to `temp/trackId.mp3`
8. `MusicPlayerController.playTrack()` called
9. JavaFX `MediaPlayer` created with local file
10. Audio plays, UI updates with progress

## Build Process

### Server Compilation
```
src/com/musicplayer/server/*.java
src/com/musicplayer/models/*.java
          ↓
    [javac compile]
          ↓
bin/com/musicplayer/server/*.class
bin/com/musicplayer/models/*.class
```

### Client Compilation
```
src/com/musicplayer/client/*.java
+ copied models/*.java
+ copied protocol/*.java
          ↓
  [javac with JavaFX]
          ↓
bin/com/musicplayer/client/*.class
bin/com/musicplayer/models/*.class
bin/com/musicplayer/protocol/*.class
+ bin/style.css
```

## Testing Checklist

- [ ] Server compiles without errors
- [ ] Client compiles without errors
- [ ] Server starts and shows port 8888
- [ ] Client starts and shows GUI
- [ ] Client connects to server automatically
- [ ] Library loads and displays tracks
- [ ] Can add track to queue
- [ ] Can add track to stack
- [ ] Queue displays tracks in order
- [ ] Stack displays tracks in reverse
- [ ] Can remove track from queue
- [ ] Can remove track from stack
- [ ] Play button downloads track
- [ ] Audio plays (if real .mp3 provided)
- [ ] Progress bar updates
- [ ] Volume slider works
- [ ] Pause button works
- [ ] Next button plays next track
- [ ] Auto-play next works
- [ ] Multiple clients can connect
- [ ] Server console commands work (list, status, quit)

## Maintenance

### Adding New Features

**New Track Property**
1. Edit `Track.java` (add field)
2. Update constructor and getters
3. Update `toProtocolString()` and `fromProtocolString()`
4. Recompile server and client

**New Protocol Command**
1. Add constant to `Protocol.java`
2. Add handler in `ClientHandler.java`
3. Add client method in `NetworkClient.java`
4. Update UI in `MusicPlayerApp.java`

**UI Changes**
1. Edit `MusicPlayerApp.java`
2. Update `style.css` for styling
3. Recompile client only

### Troubleshooting

**Compilation Errors**
- Check Java version: `java -version`
- Verify all source files exist
- Check JavaFX path in client scripts

**Runtime Errors**
- Check server is running first
- Verify port 8888 is available
- Check firewall settings
- Ensure music files exist at specified paths

**Playback Issues**
- Verify .mp3 format compatibility
- Check file permissions
- Ensure temp/ directory is writable
- Test with different audio files

## Deployment

### For Distribution

**Server Package**
- Include: server/bin/, resources/music/
- Run: `java -cp bin com.musicplayer.server.MusicServer`

**Client Package**
- Include: client/bin/, JavaFX runtime
- Run with JavaFX: `java --module-path ... -cp bin com.musicplayer.client.MusicPlayerApp`

**Or Create JARs**
```bash
# Server
jar cfe MusicServer.jar com.musicplayer.server.MusicServer -C server/bin .

# Client (with JavaFX modules)
jlink --module-path ... --add-modules javafx.controls,javafx.media --output runtime
jar cfe MusicClient.jar com.musicplayer.client.MusicPlayerApp -C client/bin .
```

## License & Credits

Original C++ console application converted to Java/JavaFX with client-server architecture.

Educational project - free to use, modify, and learn from.

---

*For questions or issues, refer to README.md and ARCHITECTURE.md*
