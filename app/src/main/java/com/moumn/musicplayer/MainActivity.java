package com.moumn.musicplayer;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    ImageButton btnPlayPause, btnForward, btnBackward;
    TextView txtStatus, txtElapsed, txtRemaining;
    ProgressBar progressBar;

    Handler handler = new Handler();
    boolean isPlaying = false;
    int duration = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnForward = findViewById(R.id.btnForward);
        btnBackward = findViewById(R.id.btnBackward);

        txtStatus = findViewById(R.id.txtStatus);
        txtElapsed = findViewById(R.id.txtElapsed);
        txtRemaining = findViewById(R.id.txtRemaining);
        progressBar = findViewById(R.id.progressBar);

        btnPlayPause.setOnClickListener(v -> {
            if (!isPlaying) {
                // تشغيل
                Intent i = new Intent(MainActivity.this, MusicService.class);
                startService(i);
                txtStatus.setText("قيد التشغيل");
                isPlaying = true;
                btnPlayPause.setImageResource(R.drawable.ic_puse);
                startUpdateThread();
            } else {
                // إيقاف
                Intent i = new Intent(MainActivity.this, MusicService.class);
                stopService(i);
                txtStatus.setText("متوقف");
                isPlaying = false;
                btnPlayPause.setImageResource(R.drawable.ic_play);
                progressBar.setProgress(0);
                txtElapsed.setText("00:00");
                txtRemaining.setText("00:00");
            }
        });

        btnForward.setOnClickListener(v -> {
            if (MusicService.mediaPlayer != null) {
                int pos = MusicService.mediaPlayer.getCurrentPosition();
                int newPos = pos + 10000;
                if (newPos < duration) {
                    MusicService.mediaPlayer.seekTo(newPos);
                } else {
                    MusicService.mediaPlayer.seekTo(duration);
                }
            }
        });

        btnBackward.setOnClickListener(v -> {
            if (MusicService.mediaPlayer != null) {
                int pos = MusicService.mediaPlayer.getCurrentPosition();
                int newPos = pos - 10000;
                if (newPos > 0) {
                    MusicService.mediaPlayer.seekTo(newPos);
                } else {
                    MusicService.mediaPlayer.seekTo(0);
                }
            }
        });
    }

    private void startUpdateThread() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isPlaying && MusicService.mediaPlayer != null) {
                    if (duration == 0) {
                        duration = MusicService.mediaPlayer.getDuration();
                        progressBar.setMax(duration);
                    }
                    int pos = MusicService.mediaPlayer.getCurrentPosition();
                    progressBar.setProgress(pos);

                    txtElapsed.setText(formatTime(pos));
                    int remaining = duration - pos;
                    txtRemaining.setText(formatTime(remaining));

                    handler.postDelayed(this, 1000);
                }
            }
        }, 1000);
    }

    private String formatTime(int millis) {
        int seconds = millis / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
