package com.yavarhesab.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.*;
import android.text.InputType;

import org.json.JSONObject;
import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.*;

public class MainActivity extends Activity {

    private static final String API_URL =
    "https://script.google.com/macros/s/AKfycbxBD0-Ydb0D7qGIshgVYsyJly3PqJCCzhuUV0PN13adExsF3S_yz4yMJKfePz-v7m4a/exec";

    private final int BG = Color.rgb(13, 23, 40);
    private final int PANEL = Color.rgb(24, 39, 62);
    private final int PANEL2 = Color.rgb(30, 49, 76);
    private final int BLUE = Color.rgb(48, 119, 205);
    private final int TEAL = Color.rgb(75, 204, 194);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(172, 190, 211);
    private final int RED = Color.rgb(238, 105, 105);

    private String token = "";
    private String role = "";
    private String employeeName = "";
    private String employeeId = "";
    private String currentPassword = "";

    private LinearLayout root;
    private TextView status;
    private EditText username;
    private EditText password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        showLogin();
        testConnection();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private GradientDrawable borderShape(int color, int stroke, int radius) {
        GradientDrawable d = shape(color, radius);
        d.setStroke(dp(1), stroke);
        return d;
    }

    private void animate(View view) {
        AlphaAnimation animation = new AlphaAnimation(0f, 1f);
        animation.setDuration(300);
        view.startAnimation(animation);
    }

    private void setupRoot() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(BG);
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(22), dp(20), dp(28));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        scroll.addView(root);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        setContentView(page);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        t.setTypeface(Typeface.create("sans-serif", bold ?
                Typeface.BOLD : Typeface.NORMAL));
        t.setIncludeFontPadding(true);
        return t;
    }

    private void addTitle(String title, String subtitle) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(4), dp(12), dp(4), dp(20));

        TextView brand = text("YAVAR  •  یاور حساب", 13, TEAL, true);
        header.addView(brand);

        TextView heading = text(title, 27, WHITE, true);
        heading.setPadding(0, dp(12), 0, dp(5));
        header.addView(heading);

        TextView sub = text(subtitle, 13, MUTED, false);
        header.addView(sub);
root.addView(header);
    }

    private void addSection(String title) {
        TextView t = text(title, 17, WHITE, true);
        t.setPadding(dp(3), dp(18), dp(3), dp(10));
        root.addView(t);
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(17), dp(15), dp(17), dp(15));
        box.setBackground(shape(PANEL, 18));

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(7), 0, dp(7));
        root.addView(box, p);
        return box;
    }

    private void addCardText(LinearLayout box, String value,
                             int size, int color, boolean bold) {
        TextView t = text(value, size, color, bold);
        t.setPadding(0, dp(4), 0, dp(4));
        box.addView(t);
    }

    private Button button(String label, boolean primary, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setTextColor(WHITE);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setPadding(dp(12), dp(10), dp(12), dp(10));
        b.setBackground(shape(primary ? BLUE : PANEL2, 14));

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, dp(54));
        p.setMargins(0, dp(7), 0, dp(7));
        root.addView(b, p);

        b.setOnClickListener(v -> {
            b.setEnabled(false);
            b.setAlpha(0.7f);
            action.run();
            b.postDelayed(() -> {
                b.setEnabled(true);
                b.setAlpha(1f);
            }, 1200);
        });

        return b;
    }

    private EditText input(String hint, int inputType) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(15);
        e.setTextColor(WHITE);
        e.setHintTextColor(MUTED);
        e.setHint(hint);
        e.setInputType(inputType);
        e.setPadding(dp(16), 0, dp(16), 0);
        e.setBackground(borderShape(PANEL, PANEL2, 14));
        e.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, dp(55));
        p.setMargins(0, dp(7), 0, dp(7));
        root.addView(e, p);

        return e;
    }

    private void addStatus(String message, int color) {
        status = text(message, 13, color, false);
        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(5), dp(12), dp(5), dp(12));
        root.addView(status);
    }

    private void showLogin() {
        setupRoot();

        LinearLayout logo = new LinearLayout(this);
        logo.setGravity(Gravity.CENTER);
        logo.setOrientation(LinearLayout.VERTICAL);
        logo.setPadding(0, dp(28), 0, dp(24));

        TextView icon = text("۷", 42, WHITE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(BLUE, 25));

        LinearLayout.LayoutParams ip =
                new LinearLayout.LayoutParams(dp(85), dp(85));
        logo.addView(icon, ip);

        TextView title = text("یاور حساب", 29, WHITE, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(15), 0, dp(5));
        logo.addView(title);

        TextView subtitle = text("سامانه هوشمند مدیریت حقوق و دستمزد",
                13, MUTED, false);
        subtitle.setGravity(Gravity.CENTER);
        logo.addView(subtitle);

        root.addView(logo);

        LinearLayout loginCard = card();
        addCardText(loginCard, "ورود به حساب کاربری", 20, WHITE, true);
        addCardText(loginCard, "نام کاربری و رمز عبور خود را وارد کنید.",
                13, MUTED, false);

        username = new EditText(this);
        username.setHint("نام کاربری یا کد پرسنلی");
username.setTextColor(WHITE);
        username.setHintTextColor(MUTED);
        username.setTextSize(15);
        username.setSingleLine(true);
        username.setPadding(dp(14), 0, dp(14), 0);
        username.setBackground(borderShape(PANEL2, PANEL2, 12));
        username.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, dp(52));
        p.setMargins(0, dp(15), 0, dp(8));
        loginCard.addView(username, p);

        password = new EditText(this);
        password.setHint("رمز عبور");
        password.setTextColor(WHITE);
        password.setHintTextColor(MUTED);
        password.setTextSize(15);
        password.setSingleLine(true);
        password.setInputType(InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD);
        password.setPadding(dp(14), 0, dp(14), 0);
        password.setBackground(borderShape(PANEL2, PANEL2, 12));
        password.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        loginCard.addView(password, p);

        Button login = new Button(this);
        login.setText("ورود به سامانه");
        login.setTextColor(WHITE);
        login.setTextSize(15);
        login.setAllCaps(false);
        login.setTypeface(Typeface.DEFAULT_BOLD);
        login.setBackground(shape(BLUE, 13));

        LinearLayout.LayoutParams bp =
                new LinearLayout.LayoutParams(-1, dp(52));
        bp.setMargins(0, dp(15), 0, dp(5));
        loginCard.addView(login, bp);

        login.setOnClickListener(v -> loginUser());

        addStatus("در حال بررسی اتصال به سرور...", MUTED);

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(25), 0, dp(5));
        TextView foot = text("نسخه اندروید  •  Yavar Hesab",
                12, MUTED, false);
        foot.setGravity(Gravity.CENTER);
        footer.addView(foot);
        root.addView(footer);

        animate(root);
    }

    private void testConnection() {
        new Thread(() -> {
            try {
                request("getSetupState", new JSONArray());
                runOnUiThread(() -> {
                    if (status != null)
                        status.setText("● اتصال به سرور برقرار است");
                    if (status != null)
                        status.setTextColor(TEAL);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (status != null)
                        status.setText("● اتصال برقرار نیست");
                    if (status != null)
                        status.setTextColor(RED);
                });
            }
        }).start();
    }

    private void loginUser() {
        String user = username.getText().toString().trim();
        String pass = password.getText().toString();

        if (user.isEmpty() || pass.isEmpty()) {
            status.setText("نام کاربری و رمز عبور را وارد کنید.");
            status.setTextColor(RED);
            return;
        }

        status.setText("در حال ورود به سامانه...");
        status.setTextColor(TEAL);

        new Thread(() -> {
            try {
                JSONArray args = new JSONArray();
                args.put(user);
                args.put(pass);

                JSONObject response = request("login", args);

                if (!response.optBoolean("ok"))
                    throw new Exception(response.optString("error",
                            "ورود ناموفق بود."));

                JSONObject result = response.optJSONObject("result");
                if (result == null)
                    throw new Exception("پاسخ سرور معتبر نیست.");

                JSONObject account = result.optJSONObject("user");
                if (account == null)
                    throw new Exception("اطلاعات حساب دریافت نشد.");
token = result.optString("token", "");
                role = account.optString("role", "");
                employeeName = account.optString("name", user);
                employeeId = account.optString("employeeId", "");
                currentPassword = pass;

                if (token.isEmpty())
                    throw new Exception("توکن ورود دریافت نشد.");

                runOnUiThread(() -> {
                    if ("worker".equals(role)) {
                        boolean mustChange =
                                result.optBoolean("mustChangePassword", true);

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
                runOnUiThread(() -> {
                    if (status != null) {
                        status.setText(e.getMessage());
                        status.setTextColor(RED);
                    } else {
                        showMessage("خطا در ورود", e.getMessage());
                    }
                });
            }
        }).start();
    }

    private void showManagerHome() {
        setupRoot();

        addTitle("داشبورد مدیریت",
                "خوش آمدید " + employeeName + "  •  پنل مدیریتی");

        LinearLayout welcome = card();
        addCardText(welcome, "مدیریت پیمانکاری یاور آزاد", 18,
                WHITE, true);
        addCardText(welcome, "سامانه به اطلاعات اصلی متصل است.",
                13, TEAL, false);

        addSection("نمای کلی سامانه");

        LinearLayout stats = card();
        stats.setBackground(shape(PANEL2, 18));

        TextView info = text("در حال دریافت اطلاعات سامانه...",
                15, MUTED, false);
        info.setPadding(0, dp(8), 0, dp(8));
        stats.addView(info);

        addSection("بخش‌های سامانه");

        addTile("👷", "مدیریت کارگران",
                "اطلاعات و پرونده پرسنل");
        addTile("📅", "حضور و غیاب",
                "سوابق روزانه و شیفت‌ها");
        addTile("💰", "حقوق و دستمزد",
                "کارکرد و محاسبات حقوق");
        addTile("💳", "پرداخت‌ها",
                "ثبت و پیگیری پرداختی‌ها");
        addTile("📊", "گزارش‌ها",
                "گزارش‌های مالی و عملکرد");
        addTile("⚙", "تنظیمات",
                "تنظیمات حساب و سامانه");

        button("↻  تازه‌سازی اطلاعات", true,
                () -> loadManagerData(info));

        button("خروج از حساب", false, this::logout);

        loadManagerData(info);
        animate(root);
    }

    private void addTile(String icon, String title, String description) {
        LinearLayout box = card();
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);

        TextView symbol = text(icon, 25, TEAL, true);
        symbol.setGravity(Gravity.CENTER);
        symbol.setBackground(shape(PANEL2, 14));

        LinearLayout.LayoutParams sp =
                new LinearLayout.LayoutParams(dp(55), dp(55));
        box.addView(symbol, sp);

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(14), 0, 0, 0);

        labels.addView(text(title, 16, WHITE, true));
        labels.addView(text(description, 12, MUTED, false));

        box.addView(labels);
    }

    private void loadManagerData(TextView info) {
        info.setText("در حال دریافت اطلاعات...");
        info.setTextColor(TEAL);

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
                        "کارگران ثبت‌شده       " + ec + "\n\n" +
                        "سوابق حقوق             " + wc + "\n\n" +
                        "سوابق حضور و غیاب      " + ac + "\n\n" +
                        "سوابق پرداخت            " + pc;

                runOnUiThread(() -> {
                    info.setText(message);
                    info.setTextColor(WHITE);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    info.setText("خطا در دریافت اطلاعات:\n" +
                            e.getMessage());
                    info.setTextColor(RED);
                });
            }
        }).start();
    }

    private void showWorkerHome() {
        setupRoot();

        addTitle("پنل کارگر",
                "خوش آمدید " + employeeName);

        LinearLayout welcome = card();
        addCardText(welcome, "حساب کاربری شما فعال است", 17,
                WHITE, true);
        addCardText(welcome,
                "برای مشاهده اطلاعات حساب، صورتحساب را دریافت کنید.",
                13, MUTED, false);

        addSection("صورتحساب");

        TextView output = text("برای دریافت صورتحساب روی دکمه زیر بزنید.",
                14, MUTED, false);
        output.setGravity(Gravity.RIGHT | Gravity.TOP);
        output.setPadding(dp(3), dp(12), dp(3), dp(12));

        LinearLayout report = card();
        report.addView(output);

        button("دریافت صورتحساب", true,
                () -> loadWorkerData(output));

        button("تغییر رمز عبور", false,
                () -> showChangePassword(false));

        button("خروج از حساب", false, this::logout);

        animate(root);
    }

    private void loadWorkerData(TextView output) {
        output.setText("در حال دریافت صورتحساب...");
        output.setTextColor(TEAL);

        new Thread(() -> {
            try {
                JSONArray args = new JSONArray();
                args.put(token);

                // آرگومان دوم باید شناسه کارگر باشد، نه ماه
                args.put(employeeId);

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
                        "ماه: " + data.optString("month") + "\n\n" +
                        "مبلغ کارکرد: " +
                        money(data.optDouble("monthlyClaim")) + " ریال\n\n" +
"اضافه‌کاری: " +
                        money(data.optDouble("monthlyOvertime")) + " ریال\n\n" +
                        "جمع حقوق ماه: " +
                        money(data.optDouble("monthlyTotal")) + " ریال\n\n" +
                        "پرداختی این ماه: " +
                        money(data.optDouble("monthlyPaymentsTotal")) +
                        " ریال\n\n" +
                        "کل مطالبات تا امروز: " +
                        money(data.optDouble("totalClaims")) + " ریال\n\n" +
                        "کل پرداختی‌ها: " +
                        money(data.optDouble("totalPayments")) + " ریال\n\n" +
                        "مانده حساب: " +
                        money(data.optDouble("balance")) + " ریال";

                runOnUiThread(() -> {
                    output.setText(report);
                    output.setTextColor(WHITE);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    output.setText("خطا در دریافت صورتحساب:\n" +
                            e.getMessage());
                    output.setTextColor(RED);
                });
            }
        }).start();
    }

    private void showChangePassword(boolean firstTime) {
        setupRoot();

        addTitle(firstTime ? "تغییر رمز اولیه" : "تغییر رمز عبور",
                firstTime
                        ? "برای ادامه، رمز اولیه را تغییر دهید."
                        : "رمز جدید حساب خود را ثبت کنید.");

        LinearLayout box = card();

        EditText oldPass = input("رمز فعلی",
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText newPass = input("رمز جدید (حداقل ۸ نویسه)",
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText repeatPass = input("تکرار رمز جدید",
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_VARIATION_PASSWORD);

        if (firstTime)
            oldPass.setText(currentPassword);

        button("ثبت رمز جدید", true, () -> {
            String old = oldPass.getText().toString();
            String next = newPass.getText().toString();
            String repeat = repeatPass.getText().toString();

            if (next.length() < 8) {
                showMessage("خطا",
                        "رمز جدید باید حداقل ۸ نویسه باشد.");
                return;
            }

            if (!next.equals(repeat)) {
                showMessage("خطا",
                        "تکرار رمز با رمز جدید یکسان نیست.");
                return;
            }

            changePassword(old, next);
        });

        if (!firstTime) {
            button("بازگشت به پنل", false,
                    this::showWorkerHome);
        }

        animate(root);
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
                    showMessage("موفق",
                            "رمز عبور با موفقیت تغییر کرد.");
                    showWorkerHome();
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        showMessage("خطا", e.getMessage()));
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
