# Testing and Validation Guide

## Overview
This guide helps you test all functionality of the Music Player application.

---

## ✅ Pre-Flight Checklist

Before testing, ensure:
- [ ] Java JDK 11+ installed (`java -version`)
- [ ] JavaFX SDK downloaded and path configured
- [ ] All source files present in correct directories
- [ ] Compilation successful (no errors)

---

## 🧪 Test Suite

### 1. Server Tests

#### Test 1.1: Server Startup
**Objective**: Verify server starts correctly

**Steps**:
1. Open terminal
2. Navigate to `server` directory
3. Run `run.bat`

**Expected Result**:
```
========================================
   MUSIC STREAMING SERVER v1.0
========================================
Server started on port: 8888
Waiting for clients...
```

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 1.2: Server Console Commands
**Objective**: Test admin commands

**Steps**:
1. With server running, type: `list`
2. Type: `status`
3. Type: `help`

**Expected Results**:
- `list`: Shows all 6 tracks
- `status`: Shows running status, port 8888, 6 tracks
- `help`: Shows available commands

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 1.3: Multiple Client Connections
**Objective**: Server handles multiple clients

**Steps**:
1. Start server
2. Start first client (client A)
3. Start second client (client B)
4. Check server console

**Expected Result**:
```
[Server] Client connected: 127.0.0.1
[Server] Client connected: 127.0.0.1
```

**Status**: ⬜ Pass ⬜ Fail

---

### 2. Client Tests

#### Test 2.1: Client Startup and Connection
**Objective**: Client launches and connects to server

**Steps**:
1. Ensure server is running
2. Navigate to `client` directory
3. Run `run.bat`

**Expected Result**:
- JavaFX window opens
- Status bar shows: "Connected to server: localhost:8888"
- Library panel populates with tracks

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 2.2: Library Display
**Objective**: Tracks load from server

**Steps**:
1. With client connected, look at Library panel (left)
2. Verify all tracks are listed

**Expected Result**:
- 6 tracks visible
- Format: "Artist - Title (duration)"
- All tracks selectable

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 2.3: Add to Queue
**Objective**: Adding tracks to standard queue

**Steps**:
1. Select Track 1 in Library
2. Click "Add to Queue"
3. Select Track 2 in Library
4. Click "Add to Queue"
5. Check Queue panel (middle)

**Expected Result**:
- Queue panel shows: [Track 1, Track 2]
- Order preserved (FIFO)
- Status bar: "Added to queue: ..."

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 2.4: Add to Stack
**Objective**: Adding tracks to priority stack

**Steps**:
1. Select Track 3 in Library
2. Click "Play Next (Priority)"
3. Select Track 4 in Library
4. Click "Play Next (Priority)"
5. Check Stack panel (right)

**Expected Result**:
- Stack panel shows: [Track 4, Track 3]
- Reverse order (LIFO - Track 4 on top)
- Status bar: "Added to Play Next: ..."

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 2.5: Remove from Queue
**Objective**: Remove track from queue

**Steps**:
1. Add 3 tracks to queue
2. Select middle track in Queue panel
3. Click "Remove Selected"

**Expected Result**:
- Selected track removed
- Other tracks remain in order
- Queue size decreases by 1

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 2.6: Remove from Stack
**Objective**: Remove track from stack

**Steps**:
1. Add 3 tracks to stack
2. Select middle track in Stack panel
3. Click "Remove Selected"

**Expected Result**:
- Selected track removed
- Other tracks remain
- Stack size decreases by 1

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 2.7: Clear Queue
**Objective**: Clear all tracks from queue

**Steps**:
1. Add several tracks to queue
2. Click "Clear Queue" button

**Expected Result**:
- Queue panel becomes empty
- Status updated

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 2.8: Clear Stack
**Objective**: Clear all tracks from stack

**Steps**:
1. Add several tracks to stack
2. Click "Clear Stack" button

**Expected Result**:
- Stack panel becomes empty
- Status updated

**Status**: ⬜ Pass ⬜ Fail

---

### 3. Playback Tests (Requires Real Audio Files)

#### Test 3.1: Play Track from Library
**Objective**: Download and play track

**Steps**:
1. Select a track in Library
2. Click "Play Now"
3. Wait for download

**Expected Result**:
- Status: "Downloading track..."
- Then: "Playing: Artist - Title"
- Current track label updates
- Progress bar starts moving
- Audio plays (if real .mp3)

**Status**: ⬜ Pass ⬜ Fail ⬜ N/A (no audio files)

---

#### Test 3.2: Pause and Resume
**Objective**: Pause/resume playback

**Steps**:
1. Start playing a track
2. Click "Pause" button
3. Wait 2 seconds
4. Click "Resume" button

**Expected Result**:
- Playback pauses (progress stops)
- Button changes to "Resume"
- Playback resumes from same position
- Button changes back to "Pause"

**Status**: ⬜ Pass ⬜ Fail ⬜ N/A

---

#### Test 3.3: Stop Playback
**Objective**: Stop current track

**Steps**:
1. Start playing a track
2. Click "Stop" button

**Expected Result**:
- Playback stops immediately
- Current track label: "No track playing"
- Progress bar resets to 0
- Time label: "0:00 / 0:00"

**Status**: ⬜ Pass ⬜ Fail ⬜ N/A

---

#### Test 3.4: Volume Control
**Objective**: Adjust volume

**Steps**:
1. Start playing a track
2. Move volume slider to left (0%)
3. Move volume slider to middle (50%)
4. Move volume slider to right (100%)

**Expected Result**:
- Volume changes accordingly
- No playback interruption

**Status**: ⬜ Pass ⬜ Fail ⬜ N/A

---

#### Test 3.5: Next Track (Manual)
**Objective**: Skip to next track

**Steps**:
1. Add tracks to queue: [A, B, C]
2. Start playback (plays A)
3. Click "Next" button
4. Check which track plays

**Expected Result**:
- Track A stops
- Track B starts playing
- Queue updates

**Status**: ⬜ Pass ⬜ Fail ⬜ N/A

---

#### Test 3.6: Auto-Play Next
**Objective**: Automatic track progression

**Steps**:
1. Add short tracks to queue (or wait for track to end)
2. Let track finish playing
3. Observe behavior

**Expected Result**:
- When track ends, next track automatically starts
- Continues until queue/stack empty
- Then stops

**Status**: ⬜ Pass ⬜ Fail ⬜ N/A

---

#### Test 3.7: Priority System (Stack before Queue)
**Objective**: Stack has priority over queue

**Steps**:
1. Add Track A to Queue
2. Add Track B to Queue
3. Add Track X to Stack (Play Next)
4. Click "Play"
5. Observe playback order

**Expected Result**:
- Plays: X (from stack) → A (from queue) → B (from queue)
- Stack emptied first, then queue

**Status**: ⬜ Pass ⬜ Fail ⬜ N/A

---

### 4. Network Tests

#### Test 4.1: Connection Lost (Server Stops)
**Objective**: Handle server disconnection

**Steps**:
1. Connect client to server
2. Stop server (type `quit`)
3. Try to refresh library in client

**Expected Result**:
- Error message or connection failure indication
- Client doesn't crash

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 4.2: Reconnection
**Objective**: Reconnect after disconnect

**Steps**:
1. Stop server while client is connected
2. Restart server
3. In client: File → Connect to Server

**Expected Result**:
- Client reconnects successfully
- Library reloads
- Status: "Connected to server..."

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 4.3: Concurrent Downloads
**Objective**: Multiple clients download simultaneously

**Steps**:
1. Start server
2. Start 2-3 clients
3. In each client, click "Play Now" on different tracks at same time

**Expected Result**:
- All clients download successfully
- No data corruption
- Server handles all requests

**Status**: ⬜ Pass ⬜ Fail

---

### 5. Edge Case Tests

#### Test 5.1: Empty Queue Play
**Objective**: Play with empty queue

**Steps**:
1. Ensure queue and stack are empty
2. Click "Play" button

**Expected Result**:
- Status: "No tracks in queue"
- No crash

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 5.2: Play Next on Empty Stack
**Objective**: Next button with empty playlists

**Steps**:
1. Empty both queue and stack
2. Click "Next" button

**Expected Result**:
- No action or message
- No crash

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 5.3: Add to Full Queue
**Objective**: Queue capacity limit

**Steps**:
1. Add 50 tracks to queue (max capacity)
2. Try to add 51st track

**Expected Result**:
- Message: "Queue is full"
- Track not added
- No crash

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 5.4: Rapid Button Clicks
**Objective**: UI responsiveness under stress

**Steps**:
1. Rapidly click "Add to Queue" 10 times
2. Rapidly click "Play/Pause" multiple times
3. Rapidly click "Next" button

**Expected Result**:
- UI remains responsive
- No duplicate entries
- No crashes

**Status**: ⬜ Pass ⬜ Fail

---

### 6. UI Tests

#### Test 6.1: Window Resize
**Objective**: UI adapts to window size

**Steps**:
1. Launch client
2. Resize window (smaller, larger)
3. Check all panels

**Expected Result**:
- Panels adjust proportionally
- All controls remain accessible
- No overlap or cutoff

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 6.2: Progress Bar Updates
**Objective**: Progress bar reflects playback

**Steps**:
1. Play a track
2. Observe progress bar and time label

**Expected Result**:
- Progress bar fills smoothly (0% to 100%)
- Time label updates: "current / total"
- Accurate representation

**Status**: ⬜ Pass ⬜ Fail ⬜ N/A

---

#### Test 6.3: Track Selection Highlighting
**Objective**: Visual feedback on selection

**Steps**:
1. Click different tracks in Library panel
2. Check visual indication

**Expected Result**:
- Selected track highlighted (blue background)
- Only one track selected at a time
- Clear visual feedback

**Status**: ⬜ Pass ⬜ Fail

---

### 7. Menu Tests

#### Test 7.1: Connect Menu Item
**Objective**: Manual connection via menu

**Steps**:
1. Start client (don't start server first)
2. Start server
3. In client: File → Connect to Server

**Expected Result**:
- Connection established
- Library loads
- Status updated

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 7.2: Disconnect Menu Item
**Objective**: Manual disconnection

**Steps**:
1. With client connected
2. File → Disconnect

**Expected Result**:
- Disconnects from server
- Status: "Disconnected from server"
- Library clears

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 7.3: About Dialog
**Objective**: Display about information

**Steps**:
1. Help → About

**Expected Result**:
- Dialog appears
- Shows version and description
- OK button closes dialog

**Status**: ⬜ Pass ⬜ Fail

---

#### Test 7.4: Exit Menu Item
**Objective**: Graceful application exit

**Steps**:
1. File → Exit

**Expected Result**:
- Application closes cleanly
- No error messages
- Server connection closed properly

**Status**: ⬜ Pass ⬜ Fail

---

## 📊 Test Summary

Total Tests: 42

### Results:
- ⬜ Passed: ____
- ⬜ Failed: ____
- ⬜ N/A: ____ (audio tests without files)

### Critical Issues:
(List any critical bugs found)

### Minor Issues:
(List any minor issues or improvements)

---

## 🐛 Bug Report Template

**Bug ID**: #___
**Severity**: Critical / Major / Minor
**Test**: (Test number and name)
**Steps to Reproduce**:
1. 
2. 
3. 

**Expected Result**:

**Actual Result**:

**Screenshots/Logs**:

**Environment**:
- Java version:
- JavaFX version:
- OS:

---

## ✅ Sign-Off

**Tester**: _________________
**Date**: ___________________
**Overall Assessment**: Pass / Fail / Conditional Pass

**Notes**:

---

## 📝 Testing Without Real Audio Files

If you don't have .mp3 files, you can still test:

✅ **Working**:
- Server startup and console commands
- Client startup and GUI
- Connection to server
- Library loading and display
- Add/remove from queue
- Add/remove from stack
- Clear queue/stack
- UI interactions
- Menu items
- Multiple clients
- Network communication

❌ **Not Working**:
- Actual audio playback
- Progress bar during playback
- Volume control effect
- Auto-play next (will trigger but no audio)

**Workaround**: Test all non-audio features first. For audio testing, add at least one real .mp3 file.

---

## 🎯 Acceptance Criteria

For project to be considered "complete", must pass:

✅ **Must Pass (Critical)**:
- [x] Server starts without errors
- [x] Client starts and connects
- [x] Library loads from server
- [x] Can add tracks to queue
- [x] Can add tracks to stack
- [x] Queue FIFO order maintained
- [x] Stack LIFO order maintained
- [x] Can remove tracks
- [x] Multiple clients can connect
- [x] No crashes during normal operation

✅ **Should Pass (Important)**:
- [ ] Audio playback works (requires .mp3 files)
- [ ] Progress bar updates
- [ ] Volume control functions
- [ ] Auto-play next track
- [ ] Pause/resume works
- [ ] Next button works
- [ ] Priority system (stack before queue)

✅ **Nice to Have**:
- [ ] UI resizes gracefully
- [ ] All menu items work
- [ ] Error messages are clear
- [ ] Performance is acceptable

---

**Happy Testing! 🧪**
