package com.example.musicplayer;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.provider.MediaStore;
import android.support.v4.media.session.MediaSessionCompat;
import android.widget.Toast;
import android.content.pm.ServiceInfo;
import androidx.core.app.NotificationCompat;

import java.io.IOException;
import java.util.List;
import java.util.Random;

public class MusicService extends Service implements MediaPlayer.OnCompletionListener {

    private static final String CHANNEL_ID = "MusicPlayerChannel";
    private static final int NOTIFICATION_ID = 1;
    
    private MediaPlayer mediaPlayer;
    private List<Song> songList;
    private int currentSongIndex = 0;
    private final IBinder binder = new MusicBinder();
    private MediaSessionCompat mediaSession;
    private boolean isPlaying = false;
    private boolean isShuffleOn = false;
    private Random random;
    private List<Song> originalSongList;
    private int repeatMode = 0; // 0: no repeat, 1: repeat all, 2: repeat one

    public class MusicBinder extends Binder {
        MusicService getService() {
            return MusicService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setOnCompletionListener(this);
        createNotificationChannel();
        setupMediaSession();
        random = new Random();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;
        if (action != null) {
            switch (action) {
                case "PLAY":
                    resumeMusic();
                    break;
                case "PAUSE":
                    pauseMusic();
                    break;
                case "NEXT":
                    nextSong();
                    break;
                case "PREVIOUS":
                    previousSong();
                    break;
            }
        }
        return START_NOT_STICKY;
    }

    private void setupMediaSession() {
        mediaSession = new MediaSessionCompat(this, "MusicService");
        mediaSession.setActive(true);
    }

    public static void playSong(Context context, List<Song> songs, int position) {
        Intent intent = new Intent(context, MusicService.class);
        context.startService(intent);
        
        if (context instanceof MainActivity) {
            MusicService service = ((MainActivity) context).getMusicService();
            if (service != null) {
                service.setSongList(songs);
                service.playSongAt(position);
            }
        }
    }

    public void setSongList(List<Song> songs) {
        this.songList = songs;
    }

    public void playSongAt(int position) {
        if (songList == null || position < 0 || position >= songList.size()) {
            return;
        }

        currentSongIndex = position;
        Song song = songList.get(position);

        try {
            mediaPlayer.reset();
            Uri songUri = ContentUris.withAppendedId(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, song.getId());
            
            mediaPlayer.setDataSource(this, songUri);
            mediaPlayer.prepare();
            mediaPlayer.start();
            
            isPlaying = true;
            showNotification(song);
            
            updateActivityUI();
            
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error playing song", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateActivityUI() {
        // Since we can't easily access the Activity instance from here if it's not the context,
        // we'll rely on the Activity's own update mechanism (onResume or binding).
        // However, if we want real-time updates, we should use a callback or broadcast.
        // For now, let's just make sure the Service's state is correct.
    }

    public void pauseMusic() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            isPlaying = false;
            showNotification(getCurrentSong());
            stopForeground(false);
        }
    }

    public void resumeMusic() {
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            isPlaying = true;
            Song currentSong = getCurrentSong();
            if (currentSong != null) {
                showNotification(currentSong);
            }
        }
    }

    public void nextSong() {
        if (songList != null) {
            if (isShuffleOn) {
                currentSongIndex = random.nextInt(songList.size());
            } else if (currentSongIndex < songList.size() - 1) {
                currentSongIndex++;
            } else {
                currentSongIndex = 0; // Loop back to first song
            }
            playSongAt(currentSongIndex);
        }
    }

    public void toggleShuffle() {
        isShuffleOn = !isShuffleOn;
    }

    public boolean isShuffleOn() {
        return isShuffleOn;
    }

    public void toggleRepeat() {
        repeatMode = (repeatMode + 1) % 3;
    }

    public int getRepeatMode() {
        return repeatMode;
    }

    public void previousSong() {
        if (songList != null && currentSongIndex > 0) {
            currentSongIndex--;
            playSongAt(currentSongIndex);
        }
    }

    public Song getCurrentSong() {
        if (songList != null && currentSongIndex >= 0 && currentSongIndex < songList.size()) {
            return songList.get(currentSongIndex);
        }
        return null;
    }

    public boolean isServicePlaying() {
        return isPlaying;
    }

    public int getCurrentPosition() {
        if (mediaPlayer != null) {
            return mediaPlayer.getCurrentPosition();
        }
        return 0;
    }

    public int getDuration() {
        if (mediaPlayer != null) {
            return mediaPlayer.getDuration();
        }
        return 0;
    }

    public void seekTo(int position) {
        if (mediaPlayer != null) {
            mediaPlayer.seekTo(position);
        }
    }

    public void setVolume(float volume) {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volume, volume);
        }
    }

    @Override
    public void onCompletion(MediaPlayer mp) {
        if (repeatMode == 2) {
            // Repeat one
            playSongAt(currentSongIndex);
        } else if (songList != null) {
            if (repeatMode == 1) {
                // Repeat all
                currentSongIndex = (currentSongIndex + 1) % songList.size();
                playSongAt(currentSongIndex);
            } else if (currentSongIndex < songList.size() - 1) {
                // No repeat, play next
                currentSongIndex++;
                playSongAt(currentSongIndex);
            } else {
                // End of playlist
                stopForeground(true);
                stopSelf();
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Music Player",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Music Player Controls");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void showNotification(Song song) {
        if (song == null) return;
        
        Intent notificationIntent = new Intent(this, PlayerActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_music_note)
                .setContentTitle(song.getTitle())
                .setContentText(song.getArtist())
                .setContentIntent(pendingIntent)
                .setOngoing(isPlaying)
                .addAction(R.drawable.ic_previous, "Previous", 
                    PendingIntent.getService(this, 1, 
                        new Intent(this, MusicService.class).setAction("PREVIOUS"), 
                        PendingIntent.FLAG_IMMUTABLE))
                .addAction(isPlaying ? R.drawable.ic_pause : R.drawable.ic_play, 
                    isPlaying ? "Pause" : "Play", 
                    PendingIntent.getService(this, 2, 
                        new Intent(this, MusicService.class).setAction(isPlaying ? "PAUSE" : "PLAY"), 
                        PendingIntent.FLAG_IMMUTABLE))
                .addAction(R.drawable.ic_next, "Next", 
                    PendingIntent.getService(this, 3, 
                        new Intent(this, MusicService.class).setAction("NEXT"), 
                        PendingIntent.FLAG_IMMUTABLE))
                .setStyle(new androidx.media.app.NotificationCompat.MediaStyle()
                    .setShowActionsInCompactView(0, 1, 2)
                    .setMediaSession(mediaSession.getSessionToken()));

        Notification notification = builder.build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (mediaSession != null) {
            mediaSession.release();
            mediaSession = null;
        }
    }
}
