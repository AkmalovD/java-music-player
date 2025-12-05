# Architecture Documentation

## System Overview

```
┌─────────────────┐         Network          ┌─────────────────┐
│                 │      (TCP Socket)         │                 │
│  JavaFX Client  │ ◄──────────────────────► │  Java Server    │
│                 │      Port 8888            │                 │
└─────────────────┘                           └─────────────────┘
        │                                              │
        │                                              │
        ▼                                              ▼
┌─────────────────┐                           ┌─────────────────┐
│  Player Control │                           │  Music Library  │
│  Queue & Stack  │                           │  (Array-based)  │
│  MediaPlayer    │                           └─────────────────┘
└─────────────────┘                                    │
        │                                              │
        ▼                                              ▼
┌─────────────────┐                           ┌─────────────────┐
│  Local Cache    │                           │  Audio Files    │
│  (temp/)        │                           │  (resources/)   │
└─────────────────┘                           └─────────────────┘
```

## Component Details

### Server Architecture

**MusicServer**
- Main server class
- Listens on port 8888
- Accepts multiple client connections
- Multi-threaded: one thread per client
- Console interface for admin commands

**ClientHandler** (Thread per client)
- Processes client requests
- Sends track list
- Streams audio files
- Handles disconnection gracefully

**MusicLibrary**
- Dynamic array implementation (Java ArrayList)
- Stores Track objects
- Provides CRUD operations
- Initialized with sample data

**Track Model**
```java
class Track {
    int id;
    String title;
    String artist;
    int duration;
    String filePath;
}
```

### Client Architecture

**MusicPlayerApp** (JavaFX)
- Main GUI application
- Three-panel layout:
  1. Library (server tracks)
  2. Queue (FIFO playlist)
  3. Stack (LIFO priority)
- Player controls at bottom
- Event-driven UI updates

**NetworkClient**
- Socket communication with server
- Request/response protocol
- File download management
- Async operations (background threads)

**MusicPlayerController**
- Manages playback state
- Controls MediaPlayer
- Maintains queue and stack
- Observer pattern for UI updates

**TrackQueue** (FIFO)
```
enqueue(A) → enqueue(B) → enqueue(C)
[A] [B] [C]
 ↑
dequeue() returns A (first in)
```

**TrackStack** (LIFO)
```
push(A) → push(B) → push(C)
[C]
[B]
[A]
 ↑
pop() returns C (last in)
```

## Communication Protocol

### Message Format
```
COMMAND|PARAMETER1|PARAMETER2|...
```

### Client Requests

1. **LIST_TRACKS**
   - No parameters
   - Returns: List of all tracks

2. **GET_TRACK|trackId**
   - Parameter: Track ID
   - Returns: Single track metadata

3. **STREAM|trackId**
   - Parameter: Track ID
   - Returns: Audio file binary data

4. **DISCONNECT**
   - No parameters
   - Closes connection

### Server Responses

1. **OK|data**
   - Success with optional data
   - Example: `OK|6` (6 tracks available)

2. **ERROR|message**
   - Error occurred
   - Example: `ERROR|Track not found`

3. **END**
   - End of multi-line response
   - Used after track lists

### Example Session

```
Client → Server: LIST_TRACKS
Server → Client: OK|3
Server → Client: 1|Numb|Linkin Park|187|path1.mp3
Server → Client: 2|Get Lucky|Daft Punk|248|path2.mp3
Server → Client: 3|Bohemian Rhapsody|Queen|354|path3.mp3
Server → Client: END

Client → Server: STREAM|2
Server → Client: OK|4567890
Server → Client: [binary data, 4567890 bytes]
```

## Data Flow

### Playing a Track

1. User selects track in library
2. User clicks "Play Now"
3. Client sends `STREAM|trackId` to server
4. Server reads audio file
5. Server sends file size: `OK|filesize`
6. Server streams binary data
7. Client saves to `temp/trackId.mp3`
8. Client creates MediaPlayer with local file
9. MediaPlayer plays audio
10. UI updates with progress

### Queue Management

1. User adds track to queue: `addToQueue(track)`
2. Track stored in `TrackQueue` (FIFO)
3. User clicks "Next" or track ends
4. Controller checks stack first (priority)
5. If stack empty, dequeue from queue
6. Play dequeued track
7. Repeat until both empty

### Priority System

```
Playback Order:
1. Current playing track (if any)
2. Play Next Stack (LIFO) - highest priority
3. Standard Queue (FIFO) - standard priority
4. Nothing left → stop
```

## Threading Model

### Server Threads
- **Main Thread**: Accepts client connections
- **Console Thread**: Handles admin commands (daemon)
- **Client Threads**: One per connected client

### Client Threads
- **JavaFX Application Thread**: UI rendering and events
- **Network Threads**: Background tasks for downloads
- **MediaPlayer Thread**: Audio playback (JavaFX internal)

## Design Patterns

### Observer Pattern
- `MusicPlayerController` notifies listeners
- `MusicPlayerApp` implements `PlayerListener`
- UI updates on state changes

### Client-Server Pattern
- Clear separation of concerns
- Network abstraction via `NetworkClient`
- Scalable: multiple clients can connect

### MVC Pattern
- **Model**: Track, TrackQueue, TrackStack
- **View**: JavaFX UI components
- **Controller**: MusicPlayerController, event handlers

## Performance Considerations

### Server
- Thread pool could improve scalability
- Currently: unlimited threads (one per client)
- File streaming: 8KB buffer size
- No caching: reads file each time

### Client
- File caching: Downloaded tracks stored in `temp/`
- No redownload if file exists (could be improved)
- UI updates on JavaFX thread (thread-safe)
- Progress bar: updates every ~100ms

## Security Considerations

⚠️ **This is an educational project. Not production-ready!**

Missing security features:
- No authentication
- No encryption (plain TCP)
- No input validation
- No rate limiting
- File path injection vulnerability
- No access control

For production use, add:
- TLS/SSL encryption
- User authentication
- Input sanitization
- Rate limiting
- Whitelist allowed file paths
- Logging and monitoring

## Comparison: C++ vs Java

| Feature | C++ Version | Java Version |
|---------|-------------|--------------|
| UI | Console text | JavaFX GUI |
| Architecture | Single process | Client-Server |
| Data Structures | Manual (arrays, linked lists) | Java Collections |
| Playback | Simulated (sleep) | Real audio (MediaPlayer) |
| Networking | None | TCP sockets |
| Threading | std::thread (playback simulation) | Multi-threaded server + async client |
| Memory | Manual (new/delete) | Garbage collected |
| Platform | Compiled binary | JVM (cross-platform) |

## Future Improvements

### Short Term
- [ ] Persistent queue/stack (save state)
- [ ] Drag-and-drop reordering
- [ ] Keyboard shortcuts
- [ ] System tray integration

### Medium Term
- [ ] SQLite database for tracks
- [ ] Search and filter
- [ ] Playlists (named collections)
- [ ] Album artwork

### Long Term
- [ ] Streaming without full download
- [ ] User accounts and authentication
- [ ] Web-based client
- [ ] Mobile app
- [ ] Lyrics display
- [ ] Equalizer

## Testing

### Unit Testing
Not implemented. Could add:
- JUnit tests for models
- Mock network client
- Test queue/stack operations

### Integration Testing
Manual testing:
1. Start server
2. Connect multiple clients
3. Verify track list sync
4. Test queue/stack operations
5. Verify playback

### Load Testing
Test with:
- Multiple simultaneous clients
- Large music library (1000+ tracks)
- Concurrent streaming
- Network interruption

## Build Alternatives

### Maven Project

Could convert to Maven with `pom.xml`:
```xml
<dependencies>
    <dependency>
        <groupId>org.openjfx</groupId>
        <artifactId>javafx-controls</artifactId>
        <version>21</version>
    </dependency>
    <dependency>
        <groupId>org.openjfx</groupId>
        <artifactId>javafx-media</artifactId>
        <version>21</version>
    </dependency>
</dependencies>
```

### Gradle Project

Or Gradle with `build.gradle`:
```groovy
plugins {
    id 'application'
    id 'org.openjfx.javafxplugin' version '0.1.0'
}

javafx {
    modules = ['javafx.controls', 'javafx.media']
}
```

## Conclusion

This Java/JavaFX implementation preserves the core concepts of the C++ original (queue, stack, library management) while modernizing with:
- Professional GUI
- Network architecture
- Real audio playback
- Scalable design

The project demonstrates:
- Java OOP principles
- JavaFX UI development
- Socket programming
- Multi-threading
- Data structures implementation
