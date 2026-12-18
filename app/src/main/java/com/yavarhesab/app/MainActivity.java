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

    private String token = "";
    private String role = "";
    private String employeeName = "";
    private String currentPassword = "";

    private LinearLayout root;
    private EditText username, password;
    private TextView status;

    private final int BLUE = Color.rgb(20, 65, 120);
    private final int BG = Color.rgb(245, 247, 250);
    private final int GREEN = Color.rgb(20, 130, 90);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showLogin();
        testConnection();
    }

    private void setupRoot(String titleText) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        root.setPadding(28, 35, 28, 30);
        root.setBackgroundColor(BG);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText(titleText);
        title.setTextSize(27);
        title.setTextColor(BLUE);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 10, 0, 10);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("سامانه مدیریت حقوق و دستمزد");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 25);
        root.addView(subtitle);
    }

    private void addText(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.rgb(45, 50, 60));
        t.setPadding(5, 12, 5, 12);
        root.addView(t);
    }

    private EditText addInput(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setInputType(type);
        e.setPadding(15, 10, 15, 10);
        root.addView(e, new LinearLayout.LayoutParams(
            -1, -2
        ));
        return e;
    }

    private Button addButton(String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(BLUE)
        );
        b.setTextColor(Color.WHITE);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 12, 0, 5);
        root.addView(b, p);

        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void addStatus(String text) {
        status = new TextView(this);
        status.setText(text);
        status.setTextSize(14);
        status.setTextColor(GREEN);
        status.setGravity(Gravity.CENTER);
        status.setPadding(5, 15, 5, 10);
        root.addView(status);
    }

    private void showLogin() {
        setupRoot("یاور حساب");

        addText("برای ورود، اطلاعات حساب خود را وارد کنید.", 15);

        username = addInput("نام کاربری یا کد پرسنلی",
             android.text.InputType.TYPE_CLASS_TEXT);

        password = addInput("رمز عبور",
            android.text.InputType.TYPE_CLASS_TEXT |
            android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        addButton("ورود به سامانه", () -> loginUser());
addStatus("در حال بررسی اتصال...");
    }

    private void testConnection() {
        new Thread(() -> {
            try {
                request("getSetupState", new JSONArray());
                runOnUiThread(() -> {
                    if (status != null)
                        status.setText("اتصال به سرور برقرار است");
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (status != null)
                        status.setText("خطا در اتصال: " + e.getMessage());
                });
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

                if (!response.optBoolean("ok")) {
                    String error = response.optString("error",
                        "خطا در ورود");
                    runOnUiThread(() -> status.setText(error));
                    return;
                }

                JSONObject result = response.optJSONObject("result");

                if (result == null)
                    throw new Exception("پاسخ سرور معتبر نیست.");

                JSONObject account = result.optJSONObject("user");

                if (account == null)
                    throw new Exception("اطلاعات کاربر دریافت نشد.");

                token = result.optString("token", "");
                role = account.optString("role", "");
                employeeName = account.optString("name", user);
                currentPassword = pass;

                if (token.isEmpty())
                    throw new Exception("توکن ورود دریافت نشد.");

                runOnUiThread(() -> {
                    if ("worker".equals(role)) {
                        boolean mustChange =
                            result.optBoolean("mustChangePassword", false);

                        if (mustChange) {
                            showChangePassword(true);
                        } else {
                            showWorkerHome();
                        }
                    } else {
                        showManagerHome();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                    status.setText("خطا: " + e.getMessage())
                );
            }
        }).start();
    }

    private void showManagerHome() {
        setupRoot("پنل مدیریت");

        addText("خوش آمدید", 19);
        addText("نقش حساب: " + role, 15);
        addText("در حال دریافت اطلاعات سامانه...", 15);

        TextView info = new TextView(this);
        info.setTextSize(16);
        info.setTextColor(BLUE);
        root.addView(info);

        addButton("تازه‌سازی اطلاعات", () -> loadManagerData(info));

        addButton("خروج از حساب", () -> logout());

        loadManagerData(info);
    }

    private void loadManagerData(TextView info) {
        info.setText("در حال دریافت اطلاعات...");

        new Thread(() -> {
            try {
                JSONArray args = new JSONArray();
                args.put(token);

                JSONObject response = request("getAppData", args);

                if (!response.optBoolean("ok"))
                    throw new Exception(response.optString("error"));

                JSONObject result = response.optJSONObject("result");
                JSONObject data = result == null ? null :
                    result.optJSONObject("data");

                if (data == null)
                    throw new Exception("اطلاعات سامانه دریافت نشد.");
JSONArray employees = data.optJSONArray("employees");
                JSONArray wages = data.optJSONArray("wages");
                JSONArray attendance = data.optJSONArray("attendance");
                JSONArray payments = data.optJSONArray("payments");

                int ec = employees == null ? 0 : employees.length();
                int wc = wages == null ? 0 : wages.length();
                int ac = attendance == null ? 0 : attendance.length();
                int pc = payments == null ? 0 : payments.length();

                String message =
                    "اتصال به اطلاعات اصلی برقرار شد.\n\n" +
                    "تعداد کارگران: " + ec + "\n" +
                    "سوابق حقوق: " + wc + "\n" +
                    "سوابق حضور و غیاب: " + ac + "\n" +
                    "سوابق پرداخت: " + pc;

                runOnUiThread(() -> info.setText(message));

            } catch (Exception e) {
                runOnUiThread(() ->
                    info.setText("خطا در دریافت اطلاعات: " + e.getMessage())
                );
            }
        }).start();
    }

    private void showWorkerHome() {
        setupRoot("پنل کارگر");

        addText("خوش آمدید " + employeeName, 19);
        addText("برای مشاهده صورتحساب، ماه مورد نظر را وارد کنید.", 15);

        EditText month = addInput("سال/ماه مثال: 1405/09",
            android.text.InputType.TYPE_CLASS_TEXT);

        month.setText("1405/09");

        TextView resultText = new TextView(this);
        resultText.setTextSize(15);
        resultText.setTextColor(Color.DKGRAY);
        resultText.setPadding(5, 20, 5, 20);
        root.addView(resultText);

        addButton("مشاهده صورتحساب ماه", () -> {
            String selectedMonth = month.getText().toString().trim();
            loadWorkerData(selectedMonth, resultText);
        });

        addButton("تغییر رمز عبور", () -> showChangePassword(false));

        addButton("خروج از حساب", () -> logout());
    }

    private void loadWorkerData(String month, TextView output) {
        if (!month.matches("\\d{4}/\\d{2}")) {
            output.setText("ماه را به شکل 1405/09 وارد کنید.");
            return;
        }

        output.setText("در حال دریافت صورتحساب...");

        new Thread(() -> {
            try {
                JSONArray args = new JSONArray();
                args.put(token);
                args.put(month);

                JSONObject response =
                    request("getWorkerPortalData", args);

                if (!response.optBoolean("ok"))
                    throw new Exception(response.optString("error"));

                JSONObject data = response.optJSONObject("result");

                if (data == null)
                    throw new Exception("اطلاعات صورتحساب دریافت نشد.");

                JSONObject employee = data.optJSONObject("employee");
                String name = employee == null ? employeeName :
                    employee.optString("name", employeeName);

                String report =
                    "صورتحساب کارگر\n\n" +
                    "نام: " + name + "\n" +
                    "ماه: " + data.optString("month") + "\n" +
                    "مبلغ کارکرد: " +
                    money(data.optDouble("monthlyClaim")) + " ریال\n" +
                    "اضافه‌کاری: " +
                    money(data.optDouble("monthlyOvertime")) + " ریال\n" +
                    "جمع حقوق ماه: " +
                    money(data.optDouble("monthlyTotal")) + " ریال\n" +
                    "پرداختی این ماه: " +
                    money(data.optDouble("monthlyPaymentsTotal")) + " ریال\n\n" +
                    "کل مطالبات تا امروز: " +
                    money(data.optDouble("totalClaims")) + " ریال\n" +
                    "کل پرداختی‌ها: " +
                    money(data.optDouble("totalPayments")) + " ریال\n" +
                    "مانده حساب: " +
                    money(data.optDouble("balance")) + " ریال";

                runOnUiThread(() -> output.setText(report));
} catch (Exception e) {
                runOnUiThread(() ->
                    output.setText("خطا: " + e.getMessage())
                );
            }
        }).start();
    }

    private void showChangePassword(boolean firstTime) {
        setupRoot(firstTime ?
            "تغییر رمز اولیه" : "تغییر رمز عبور");

        if (firstTime)
            addText("برای ادامه، ابتدا رمز اولیه خود را تغییر دهید.", 15);

        EditText oldPass = addInput("رمز فعلی",
            android.text.InputType.TYPE_CLASS_TEXT |
            android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        if (firstTime)
            oldPass.setText(currentPassword);

        EditText newPass = addInput("رمز جدید (حداقل ۸ نویسه)",
            android.text.InputType.TYPE_CLASS_TEXT |
            android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText repeatPass = addInput("تکرار رمز جدید",
            android.text.InputType.TYPE_CLASS_TEXT |
            android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        addButton("ثبت رمز جدید", () -> {
            String old = oldPass.getText().toString();
            String next = newPass.getText().toString();
            String repeat = repeatPass.getText().toString();

            if (next.length() < 8) {
                showMessage("خطا", "رمز جدید باید حداقل ۸ نویسه باشد.");
                return;
            }

            if (!next.equals(repeat)) {
                showMessage("خطا", "تکرار رمز با رمز جدید یکسان نیست.");
                return;
            }

            changePassword(old, next);
        });

        if (!firstTime)
            addButton("بازگشت", () -> showWorkerHome());
    }

    private void changePassword(String oldPass, String newPass) {
        new Thread(() -> {
            try {
                JSONArray args = new JSONArray();
                args.put(token);
                args.put(oldPass);
                args.put(newPass);

                JSONObject response =
                    request("changeWorkerPassword", args);

                if (!response.optBoolean("ok"))
                    throw new Exception(response.optString("error"));

                currentPassword = newPass;

                runOnUiThread(() -> {
                    showMessage("موفق", "رمز عبور با موفقیت تغییر کرد.");
                    showWorkerHome();
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                    showMessage("خطا", e.getMessage())
                );
            }
        }).start();
    }

    private void logout() {
        new Thread(() -> {
            try {
                JSONArray args = new JSONArray();
                args.put(token);
                request("logout", args);
            } catch (Exception ignored) {}

            token = "";
            role = "";

            runOnUiThread(() -> showLogin());
        }).start();
    }

    private String money(double value) {
        return String.format("%,.0f", value);
    }

    private JSONObject request(String action, JSONArray args)
        throws Exception {

        URL url = new URL(API_URL);
        HttpURLConnection conn =
            (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setConnectTimeout(25000);
        conn.setReadTimeout(25000);
        conn.setDoOutput(true);
        conn.setInstanceFollowRedirects(true);

        conn.setRequestProperty(
            "Content-Type", "application/json; charset=UTF-8"
        );

        JSONObject body = new JSONObject();
        body.put("action", action);
        body.put("args", args);

        OutputStream os = conn.getOutputStream();
        os.write(body.toString().getBytes("UTF-8"));
        os.flush();
        os.close();

        int code = conn.getResponseCode();

        InputStream input = code >= 400 ?
            conn.getErrorStream() : conn.getInputStream();

        if (input == null)
            throw new Exception("پاسخ سرور خالی است. کد: " + code);
BufferedReader reader = new BufferedReader(
            new InputStreamReader(input, "UTF-8")
        );

        StringBuilder result = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null)
            result.append(line);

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
