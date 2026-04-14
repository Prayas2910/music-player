# Music Player Application

A complete Android Music Player application built with Java and Gradle that allows users to scan, play, and control music files from their device's external storage.

## Features

- **Music Scanning**: Automatically scans device's external storage for MP3 files
- **Song List**: Displays all songs in a RecyclerView with album art, title, artist, and duration
- **Background Playback**: Uses a Service to handle audio playback in the background
- **Player Controls**: Play/Pause, Next, Previous buttons with seek bar functionality
- **Album Art**: Displays album artwork using Glide image loading library
- **Modern UI**: Material Design components with clean, modern interface
- **Permissions**: Proper handling of storage permissions for API 24-34
- **Shuffle Mode**: Randomize song playback order with visual indicator
- **Repeat Modes**: Three repeat options (No repeat, Repeat all, Repeat one)
- **Volume Control**: Adjustable volume slider in player screen
- **Song Search**: Search songs by title or artist name

## Technical Specifications

- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Language**: Java
- **Build System**: Gradle
- **Architecture**: MVC with Service for background playback

## Key Components

### Core Classes
- `MainActivity`: Main activity displaying song list and mini player controls
- `PlayerActivity`: Full-screen player with seek bar and playback controls
- `MusicService`: Background service handling audio playback
- `SongAdapter`: RecyclerView adapter for song list
- `Song`: Model class representing a music track

### Key Features Implementation
- **MediaStore API**: Used to scan and retrieve music files from device storage
- **MediaPlayer**: Core audio playback functionality
- **Service Binding**: Proper service binding for communication between activities and service
- **Permissions**: Runtime permission handling for storage access
- **Notifications**: Foreground service notification for music controls

## Dependencies

```gradle
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.10.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
implementation 'androidx.recyclerview:recyclerview:1.3.1'
implementation 'com.github.bumptech.glide:glide:4.15.1'
implementation 'androidx.cardview:cardview:1.0.0'
```

## Permissions

The app requests the following permissions:
- `READ_EXTERNAL_STORAGE` (for API 32 and below)
- `READ_MEDIA_AUDIO` (for API 33 and above)
- `FOREGROUND_SERVICE` (for background music playback)
- `WAKE_LOCK` (for preventing sleep during playback)

## Project Structure

```
app/
  src/main/
    java/com/example/musicplayer/
      MainActivity.java
      PlayerActivity.java
      MusicService.java
      SongAdapter.java
      Song.java
    res/
      layout/
        activity_main.xml
        activity_player.xml
        item_song.xml
      drawable/
        ic_music_note.xml
        ic_play.xml
        ic_pause.xml
        ic_next.xml
        ic_previous.xml
        ic_arrow_back.xml
        rounded_background.xml
        play_button_background.xml
      values/
        colors.xml
        strings.xml
        themes.xml
      xml/
        backup_rules.xml
        data_extraction_rules.xml
```

## Usage

1. Grant storage permissions when prompted
2. The app will automatically scan for MP3 files on your device
3. Browse the song list and tap any song to start playing
4. Use the mini player controls at the bottom or tap to open the full player
5. Control playback with play/pause, next, and previous buttons
6. Use the seek bar to jump to specific positions in the song
7. **Shuffle Mode**: Tap the shuffle button to randomize playback order (button turns purple when active)
8. **Repeat Modes**: Tap the repeat button to cycle through:
   - No repeat (default)
   - Repeat all (button turns blue)
   - Repeat one (button turns green)
9. **Volume Control**: Use the volume slider in the player screen to adjust volume
10. **Search Songs**: Use the search bar to filter songs by title or artist name

## Build Instructions

1. Open the project in Android Studio
2. Ensure you have the latest Android SDK and build tools
3. Sync the project with Gradle files
4. Build and run the application on an Android device or emulator

## Notes

- The app only supports MP3 files
- Album art is loaded from device's MediaStore
- Background playback continues even when the app is closed
- The app follows Android Material Design guidelines
- Tested on Android 7.0 (API 24) through Android 14 (API 34)
