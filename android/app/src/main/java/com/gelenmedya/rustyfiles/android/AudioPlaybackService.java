package com.gelenmedya.rustyfiles.android;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;

public final class AudioPlaybackService extends Service {
    private static final String CHANNEL_ID = "music_playback";
    private static final int NOTIFICATION_ID = 42;
    private static final String ACTION_ATTACH = "com.gelenmedya.rustyfiles.android.ATTACH_AUDIO";
    private static final String ACTION_TOGGLE = "com.gelenmedya.rustyfiles.android.TOGGLE_AUDIO";
    private static final String EXTRA_TITLE = "track_title";
    private static volatile MediaPlayer pendingPlayer;
    private static volatile String pendingTitle;
    private static AudioPlaybackService instance;

    private MediaPlayer player;
    private String trackTitle = "Music";

    static void attach(Context context, MediaPlayer player, String title) {
        AudioPlaybackService service = instance;
        if (service != null) {
            service.attachPlayer(player, title);
            return;
        }

        pendingPlayer = player;
        pendingTitle = title;
        Intent intent = new Intent(context, AudioPlaybackService.class)
            .setAction(ACTION_ATTACH)
            .putExtra(EXTRA_TITLE, title);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    static void updatePlaybackState(Context context, boolean playing) {
        AudioPlaybackService service = instance;
        if (service != null) {
            service.updateNotification(playing);
        }
    }

    static void refreshNotification() {
        AudioPlaybackService service = instance;
        if (service != null) {
            service.updateNotification(isPlaying(service.player));
        }
    }

    static void stopPlayback(Context context, MediaPlayer player) {
        AudioPlaybackService service = instance;
        if (service != null) {
            service.stopPlayback(player);
        } else {
            release(player);
            context.stopService(new Intent(context, AudioPlaybackService.class));
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_ATTACH : intent.getAction();
        if (ACTION_TOGGLE.equals(action)) {
            togglePlayback();
        } else {
            MediaPlayer requestedPlayer = pendingPlayer;
            if (requestedPlayer != null) {
                attachPlayer(requestedPlayer, pendingTitle);
                pendingPlayer = null;
                pendingTitle = null;
            } else if (intent != null) {
                trackTitle = intent.getStringExtra(EXTRA_TITLE);
            }
            startForeground(NOTIFICATION_ID, buildNotification(
                player != null && isPlaying(player)
            ));
        }
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        if (instance == this) {
            instance = null;
        }
        release(player);
        player = null;
        super.onDestroy();
    }

    private void attachPlayer(MediaPlayer nextPlayer, String title) {
        player = nextPlayer;
        trackTitle = title == null || title.isEmpty() ? "Music" : title;
        startForeground(NOTIFICATION_ID, buildNotification(isPlaying(nextPlayer)));
    }

    private void togglePlayback() {
        if (player == null) {
            return;
        }
        try {
            if (player.isPlaying()) {
                player.pause();
                updateNotification(false);
            } else {
                if (player.getDuration() > 0
                    && player.getCurrentPosition() >= player.getDuration()) {
                    player.seekTo(0);
                }
                player.start();
                updateNotification(true);
            }
        } catch (IllegalStateException exception) {
            android.util.Log.w("RustyFiles", "Could not toggle background audio", exception);
        }
    }

    private void stopPlayback(MediaPlayer expectedPlayer) {
        if (expectedPlayer == null || player == expectedPlayer) {
            release(player);
            player = null;
            stopForeground(true);
            stopSelf();
        }
    }

    private void updateNotification(boolean playing) {
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, buildNotification(playing));
        }
    }

    private Notification buildNotification(boolean playing) {
        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent openPendingIntent = PendingIntent.getActivity(
            this, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        PendingIntent togglePendingIntent = PendingIntent.getService(
            this, 1, new Intent(this, AudioPlaybackService.class).setAction(ACTION_TOGGLE),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        Notification.Builder builder = new Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("RustyFiles music")
            .setContentText(trackTitle)
            .setContentIntent(openPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(
                playing ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play,
                playing ? "Pause" : "Resume",
                togglePendingIntent
            );
        return builder.build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(new NotificationChannel(
                CHANNEL_ID, "Music playback", NotificationManager.IMPORTANCE_LOW
            ));
        }
    }

    private static boolean isPlaying(MediaPlayer player) {
        try {
            return player != null && player.isPlaying();
        } catch (IllegalStateException exception) {
            return false;
        }
    }

    private static void release(MediaPlayer player) {
        if (player != null) {
            player.release();
        }
    }
}
