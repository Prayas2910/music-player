# Android Studio "No Module Found" Fix

## Quick Fix Steps:

### 1. Clean Project
```bash
# Navigate to project directory
cd "/home/prayas-sawwalakhe/Desktop/Programs/My Projects/Music_player/music-player"

# Remove .idea folder and build cache
rm -rf .idea
rm -rf app/build
rm -rf build
```

### 2. Open Android Studio
1. Close Android Studio completely
2. Re-open Android Studio
3. Click "Open an existing project"
4. Navigate to: `/home/prayas-sawwalakhe/Desktop/Programs/My Projects/Music_player/music-player`
5. Click "OK"

### 3. Wait for Gradle Sync
- Android Studio will detect the project structure
- Wait for Gradle to sync (may take a few minutes)
- If prompted, click "Sync Now"

### 4. If Still Issues
1. **File** -> **Project Structure** -> **Modules**
2. Click **+** -> **Import Module**
3. Select the `app` folder
4. Click **Finish**

### 5. Verify Project Structure
- In Project view, you should see:
  ```
  music-player
  - app
    - src/main
      - java/com/example/musicplayer
      - res
      - AndroidManifest.xml
    - build.gradle
  - build.gradle (root)
  - settings.gradle
  ```

### 6. Run the App
1. Select your device/emulator
2. Click the green Run button (or press Shift+F10)

## Alternative: Create New Project
If the above doesn't work:
1. Create a new Android project in Android Studio
2. Copy the source files from this project to the new one
3. Use the same package name: `com.example.musicplayer`
