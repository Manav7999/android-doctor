package com.androiddoctor.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {

    private final String[] langNames = new String[] { "Hinglish", "English", "हिन्दी" };
    private final String[] themeNames = new String[] { "Dark (OLED)", "Light (White)" };
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("ad_prefs", MODE_PRIVATE);
        buildUi();
    }

    private void buildUi() {
        boolean isLight = prefs.getBoolean("light_theme", false);
        int bgColor = isLight ? Color.parseColor("#F5F5F7") : Color.parseColor("#0D0D0D");
        int barColor = isLight ? Color.parseColor("#FFFFFF") : Color.parseColor("#111111");
        int cardColor = isLight ? Color.parseColor("#FFFFFF") : Color.parseColor("#141414");
        int borderColor = isLight ? Color.parseColor("#E0E0E5") : Color.parseColor("#222222");
        int textColor = isLight ? Color.parseColor("#111111") : Color.parseColor("#F5F5F5");
        int subColor = isLight ? Color.parseColor("#66666E") : Color.parseColor("#8E8E93");

        float d = getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bgColor);

        // Top Bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(barColor);
        topBar.setPadding((int) (10 * d), (int) (12 * d), (int) (16 * d), (int) (12 * d));

        android.widget.ImageView btnBack = new android.widget.ImageView(this);
        btnBack.setImageResource(R.drawable.ic_back);
        btnBack.setColorFilter(textColor);
        btnBack.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        int bp = (int) (8 * d);
        btnBack.setPadding(bp, bp, bp, bp);
        btnBack.setClickable(true);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        topBar.addView(btnBack, new LinearLayout.LayoutParams((int) (40 * d), (int) (40 * d)));

        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextColor(textColor);
        title.setTextSize(19f);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding((int) (6 * d), 0, 0, 0);
        topBar.addView(title);
        root.addView(topBar);

        View line = new View(this);
        line.setBackgroundColor(borderColor);
        root.addView(line, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (int) (1 * d)));

        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding((int) (14 * d), (int) (14 * d), (int) (14 * d), (int) (24 * d));

        addSectionHeader(body, "APPEARANCE & LANGUAGE", subColor, d);

        int themeIdx = isLight ? 1 : 0;
        addRow(body, "App Theme", themeNames[themeIdx], "Switch between OLED Dark & Light White",
                cardColor, borderColor, textColor, subColor, d, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        new AlertDialog.Builder(SettingsActivity.this)
                                .setTitle("Select Theme")
                                .setItems(themeNames, new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dialog, int which) {
                                        prefs.edit().putBoolean("light_theme", which == 1).apply();
                                        Toast.makeText(SettingsActivity.this,
                                                "Theme updated: " + themeNames[which], Toast.LENGTH_SHORT).show();
                                        buildUi();
                                    }
                                }).show();
                    }
                });

        int langIdx = prefs.getInt("lang_idx", 0);
        if (langIdx < 0 || langIdx >= langNames.length) langIdx = 0;
        addRow(body, "Language", langNames[langIdx], "Change interface language",
                cardColor, borderColor, textColor, subColor, d, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        new AlertDialog.Builder(SettingsActivity.this)
                                .setTitle("Select Language")
                                .setItems(langNames, new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dialog, int which) {
                                        prefs.edit().putInt("lang_idx", which).apply();
                                        Toast.makeText(SettingsActivity.this,
                                                "Language: " + langNames[which], Toast.LENGTH_SHORT).show();
                                        buildUi();
                                    }
                                }).show();
                    }
                });

        addSectionHeader(body, "SECURITY & PRIVACY", subColor, d);

        addRow(body, "Open Security Shield", "Scan", "Check spyware patterns, hidden APKs & files",
                cardColor, borderColor, textColor, subColor, d, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        startActivity(new Intent(SettingsActivity.this, SecurityActivity.class));
                    }
                });

        addRow(body, "App Permissions & Info", "Open", "Review Android permissions for Android Doctor",
                cardColor, borderColor, textColor, subColor, d, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        try {
                            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            i.setData(Uri.parse("package:" + getPackageName()));
                            startActivity(i);
                        } catch (Exception e) {
                            Toast.makeText(SettingsActivity.this, "Cannot open app info", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        addRow(body, "Clear App Cache", "Clean", "Safely clear Android Doctor temporary cache",
                cardColor, borderColor, textColor, subColor, d, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        try {
                            int deleted = deleteDirFiles(getCacheDir());
                            Toast.makeText(SettingsActivity.this,
                                    "Cache cleared (" + deleted + " items)", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Toast.makeText(SettingsActivity.this, "Cache already clean", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        addSectionHeader(body, "SAFETY & PRIVACY GUARANTEE", subColor, d);

        TextView safetyCard = new TextView(this);
        safetyCard.setText(
                "• 100% Offline Diagnostics: Your files, photos, chats, and app list never leave your device.\n"
                + "• Zero Ads & Zero Tracking: No analytics SDK, no advertising IDs, no background data collection.\n"
                + "• Safe Junk Cleaner: Protected folders (DCIM/Camera, WhatsApp, Documents, Music, Android/data) are never deleted.\n"
                + "• No Root Required: Uses only official Android SDK APIs compatible from Android 5.1 (API 21) to Android 16+.");
        safetyCard.setTextColor(subColor);
        safetyCard.setTextSize(12.2f);
        safetyCard.setLineSpacing(4f * d, 1f);
        GradientDrawable sBg = new GradientDrawable();
        sBg.setColor(cardColor);
        sBg.setCornerRadius(18f * d);
        sBg.setStroke((int) (1 * d), borderColor);
        safetyCard.setBackground(sBg);
        safetyCard.setPadding((int) (14 * d), (int) (14 * d), (int) (14 * d), (int) (14 * d));
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sLp.setMargins(0, 0, 0, (int) (10 * d));
        body.addView(safetyCard, sLp);

        addSectionHeader(body, "ABOUT", subColor, d);

        addRow(body, "Share Android Doctor", "Share", "https://androiddoctor-gamma.vercel.app",
                cardColor, borderColor, textColor, subColor, d, new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent send = new Intent(Intent.ACTION_SEND);
                        send.setType("text/plain");
                        send.putExtra(Intent.EXTRA_TEXT,
                                "Check out Android Doctor (free, zero ads, works on Android 5.1 to 16+): https://androiddoctor-gamma.vercel.app");
                        startActivity(Intent.createChooser(send, "Share Android Doctor"));
                    }
                });

        TextView about = new TextView(this);
        about.setText("Android Doctor v7.6  •  minSdk 21 → targetSdk 34\nDevice: "
                + Build.MANUFACTURER + " " + Build.MODEL + " (Android " + Build.VERSION.RELEASE + ")\n"
                + "Engineered by Manav Dutt");
        about.setTextColor(subColor);
        about.setTextSize(11.5f);
        about.setGravity(Gravity.CENTER);
        about.setPadding(0, (int) (14 * d), 0, (int) (6 * d));
        body.addView(about);

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private void addSectionHeader(LinearLayout parent, String text, int color, float d) {
        TextView h = new TextView(this);
        h.setText(text);
        h.setTextColor(color);
        h.setTextSize(10.5f);
        h.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins((int) (4 * d), (int) (12 * d), 0, (int) (6 * d));
        parent.addView(h, lp);
    }

    private void addRow(LinearLayout parent, String title, String badge, String sub,
                        int cardColor, int borderColor, int textColor, int subColor, float d,
                        View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardColor);
        bg.setCornerRadius(18f * d);
        bg.setStroke((int) (1 * d), borderColor);
        row.setBackground(bg);
        row.setPadding((int) (14 * d), (int) (13 * d), (int) (14 * d), (int) (13 * d));
        row.setClickable(true);
        row.setOnClickListener(listener);

        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(textColor);
        t.setTextSize(14f);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        txt.addView(t);

        TextView s = new TextView(this);
        s.setText(sub);
        s.setTextColor(subColor);
        s.setTextSize(11.5f);
        txt.addView(s);
        row.addView(txt, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView b = new TextView(this);
        b.setText(badge);
        b.setTextColor(Color.parseColor("#3B82F6"));
        b.setTextSize(12f);
        b.setTypeface(null, android.graphics.Typeface.BOLD);
        row.addView(b);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, (int) (8 * d));
        parent.addView(row, lp);
    }

    private int deleteDirFiles(java.io.File dir) {
        if (dir == null || !dir.isDirectory()) return 0;
        int count = 0;
        java.io.File[] list = dir.listFiles();
        if (list != null) {
            for (java.io.File f : list) {
                if (f.isDirectory()) count += deleteDirFiles(f);
                else if (f.delete()) count++;
            }
        }
        return count;
    }
}
