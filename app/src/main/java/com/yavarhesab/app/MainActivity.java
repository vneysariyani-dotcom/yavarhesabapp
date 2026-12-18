package com.yavarhesab.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    int navy = Color.rgb(15, 32, 65);
    int blue = Color.rgb(30, 110, 220);
    int white = Color.WHITE;

    LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    void showHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(245, 247, 252));

        TextView header = new TextView(this);
        header.setText("یاور حساب\nسامانه حقوق و دستمزد");
        header.setTextColor(white);
        header.setTextSize(25);
        header.setGravity(Gravity.CENTER);
        header.setPadding(20, 45, 20, 45);
        header.setBackgroundColor(navy);

        root.addView(header);

        TextView welcome = new TextView(this);
        welcome.setText("خوش آمدید");
        welcome.setTextSize(22);
        welcome.setTextColor(navy);
        welcome.setGravity(Gravity.CENTER);
        welcome.setPadding(20, 35, 20, 35);

        root.addView(welcome);

        String[] menus = {
            "مدیریت کارگران",
            "حضور و غیاب",
            "حقوق و دستمزد",
            "پرداخت‌ها",
            "فیش حقوقی",
            "گزارش‌ها"
        };

        for (String menu : menus) {
            TextView item = new TextView(this);
            item.setText(menu);
            item.setTextSize(19);
            item.setTextColor(white);
            item.setGravity(Gravity.CENTER);
            item.setPadding(20, 25, 20, 25);
            item.setBackgroundColor(blue);

            LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                );

            lp.setMargins(20, 8, 20, 8);
            root.addView(item, lp);
        }

        setContentView(root);
    }
}
