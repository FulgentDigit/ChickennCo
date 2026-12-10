package com.fulgentbridge.chickennco;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends Activity {

    private static final int BG = Color.rgb(248, 244, 239);
    private static final int BURGUNDY = Color.rgb(101, 13, 36);
    private static final int GOLD = Color.rgb(222, 174, 91);
    private static final int DARK = Color.rgb(48, 37, 42);
    private static final int MUTED = Color.rgb(128, 116, 122);
    private static final int WHITE = Color.WHITE;

    private EditText identityInput;
    private EditText passwordInput;
    private Button loginButton;
    private TextView passwordToggle;

    private boolean passwordVisible = false;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.setStatusBarColor(BURGUNDY);
        window.setNavigationBarColor(BG);
        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        buildScreen();
    }

    private void buildScreen() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(26), dp(35), dp(26), dp(25));

        scrollView.addView(root);
        setContentView(scrollView);

        TextView logoText = new TextView(this);
        logoText.setText("CHICKEN & CO.");
        logoText.setTextColor(BURGUNDY);
        logoText.setTextSize(25);
        logoText.setTypeface(null, Typeface.BOLD);
        logoText.setGravity(Gravity.CENTER);
        root.addView(logoText);

        TextView welcome = new TextView(this);
        welcome.setText("Welcome Back");
        welcome.setTextColor(DARK);
        welcome.setTextSize(27);
        welcome.setTypeface(null, Typeface.BOLD);
        welcome.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams welcomeParams =
                new LinearLayout.LayoutParams(
                        -1, -2
                );
        welcomeParams.topMargin = dp(35);
        root.addView(welcome, welcomeParams);

        TextView subtitle = new TextView(this);
        subtitle.setText("Sign in to continue enjoying your favourites.");
        subtitle.setTextColor(MUTED);
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subtitleParams =
                new LinearLayout.LayoutParams(-1, -2);
        subtitleParams.topMargin = dp(9);
        root.addView(subtitle, subtitleParams);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(24), dp(20), dp(24));
        card.setBackground(background(WHITE, dp(18), 0xFFE9E0DB));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(-1, -2);
        cardParams.topMargin = dp(30);
        root.addView(card, cardParams);

        addLabel(card, "Email address or phone number");

        identityInput = new EditText(this);
        identityInput.setSingleLine(true);
        identityInput.setTextSize(15);
        identityInput.setTextColor(DARK);
        identityInput.setHintTextColor(MUTED);
        identityInput.setHint("Enter email or phone number");
        identityInput.setPadding(dp(14), 0, dp(14), 0);
        identityInput.setBackground(
                background(BG, dp(10), 0xFFE8DED9)
        );

        LinearLayout.LayoutParams inputParams =
                new LinearLayout.LayoutParams(-1, dp(52));
        inputParams.topMargin = dp(9);
        card.addView(identityInput, inputParams);

        addLabel(card, "Password");

        LinearLayout passwordContainer = new LinearLayout(this);
        passwordContainer.setOrientation(LinearLayout.HORIZONTAL);
        passwordContainer.setGravity(Gravity.CENTER_VERTICAL);
        passwordContainer.setPadding(dp(12), 0, dp(12), 0);
        passwordContainer.setBackground(
                background(BG, dp(10), 0xFFE8DED9)
        );

        LinearLayout.LayoutParams passwordContainerParams =
                new LinearLayout.LayoutParams(-1, dp(52));
        passwordContainerParams.topMargin = dp(9);
        card.addView(passwordContainer, passwordContainerParams);

        passwordInput = new EditText(this);
        passwordInput.setSingleLine(true);
        passwordInput.setTextSize(15);
        passwordInput.setTextColor(DARK);
        passwordInput.setHintTextColor(MUTED);
        passwordInput.setHint("Enter your password");
        passwordInput.setBackgroundColor(Color.TRANSPARENT);
        passwordInput.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        passwordContainer.addView(
                passwordInput,
                new LinearLayout.LayoutParams(0, -1, 1)
        );

        passwordToggle = new TextView(this);
        passwordToggle.setText("SHOW");
        passwordToggle.setTextColor(BURGUNDY);
        passwordToggle.setTextSize(12);
        passwordToggle.setTypeface(null, Typeface.BOLD);
        passwordToggle.setGravity(Gravity.CENTER);
        passwordToggle.setPadding(dp(8), 0, dp(4), 0);
        passwordToggle.setOnClickListener(v -> togglePassword());

        passwordContainer.addView(
                passwordToggle,
                new LinearLayout.LayoutParams(-2, -1)
        );

        loginButton = new Button(this);
        loginButton.setText("SIGN IN");
        loginButton.setTextColor(WHITE);
        loginButton.setTextSize(15);
        loginButton.setTypeface(null, Typeface.BOLD);
        loginButton.setAllCaps(false);
        loginButton.setBackground(
                background(BURGUNDY, dp(12), BURGUNDY)
        );

        LinearLayout.LayoutParams loginParams =
                new LinearLayout.LayoutParams(-1, dp(54));
        loginParams.topMargin = dp(25);
        card.addView(loginButton, loginParams);

        loginButton.setOnClickListener(v -> login());

        TextView dividerText = new TextView(this);
        dividerText.setText("OR");
        dividerText.setTextColor(MUTED);
        dividerText.setTextSize(12);
        dividerText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dividerTextParams =
                new LinearLayout.LayoutParams(-1, -2);
        dividerTextParams.topMargin = dp(20);
        card.addView(dividerText, dividerTextParams);

        LinearLayout dividerLayout = new LinearLayout(this);
        dividerLayout.setOrientation(LinearLayout.HORIZONTAL);
        dividerLayout.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(-1, dp(1));
        dividerParams.topMargin = dp(12);
        dividerParams.bottomMargin = dp(12);
        card.addView(dividerLayout, dividerParams);

        View dividerLine = new View(this);
        dividerLine.setBackgroundColor(0xFFE8DED9);
        dividerLayout.addView(
                dividerLine,
                new LinearLayout.LayoutParams(-1, dp(1))
        );

        TextView registerText = new TextView(this);
        registerText.setText("Don't have an account?  Create Account");
        registerText.setTextColor(BURGUNDY);
        registerText.setTextSize(14);
        registerText.setTypeface(null, Typeface.BOLD);
        registerText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams registerParams =
                new LinearLayout.LayoutParams(-1, -2);
        registerParams.topMargin = dp(22);
        card.addView(registerText, registerParams);

        registerText.setOnClickListener(v ->
                startActivity(new Intent(
                        LoginActivity.this,
                        RegisterActivity.class
                ))
        );

        TextView guestText = new TextView(this);
        guestText.setText("Continue as Guest");
        guestText.setTextColor(MUTED);
        guestText.setTextSize(14);
        guestText.setGravity(Gravity.CENTER);
        guestText.setPadding(0, dp(22), 0, dp(10));
        root.addView(guestText);

        guestText.setOnClickListener(v -> finish());

        TextView footer = new TextView(this);
        footer.setText("Good food. Great moments. Chicken & Co.");
        footer.setTextColor(MUTED);
        footer.setTextSize(11);
        footer.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams footerParams =
                new LinearLayout.LayoutParams(-1, -2);
        footerParams.topMargin = dp(15);
        root.addView(footer, footerParams);
    }

    private void addLabel(LinearLayout parent, String value) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextColor(DARK);
        label.setTextSize(14);
        label.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(18);
        parent.addView(label, params);
    }

    private void togglePassword() {
        if (passwordVisible) {
            passwordInput.setInputType(
                    android.text.InputType.TYPE_CLASS_TEXT |
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            );
            passwordToggle.setText("SHOW");
            passwordVisible = false;
        } else {
            passwordInput.setInputType(
                    android.text.InputType.TYPE_CLASS_TEXT |
                    android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            );
            passwordToggle.setText("HIDE");
            passwordVisible = true;
        }

        passwordInput.setSelection(
                passwordInput.getText().length()
        );
    }

    private void login() {

        String identity =
                identityInput.getText().toString().trim();

        String password =
                passwordInput.getText().toString().trim();

        if (identity.isEmpty()) {
            identityInput.setError("Enter your email or phone number");
            identityInput.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            passwordInput.setError("Enter your password");
            passwordInput.requestFocus();
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("PLEASE WAIT...");

        executor.execute(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("email", identity);
                body.put("phone", identity);
                body.put("password", password);

                JSONObject response = ApiClient.request(
                        LoginActivity.this,
                        "login.php",
                        "POST",
                        body,
                        false
                );

                String token = response.optString("token", "");

                runOnUiThread(() -> {

                    loginButton.setEnabled(true);
                    loginButton.setText("SIGN IN");

                    if (token != null && !token.trim().isEmpty()) {

                        ApiClient.saveAuth(
                                LoginActivity.this,
                                token,
                                response.optJSONObject("customer")
                        );

                        Toast.makeText(
                                LoginActivity.this,
                                "Welcome back!",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();

                    } else {
                        String message = response.optString(
                                "message",
                                "Unable to sign in. Please check your details."
                        );

                        new AlertDialog.Builder(LoginActivity.this)
                                .setTitle("Sign In Failed")
                                .setMessage(message)
                                .setPositiveButton("OK", null)
                                .show();
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() -> {
                    loginButton.setEnabled(true);
                    loginButton.setText("SIGN IN");

                    Toast.makeText(
                            LoginActivity.this,
                            "Connection error: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private GradientDrawable background(
            int color,
            int radius,
            int strokeColor
    ) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
