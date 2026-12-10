package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class MusicActivity extends Activity {

    LinearLayout list;
    LinearLayout playerPanel;
    ProgressBar loading;

    TextView nowTitle;
    TextView nowArtist;
    TextView playbackStatus;
    TextView currentTime;
    TextView totalTime;

    Button previousButton;
    Button playPauseButton;
    Button nextButton;

    SeekBar seekBar;

    MediaPlayer mediaPlayer;

    final ArrayList<Track> tracks = new ArrayList<>();

    int currentIndex = -1;
    boolean prepared = false;
    boolean isPreparing = false;
    boolean isSeeking = false;

    final Handler handler = new Handler(Looper.getMainLooper());

    final int BURGUNDY = 0xff650d24;
    final int GOLD = 0xffdeae5b;
    final int BG = 0xfff8f4ef;
    final int DARK = 0xff30252a;
    final int MUTED = 0xff80747a;

    final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && prepared) {
                try {
                    if (mediaPlayer.isPlaying()) {
                        int position = mediaPlayer.getCurrentPosition();
                        int duration = mediaPlayer.getDuration();

                        if (!isSeeking && duration > 0) {
                            seekBar.setMax(duration);
                            seekBar.setProgress(position);
                        }

                        currentTime.setText(formatTime(position));
                        totalTime.setText(formatTime(duration));
                    }
                } catch (Exception ignored) {
                }
            }

            handler.postDelayed(this, 500);
        }
    };

    static class Track {
        int id;
        String title;
        String artist;

        Track(int id, String title, String artist) {
            this.id = id;
            this.title = title;
            this.artist = artist;
        }
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(20), dp(24), dp(20), dp(24));

        scroll.addView(list);
        setContentView(scroll);

        buildHeader();
        buildPlayer();

        load();

        handler.post(progressRunnable);
    }

    void buildHeader() {

        TextView brand = new TextView(this);
        brand.setText("CHICKEN & CO.");
        brand.setTextSize(13);
        brand.setTextColor(GOLD);
        brand.setTypeface(null, Typeface.BOLD);
        brand.setLetterSpacing(0.15f);
        list.addView(brand);

        TextView title = new TextView(this);
        title.setText("Restaurant Music");
        title.setTextSize(29);
        title.setTextColor(BURGUNDY);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, dp(10), 0, dp(6));
        list.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Enjoy relaxing sounds while you dine.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(MUTED);
        subtitle.setPadding(0, 0, 0, dp(22));
        list.addView(subtitle);

        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setGravity(Gravity.CENTER);
        banner.setPadding(dp(18), dp(22), dp(18), dp(22));
        banner.setBackground(round(BURGUNDY, 18));

        TextView musicIcon = new TextView(this);
        musicIcon.setText("♫");
        musicIcon.setTextSize(44);
        musicIcon.setTextColor(GOLD);
        musicIcon.setGravity(Gravity.CENTER);
        banner.addView(musicIcon);

        TextView bannerText = new TextView(this);
        bannerText.setText("A little music,\na better dining experience.");
        bannerText.setTextSize(17);
        bannerText.setTypeface(null, Typeface.BOLD);
        bannerText.setTextColor(Color.WHITE);
        bannerText.setGravity(Gravity.CENTER);
        bannerText.setPadding(0, dp(8), 0, 0);
        banner.addView(bannerText);

        LinearLayout.LayoutParams bannerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(150)
                );

        bannerParams.setMargins(0, 0, 0, dp(24));
        list.addView(banner, bannerParams);

        TextView section = new TextView(this);
        section.setText("AVAILABLE TRACKS");
        section.setTextSize(12);
        section.setTextColor(BURGUNDY);
        section.setTypeface(null, Typeface.BOLD);
        section.setLetterSpacing(0.1f);
        section.setPadding(0, 0, 0, dp(12));
        list.addView(section);

        loading = new ProgressBar(this);
        loading.setIndeterminate(true);
        loading.setIndeterminateTintList(
                android.content.res.ColorStateList.valueOf(BURGUNDY)
        );

        LinearLayout.LayoutParams progressParams =
                new LinearLayout.LayoutParams(dp(40), dp(40));

        progressParams.gravity = Gravity.CENTER;
        list.addView(loading, progressParams);
    }

    void buildPlayer() {

        playerPanel = new LinearLayout(this);
        playerPanel.setOrientation(LinearLayout.VERTICAL);
        playerPanel.setPadding(dp(16), dp(16), dp(16), dp(16));
        playerPanel.setBackground(round(Color.WHITE, 18));

        LinearLayout.LayoutParams panelParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        panelParams.setMargins(0, 0, 0, dp(22));
        list.addView(playerPanel, panelParams);

        TextView heading = new TextView(this);
        heading.setText("NOW PLAYING");
        heading.setTextSize(11);
        heading.setTextColor(GOLD);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setLetterSpacing(0.12f);
        playerPanel.addView(heading);

        nowTitle = new TextView(this);
        nowTitle.setText("Select a track to begin");
        nowTitle.setTextSize(17);
        nowTitle.setTextColor(BURGUNDY);
        nowTitle.setTypeface(null, Typeface.BOLD);
        nowTitle.setPadding(0, dp(9), 0, dp(3));
        playerPanel.addView(nowTitle);

        nowArtist = new TextView(this);
        nowArtist.setText("Chicken & Co. Restaurant Playlist");
        nowArtist.setTextSize(12);
        nowArtist.setTextColor(MUTED);
        playerPanel.addView(nowArtist);

        playbackStatus = new TextView(this);
        playbackStatus.setText("Ready to play");
        playbackStatus.setTextSize(11);
        playbackStatus.setTextColor(MUTED);
        playbackStatus.setPadding(0, dp(12), 0, 0);
        playerPanel.addView(playbackStatus);

        seekBar = new SeekBar(this);
        seekBar.setMax(1000);
        seekBar.setProgressTintList(
                android.content.res.ColorStateList.valueOf(BURGUNDY)
        );
        seekBar.setThumbTintList(
                android.content.res.ColorStateList.valueOf(GOLD)
        );
        seekBar.setProgressBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xffeadfe1)
        );

        playerPanel.addView(seekBar);

        seekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar bar,
                            int progress,
                            boolean fromUser
                    ) {
                        if (fromUser && prepared && mediaPlayer != null) {
                            currentTime.setText(
                                    formatTime(progress)
                            );
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar bar) {
                        isSeeking = true;
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar bar) {
                        if (prepared && mediaPlayer != null) {
                            try {
                                mediaPlayer.seekTo(bar.getProgress());
                            } catch (Exception ignored) {
                            }
                        }

                        isSeeking = false;
                    }
                }
        );

        LinearLayout times = new LinearLayout(this);
        times.setOrientation(LinearLayout.HORIZONTAL);
        times.setGravity(Gravity.CENTER_VERTICAL);

        currentTime = new TextView(this);
        currentTime.setText("0:00");
        currentTime.setTextSize(11);
        currentTime.setTextColor(MUTED);

        totalTime = new TextView(this);
        totalTime.setText("0:00");
        totalTime.setTextSize(11);
        totalTime.setTextColor(MUTED);

        times.addView(currentTime);

        Space spacer = new Space(this);
        times.addView(
                spacer,
                new LinearLayout.LayoutParams(
                        0,
                        1,
                        1
                )
        );

        times.addView(totalTime);
        playerPanel.addView(times);

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setPadding(0, dp(12), 0, 0);

        previousButton = controlButton("⏮");
        playPauseButton = controlButton("▶");
        nextButton = controlButton("⏭");

        controls.addView(previousButton);
        controls.addView(playPauseButton);
        controls.addView(nextButton);

        playerPanel.addView(controls);

        previousButton.setOnClickListener(v -> previousTrack());
        nextButton.setOnClickListener(v -> nextTrack());

        playPauseButton.setOnClickListener(v -> togglePlayback());
    }

    Button controlButton(String text) {

        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(19);
        button.setTextColor(BURGUNDY);
        button.setAllCaps(false);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(12), 0, dp(12), 0);
        button.setBackground(round(0xfff3e7e9, 14));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        dp(58),
                        dp(48)
                );

        params.setMargins(dp(6), 0, dp(6), 0);
        button.setLayoutParams(params);

        return button;
    }

    void load() {

        loading.setVisibility(View.VISIBLE);

        new Thread(() -> {

            try {

                JSONObject response = ApiClient.request(
                        this,
                        "music.php",
                        "GET",
                        null,
                        false
                );

                JSONArray data = response.optJSONArray("data");

                ArrayList<Track> loaded = new ArrayList<>();

                if (data != null) {

                    for (int i = 0; i < data.length(); i++) {

                        JSONObject item = data.optJSONObject(i);

                        if (item == null) continue;

                        int id = item.optInt("id");

                        if (id <= 0) continue;

                        String name = item.optString("title", "Track");
                        String artist = item.optString(
                                "artist",
                                "Chicken & Co. Playlist"
                        );

                        loaded.add(new Track(id, name, artist));
                    }
                }

                runOnUiThread(() -> {

                    loading.setVisibility(View.GONE);

                    if (loaded.isEmpty()) {
                        showEmpty("No music tracks available yet.");
                        return;
                    }

                    tracks.clear();
                    tracks.addAll(loaded);

                    for (int i = 0; i < tracks.size(); i++) {
                        Track track = tracks.get(i);
                        addTrack(track, i);
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    loading.setVisibility(View.GONE);

                    showEmpty(
                            "Unable to load music.\n"
                                    + errorMessage(e)
                    );

                    Button retry = new Button(this);
                    retry.setText("RETRY");
                    retry.setTextColor(Color.WHITE);
                    retry.setAllCaps(false);
                    retry.setBackground(round(BURGUNDY, 12));

                    LinearLayout.LayoutParams params =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    dp(48)
                            );

                    params.setMargins(0, dp(12), 0, dp(12));
                    list.addView(retry, params);

                    retry.setOnClickListener(v -> {
                        list.removeView(retry);
                        removeErrorMessages();
                        load();
                    });
                });
            }

        }).start();
    }

    void addTrack(Track track, int index) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(12), dp(12), dp(12));
        card.setBackground(round(Color.WHITE, 16));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, dp(12));
        list.addView(card, cardParams);

        TextView icon = new TextView(this);
        icon.setText("♫");
        icon.setTextSize(25);
        icon.setTextColor(BURGUNDY);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(round(0xfff3e7e9, 12));

        LinearLayout.LayoutParams iconParams =
                new LinearLayout.LayoutParams(dp(48), dp(48));

        iconParams.setMargins(0, 0, dp(12), 0);
        card.addView(icon, iconParams);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        card.addView(info, infoParams);

        TextView title = new TextView(this);
        title.setText(track.title);
        title.setTextSize(15);
        title.setTextColor(DARK);
        title.setTypeface(null, Typeface.BOLD);
        info.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(track.artist);
        subtitle.setTextSize(12);
        subtitle.setTextColor(MUTED);
        subtitle.setPadding(0, dp(4), 0, 0);
        info.addView(subtitle);

        Button play = new Button(this);
        play.setText("PLAY");
        play.setTextSize(12);
        play.setTypeface(null, Typeface.BOLD);
        play.setTextColor(Color.WHITE);
        play.setAllCaps(false);
        play.setBackground(round(BURGUNDY, 12));

        LinearLayout.LayoutParams playParams =
                new LinearLayout.LayoutParams(dp(72), dp(42));

        card.addView(play, playParams);

        play.setOnClickListener(v -> {

            if (currentIndex == index
                    && mediaPlayer != null
                    && prepared) {

                togglePlayback();

            } else {

                startTrack(index);
            }
        });
    }

    void startTrack(int index) {

        if (index < 0 || index >= tracks.size()) return;

        currentIndex = index;

        Track track = tracks.get(index);

        nowTitle.setText(track.title);
        nowArtist.setText(track.artist);

        playbackStatus.setText("Connecting to music server...");
        playPauseButton.setText("…");

        previousButton.setEnabled(false);
        nextButton.setEnabled(false);
        playPauseButton.setEnabled(false);

        prepared = false;
        isPreparing = true;

        releasePlayer();

        seekBar.setProgress(0);
        currentTime.setText("0:00");
        totalTime.setText("0:00");

        updateTrackButtons();

        new Thread(() -> {

            try {

                JSONObject response = ApiClient.request(
                        this,
                        "music_track.php?id=" + track.id,
                        "GET",
                        null,
                        false
                );

                String url = response.optString("url", "").trim();

                if (url.isEmpty()) {
                    throw new Exception("Track URL missing from API response.");
                }

                if (!url.startsWith("https://")
                        && !url.startsWith("http://")) {
                    throw new Exception("Invalid music URL.");
                }

                runOnUiThread(() -> preparePlayer(url, index));

            } catch (Exception e) {

                runOnUiThread(() -> {

                    if (currentIndex != index) return;

                    isPreparing = false;

                    playPauseButton.setEnabled(true);
                    playPauseButton.setText("▶");

                    previousButton.setEnabled(true);
                    nextButton.setEnabled(true);

                    playbackStatus.setText("Unable to load track");

                    Toast.makeText(
                            this,
                            errorMessage(e),
                            Toast.LENGTH_LONG
                    ).show();

                    updateTrackButtons();
                });
            }

        }).start();
    }

    void preparePlayer(String url, int index) {

        if (isFinishing() || currentIndex != index) return;

        try {

            releasePlayer();

            mediaPlayer = new MediaPlayer();

            mediaPlayer.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
            );

            mediaPlayer.setDataSource(url);

            mediaPlayer.setOnPreparedListener(mp -> {

                if (currentIndex != index) return;

                prepared = true;
                isPreparing = false;

                try {

                    mp.start();

                    playPauseButton.setText("Ⅱ");
                    playPauseButton.setEnabled(true);

                    previousButton.setEnabled(true);
                    nextButton.setEnabled(true);

                    playbackStatus.setText("Now playing");

                    seekBar.setMax(mp.getDuration());
                    totalTime.setText(formatTime(mp.getDuration()));

                    updateTrackButtons();

                } catch (Exception e) {
                    playbackError("Unable to start playback.");
                }
            });

            mediaPlayer.setOnCompletionListener(mp -> {

                if (currentIndex == index) {
                    nextTrack();
                }
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {

                if (currentIndex == index) {
                    playbackError("Unable to play this track. Please try again.");
                }

                return true;
            });

            mediaPlayer.prepareAsync();

        } catch (Exception e) {

            playbackError(errorMessage(e));
        }
    }

    void togglePlayback() {

        if (isPreparing) return;

        if (mediaPlayer == null || !prepared) {

            if (currentIndex >= 0) {
                startTrack(currentIndex);
            } else if (!tracks.isEmpty()) {
                startTrack(0);
            }

            return;
        }

        try {

            if (mediaPlayer.isPlaying()) {

                mediaPlayer.pause();

                playPauseButton.setText("▶");
                playbackStatus.setText("Paused");

            } else {

                mediaPlayer.start();

                playPauseButton.setText("Ⅱ");
                playbackStatus.setText("Now playing");
            }

        } catch (Exception e) {

            playbackError("Playback could not continue.");
        }
    }

    void previousTrack() {

        if (tracks.isEmpty()) return;

        if (currentIndex <= 0) {
            startTrack(tracks.size() - 1);
        } else {
            startTrack(currentIndex - 1);
        }
    }

    void nextTrack() {

        if (tracks.isEmpty()) return;

        int next = currentIndex + 1;

        if (next >= tracks.size()) {
            next = 0;
        }

        startTrack(next);
    }

    void updateTrackButtons() {

        if (currentIndex < 0) return;

        for (int i = 0; i < tracks.size(); i++) {

            View child = list.getChildAt(
                    getTrackCardPosition(i)
            );

            if (!(child instanceof LinearLayout)) continue;

            LinearLayout card = (LinearLayout) child;

            if (card.getChildCount() < 3) continue;

            View buttonView = card.getChildAt(2);

            if (buttonView instanceof Button) {

                Button button = (Button) buttonView;

                button.setText(
                        i == currentIndex
                                && prepared
                                && mediaPlayer != null
                                && mediaPlayer.isPlaying()
                                ? "PAUSE"
                                : "PLAY"
                );
            }
        }
    }

    int getTrackCardPosition(int index) {
        // Header and player content are above the track cards.
        // The track cards are added after the initial header/player views.
        return index + 5;
    }

    void playbackError(String message) {

        releasePlayer();

        prepared = false;
        isPreparing = false;

        playPauseButton.setEnabled(true);
        playPauseButton.setText("▶");

        previousButton.setEnabled(true);
        nextButton.setEnabled(true);

        playbackStatus.setText("Playback error");

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();

        updateTrackButtons();
    }

    void releasePlayer() {

        prepared = false;

        if (mediaPlayer != null) {

            try {
                mediaPlayer.setOnPreparedListener(null);
                mediaPlayer.setOnCompletionListener(null);
                mediaPlayer.setOnErrorListener(null);
                mediaPlayer.reset();
                mediaPlayer.release();
            } catch (Exception ignored) {
            }

            mediaPlayer = null;
        }
    }

    void showEmpty(String message) {

        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(14);
        text.setTextColor(MUTED);
        text.setGravity(Gravity.CENTER);
        text.setPadding(dp(16), dp(20), dp(16), dp(20));
        text.setBackground(round(Color.WHITE, 14));

        list.addView(text);
    }

    void removeErrorMessages() {

        for (int i = list.getChildCount() - 1; i >= 0; i--) {

            View child = list.getChildAt(i);

            if (child instanceof TextView) {

                TextView text = (TextView) child;

                if (text.getText().toString().startsWith("Unable to load music")
                        || text.getText().toString().startsWith("No music tracks")) {

                    list.removeView(child);
                }
            }
        }
    }

    String formatTime(int milliseconds) {

        int seconds = Math.max(0, milliseconds / 1000);

        int minutes = seconds / 60;
        seconds = seconds % 60;

        return String.format(
                java.util.Locale.getDefault(),
                "%d:%02d",
                minutes,
                seconds
        );
    }

    String errorMessage(Exception e) {

        if (e == null || e.getMessage() == null
                || e.getMessage().trim().isEmpty()) {
            return "Please check your internet connection and try again.";
        }

        return e.getMessage();
    }

    GradientDrawable round(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    int dp(float value) {

        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
        );
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacks(progressRunnable);

        releasePlayer();

        super.onDestroy();
    }
}
