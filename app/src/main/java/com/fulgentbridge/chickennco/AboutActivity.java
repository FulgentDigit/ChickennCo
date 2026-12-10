package com.fulgentbridge.chickennco;

import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AboutActivity extends AppCompatActivity {

    private final int NAVY = Color.rgb(16, 27, 50);
    private final int ORANGE = Color.rgb(241, 90, 36);
    private final int YELLOW = Color.rgb(255, 201, 40);
    private final int CREAM = Color.rgb(255, 248, 239);
    private final int TEXT = Color.rgb(45, 48, 58);

    private final String IMAGE_BASE =
            "https://uhd.com.ng/chickennco/upload/about/";

    private ExecutorService imageExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(NAVY);

        imageExecutor = Executors.newFixedThreadPool(3);

        buildScreen();
    }

    private void buildScreen() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(CREAM);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(25));

        // HEADER
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(15), dp(15), dp(15), dp(15));
        header.setBackground(background(NAVY, 18));

        ImageView logo = new ImageView(this);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setBackground(background(Color.WHITE, 12));
        logo.setPadding(dp(4), dp(4), dp(4), dp(4));

        header.addView(logo, new LinearLayout.LayoutParams(
                dp(55), dp(55)
        ));

        loadLogo(logo);

        LinearLayout brandBox = new LinearLayout(this);
        brandBox.setOrientation(LinearLayout.VERTICAL);
        brandBox.setPadding(dp(12), 0, 0, 0);

        TextView brand = text(
                "CHICKEN & CO",
                22, YELLOW, true
        );
        brandBox.addView(brand);

        TextView location = text(
                "IJEBU ODE",
                12, Color.WHITE, true
        );
        location.setPadding(0, dp(5), 0, 0);
        brandBox.addView(location);

        header.addView(brandBox);
        root.addView(header);

        // HERO
        ImageView heroImage = new ImageView(this);
        heroImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        heroImage.setBackground(background(ORANGE, 20));
        heroImage.setClipToOutline(true);

        LinearLayout.LayoutParams heroParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(230)
                );

        heroParams.setMargins(0, dp(18), 0, dp(15));
        root.addView(heroImage, heroParams);

        loadImage("4631-albums-1.jpg", heroImage);

        TextView heroTitle = text(
                "GOOD FOOD.\nGREAT MOMENTS.",
                29, NAVY, true
        );
        root.addView(heroTitle);

        TextView heroDescription = text(
                "Welcome to Chicken & Co, where great taste "
                        + "meets unforgettable moments.",
                15, TEXT, false
        );

        heroDescription.setPadding(0, dp(10), 0, dp(20));
        root.addView(heroDescription);

        // OUR STORY
        addSectionTitle(root, "OUR STORY");

        addParagraph(root,
                "Chicken & Co is built around a love for delicious "
                        + "food, quality ingredients and memorable "
                        + "dining experiences. We bring together "
                        + "bold flavours, satisfying meals and "
                        + "warm hospitality.");

        // RESTAURANT LOGO REPLACES OLD STORY PICTURE
        LinearLayout logoCard = new LinearLayout(this);
        logoCard.setOrientation(LinearLayout.VERTICAL);
        logoCard.setGravity(Gravity.CENTER);
        logoCard.setPadding(dp(20), dp(24), dp(20), dp(24));
        logoCard.setBackground(background(Color.WHITE, 18));

        ImageView storyLogo = new ImageView(this);
        storyLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        storyLogo.setAdjustViewBounds(true);

        logoCard.addView(storyLogo,
                new LinearLayout.LayoutParams(
                        dp(190),
                        dp(190)
                ));

        TextView logoCaption = text(
                "CHICKEN & CO",
                17, NAVY, true
        );

        logoCaption.setGravity(Gravity.CENTER);
        logoCaption.setPadding(0, dp(12), 0, 0);
        logoCard.addView(logoCaption);

        LinearLayout.LayoutParams logoCardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        logoCardParams.setMargins(0, dp(8), 0, dp(15));
        root.addView(logoCard, logoCardParams);

        loadLogo(storyLogo);

        addParagraph(root,
                "From crispy chicken to tasty burgers, wings "
                        + "and irresistible sides, we are here "
                        + "to make every craving worth it.");

        // OUR VALUES
        addSectionTitle(root, "WHAT WE STAND FOR");

        addValueCard(root,
                "01  QUALITY",
                "We are committed to serving delicious meals "
                        + "prepared with care.");

        addValueCard(root,
                "02  GREAT TASTE",
                "Every bite should be full of flavour "
                        + "and satisfaction.");

        addValueCard(root,
                "03  HOSPITALITY",
                "Every customer deserves a welcoming "
                        + "and enjoyable experience.");

        addValueCard(root,
                "04  CUSTOMER SATISFACTION",
                "Your happiness is at the heart "
                        + "of what we do.");

        // MISSION
        addSectionTitle(root, "OUR MISSION");

        addParagraph(root,
                "To serve delicious, satisfying food while "
                        + "creating memorable experiences "
                        + "for our customers.");

        ImageView missionImage = new ImageView(this);
        missionImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        missionImage.setBackground(background(ORANGE, 16));
        missionImage.setClipToOutline(true);

        addImageView(root, missionImage, 190);
        loadImage("4631-albums-6.jpg", missionImage);

        // VISION
        addSectionTitle(root, "OUR VISION");

        addParagraph(root,
                "To become a trusted and loved food destination, "
                        + "known for excellent taste, quality "
                        + "and outstanding service.");

        // GALLERY
        addSectionTitle(root, "A TASTE OF CHICKEN & CO");

        ImageView galleryOne = new ImageView(this);
        galleryOne.setScaleType(ImageView.ScaleType.CENTER_CROP);
        galleryOne.setBackground(background(ORANGE, 16));
        galleryOne.setClipToOutline(true);

        addImageView(root, galleryOne, 190);
        loadImage("4631-albums-7.jpg", galleryOne);

        ImageView galleryTwo = new ImageView(this);
        galleryTwo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        galleryTwo.setBackground(background(ORANGE, 16));
        galleryTwo.setClipToOutline(true);

        addImageView(root, galleryTwo, 190);
        loadImage("4631-albums-1.jpg", galleryTwo);

        // VISIT US
        LinearLayout visit = new LinearLayout(this);
        visit.setOrientation(LinearLayout.VERTICAL);
        visit.setPadding(dp(20), dp(20), dp(20), dp(20));
        visit.setBackground(background(NAVY, 20));

        TextView visitTitle = text(
                "COME VISIT US",
                22, YELLOW, true
        );
        visit.addView(visitTitle);

        TextView visitDescription = text(
                "Chicken & Co\n"
                        + "Ijebu Ode, Ogun State, Nigeria\n\n"
                        + "Good food is waiting for you.",
                15, Color.WHITE, false
        );

        visitDescription.setPadding(0, dp(12), 0, 0);
        visit.addView(visitDescription);

        LinearLayout.LayoutParams visitParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        visitParams.setMargins(0, dp(20), 0, dp(20));
        root.addView(visit, visitParams);

        // FOOTER
        TextView footer = text(
                "CHICKEN & CO\n"
                        + "GOOD FOOD. GREAT MOMENTS.\n\n"
                        + "© Chicken & Co",
                13, NAVY, true
        );

        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(15), 0, dp(10));

        root.addView(footer);

        scroll.addView(root);
        setContentView(scroll);
    }

    // LOAD RESTAURANT LOGO
    private void loadLogo(ImageView imageView) {

        imageExecutor.execute(() -> {

            Bitmap bitmap = null;

            try {
                URL url = new URL(
                        "https://uhd.com.ng/chickennco/upload/about/ic_logo.jpg"
                );

                HttpURLConnection connection =
                        (HttpURLConnection) url.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setInstanceFollowRedirects(true);
                connection.connect();

                try (InputStream input =
                             connection.getInputStream()) {

                    bitmap = BitmapFactory.decodeStream(input);
                }

                connection.disconnect();

            } catch (Exception e) {
                e.printStackTrace();
            }

            Bitmap finalBitmap = bitmap;

            runOnUiThread(() -> {
                if (finalBitmap != null && !isFinishing()) {
                    imageView.setImageBitmap(finalBitmap);
                }
            });
        });
    }

    private void addSectionTitle(
            LinearLayout root, String title) {

        TextView heading = text(
                title, 21, NAVY, true
        );

        heading.setPadding(0, dp(22), 0, dp(10));
        root.addView(heading);
    }

    private void addParagraph(
            LinearLayout root, String content) {

        TextView paragraph = text(
                content, 15, TEXT, false
        );

        paragraph.setPadding(0, dp(5), 0, dp(12));
        root.addView(paragraph);
    }

    private void addValueCard(
            LinearLayout root,
            String title,
            String description) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(background(Color.WHITE, 16));

        TextView heading = text(
                title, 17, ORANGE, true
        );

        card.addView(heading);

        TextView body = text(
                description, 14, TEXT, false
        );

        body.setPadding(0, dp(8), 0, 0);
        card.addView(body);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, dp(5), 0, dp(8));
        root.addView(card, params);
    }

    private void addImageView(
            LinearLayout root,
            ImageView image,
            int height) {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(height)
                );

        params.setMargins(0, dp(8), 0, dp(12));
        root.addView(image, params);
    }

    private void loadImage(
            String filename,
            ImageView imageView) {

        imageExecutor.execute(() -> {

            Bitmap bitmap = null;

            try {
                URL url = new URL(IMAGE_BASE + filename);

                HttpURLConnection connection =
                        (HttpURLConnection) url.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setInstanceFollowRedirects(true);
                connection.setRequestMethod("GET");
                connection.connect();

                try (InputStream input =
                             connection.getInputStream()) {

                    bitmap = BitmapFactory.decodeStream(input);
                }

                connection.disconnect();

            } catch (Exception e) {
                e.printStackTrace();
            }

            Bitmap finalBitmap = bitmap;

            runOnUiThread(() -> {
                if (finalBitmap != null && !isFinishing()) {
                    imageView.setImageBitmap(finalBitmap);
                }
            });
        });
    }

    private TextView text(
            String value,
            float size,
            int color,
            boolean bold) {

        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(null, Typeface.BOLD);
        }

        return view;
    }

    private GradientDrawable background(
            int color,
            int radius) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (imageExecutor != null) {
            imageExecutor.shutdownNow();
        }
    }
}
