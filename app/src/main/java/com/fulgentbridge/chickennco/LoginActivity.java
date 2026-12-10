package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import org.json.JSONObject;

public class LoginActivity extends Activity {

    EditText identity, password;
    Button signInButton;
    LinearLayout root;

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

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(24));
        root.setBackgroundColor(BG);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);

        setContentView(scroll);

        buildUI();
    }

    void buildUI() {

        TextView logo = new TextView(this);
        logo.setText("CHICKEN & CO.");
        logo.setTextSize(15);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setTextColor(GOLD);
        logo.setLetterSpacing(0.15f);
        logo.setGravity(Gravity.CENTER);
        addView(logo, 0, 0, 0, 0);

        TextView heading = new TextView(this);
        heading.setText("Welcome Back");
        heading.setTextSize(30);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setTextColor(BURGUNDY);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0, dp(24), 0, dp(8));
        root.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Sign in to your account and enjoy your favourites.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(MUTED);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, dp(28));
        root.addView(subtitle);

        TextView identityLabel = label("Email address or phone number");
        root.addView(identityLabel);

        identity = field("Enter email or phone");
        identity.setInputType( android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        root.addView(identity);

        TextView passwordLabel = label("Password");
        passwordLabel.setPadding(0, dp(18), 0, dp(8));
        root.addView(passwordLabel);

        LinearLayout passwordLayout = new LinearLayout(this);
        passwordLayout.setOrientation(LinearLayout.HORIZONTAL);
        passwordLayout.setGravity(Gravity.CENTER_VERTICAL);
        passwordLayout.setBackground(round(BG, 12, 0xffe6ddd7, 1));
        passwordLayout.setPadding(dp(12), 0, dp(8), 0);

        password = new EditText(this);
        password.setHint("Enter password");
        password.setSingleLine(true);
        password.setTextSize(15);
        password.setTextColor(DARK);
        password.setHintTextColor(MUTED);
        password.setBackgroundColor(Color.TRANSPARENT);
        password.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        LinearLayout.LayoutParams passwordParams =
                new LinearLayout.LayoutParams(0, dp(52), 1);

        passwordLayout.addView(password, passwordParams);

        TextView showPassword = new TextView(this);
        showPassword.setText("SHOW");
        showPassword.setTextColor(BURGUNDY);
        showPassword.setTypeface(null, Typeface.BOLD);
        showPassword.setTextSize(12);
        showPassword.setPadding(dp(8), dp(12), dp(8), dp(12));

        passwordLayout.addView(showPassword);

        showPassword.setOnClickListener(v -> {
            if (password.getInputType()
                    == (android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD)) {

                password.setInputType(
                        android.text.InputType.TYPE_CLASS_TEXT
                                | android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                );
                showPassword.setText("HIDE");

            } else {

                password.setInputType(
                        android.text.InputType.TYPE_CLASS_TEXT
                                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
                );
                showPassword.setText("SHOW");
            }

            password.setSelection(password.getText().length());
        });

        LinearLayout.LayoutParams passwordBoxParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(52)
                );

        root.addView(passwordLayout, passwordBoxParams);

        signInButton = new Button(this);
        signInButton.setText("SIGN IN");
        signInButton.setTextColor(Color.WHITE);
        signInButton.setTextSize(15);
        signInButton.setTypeface(null, Typeface.BOLD);
        signInButton.setAllCaps(false);
        signInButton.setBackground(round(BURGUNDY, 14, BURGUNDY, 0));

        LinearLayout.LayoutParams signInParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(54)
                );

        signInParams.setMargins(0, dp(28), 0, dp(12));
        root.addView(signInButton, signInParams);

        signInButton.setOnClickListener(v -> login());

        TextView createAccount = new TextView(this);
        createAccount.setText("Don't have an account?  Create account");
        createAccount.setTextColor(BURGUNDY);
        createAccount.setTextSize(14);
        createAccount.setTypeface(null, Typeface.BOLD);
        createAccount.setGravity(Gravity.CENTER);
        createAccount.setPadding(0, dp(16), 0, dp(16));
        root.addView(createAccount);

        createAccount.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );

        LinearLayout dividerLayout = new LinearLayout(this);
        dividerLayout.setOrientation(LinearLayout.HORIZONTAL;
        dividerLayout.setGravity(Gravity.CENTER_VERTICAL);

        View line1 = new View(this);
        line1.setBackgroundColor(0xffe6ddd7);

        TextView orText = new TextView(this);
        orText.setText("  OR  ");
        orText.setTextColor(MUTED);
        orText.setTextSize(12);

        View line2 = new View(this);
        line2.setBackgroundColor(0xffe6ddd7);

        dividerLayout.addView(line1,
                new LinearLayout.LayoutParams(0, dp(1), 1));
        dividerLayout.addView(orText);
        dividerLayout.addView(line2,
                new LinearLayout.LayoutParams(0, dp(1), 1));

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(30)
                );

        dividerParams.setMargins(0, dp(8), 0, dp(8));
        root.addView(dividerLayout, dividerParams);

        Button guestButton = new Button(this);
        guestButton.setText("CONTINUE AS GUEST");
        guestButton.setTextColor(BURGUNDY);
        guestButton.setTextSize(14);
        guestButton.setTypeface(null, Typeface.BOLD);
        guestButton.setAllCaps(false);
        guestButton.setBackground(round(BG, 14, GOLD, dp(2)));

        LinearLayout.LayoutParams guestParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(54)
                );

        root.addView(guestButton, guestParams);

        guestButton.setOnClickListener(v -> finish());

        TextView guestNote = new TextView(this);
        guestNote.setText(
                "You can browse the menu, add items to your basket, " +
                        "and place orders without creating an account."
        );
        guestNote.setTextSize(12);
        guestNote.setTextColor(MUTED);
        guestNote.setGravity(Gravity.CENTER);
        guestNote.setPadding(0, dp(14), 0, dp(10));
        root.addView(guestNote);
    }

    TextView label(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(13);
        t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(DARK);
        t.setPadding(0, 0, 0, dp(8));
        return t;
    }

    EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextSize(15);
        e.setTextColor(DARK);
        e.setHintTextColor(MUTED);
        e.setPadding(dp(14), 0, dp(14), 0);
        e.setBackground(round(BG, 12, 0xffe6ddd7, 1));
        e.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
        ));
        return e;
    }

    GradientDrawable round(int color, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (strokeWidth > 0) {
            d.setStroke(dp(strokeWidth), strokeColor);
        }
        return d;
    }

    void addView(View view, int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        p.setMargins(left, top, right, bottom);
        root.addView(view, p);
    }

    int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    void login() {

        String id = identity.getText().toString().trim();
        String pw = password.getText().toString();

        if (id.isEmpty() || pw.isEmpty()) {
            toast("Enter your email/phone and password");
            return;
        }

        signInButton.setEnabled(false);
        signInButton.setText("SIGNING IN...");

        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("email", id);
                body.put("phone", id);
                body.put("password", pw);

                JSONObject res = ApiClient.request(
                        this,
                        "login.php",
                        "POST",
                        body,
                        false
                );

                String token = res.optString("token");

                if (token.isEmpty()) {
                    throw new Exception("Login response did not include token");
                }

                ApiClient.saveAuth(
                        this,
                        token,
                        res.optJSONObject("customer")
                );

                runOnUiThread(() -> {
                    toast("Signed in successfully");
                    finish();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    signInButton.setEnabled(true);
                    signInButton.setText("SIGN IN");
                    toast(e.getMessage() == null
                            ? "Login failed. Please try again."
                            : e.getMessage());
                });
            }
        }).start();
    }

    void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}
