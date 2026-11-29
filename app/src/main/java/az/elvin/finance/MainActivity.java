package az.elvin.finance;

import android.app.*;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.view.*;
import java.util.Locale;

public class MainActivity extends Activity {

    SharedPreferences prefs;
    LinearLayout root;
    double income, expense, debt;
    int gold = Color.rgb(225,190,120);
    int navy = Color.rgb(12,23,40);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("finance", MODE_PRIVATE);
        income = prefs.getFloat("income", 0);
        expense = prefs.getFloat("expense", 0);
        debt = prefs.getFloat("debt", 0);
        showHome();
    }

    int dp(int n) {
        return Math.round(n * getResources()
            .getDisplayMetrics().density);
    }

    String money(double n) {
        return String.format(Locale.US, "%.2f ₼", n);
    }

    void save() {
        prefs.edit()
            .putFloat("income", (float) income)
            .putFloat("expense", (float) expense)
            .putFloat("debt", (float) debt)
            .apply();
    }

    void showHome() {
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(navy);

        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(22), dp(48), dp(22), dp(40));
        scroll.addView(root);
        setContentView(scroll);

        text("ELVIN FINANCE", 29, gold);
        text("Maliyyən öz nəzarətində", 15, Color.LTGRAY);

        card("Sərbəst büdcə", money(income-expense), gold);
        card("Ümumi gəlir", money(income), 0xFF72D6A0);
        card("Ümumi xərc", money(expense), 0xFFFF9292);
        card("Qalan borc", money(debt), gold);

        button("＋ Gəlir əlavə et", 0);
        button("− Xərc əlavə et", 1);
        button("＋ Borc əlavə et", 2);
        button("Borc ödə", 3);

        text("Elvin Finance • v1.0", 13, Color.GRAY);
    }

    void text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0, dp(8), 0, dp(8));
        root.addView(t);
    }

    void card(String label, String value, int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(1);
        box.setPadding(dp(18),dp(14),dp(18),dp(14));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF1B304B);
        bg.setCornerRadius(dp(18));
        box.setBackground(bg);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,dp(10),0,dp(4));
        root.addView(box,p);

        TextView a = new TextView(this);
        a.setText(label);
        a.setTextColor(Color.LTGRAY);
        a.setTextSize(15);
        box.addView(a);

        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(28);
        v.setTextColor(color);
        v.setTypeface(null, Typeface.BOLD);
        box.addView(v);
    }

    void button(String label, int type) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTextColor(navy);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(gold);
        bg.setCornerRadius(dp(14));
        b.setBackground(bg);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,dp(52));
        p.setMargins(0,dp(12),0,0);
        root.addView(b,p);

        b.setOnClickListener(v -> input(label,type));
    }

    void input(String title, int type) {
        EditText e = new EditText(this);
        e.setHint("Məbləğ (₼)");
        e.setInputType(8194);

        AlertDialog d = new AlertDialog.Builder(this)
            .setTitle(title)
            .setView(e)
            .setNegativeButton("Ləğv et",null)
            .setPositiveButton("Yadda saxla",null)
            .create();

        d.setOnShowListener(x -> {
            d.getButton(-1).setOnClickListener(v -> {
                try {
                    double n = Double.parseDouble(
                        e.getText().toString()
                        .replace(',','.'));

                    if (!Double.isFinite(n) || n <= 0
                        || n > 100000000) {
                        e.setError("Düzgün məbləğ yaz");
                        return;
                    }

                    if(type == 0) income += n;
                    if(type == 1) expense += n;
                    if(type == 2) debt += n;

                    if(type == 3) {
                        if(n > debt) {
                            e.setError("Borc məbləğindən artıqdır");
                            return;
                        }
                        debt -= n;
                        expense += n;
                    }

                    save();
                    d.dismiss();
                    showHome();

                } catch(Exception ex) {
                    e.setError("Məbləği düzgün yaz");
                }
            });
        });

        d.show();
    }
}
