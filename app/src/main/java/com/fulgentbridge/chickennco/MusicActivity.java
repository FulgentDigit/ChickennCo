package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

public class MusicActivity extends Activity {

    LinearLayout list;
    ProgressBar progress;

    final int BURGUNDY = 0xff650d24;
    final int GOLD = 0xffdeae5b;
    final int BG = 0xfff8f4ef;
    final int DARK = 0xff30252a;
    final int MUTED = 0xff80747a;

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
        load();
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

        progress = new ProgressBar(this);
        progress.setIndeterminate(true);
        progress.setIndeterminateTintList(
                android.content.res.ColorStateList.valueOf(BURGUNDY)
        );

        LinearLayout.LayoutParams progressParams =
                new LinearLayout.LayoutParams(dp(40), dp(40));

        progressParams.gravity = Gravity.CENTER;
        list.addView(progress, progressParams);
    }

    void load() {
        new Thread(() -> {
            try {
                JSONObject response = ApiClient.request(
                        this,
                        "music.php",
                        "GET",
                        null,
                        false
                );

                JSONArray tracks = response.optJSONArray("data");

                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);

                    if (tracks == null || tracks.length() == 0) {
                        showEmpty("No music tracks available yet.");
                        return;
                    }

                    for (int i = 0; i < tracks.length(); i++) {
                        JSONObject track = tracks.optJSONObject(i);

                        if (track == null) continue;

                        String name = track.optString("title", "Track");
                        int id = track.optInt("id");

                        addTrack(id, name);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);
                    showEmpty("Unable to load music.\n" +
                            (e.getMessage() == null
                                    ? "Please try again."
                                    : e.getMessage()));

                    Button retry = new Button(this);
                    retry.setText("RETRY");
                    retry.setTextColor(Color.WHITE);
                    retry.setBackground(round(BURGUNDY, 12));

                    list.addView(retry);
                    retry.setOnClickListener(v -> {
                        list.removeView(retry);
                        load();
                    });
                });
            }
        }).start();
    }

    void addTrack(int id, String name) {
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
        title.setText(name);
        title.setTextSize(15);
        title.setTextColor(DARK);
        title.setTypeface(null, Typeface.BOLD);
        info.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Restaurant playlist");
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

        play.setOnClickListener(v -> play(id, name, play));
    }

    void play(int id, String name, Button button) {
        button.setEnabled(false);
        button.setText("...");

        new Thread(() -> {
            try {
                JSONObject response = ApiClient.request(
                        this,
                        "music_track.php?id=" + id,
                        "GET",
                        null,
                        false
                );

                String url = response.optString("url");

                runOnUiThread(() -> {
                    button.setEnabled(true);
                    button.setText("PLAY");

                    if (url.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Track URL missing from API response",
                                Toast.LENGTH_LONG
                        ).show();
                    } else {
                        showTrackDialog(name, url);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    button.setEnabled(true);
                    button.setText("PLAY");

                    Toast.makeText(
                            this,
                            e.getMessage() == null
                                    ? "Unable to load track."
                                    : e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        }).start();
    }

    void showTrackDialog(String name, String url) {
        new AlertDialog.Builder(this)
                .setTitle(name)
                .setMessage(
                        "Track URL:\n\n" + url +
                                "\n\nThe track URL has been retrieved successfully."
                )
                .setPositiveButton("OK", null)
                .show();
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
}
