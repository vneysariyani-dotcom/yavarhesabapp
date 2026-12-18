package com.yavarhesab.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;
import org.json.JSONArray;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.*;

public class MainActivity extends Activity {

    private static final String API_URL =
    "https://script.google.com/macros/s/AKfycbxBD0-Ydb0D7qGIshgVYsyJly3PqJCCzhuUV0PN13adExsF3S_yz4yMJKfePz-v7m4a/exec";

    LinearLayout root;
    EditText username, password;
    TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        android.os.StrictMode.setThreadPolicy(
            new android.os.StrictMode.ThreadPolicy.Builder()
            .permitAll().build()
        );

        showLogin();
        testConnection();
    }

    private void showLogin() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(35,35,35,35);
        root.setBackgroundColor(Color.rgb(245,247,250));

        TextView title = new TextView(this);
        title.setText("یاور حساب");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(20,65,120));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("سامانه مدیریت حقوق و دستمزد");
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        username = new EditText(this);
        username.setHint("نام کاربری");
        username.setSingleLine(true);
        root.addView(username);

        password = new EditText(this);
        password.setHint("رمز عبور");
        password.setSingleLine(true);
        password.setInputType(129);
        root.addView(password);

        Button login = new Button(this);
        login.setText("ورود به سامانه");
        root.addView(login);

        status = new TextView(this);
        status.setText("در حال بررسی اتصال...");
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        root.addView(status);

        login.setOnClickListener(v -> loginUser());

        setContentView(root);
    }

    private void testConnection() {
        new Thread(() -> {
            try {
                JSONObject response = request("getSetupState", new JSONArray());

                runOnUiThread(() ->
                    status.setText("اتصال به سرور برقرار شد")
                );

            } catch (Exception e) {
                runOnUiThread(() ->
                    status.setText("خطا در اتصال: " + e.getMessage())
                );
            }
        }).start();
    }

    private void loginUser() {
        String user = username.getText().toString().trim();
        String pass = password.getText().toString();

        if (user.isEmpty() || pass.isEmpty()) {
            status.setText("نام کاربری و رمز عبور را وارد کنید");
            return;
        }

        status.setText("در حال ورود...");

        new Thread(() -> {
            try {
                JSONArray args = new JSONArray();
                args.put(user);
                args.put(pass);

                JSONObject response = request("login", args);

                runOnUiThread(() -> {
                    if (response.optBoolean("ok")) {
                        status.setText("ورود موفقیت‌آمیز بود");
                        showMessage("ورود موفق", "اتصال و ورود تأیید شد.");
                    } else {
                        status.setText(response.optString("error", "خطا در ورود"));
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                    status.setText("خطا: " + e.getMessage())
                );
            }
        }).start();
    }
private JSONObject request(String action, JSONArray args) throws Exception {
        URL url = new URL(API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(20000);
        conn.setDoOutput(true);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

        JSONObject body = new JSONObject();
        body.put("action", action);
        body.put("args", args);

        OutputStream os = conn.getOutputStream();
        os.write(body.toString().getBytes("UTF-8"));
        os.close();

        InputStream input = conn.getResponseCode() >= 400
            ? conn.getErrorStream()
            : conn.getInputStream();

        BufferedReader reader = new BufferedReader(
            new InputStreamReader(input, "UTF-8")
        );

        StringBuilder result = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            result.append(line);
        }

        reader.close();
        conn.disconnect();

        return new JSONObject(result.toString());
    }

    private void showMessage(String title, String message) {
        new android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("باشه", null)
            .show();
    }
}
