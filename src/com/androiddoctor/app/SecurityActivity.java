package com.androiddoctor.app;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class SecurityActivity extends Activity {

    private ShieldView shieldView;
    private TextView tvHeadline, tvSubline;
    private TextView tvAppsCount, tvFilesCount, tvRisksCount;
    private Button btnScan;
    private LinearLayout findingsContainer;
    private boolean scanning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        float d = getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0D0D0D"));

        // Top Bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(Color.parseColor("#0D0D0D"));
        topBar.setPadding((int) (12 * d), (int) (12 * d), (int) (16 * d), (int) (12 * d));

        android.widget.ImageView btnBack = new android.widget.ImageView(this);
        btnBack.setImageResource(R.drawable.ic_back);
        btnBack.setColorFilter(Color.parseColor("#EAEAEA"));
        btnBack.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        int bp = (int) (8 * d);
        btnBack.setPadding(bp, bp, bp, bp);
        btnBack.setClickable(true);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        topBar.addView(btnBack, new LinearLayout.LayoutParams((int) (40 * d), (int) (40 * d)));

        TextView title = new TextView(this);
        title.setText("Security Shield");
        title.setTextColor(Color.parseColor("#F0F0F0"));
        title.setTextSize(19f);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding((int) (6 * d), 0, 0, 0);
        topBar.addView(title);
        root.addView(topBar);

        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding((int) (16 * d), (int) (20 * d), (int) (16 * d), (int) (24 * d));

        // Animated Shield Hero
        shieldView = new ShieldView(this);
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams((int) (168 * d), (int) (168 * d));
        body.addView(shieldView, svLp);

        tvHeadline = new TextView(this);
        tvHeadline.setText("Ready to Protect");
        tvHeadline.setTextColor(Color.parseColor("#F0F0F0"));
        tvHeadline.setTextSize(21f);
        tvHeadline.setTypeface(null, android.graphics.Typeface.BOLD);
        tvHeadline.setGravity(Gravity.CENTER);
        tvHeadline.setPadding(0, (int) (10 * d), 0, (int) (4 * d));
        body.addView(tvHeadline);

        tvSubline = new TextView(this);
        tvSubline.setText("Heuristic scan for spyware patterns, sideloaded risks, hidden APKs & suspicious files.");
        tvSubline.setTextColor(Color.parseColor("#A3A3A3"));
        tvSubline.setTextSize(12.5f);
        tvSubline.setGravity(Gravity.CENTER);
        tvSubline.setPadding((int) (12 * d), 0, (int) (12 * d), (int) (16 * d));
        body.addView(tvSubline);

        btnScan = new Button(this);
        btnScan.setText("Start Security Scan");
        btnScan.setAllCaps(false);
        btnScan.setTextColor(Color.WHITE);
        btnScan.setTextSize(14f);
        btnScan.setTypeface(null, android.graphics.Typeface.BOLD);
        btnScan.setBackgroundResource(R.drawable.btn_teal);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (46 * d));
        btnLp.setMargins(0, 0, 0, (int) (16 * d));
        btnScan.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startScan(); }
        });
        body.addView(btnScan, btnLp);

        // Stats Row
        LinearLayout statsRow = new LinearLayout(this);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);
        statsRow.setBackgroundResource(R.drawable.card_bg);
        statsRow.setPadding((int) (12 * d), (int) (14 * d), (int) (12 * d), (int) (14 * d));

        tvAppsCount = addStatCol(statsRow, "APPS SCANNED");
        tvFilesCount = addStatCol(statsRow, "FILES SCANNED");
        tvRisksCount = addStatCol(statsRow, "RISKS FOUND");
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        srLp.setMargins(0, 0, 0, (int) (16 * d));
        body.addView(statsRow, srLp);

        // Findings Section Header
        TextView fHeader = new TextView(this);
        fHeader.setText("SCAN RESULTS");
        fHeader.setTextColor(Color.parseColor("#A3A3A3"));
        fHeader.setTextSize(11f);
        fHeader.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams fhLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        fhLp.setMargins((int) (4 * d), 0, 0, (int) (8 * d));
        body.addView(fHeader, fhLp);

        findingsContainer = new LinearLayout(this);
        findingsContainer.setOrientation(LinearLayout.VERTICAL);
        body.addView(findingsContainer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
        // Run an initial scan automatically when user opens Security Shield!
        startScan();
    }

    private TextView addStatCol(LinearLayout parent, String label) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);

        TextView val = new TextView(this);
        val.setText("--");
        val.setTextColor(Color.parseColor("#F0F0F0"));
        val.setTextSize(19f);
        val.setTypeface(null, android.graphics.Typeface.BOLD);
        col.addView(val);

        TextView lbl = new TextView(this);
        lbl.setText(label);
        lbl.setTextColor(Color.parseColor("#A3A3A3"));
        lbl.setTextSize(9.5f);
        lbl.setTypeface(null, android.graphics.Typeface.BOLD);
        col.addView(lbl);

        parent.addView(col, lp);
        return val;
    }

    private void startScan() {
        if (scanning) return;
        scanning = true;
        findingsContainer.removeAllViews();
        btnScan.setEnabled(false);
        btnScan.setText("Scanning...");
        tvHeadline.setText("Scanning Device...");
        tvSubline.setText("Checking installed apps, permissions, disguised APKs & files...");
        shieldView.setState(ShieldView.STATE_SCANNING);

        new Thread(new Runnable() {
            @Override public void run() {
                final SecurityScanner.Report report = SecurityScanner.scan(SecurityActivity.this);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        renderReport(report);
                    }
                });
            }
        }).start();
    }

    private void renderReport(SecurityScanner.Report report) {
        scanning = false;
        btnScan.setEnabled(true);
        btnScan.setText("Scan Again");

        tvAppsCount.setText(String.valueOf(report.appsScanned));
        tvFilesCount.setText(String.valueOf(report.filesScanned));
        int totalRisks = report.highRiskCount + report.mediumRiskCount;
        tvRisksCount.setText(String.valueOf(totalRisks));

        if (report.highRiskCount > 0) {
            shieldView.setState(ShieldView.STATE_DANGER);
            tvHeadline.setText(report.highRiskCount + " High-Risk Item(s)");
            tvHeadline.setTextColor(Color.parseColor("#EF5350"));
            tvSubline.setText("Review and remove suspicious apps or disguised files below.");
            tvRisksCount.setTextColor(Color.parseColor("#EF5350"));
        } else if (report.mediumRiskCount > 0) {
            shieldView.setState(ShieldView.STATE_WARN);
            tvHeadline.setText("Minor Warnings Found");
            tvHeadline.setTextColor(Color.parseColor("#FFA726"));
            tvSubline.setText("No high-risk malware patterns, only permissions/files to review.");
            tvRisksCount.setTextColor(Color.parseColor("#FFA726"));
        } else {
            shieldView.setState(ShieldView.STATE_SAFE);
            tvHeadline.setText("Device Protected");
            tvHeadline.setTextColor(Color.parseColor("#4CAF50"));
            tvSubline.setText("No spyware patterns, hidden APKs, or suspicious files detected.");
            tvRisksCount.setTextColor(Color.parseColor("#4CAF50"));
        }

        float d = getResources().getDisplayMetrics().density;
        if (report.findings.isEmpty()) {
            TextView okRow = new TextView(this);
            okRow.setText("All " + report.appsScanned + " user apps & " + report.filesScanned + " storage files passed heuristic checks.");
            okRow.setTextColor(Color.parseColor("#EAEAEA"));
            okRow.setTextSize(13f);
            okRow.setBackgroundResource(R.drawable.card_bg);
            okRow.setPadding((int) (14 * d), (int) (14 * d), (int) (14 * d), (int) (14 * d));
            findingsContainer.addView(okRow);
            return;
        }

        for (final SecurityScanner.Finding f : report.findings) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackgroundResource(R.drawable.card_bg);
            card.setPadding((int) (12 * d), (int) (12 * d), (int) (12 * d), (int) (12 * d));
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cLp.setMargins(0, 0, 0, (int) (8 * d));

            View bar = new View(this);
            bar.setBackgroundColor(Color.parseColor(f.isHighRisk ? "#EF5350" : "#FFA726"));
            card.addView(bar, new LinearLayout.LayoutParams((int) (5 * d), (int) (46 * d)));

            LinearLayout txt = new LinearLayout(this);
            txt.setOrientation(LinearLayout.VERTICAL);
            txt.setPadding((int) (12 * d), 0, (int) (8 * d), 0);

            TextView t = new TextView(this);
            t.setText(f.title);
            t.setTextColor(Color.parseColor("#F0F0F0"));
            t.setTextSize(13.5f);
            t.setTypeface(null, android.graphics.Typeface.BOLD);
            txt.addView(t);

            TextView det = new TextView(this);
            det.setText(f.detail);
            det.setTextColor(Color.parseColor("#A3A3A3"));
            det.setTextSize(11.5f);
            txt.addView(det);

            card.addView(txt, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            if (f.packageName != null) {
                Button act = new Button(this);
                act.setText("Inspect");
                act.setAllCaps(false);
                act.setTextColor(Color.WHITE);
                act.setTextSize(11.5f);
                act.setBackgroundResource(f.isHighRisk ? R.drawable.btn_danger : R.drawable.btn_warn);
                act.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        try {
                            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            i.setData(Uri.parse("package:" + f.packageName));
                            startActivity(i);
                        } catch (Exception e) {
                            Toast.makeText(SecurityActivity.this, "Cannot open app info", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                card.addView(act, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, (int) (34 * d)));
            } else if (f.file != null) {
                Button act = new Button(this);
                act.setText("Delete");
                act.setAllCaps(false);
                act.setTextColor(Color.WHITE);
                act.setTextSize(11.5f);
                act.setBackgroundResource(R.drawable.btn_danger);
                act.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        new AlertDialog.Builder(SecurityActivity.this)
                                .setTitle("Delete Suspicious File?")
                                .setMessage(f.file.getName())
                                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dialog, int which) {
                                        if (f.file.delete()) {
                                            Toast.makeText(SecurityActivity.this, "File deleted!", Toast.LENGTH_SHORT).show();
                                            startScan();
                                        } else {
                                            Toast.makeText(SecurityActivity.this, "Delete failed.", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
                });
                card.addView(act, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, (int) (34 * d)));
            }

            findingsContainer.addView(card, cLp);
        }
    }

    @Override
    protected void onDestroy() {
        if (shieldView != null) shieldView.stopAnim();
        super.onDestroy();
    }

    private static class ShieldView extends View {
        static final int STATE_SCANNING = 0;
        static final int STATE_SAFE = 1;
        static final int STATE_WARN = 2;
        static final int STATE_DANGER = 3;

        private int state = STATE_SCANNING;
        private float pulse = 0f;
        private ValueAnimator anim;

        private final Paint shieldFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shieldStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint radarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path shieldPath = new Path();

        ShieldView(Context ctx) {
            super(ctx);
            float d = ctx.getResources().getDisplayMetrics().density;
            shieldFill.setStyle(Paint.Style.FILL);
            shieldStroke.setStyle(Paint.Style.STROKE);
            shieldStroke.setStrokeWidth(4f * d);
            radarPaint.setStyle(Paint.Style.STROKE);
            radarPaint.setStrokeWidth(2.5f * d);
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeWidth(5f * d);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);
            iconPaint.setColor(Color.parseColor("#F0F0F0"));

            anim = ValueAnimator.ofFloat(0f, 1f);
            anim.setDuration(1400);
            anim.setInterpolator(new LinearInterpolator());
            anim.setRepeatCount(ValueAnimator.INFINITE);
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator animation) {
                    pulse = (Float) animation.getAnimatedValue();
                    invalidate();
                }
            });
            anim.start();
        }

        void setState(int s) {
            this.state = s;
            invalidate();
        }

        void stopAnim() {
            if (anim != null) anim.cancel();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float cx = w / 2f;
            float cy = h / 2f;

            int topColor;
            int botColor;
            int rimColor;
            if (state == STATE_SAFE) {
                topColor = Color.parseColor("#66BB6A");
                botColor = Color.parseColor("#2E7D32");
                rimColor = Color.parseColor("#A5D6A7");
            } else if (state == STATE_WARN) {
                topColor = Color.parseColor("#FFB74D");
                botColor = Color.parseColor("#E65100");
                rimColor = Color.parseColor("#FFE0B2");
            } else if (state == STATE_DANGER) {
                topColor = Color.parseColor("#EF5350");
                botColor = Color.parseColor("#B71C1C");
                rimColor = Color.parseColor("#FFCDD2");
            } else {
                topColor = Color.parseColor("#FF8A00");
                botColor = Color.parseColor("#E8431B");
                rimColor = Color.parseColor("#FFD2B5");
            }

            // Show subtle pulse ring ONLY while actively scanning (no static overlapping circle!)
            if (state == STATE_SCANNING) {
                float r = (w * 0.30f) + pulse * (w * 0.19f);
                radarPaint.setColor(topColor);
                radarPaint.setAlpha((int) ((1f - pulse) * 140));
                canvas.drawCircle(cx, cy, r, radarPaint);
            }

            // Symmetrical Shield shape
            float sw = w * 0.34f;
            float top = h * 0.11f;
            float shoulder = top + h * 0.11f;
            float mid = h * 0.49f;
            float bot = h * 0.89f;

            shieldPath.reset();
            shieldPath.moveTo(cx, top);
            shieldPath.lineTo(cx + sw, shoulder);
            shieldPath.lineTo(cx + sw, mid);
            shieldPath.cubicTo(cx + sw, h * 0.72f, cx + sw * 0.55f, h * 0.83f, cx, bot);
            shieldPath.cubicTo(cx - sw * 0.55f, h * 0.83f, cx - sw, h * 0.72f, cx - sw, mid);
            shieldPath.lineTo(cx - sw, shoulder);
            shieldPath.close();

            // Rich diagonal gradient fill inside the shield
            android.graphics.LinearGradient grad = new android.graphics.LinearGradient(
                    cx - sw, top, cx + sw, bot, topColor, botColor, android.graphics.Shader.TileMode.CLAMP);
            shieldFill.setShader(grad);
            canvas.drawPath(shieldPath, shieldFill);
            shieldFill.setShader(null);

            // Subtle right-half two-tone sheen for pro depth
            canvas.save();
            canvas.clipPath(shieldPath);
            shieldFill.setColor(Color.argb(34, 0, 0, 0));
            canvas.drawRect(cx, top, cx + sw + 10f, bot + 10f, shieldFill);
            canvas.restore();

            // Crisp thin rim stroke
            shieldStroke.setColor(rimColor);
            shieldStroke.setAlpha(150);
            shieldStroke.setStrokeWidth(getResources().getDisplayMetrics().density * 2f);
            canvas.drawPath(shieldPath, shieldStroke);

            // Crisp white center icon
            float d = getResources().getDisplayMetrics().density;
            iconPaint.setColor(Color.WHITE);
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeWidth(6.5f * d);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setStrokeJoin(Paint.Join.ROUND);

            if (state == STATE_SAFE) {
                canvas.drawLine(cx - w * 0.13f, cy + h * 0.01f, cx - w * 0.03f, cy + h * 0.11f, iconPaint);
                canvas.drawLine(cx - w * 0.03f, cy + h * 0.11f, cx + w * 0.14f, cy - h * 0.08f, iconPaint);
            } else if (state == STATE_WARN || state == STATE_DANGER) {
                canvas.drawLine(cx, cy - h * 0.14f, cx, cy + h * 0.05f, iconPaint);
                Paint dotP = new Paint(Paint.ANTI_ALIAS_FLAG);
                dotP.setColor(Color.WHITE);
                dotP.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy + h * 0.16f, 4.2f * d, dotP);
            } else {
                float sy = top + h * 0.18f + (pulse * h * 0.42f);
                iconPaint.setStrokeWidth(4f * d);
                canvas.drawLine(cx - sw * 0.58f, sy, cx + sw * 0.58f, sy, iconPaint);
            }
        }
    }
}
