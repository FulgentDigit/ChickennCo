package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import org.json.JSONObject;

import java.util.Locale;

public class CustomOrderActivity extends Activity {

    private static final int BG = 0xfff8f4ef;
    private static final int BURGUNDY = 0xff650d24;
    private static final int GOLD = 0xffdeae5b;
    private static final int TEXT = 0xff30252a;
    private static final int MUTED = 0xff80747a;
    private static final int WHITE = Color.WHITE;

    private EditText title;
    private EditText description;
    private EditText qty;
    private EditText date;
    private EditText budget;
    private EditText phone;

    private Button submitButton;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        buildScreen();
    }

    private void buildScreen() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(18), dp(20), dp(26));

        scroll.addView(root);
        setContentView(scroll);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = new TextView(this);
        back.setText("‹");
        back.setTextSize(38);
        back.setTextColor(BURGUNDY);
        back.setGravity(Gravity.CENTER);
        back.setPadding(dp(8), 0, dp(12), 0);

        back.setOnClickListener(v -> finish());

        header.addView(back);

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.VERTICAL);

        TextView headingTitle = text(
                "Custom Order",
                26,
                BURGUNDY
        );
        headingTitle.setTypeface(null, Typeface.BOLD);

        TextView headingSubtitle = text(
                "Make your special food request",
                13,
                MUTED
        );

        heading.addView(headingTitle);
        heading.addView(headingSubtitle);

        header.addView(heading);
        root.addView(header);

        addSpace(root, 20);

        // Intro card
        LinearLayout intro = card(root);

        TextView introIcon = text("✦", 30, GOLD);
        introIcon.setTypeface(null, Typeface.BOLD);
        intro.addView(introIcon);

        TextView introTitle = text(
                "Something special?",
                19,
                BURGUNDY
        );
        introTitle.setTypeface(null, Typeface.BOLD);

        intro.addView(introTitle);

        TextView introMessage = text(
                "Tell us what you need for your event, celebration, "
                        + "or special occasion. Our team will review your "
                        + "request and get back to you.",
                14,
                MUTED
        );

        introMessage.setLineSpacing(dp(3), 1f);
        intro.addView(introMessage);

        addSpace(root, 20);

        // Request details
        LinearLayout detailsCard = card(root);

        detailsCard.addView(sectionTitle("ORDER DETAILS"));

        addSpace(detailsCard, 10);

        title = field(
                detailsCard,
                "Order title",
                "e.g. Birthday party food"
        );

        description = field(
                detailsCard,
                "Description / requirements",
                "Describe the food, ingredients, "
                        + "preparation or special requirements"
        );

        description.setMinLines(4);
        description.setMaxLines(7);
        description.setGravity(Gravity.TOP | Gravity.START);

        qty = field(
                detailsCard,
                "Quantity",
                "Number of servings / packs"
        );
        qty.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        date = field(
                detailsCard,
                "Event date (YYYY-MM-DD)",
                "e.g. 2026-12-25"
        );
        date.setInputType(
                android.text.InputType.TYPE_CLASS_DATETIME
        );

        addSpace(root, 18);

        // Budget card
        LinearLayout budgetCard = card(root);

        budgetCard.addView(sectionTitle("BUDGET"));

        addSpace(budgetCard, 10);

        budget = field(
                budgetCard,
                "Estimated budget (₦)",
                "Your preferred budget (optional)"
        );

        budget.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        TextView budgetInfo = text(
                "Leave blank if you would like us to suggest a price.",
                12,
                MUTED
        );

        LinearLayout.LayoutParams budgetInfoParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        budgetInfoParams.topMargin = dp(6);

        budgetCard.addView(budgetInfo, budgetInfoParams);

        addSpace(root, 18);

        // Contact card
        LinearLayout contactCard = card(root);

        contactCard.addView(sectionTitle("CONTACT INFORMATION"));

        addSpace(contactCard, 10);

        phone = field(
                contactCard,
                "Contact phone",
                "Phone number we can reach you on"
        );

        phone.setInputType(
                android.text.InputType.TYPE_CLASS_PHONE
        );

        addSpace(root, 24);

        // Submit button
        submitButton = new Button(this);
        submitButton.setText("SUBMIT CUSTOM ORDER");
        submitButton.setTextColor(WHITE);
        submitButton.setTextSize(15);
        submitButton.setTypeface(null, Typeface.BOLD);
        submitButton.setAllCaps(false);
        submitButton.setBackground(
                rounded(BURGUNDY, 14, BURGUNDY)
        );

        submitButton.setPadding(
                dp(14), dp(15), dp(14), dp(15)
        );

        root.addView(submitButton,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(58)
                ));

        submitButton.setOnClickListener(v -> submit());

        addSpace(root, 12);

        TextView footer = text(
                "Chicken & Co. — Made with care",
                12,
                MUTED
        );

        footer.setGravity(Gravity.CENTER);
        root.addView(footer);
    }

    private void submit() {

        if (ApiClient.token(this).isEmpty()) {

            Toast.makeText(
                    this,
                    "Please sign in first",
                    Toast.LENGTH_LONG
            ).show();

            startActivity(
                    new Intent(this, LoginActivity.class)
            );

            return;
        }

        String orderTitle =
                title.getText().toString().trim();

        String orderDescription =
                description.getText().toString().trim();

        String quantityText =
                qty.getText().toString().trim();

        String eventDate =
                date.getText().toString().trim();

        String budgetText =
                budget.getText().toString().trim();

        String contactPhone =
                phone.getText().toString().trim();

        if (orderTitle.isEmpty()) {
            title.setError("Order title is required");
            title.requestFocus();
            return;
        }

        if (orderDescription.isEmpty()) {
            description.setError(
                    "Please describe your custom order"
            );
            description.requestFocus();
            return;
        }

        int quantity = 1;

        try {
            if (!quantityText.isEmpty()) {
                quantity = Integer.parseInt(quantityText);
            }
        } catch (Exception e) {
            qty.setError("Enter a valid quantity");
            qty.requestFocus();
            return;
        }

        if (quantity <= 0) {
            qty.setError("Quantity must be at least 1");
            qty.requestFocus();
            return;
        }

        if (!eventDate.isEmpty()
                && !eventDate.matches("\\d{4}-\\d{2}-\\d{2}")) {

            date.setError("Use YYYY-MM-DD format");
            date.requestFocus();
            return;
        }

        double budgetAmount = 0;

        try {
            if (!budgetText.isEmpty()) {
                budgetAmount = Double.parseDouble(budgetText);
            }
        } catch (Exception e) {
            budget.setError("Enter a valid budget");
            budget.requestFocus();
            return;
        }

        if (budgetAmount < 0) {
            budget.setError("Budget cannot be negative");
            budget.requestFocus();
            return;
        }

        if (contactPhone.isEmpty()) {
            phone.setError("Contact phone is required");
            phone.requestFocus();
            return;
        }

        try {

            JSONObject request = new JSONObject();

            request.put("title", orderTitle);
            request.put("description", orderDescription);
            request.put("quantity", quantity);
            request.put("event_date", eventDate);
            request.put("budget", budgetAmount);
            request.put("contact_phone", contactPhone);

            setLoading(true);

            new Thread(() -> {

                try {

                    JSONObject response = ApiClient.request(
                            this,
                            "custom_order.php",
                            "POST",
                            request,
                            true
                    );

                    runOnUiThread(() -> {

                        setLoading(false);

                        new AlertDialog.Builder(this)
                                .setTitle("Request Submitted!")
                                .setMessage(
                                        "Your custom order request "
                                                + "has been submitted successfully.\n\n"
                                                + "Our team will review your "
                                                + "request and contact you."
                                )
                                .setCancelable(false)
                                .setPositiveButton(
                                        "DONE",
                                        (dialog, which) -> finish()
                                )
                                .show();
                    });

                } catch (Exception e) {

                    runOnUiThread(() -> {

                        setLoading(false);

                        Toast.makeText(
                                this,
                                e.getMessage() == null
                                        ? "Unable to submit request"
                                        : e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    });
                }

            }).start();

        } catch (Exception e) {

            setLoading(false);

            Toast.makeText(
                    this,
                    e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void setLoading(boolean loading) {

        submitButton.setEnabled(!loading);

        submitButton.setText(
                loading
                        ? "SUBMITTING REQUEST..."
                        : "SUBMIT CUSTOM ORDER"
        );

        submitButton.setAlpha(
                loading ? 0.65f : 1f
        );
    }

    private EditText field(
            LinearLayout parent,
            String label,
            String hint
    ) {

        TextView labelView = text(
                label,
                14,
                TEXT
        );

        labelView.setTypeface(null, Typeface.BOLD);

        parent.addView(labelView);

        EditText editText = new EditText(this);

        editText.setHint(hint);
        editText.setTextSize(15);
        editText.setTextColor(TEXT);
        editText.setHintTextColor(MUTED);
        editText.setPadding(
                dp(14), dp(12), dp(14), dp(12)
        );

        editText.setBackground(
                rounded(WHITE, 12, 0xffe5d9d3)
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.topMargin = dp(8);
        params.bottomMargin = dp(16);

        parent.addView(editText, params);

        return editText;
    }

    private LinearLayout card(LinearLayout parent) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(16), dp(18), dp(16), dp(18)
        );

        card.setBackground(
                rounded(WHITE, 16, 0xffeee4de)
        );

        parent.addView(card,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                ));

        return card;
    }

    private TextView sectionTitle(String value) {

        TextView title = text(
                value,
                13,
                BURGUNDY
        );

        title.setTypeface(null, Typeface.BOLD);

        return title;
    }

    private TextView text(
            String value,
            int size,
            int color
    ) {

        TextView view = new TextView(this);

        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        return view;
    }

    private void addSpace(
            LinearLayout parent,
            int height
    ) {

        View space = new View(this);

        parent.addView(space,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(height)
                ));
    }

    private GradientDrawable rounded(
            int color,
            int radius,
            int strokeColor
    ) {

        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        if (strokeColor != color) {
            drawable.setStroke(dp(1), strokeColor);
        }

        return drawable;
    }

    private int dp(float value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density + 0.5f
        );
    }
}
