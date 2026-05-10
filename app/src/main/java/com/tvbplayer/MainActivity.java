package com.tvbplayer;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.okhttp.OkHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.ui.PlayerView;

import okhttp3.OkHttpClient;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private PlayerView playerView;
    private ExoPlayer player;
    private TextView statusText;
    private Button retryButton;

    private final String[] STREAM_URLS = {
        "http://iptv.4666888.xyz/iptv2A.php?id=34",
        "http://r.jdshipin.com/qClQf",
        "http://r.jdshipin.com/qrfbg",
        "http://r.jdshipin.com/62WM7",
        "http://r.jdshipin.com/n90gt"
    };

    private int currentSourceIndex = 0;
    private boolean playerPrepared = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        playerView = findViewById(R.id.playerView);
        statusText = findViewById(R.id.statusText);
        retryButton = findViewById(R.id.retryButton);

        // Hide system bars for immersive experience
        hideSystemBars();

        retryButton.setOnClickListener(v -> {
            retryButton.setVisibility(View.GONE);
            statusText.setVisibility(View.VISIBLE);
            statusText.setText(R.string.loading);
            currentSourceIndex = 0;
            initializePlayer();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        initializePlayer();
    }

    @Override
    protected void onStop() {
        super.onStop();
        releasePlayer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        if (player != null && !playerPrepared) {
            initializePlayer();
        }
    }

    private void hideSystemBars() {
        playerView.setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );
    }

    private void initializePlayer() {
        if (player == null) {
            // Use OkHttp for better HTTP streaming support
            OkHttpClient httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .followRedirects(true)
                .build();

            DataSource.Factory dataSourceFactory = new OkHttpDataSource.Factory(httpClient)
                .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");

            player = new ExoPlayer.Builder(this)
                .setMediaSourceFactory(new DefaultMediaSourceFactory(dataSourceFactory))
                .build();

            playerView.setPlayer(player);
            playerView.setUseController(true);
            playerView.setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS);

            player.addListener(new Player.Listener() {
                @Override
                public void onPlaybackStateChanged(int playbackState) {
                    switch (playbackState) {
                        case Player.STATE_BUFFERING:
                            statusText.setVisibility(View.VISIBLE);
                            statusText.setText(R.string.loading);
                            retryButton.setVisibility(View.GONE);
                            break;
                        case Player.STATE_READY:
                            statusText.setVisibility(View.GONE);
                            retryButton.setVisibility(View.GONE);
                            playerPrepared = true;
                            break;
                        case Player.STATE_ENDED:
                            // Live stream shouldn't end, but just in case
                            player.seekTo(0);
                            player.play();
                            break;
                    }
                }

                @Override
                public void onPlayerError(@NonNull Exception error) {
                    playerPrepared = false;
                    // Try next source
                    currentSourceIndex++;
                    if (currentSourceIndex < STREAM_URLS.length) {
                        statusText.setText("切换源 " + (currentSourceIndex + 1) + "...");
                        loadSource(currentSourceIndex);
                    } else {
                        // All sources failed, show retry
                        statusText.setVisibility(View.VISIBLE);
                        statusText.setText(R.string.error);
                        retryButton.setVisibility(View.VISIBLE);
                    }
                }

                @Override
                public void onIsPlayingChanged(boolean isPlaying) {
                    if (isPlaying) {
                        hideSystemBars();
                    }
                }
            });
        }

        loadSource(currentSourceIndex);
    }

    private void loadSource(int index) {
        if (index >= STREAM_URLS.length) {
            statusText.setVisibility(View.VISIBLE);
            statusText.setText(R.string.error);
            retryButton.setVisibility(View.VISIBLE);
            return;
        }

        String url = STREAM_URLS[index];
        MediaItem mediaItem = new MediaItem.Builder()
            .setUri(url)
            .setMediaMetadata(new androidx.media3.common.MediaMetadata.Builder()
                .setTitle("TVB翡翠台")
                .build())
            .build();

        player.setMediaItem(mediaItem);
        player.prepare();
        player.setPlayWhenReady(true);
    }

    private void releasePlayer() {
        if (player != null) {
            player.stop();
            player.release();
            player = null;
            playerPrepared = false;
        }
    }
}
