# Usage Examples

## Basic Usage Scenarios

### Scenario 1: First Time Setup

1. **Install Java JDK**
   ```bash
   # Check Java version
   java -version
   # Should show Java 11 or higher
   ```

2. **Download JavaFX SDK**
   - Go to https://openjfx.io/
   - Download JavaFX SDK for your platform
   - Extract to `C:\javafx-sdk-21\`

3. **Configure Paths**
   - Edit `client/compile.bat` line 10
   - Edit `client/run.bat` line 10
   - Set: `set JAVAFX_PATH=C:\javafx-sdk-21\lib`

4. **Compile Everything**
   ```bash
   cd MusicPlayer\server
   compile.bat
   
   cd ..\client
   compile.bat
   ```

5. **Run Server**
   ```bash
   cd ..\server
   run.bat
   ```

6. **Run Client** (in another terminal)
   ```bash
   cd ..\client
   run.bat
   ```

---

### Scenario 2: Adding Your Music Collection

**Step 1: Prepare Music Files**
```bash
# Copy your .mp3 files to resources/music/
copy "C:\My Music\*.mp3" "resources\music\"
```

**Step 2: Update Server Code**

Edit `server/src/com/musicplayer/server/MusicServer.java`:

```java
private void initializeLibrary() {
    // Clear existing samples
    
    // Add your tracks
    library.addTrack(new Track(0, 
        "The Beatles - Hey Jude", 
        431, 
        "resources/music/hey_jude.mp3"));
    
    library.addTrack(new Track(0, 
        "Pink Floyd - Comfortably Numb", 
        382, 
        "resources/music/comfortably_numb.mp3"));
    
    // Add more tracks...
}
```

**Step 3: Recompile and Restart**
```bash
cd server
compile.bat
run.bat
```

---

### Scenario 3: Basic Playback Workflow

**In Client GUI:**

1. **Load Library**
   - Client auto-connects on startup
   - Library panel (left) shows all tracks

2. **Build a Playlist**
   ```
   Select "Track 1" → Click "Add to Queue"
   Select "Track 2" → Click "Add to Queue"
   Select "Track 3" → Click "Add to Queue"
   ```
   - Queue panel (middle) now shows: [Track 1, Track 2, Track 3]

3. **Add Priority Track**
   ```
   Select "Track 5" → Click "Play Next"
   ```
   - Stack panel (right) now shows: [Track 5]

4. **Start Playback**
   ```
   Click "Play" button (▶)
   ```
   - Downloads Track 5 (from stack, priority)
   - Starts playing
   - Progress bar updates

5. **Auto-Continue**
   - When Track 5 ends → plays Track 1
   - When Track 1 ends → plays Track 2
   - When Track 2 ends → plays Track 3
   - When Track 3 ends → stops

---

### Scenario 4: Advanced Queue Management

**Building a Complex Playlist:**

```
Initial state:
Queue: empty
Stack: empty

Action 1: Add tracks to queue
Queue: [A, B, C, D]
Stack: empty

Action 2: Want to hear E right now
Click track E → "Play Next"
Queue: [A, B, C, D]
Stack: [E]

Action 3: Changed mind, want F even before E
Click track F → "Play Next"
Queue: [A, B, C, D]
Stack: [F, E]  (F on top)

Action 4: Start playing
Plays: F (stack top) → E (stack) → A → B → C → D (queue)
```

**Removing Tracks:**

```
To remove from Queue:
1. Select track in Queue panel
2. Click "Remove Selected"

To remove from Stack:
1. Select track in Stack panel
2. Click "Remove Selected"

To clear everything:
- Click "Clear Queue"
- Click "Clear Stack"
```

---

### Scenario 5: Multiple Clients

**Terminal 1 - Server:**
```bash
cd server
run.bat
# Server starts, waiting for connections
```

**Terminal 2 - Client A:**
```bash
cd client
run.bat
# Client A connects, plays music
```

**Terminal 3 - Client B:**
```bash
cd client
run.bat
# Client B connects independently
# Both clients can stream different tracks
```

**What happens:**
- Each client has own queue and stack
- Each client can play different tracks simultaneously
- Server streams to all clients independently
- Server console shows all connections

---

### Scenario 6: Server Administration

**While server is running:**

```bash
# Show all tracks in library
> list

--- MUSIC LIBRARY ---
0. Linkin Park - Numb
1. Daft Punk - Get Lucky
2. Queen - Bohemian Rhapsody
3. Metallica - Enter Sandman
4. Eminem - Lose Yourself
5. Hans Zimmer - Time
---------------------

# Show server status
> status

[Server] Status: Running
[Server] Port: 8888
[Server] Tracks: 6

# Stop server
> quit

[Server] Shutting down...
[Server] Server stopped.
```

---

### Scenario 7: Handling Disconnections

**Client loses connection:**

1. **If server crashes:**
   - Client shows "Connection refused"
   - Restart server
   - In client: File → Connect to Server

2. **If client crashes:**
   - Server logs: "Client disconnected"
   - Restart client
   - Auto-reconnects

3. **Graceful disconnect:**
   - Client: File → Disconnect
   - Server: Closes connection cleanly

---

### Scenario 8: Testing Without Real Music

**For development/testing:**

1. **Create dummy files:**
   ```bash
   cd resources\music
   type nul > track1.mp3
   type nul > track2.mp3
   type nul > track3.mp3
   ```

2. **Update server:**
   ```java
   library.addTrack(new Track(0, "Test Track 1", 180, "resources/music/track1.mp3"));
   library.addTrack(new Track(0, "Test Track 2", 200, "resources/music/track2.mp3"));
   ```

3. **What works:**
   - ✅ Connection
   - ✅ Library display
   - ✅ Add to queue/stack
   - ✅ Remove from queue/stack
   - ✅ Download (creates empty file)
   - ❌ Playback (no audio data)

4. **Testing focus:**
   - UI interactions
   - Network communication
   - Queue/stack management
   - Multi-client handling

---

### Scenario 9: Common Workflows

**A. "I want background music while coding"**
```
1. Add 10 tracks to Queue
2. Click Play
3. Minimize client
4. Music plays through entire queue
```

**B. "I want to hear my favorite song NOW"**
```
1. Currently playing something
2. Find favorite song in Library
3. Click "Play Now"
4. Song downloads and plays immediately
```

**C. "Build a party playlist"**
```
1. Add all dance tracks to Queue
2. Friend requests a song
3. Find it, click "Play Next"
4. Song plays after current, then back to queue
```

**D. "Skip current song"**
```
1. Click "Next" button
2. Current song stops
3. Next song from Stack or Queue plays
```

**E. "Pause for phone call"**
```
1. Click "Pause" button (⏸)
2. Take call
3. Click "Resume" button (▶)
```

---

### Scenario 10: Customization Examples

**Change Server Port:**

Edit `MusicServer.java`:
```java
private static final int PORT = 9999; // Changed from 8888
```

Edit `MusicPlayerApp.java`:
```java
private static final int SERVER_PORT = 9999; // Must match server
```

**Change Buffer Size (for faster/slower networks):**

Edit `ClientHandler.java`:
```java
byte[] buffer = new byte[16384]; // Larger for faster networks
// or
byte[] buffer = new byte[4096];  // Smaller for slower networks
```

**Change Queue Max Size:**

Edit `TrackQueue.java`:
```java
private static final int MAX_SIZE = 100; // Changed from 50
```

**Change Temp Download Location:**

Edit `MusicPlayerApp.java`:
```java
String tempPath = "downloads/" + selected.getId() + ".mp3";
// Instead of "temp/..."
```

---

## Troubleshooting Examples

### Problem: "Cannot find javac"

**Solution:**
```bash
# Check if Java is installed
java -version

# If not found, download JDK from:
# https://adoptium.net/

# After install, verify:
javac -version
```

---

### Problem: "JavaFX not found"

**Solution:**
```bash
# Download JavaFX SDK from:
# https://openjfx.io/

# Extract and note the path
# Edit compile.bat and run.bat:
set JAVAFX_PATH=C:\path\to\javafx-sdk\lib
```

---

### Problem: "Connection refused"

**Check 1: Is server running?**
```bash
# Should see server output
========================================
   MUSIC STREAMING SERVER v1.0
========================================
```

**Check 2: Correct host/port?**
```java
// In MusicPlayerApp.java
private static final String SERVER_HOST = "localhost";
private static final int SERVER_PORT = 8888;
```

**Check 3: Firewall blocking?**
```bash
# Windows: Allow Java in firewall settings
# Or temporarily disable firewall for testing
```

---

### Problem: "Cannot play audio"

**Check 1: Is file .mp3?**
```bash
# JavaFX supports MP3, WAV
# Not: FLAC, OGG, WMA
```

**Check 2: File exists?**
```bash
dir resources\music\*.mp3
```

**Check 3: Path correct in server?**
```java
// Must be relative to server run location
"resources/music/song.mp3"
// Not: "C:\full\path\song.mp3" (works but not portable)
```

---

## Performance Tips

**For large libraries (100+ tracks):**
- Server handles well (tested up to 1000 tracks)
- Client UI might lag - consider pagination

**For high-quality audio (FLAC, 320kbps MP3):**
- Increase buffer size
- Ensure fast network
- Consider local file sharing instead

**For many simultaneous clients:**
- Server creates one thread per client
- 10-20 clients: fine
- 100+ clients: consider thread pool

**For slow networks:**
- Reduce buffer size
- Show download progress
- Enable caching (don't redownload)

---

## Integration Examples

**With File Explorer:**
```bash
# Right-click .mp3 → Open With → MusicPlayerApp
# (Requires registration in Windows)
```

**With Spotify/iTunes Library:**
```bash
# Export playlist as .mp3 files
# Copy to resources/music/
# Update server library
```

**With Database:**
```java
// Instead of hardcoded library, load from SQLite:
ResultSet rs = stmt.executeQuery("SELECT * FROM tracks");
while (rs.next()) {
    library.addTrack(new Track(
        rs.getInt("id"),
        rs.getString("title"),
        rs.getString("artist"),
        rs.getInt("duration"),
        rs.getString("path")
    ));
}
```

---

## Summary

This music player supports:
- ✅ Queue-based playlists (FIFO)
- ✅ Priority stack ("Play Next", LIFO)
- ✅ Client-server streaming
- ✅ Multiple simultaneous clients
- ✅ Real audio playback
- ✅ Modern GUI with controls
- ✅ Cross-platform (Java)

Preserves original C++ concepts:
- ✅ Library as dynamic array
- ✅ Queue for standard playlist
- ✅ Stack for priority tracks
- ✅ Play, stop, next operations

Adds modern features:
- ✅ Network streaming
- ✅ JavaFX GUI
- ✅ Progress and volume controls
- ✅ Multi-client architecture

Enjoy your music! 🎵
