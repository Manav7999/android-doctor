package com.androiddoctor.app;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;
import android.os.Vibrator;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {

    private static final int TAB_SCAN = 0;
    private static final int TAB_APPS = 1;
    private static final int TAB_APKS = 2;
    private static final int TAB_TESTS = 3;

    private static final int FILTER_USER = 0;
    private static final int FILTER_BLOAT = 1;
    private static final int FILTER_SYSTEM = 2;

    private static final Set<String> KNOWN_BLOAT_PREFIXES = new HashSet<String>(Arrays.asList(
            "com.coloros.avastofferwall",
            "com.cleanmaster",
            "com.nearme.gamecenter",
            "com.nearme.themespace",
            "com.nearme.statistics",
            "com.oppo.market",
            "com.oppo.operationManual",
            "com.oppo.screenlock.pictorial",
            "com.oppo.usageDump",
            "com.oppoex.afterservice",
            "com.iflytek.speechcloud",
            "com.mediatek.mtklogger",
            "com.criticallog",
            "com.emoji.keyboard.touchpal",
            "com.cootek.smartinputv5",
            "com.facebook.katana",
            "com.facebook.appmanager",
            "com.facebook.services",
            "com.facebook.system",
            "com.miui.analytics",
            "com.miui.msa",
            "com.duokan",
            "com.android.dreams.",
            "com.google.android.music",
            "com.google.android.feedback"
    ));

    private int currentTab = TAB_SCAN;
    private int currentAppFilter = FILTER_USER;
    private boolean isLightTheme = false;

    private View tabScan, tabApps, tabApks, tabTests;
    private View navScan, navApps, navApks, navTests;
    private ImageView navScanIcon, navAppsIcon, navApksIcon, navTestsIcon;
    private TextView navScanText, navAppsText, navApksText, navTestsText;
    private Button btnHeaderAction;
    private TextView tvHeaderSub;

    // Scan UI
    private ScoreRingView scoreRing;
    private TextView tvScoreLabel, tvDeviceLine, tvIssueSummary;
    private TextView tvStatRam, tvStatStorage, tvStatBattery;
    private LiquidCardView liquidRam, liquidStorage, liquidBattery, liquidJunk;
    private TextView tvJunkStatus;
    private Button btnCleanJunk;
    private JunkScanner.JunkReport lastJunkReport;
    private ListView listIssues;
    private ListView listIssuesPreview;
    private View diagnosticsSheet;
    private final List<DiagnosticIssue> issues = new ArrayList<DiagnosticIssue>();
    private IssueAdapter issueAdapter;

    // Apps UI
    private Button btnFilterUser, btnFilterBloat, btnFilterSystem;
    private TextView tvAppsSummary;
    private ListView listApps;
    private SkeletonView skeletonApps;
    private final List<AppEntry> allApps = new ArrayList<AppEntry>();
    private final List<AppEntry> filteredApps = new ArrayList<AppEntry>();
    private AppAdapter appAdapter;

    // APKs UI
    private TextView tvApkSummary, tvApkEmpty;
    private ListView listApks;
    private SkeletonView skeletonApks;
    private final List<ApkEntry> apkList = new ArrayList<ApkEntry>();
    private ApkAdapter apkAdapter;

    // Tests UI
    private TextView tvSensorsInfo;
    private Button btnCleanSpeaker;
    private Button btnCopyReport;
    private Button btnShareReport;
    private Button btnTestTorch;
    private Button btnAppLang;
    private boolean torchOn = false;
    private int appLangIdx = 0;
    private final String[] appLangNames = new String[] { "Hinglish", "English", "हिन्दी" };
    private String lastReportText = "";
    private final SpeakerCleaner speakerCleaner = new SpeakerCleaner();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        isLightTheme = getSharedPreferences("ad_prefs", MODE_PRIVATE).getBoolean("light_theme", false);
        setContentView(R.layout.activity_main);

        bindViews();
        if (isLightTheme) {
            applyLightThemeRecursive(findViewById(android.R.id.content));
        }
        setupListeners();

        issueAdapter = new IssueAdapter();
        listIssues.setAdapter(issueAdapter);
        if (listIssuesPreview != null) {
            listIssuesPreview.setAdapter(issueAdapter);
            listIssuesPreview.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
                @Override public void onScrollStateChanged(android.widget.AbsListView view, int scrollState) {}
                @Override public void onScroll(android.widget.AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                    if (firstVisibleItem >= 1 && diagnosticsSheet != null && diagnosticsSheet.getVisibility() != View.VISIBLE) {
                        openDiagnosticsSheet();
                    }
                }
            });
        }

        appAdapter = new AppAdapter();
        listApps.setAdapter(appAdapter);

        apkAdapter = new ApkAdapter();
        listApks.setAdapter(apkAdapter);

        switchTab(TAB_SCAN);
        loadAppsAsync();
        runFullScan();
        loadHardwareReport();
        handleIncomingIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("ad_prefs", MODE_PRIVATE);
            int savedLang = prefs.getInt("lang_idx", 0);
            if (savedLang != appLangIdx && savedLang >= 0 && savedLang < appLangNames.length) {
                appLangIdx = savedLang;
                applyAppLangLabels();
            }
            boolean nowLight = prefs.getBoolean("light_theme", false);
            if (nowLight != isLightTheme) {
                recreate();
            }
        } catch (Throwable ignored) {}
    }

    private void applyLightThemeRecursive(View v) {
        if (v == null) return;
        if (Build.VERSION.SDK_INT >= 21) {
            try {
                getWindow().setStatusBarColor(Color.parseColor("#FFFFFF"));
                getWindow().setNavigationBarColor(Color.parseColor("#FFFFFF"));
            } catch (Throwable ignored) {}
        }
        if (v instanceof ScoreRingView) {
            ((ScoreRingView) v).setLightMode(true);
            return;
        }
        if (v instanceof LiquidCardView) {
            ((LiquidCardView) v).setLightMode(true);
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyLightThemeOnLiquidChild(vg.getChildAt(i));
            }
            return;
        }

        Drawable bg = v.getBackground();
        if (bg instanceof android.graphics.drawable.ColorDrawable) {
            int c = ((android.graphics.drawable.ColorDrawable) bg).getColor();
            if (c == Color.parseColor("#0D0D0D")) v.setBackgroundColor(Color.parseColor("#F4F4F6"));
            else if (c == Color.parseColor("#111111")) v.setBackgroundColor(Color.parseColor("#FFFFFF"));
            else if (c == Color.parseColor("#1A1A1A") || c == Color.parseColor("#222222")) {
                v.setBackgroundColor(Color.parseColor("#E2E2E8"));
            }
        }
        int id = v.getId();
        if (id == R.id.btnHeaderMenu && v instanceof ImageView) {
            ((ImageView) v).setColorFilter(Color.parseColor("#111111"));
        } else if (id == R.id.btnCloseDiagnostics && v instanceof ImageView) {
            ((ImageView) v).setColorFilter(Color.parseColor("#111111"));
        } else if (id == R.id.btnHeaderAction || id == R.id.btnOpenDev || id == R.id.btnOpenStorage
                || id == R.id.btnOpenSecurity || id == R.id.btnOpenDate || id == R.id.btnTestScreen
                || id == R.id.btnTestTouch || id == R.id.btnTestTorch || id == R.id.btnPrivacyAudit
                || id == R.id.btnPowerMode || id == R.id.btnAppLang || id == R.id.btnShareReport) {
            v.setBackgroundResource(R.drawable.btn_dark_light);
            if (v instanceof TextView) ((TextView) v).setTextColor(Color.parseColor("#111111"));
        }

        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            int tc = tv.getCurrentTextColor();
            boolean insideEmber = (id == R.id.btnHeroSecurity || id == R.id.btnCleanSpeaker
                    || id == R.id.btnSecurityScan || id == R.id.btnNetworkDoctor
                    || id == R.id.btnLargeFiles || id == R.id.btnCopyReport
                    || id == R.id.btnTestVibrate || id == R.id.btnTestSpeaker
                    || id == R.id.btnFilterUser || id == R.id.btnFilterBloat || id == R.id.btnFilterSystem);
            if (!insideEmber) {
                if (tc == Color.WHITE || tc == Color.parseColor("#FFFFFF") || tc == Color.parseColor("#F2F2F7") || tc == Color.parseColor("#E5E5EA")) {
                    if (id != R.id.btnOpenDiagnostics) {
                        tv.setTextColor(Color.parseColor("#111111"));
                    }
                } else if (tc == Color.parseColor("#8E8E93")) {
                    tv.setTextColor(Color.parseColor("#66666E"));
                }
            }
        }

        if (v instanceof ViewGroup && id != R.id.btnHeroSecurity && id != R.id.btnOpenDiagnostics) {
            ViewGroup vg = (ViewGroup) v;
            if (v.getBackground() != null && !(v.getBackground() instanceof android.graphics.drawable.ColorDrawable)) {
                if (id == View.NO_ID) {
                    if (v.getPaddingLeft() > 0) {
                        v.setBackgroundResource(R.drawable.card_bg_light);
                    }
                }
            }
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyLightThemeRecursive(vg.getChildAt(i));
            }
        }
        if (id == R.id.btnOpenDiagnostics) {
            v.setBackgroundResource(R.drawable.btn_diag_realism);
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View ch = vg.getChildAt(i);
                    if (ch instanceof TextView) ((TextView) ch).setTextColor(Color.parseColor("#FFFFFF"));
                }
            }
        }
    }

    private void applyLightThemeOnLiquidChild(View v) {
        if (v == null) return;
        if (v instanceof TextView && !(v instanceof Button)) {
            TextView tv = (TextView) v;
            int tc = tv.getCurrentTextColor();
            if (tc == Color.parseColor("#DBEAFE")) {
                tv.setTextColor(Color.parseColor("#1D4ED8"));
            } else if (tc == Color.WHITE || tc == Color.parseColor("#FFFFFF")) {
                tv.setTextColor(Color.parseColor("#111111"));
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyLightThemeOnLiquidChild(vg.getChildAt(i));
            }
        }
    }

    @Override
    protected void onDestroy() {
        speakerCleaner.stop();
        toggleTorchOffQuietly();
        super.onDestroy();
    }

    private void bindViews() {
        tabScan = findViewById(R.id.tabScan);
        tabApps = findViewById(R.id.tabApps);
        tabApks = findViewById(R.id.tabApks);
        tabTests = findViewById(R.id.tabTests);

        navScan = findViewById(R.id.navScan);
        navApps = findViewById(R.id.navApps);
        navApks = findViewById(R.id.navApks);
        navTests = findViewById(R.id.navTests);

        navScanIcon = (ImageView) findViewById(R.id.navScanIcon);
        navAppsIcon = (ImageView) findViewById(R.id.navAppsIcon);
        navApksIcon = (ImageView) findViewById(R.id.navApksIcon);
        navTestsIcon = (ImageView) findViewById(R.id.navTestsIcon);

        navScanText = (TextView) findViewById(R.id.navScanText);
        navAppsText = (TextView) findViewById(R.id.navAppsText);
        navApksText = (TextView) findViewById(R.id.navApksText);
        navTestsText = (TextView) findViewById(R.id.navTestsText);

        btnHeaderAction = (Button) findViewById(R.id.btnHeaderAction);
        tvHeaderSub = (TextView) findViewById(R.id.tvHeaderSub);

        scoreRing = (ScoreRingView) findViewById(R.id.scoreRing);
        tvScoreLabel = (TextView) findViewById(R.id.tvScoreLabel);
        tvDeviceLine = (TextView) findViewById(R.id.tvDeviceLine);
        tvIssueSummary = (TextView) findViewById(R.id.tvIssueSummary);
        tvStatRam = (TextView) findViewById(R.id.tvStatRam);
        tvStatStorage = (TextView) findViewById(R.id.tvStatStorage);
        tvStatBattery = (TextView) findViewById(R.id.tvStatBattery);
        liquidRam = (LiquidCardView) findViewById(R.id.liquidRam);
        liquidStorage = (LiquidCardView) findViewById(R.id.liquidStorage);
        liquidBattery = (LiquidCardView) findViewById(R.id.liquidBattery);
        liquidJunk = (LiquidCardView) findViewById(R.id.liquidJunk);
        tvJunkStatus = (TextView) findViewById(R.id.tvJunkStatus);
        btnCleanJunk = (Button) findViewById(R.id.btnCleanJunk);
        listIssues = (ListView) findViewById(R.id.listIssues);
        listIssuesPreview = (ListView) findViewById(R.id.listIssuesPreview);
        diagnosticsSheet = findViewById(R.id.diagnosticsSheet);

        btnFilterUser = (Button) findViewById(R.id.btnFilterUser);
        btnFilterBloat = (Button) findViewById(R.id.btnFilterBloat);
        btnFilterSystem = (Button) findViewById(R.id.btnFilterSystem);
        tvAppsSummary = (TextView) findViewById(R.id.tvAppsSummary);
        listApps = (ListView) findViewById(R.id.listApps);
        skeletonApps = (SkeletonView) findViewById(R.id.skeletonApps);
        if (skeletonApps != null) skeletonApps.setRowCount(6);

        tvApkSummary = (TextView) findViewById(R.id.tvApkSummary);
        tvApkEmpty = (TextView) findViewById(R.id.tvApkEmpty);
        listApks = (ListView) findViewById(R.id.listApks);
        skeletonApks = (SkeletonView) findViewById(R.id.skeletonApks);
        if (skeletonApks != null) skeletonApks.setRowCount(4);

        tvSensorsInfo = (TextView) findViewById(R.id.tvSensorsInfo);
        btnCleanSpeaker = (Button) findViewById(R.id.btnCleanSpeaker);
        btnCopyReport = (Button) findViewById(R.id.btnCopyReport);
        btnShareReport = (Button) findViewById(R.id.btnShareReport);
        btnTestTorch = (Button) findViewById(R.id.btnTestTorch);
        btnAppLang = (Button) findViewById(R.id.btnAppLang);
        try {
            appLangIdx = getSharedPreferences("ad_prefs", MODE_PRIVATE).getInt("lang_idx", 0);
        } catch (Throwable ignored) {}
        applyAppLangLabels();
        requestStorageIfNeeded();
    }

    private void requestStorageIfNeeded() {
        if (Build.VERSION.SDK_INT >= 23 && Build.VERSION.SDK_INT <= 32) {
            try {
                if (checkSelfPermission("android.permission.READ_EXTERNAL_STORAGE") != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[] {
                            "android.permission.READ_EXTERNAL_STORAGE",
                            "android.permission.WRITE_EXTERNAL_STORAGE"
                    }, 101);
                }
            } catch (Throwable ignored) {}
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            scanApks();
            runFullScan();
        }
    }

    private void setupListeners() {
        navScan.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchTab(TAB_SCAN); }
        });
        navApps.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchTab(TAB_APPS); }
        });
        navApks.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchTab(TAB_APKS); }
        });
        navTests.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { switchTab(TAB_TESTS); }
        });

        btnHeaderAction.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (currentTab == TAB_SCAN) {
                    runFullScan(true);
                } else if (currentTab == TAB_APPS) {
                    loadAppsAsync();
                } else if (currentTab == TAB_APKS) {
                    scanApks();
                } else {
                    loadHardwareReport();
                }
            }
        });

        btnFilterUser.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { setAppFilter(FILTER_USER); }
        });
        btnFilterBloat.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { setAppFilter(FILTER_BLOAT); }
        });
        btnFilterSystem.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { setAppFilter(FILTER_SYSTEM); }
        });

        findViewById(R.id.btnTestVibrate).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                    if (vib != null && vib.hasVibrator()) {
                        vib.vibrate(400);
                        Toast.makeText(MainActivity.this, "Vibrating...", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "No vibrator detected.", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Vibrate error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        findViewById(R.id.btnTestSpeaker).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 350);
                    Toast.makeText(MainActivity.this, "Playing speaker test tone...", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Audio error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        findViewById(R.id.btnTestScreen).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ScreenTestActivity.class));
            }
        });

        btnCleanSpeaker.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (speakerCleaner.isRunning()) {
                    speakerCleaner.stop();
                    btnCleanSpeaker.setText("Speaker Dust / Water Cleaner (165Hz, 10s)");
                    return;
                }
                btnCleanSpeaker.setText("Cleaning Speaker... 10s (Tap to Stop)");
                Toast.makeText(MainActivity.this, "Phone ko speaker side neeche rakho!", Toast.LENGTH_LONG).show();
                speakerCleaner.start(MainActivity.this, 10, new SpeakerCleaner.Callback() {
                    @Override public void onProgress(final int secondsLeft) {
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                if (speakerCleaner.isRunning()) {
                                    btnCleanSpeaker.setText("Cleaning Speaker... " + secondsLeft + "s (Tap to Stop)");
                                }
                            }
                        });
                    }
                    @Override public void onFinished() {
                        runOnUiThread(new Runnable() {
                            @Override public void run() {
                                btnCleanSpeaker.setText("Speaker Dust / Water Cleaner (165Hz, 10s)");
                                Toast.makeText(MainActivity.this, "Speaker cleaning complete!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                });
            }
        });

        findViewById(R.id.btnOpenDev).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { safeOpenSettings(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS); }
        });
        findViewById(R.id.btnOpenStorage).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { safeOpenSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS); }
        });
        findViewById(R.id.btnOpenSecurity).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { safeOpenSettings(Settings.ACTION_SECURITY_SETTINGS); }
        });
        findViewById(R.id.btnOpenDate).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { safeOpenSettings(Settings.ACTION_DATE_SETTINGS); }
        });

        btnCleanJunk.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showJunkCleanDialog();
            }
        });

        View openDiag = findViewById(R.id.btnOpenDiagnostics);
        if (openDiag != null) {
            openDiag.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { openDiagnosticsSheet(); }
            });
        }
        View closeDiag = findViewById(R.id.btnCloseDiagnostics);
        if (closeDiag != null) {
            closeDiag.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { closeDiagnosticsSheet(); }
            });
        }
        View handleDiag = findViewById(R.id.sheetHandle);
        if (handleDiag != null) {
            handleDiag.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { closeDiagnosticsSheet(); }
            });
        }
        View headerDiag = findViewById(R.id.diagnosticsHeader);
        if (headerDiag != null) {
            headerDiag.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { closeDiagnosticsSheet(); }
            });
        }

        View headerMenu = findViewById(R.id.btnHeaderMenu);
        if (headerMenu != null) {
            headerMenu.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                }
            });
        }

        btnCopyReport.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null && lastReportText.length() > 0) {
                        cm.setPrimaryClip(ClipData.newPlainText("Android Doctor Report", lastReportText));
                        Toast.makeText(MainActivity.this, "Full report copied to clipboard!", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Copy failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnShareReport.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_SUBJECT, "Android Doctor Diagnostic Report");
                    send.putExtra(Intent.EXTRA_TEXT, lastReportText);
                    startActivity(Intent.createChooser(send, "Share Report via"));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Share failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        findViewById(R.id.btnTestTouch).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, TouchTestActivity.class));
            }
        });

        btnTestTorch.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                toggleTorch();
            }
        });

        findViewById(R.id.btnSecurityScan).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SecurityActivity.class));
            }
        });

        View heroSec = findViewById(R.id.btnHeroSecurity);
        if (heroSec != null) {
            heroSec.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    runFullScan(true);
                }
            });
        }

        findViewById(R.id.btnNetworkDoctor).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                runNetworkDoctorDialog();
            }
        });

        findViewById(R.id.btnLargeFiles).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                runLargeFilesDialog();
            }
        });

        findViewById(R.id.btnPrivacyAudit).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                runPrivacyAuditDialog();
            }
        });

        findViewById(R.id.btnPowerMode).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                showPowerModeDialog();
            }
        });

        btnAppLang.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Select Language")
                        .setItems(appLangNames, new DialogInterface.OnClickListener() {
                            @Override public void onClick(DialogInterface dialog, int which) {
                                appLangIdx = which;
                                try {
                                    getSharedPreferences("ad_prefs", MODE_PRIVATE).edit().putInt("lang_idx", which).apply();
                                } catch (Throwable ignored) {}
                                applyAppLangLabels();
                            }
                        })
                        .show();
            }
        });
    }

    private void openDiagnosticsSheet() {
        if (diagnosticsSheet == null) return;
        float h = getResources().getDisplayMetrics().heightPixels;
        diagnosticsSheet.setTranslationY(h);
        diagnosticsSheet.setVisibility(View.VISIBLE);
        diagnosticsSheet.animate()
                .translationY(0f)
                .setDuration(280)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }

    private void closeDiagnosticsSheet() {
        if (diagnosticsSheet == null || diagnosticsSheet.getVisibility() != View.VISIBLE) return;
        float h = getResources().getDisplayMetrics().heightPixels;
        diagnosticsSheet.animate()
                .translationY(h)
                .setDuration(230)
                .setInterpolator(new android.view.animation.AccelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override public void run() {
                        diagnosticsSheet.setVisibility(View.GONE);
                        diagnosticsSheet.setTranslationY(0f);
                        if (listIssuesPreview != null) {
                            listIssuesPreview.setSelection(0);
                        }
                    }
                })
                .start();
    }

    @Override
    public void onBackPressed() {
        if (diagnosticsSheet != null && diagnosticsSheet.getVisibility() == View.VISIBLE) {
            closeDiagnosticsSheet();
            return;
        }
        super.onBackPressed();
    }

    private void switchTab(int tab) {
        if (diagnosticsSheet != null && diagnosticsSheet.getVisibility() == View.VISIBLE) {
            closeDiagnosticsSheet();
        }
        currentTab = tab;
        tabScan.setVisibility(tab == TAB_SCAN ? View.VISIBLE : View.GONE);
        tabApps.setVisibility(tab == TAB_APPS ? View.VISIBLE : View.GONE);
        tabApks.setVisibility(tab == TAB_APKS ? View.VISIBLE : View.GONE);
        tabTests.setVisibility(tab == TAB_TESTS ? View.VISIBLE : View.GONE);

        int activeColor = Color.parseColor("#3B82F6");
        int inactiveColor = Color.parseColor("#8E8E93");

        navScanText.setTextColor(tab == TAB_SCAN ? activeColor : inactiveColor);
        navAppsText.setTextColor(tab == TAB_APPS ? activeColor : inactiveColor);
        navApksText.setTextColor(tab == TAB_APKS ? activeColor : inactiveColor);
        navTestsText.setTextColor(tab == TAB_TESTS ? activeColor : inactiveColor);

        navScanIcon.setColorFilter(tab == TAB_SCAN ? activeColor : inactiveColor);
        navAppsIcon.setColorFilter(tab == TAB_APPS ? activeColor : inactiveColor);
        navApksIcon.setColorFilter(tab == TAB_APKS ? activeColor : inactiveColor);
        navTestsIcon.setColorFilter(tab == TAB_TESTS ? activeColor : inactiveColor);

        navScanIcon.setBackgroundResource(tab == TAB_SCAN ? (isLightTheme ? R.drawable.nav_icon_pill_light : R.drawable.nav_icon_pill) : android.R.color.transparent);
        navAppsIcon.setBackgroundResource(tab == TAB_APPS ? (isLightTheme ? R.drawable.nav_icon_pill_light : R.drawable.nav_icon_pill) : android.R.color.transparent);
        navApksIcon.setBackgroundResource(tab == TAB_APKS ? (isLightTheme ? R.drawable.nav_icon_pill_light : R.drawable.nav_icon_pill) : android.R.color.transparent);
        navTestsIcon.setBackgroundResource(tab == TAB_TESTS ? (isLightTheme ? R.drawable.nav_icon_pill_light : R.drawable.nav_icon_pill) : android.R.color.transparent);

        if (tab == TAB_SCAN) {
            btnHeaderAction.setVisibility(View.GONE);
            tvHeaderSub.setText("Real-time Device Diagnostics");
        } else if (tab == TAB_APPS) {
            btnHeaderAction.setVisibility(View.VISIBLE);
            btnHeaderAction.setText("Refresh");
            tvHeaderSub.setText("Manage Apps & Known Bloatware");
        } else if (tab == TAB_APKS) {
            btnHeaderAction.setVisibility(View.VISIBLE);
            btnHeaderAction.setText("Rescan");
            tvHeaderSub.setText("APK Compatibility & Cleanup");
        } else {
            btnHeaderAction.setVisibility(View.VISIBLE);
            btnHeaderAction.setText("Reload");
            tvHeaderSub.setText("Hardware Tests & Sensors");
        }
    }

    private void runFullScan() {
        runFullScan(false);
    }

    private void runFullScan(final boolean showPopup) {
        issues.clear();
        int score = 100;

        String abi = (Build.SUPPORTED_ABIS != null && Build.SUPPORTED_ABIS.length > 0)
                ? Build.SUPPORTED_ABIS[0] : Build.CPU_ABI;
        tvDeviceLine.setText(Build.MANUFACTURER + " " + Build.MODEL + "  |  Android " +
                Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")  |  " + abi);

        // 1. RAM check
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        long availRamMb = mi.availMem / (1024L * 1024L);
        long totalRamMb = mi.totalMem / (1024L * 1024L);
        int ramFreePct = totalRamMb > 0 ? (int) ((availRamMb * 100L) / totalRamMb) : 50;
        tvStatRam.setText(availRamMb + " MB / " + (totalRamMb / 1024) + "G");
        if (liquidRam != null) liquidRam.setFillPercent(100 - ramFreePct);
        if (ramFreePct < 10) {
            score -= 15;
            issues.add(new DiagnosticIssue(
                    "High RAM Usage (" + ramFreePct + "% free)",
                    "Background apps memory bhar rahe hain. Apps tab se unused apps Force Stop karo.",
                    "Apps",
                    DiagnosticIssue.SEVERITY_CRITICAL,
                    new Runnable() { @Override public void run() { switchTab(TAB_APPS); } }));
        } else if (ramFreePct < 18) {
            score -= 8;
            issues.add(new DiagnosticIssue(
                    "Moderate RAM Pressure (" + ramFreePct + "% free)",
                    "Device smooth rakhne ke liye heavy unused apps band/uninstall karo.",
                    "Apps",
                    DiagnosticIssue.SEVERITY_WARN,
                    new Runnable() { @Override public void run() { switchTab(TAB_APPS); } }));
        } else {
            issues.add(new DiagnosticIssue(
                    "RAM Healthy (" + ramFreePct + "% free)",
                    availRamMb + " MB available out of " + totalRamMb + " MB.",
                    "OK",
                    DiagnosticIssue.SEVERITY_OK,
                    null));
        }

        // 2. Storage check
        StatFs sf = new StatFs(Environment.getDataDirectory().getPath());
        long freeBytes = sf.getAvailableBlocksLong() * sf.getBlockSizeLong();
        long totalBytes = sf.getBlockCountLong() * sf.getBlockSizeLong();
        double freeGb = freeBytes / (1024.0 * 1024.0 * 1024.0);
        double totalGb = totalBytes / (1024.0 * 1024.0 * 1024.0);
        tvStatStorage.setText(String.format(Locale.US, "%.1f / %.0f GB", freeGb, totalGb));
        if (liquidStorage != null && totalGb > 0) {
            liquidStorage.setFillPercent((float) (((totalGb - freeGb) / totalGb) * 100.0));
        }
        if (freeGb < 1.0) {
            score -= 20;
            issues.add(new DiagnosticIssue(
                    "Critical: Very Low Storage",
                    String.format(Locale.US, "Sirf %.2f GB free hai. Storage clean karo taaki apps crash na hon.", freeGb),
                    "Clean",
                    DiagnosticIssue.SEVERITY_CRITICAL,
                    new Runnable() { @Override public void run() { safeOpenSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS); } }));
        } else if (freeGb < 3.0) {
            score -= 10;
            issues.add(new DiagnosticIssue(
                    "Low Storage Warning",
                    String.format(Locale.US, "%.1f GB free bacha hai. Old APKs aur cache clean karo.", freeGb),
                    "Storage",
                    DiagnosticIssue.SEVERITY_WARN,
                    new Runnable() { @Override public void run() { safeOpenSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS); } }));
        } else {
            issues.add(new DiagnosticIssue(
                    "Storage Healthy",
                    String.format(Locale.US, "%.1f GB free space available.", freeGb),
                    "OK",
                    DiagnosticIssue.SEVERITY_OK,
                    null));
        }

        // 3. Battery deep check
        Intent bat = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int batLevel = bat != null ? bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) : -1;
        int batTempTenth = bat != null ? bat.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) : 0;
        int batHealth = bat != null ? bat.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN) : BatteryManager.BATTERY_HEALTH_UNKNOWN;
        int batVolt = bat != null ? bat.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) : 0;
        int batPlug = bat != null ? bat.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) : 0;
        float tempC = batTempTenth / 10.0f;
        tvStatBattery.setText(batLevel + "%  " + String.format(Locale.US, "%.1fC", tempC));
        if (liquidBattery != null && batLevel >= 0) {
            liquidBattery.setFillPercent(batLevel);
        }
        if (batHealth == BatteryManager.BATTERY_HEALTH_DEAD || batHealth == BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE || batHealth == BatteryManager.BATTERY_HEALTH_OVERHEAT) {
            score -= 18;
            issues.add(new DiagnosticIssue(
                    "Battery Hardware Alert (" + batteryHealthLabel(batHealth) + ")",
                    "Voltage: " + batVolt + " mV, Temp: " + tempC + "°C. Charger & battery check karwao.",
                    "Battery",
                    DiagnosticIssue.SEVERITY_CRITICAL,
                    new Runnable() { @Override public void run() { safeOpenSettings(Intent.ACTION_POWER_USAGE_SUMMARY); } }));
        } else if (tempC >= 45.0f) {
            score -= 15;
            issues.add(new DiagnosticIssue(
                    "Battery Overheating (" + tempC + "°C)",
                    "Phone garam hai! Charging hatao aur thodi der rest do.",
                    "Battery",
                    DiagnosticIssue.SEVERITY_CRITICAL,
                    new Runnable() { @Override public void run() { safeOpenSettings(Intent.ACTION_POWER_USAGE_SUMMARY); } }));
        } else if (tempC >= 40.0f) {
            score -= 6;
            issues.add(new DiagnosticIssue(
                    "Battery Warm (" + tempC + "°C)",
                    "Heavy apps ya charging se battery warm hai.",
                    "Battery",
                    DiagnosticIssue.SEVERITY_WARN,
                    new Runnable() { @Override public void run() { safeOpenSettings(Intent.ACTION_POWER_USAGE_SUMMARY); } }));
        } else if (batPlug == BatteryManager.BATTERY_PLUGGED_USB && batLevel >= 0 && batLevel < 50) {
            issues.add(new DiagnosticIssue(
                    "Slow USB Charging (" + batLevel + "%)",
                    "PC/USB port slow charge karta hai. Fast charge ke liye wall adapter use karo.",
                    "OK",
                    DiagnosticIssue.SEVERITY_OK,
                    null));
        }

        // 3b. Ringer Mode & Volume check
        try {
            AudioManager amCheck = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            if (amCheck != null) {
                int rMode = amCheck.getRingerMode();
                if (rMode == AudioManager.RINGER_MODE_SILENT) {
                    issues.add(new DiagnosticIssue(
                            "Phone is on SILENT Mode",
                            "Calls ki ring nahi bajegi. Sound settings se normal mode par rakho.",
                            "Sound",
                            DiagnosticIssue.SEVERITY_WARN,
                            new Runnable() { @Override public void run() { safeOpenSettings(Settings.ACTION_SOUND_SETTINGS); } }));
                }
            }
        } catch (Exception ignored) {}

        // 3c. Security / USB Debugging / Root check
        try {
            int adbOn = Settings.Global.getInt(getContentResolver(), Settings.Global.ADB_ENABLED, 0);
            if (adbOn == 1) {
                issues.add(new DiagnosticIssue(
                        "USB Debugging (ADB) is ON",
                        "Kaam hone ke baad security ke liye USB Debugging OFF karna safe hota hai.",
                        "Dev",
                        DiagnosticIssue.SEVERITY_WARN,
                        new Runnable() { @Override public void run() { safeOpenSettings(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS); } }));
            }
        } catch (Exception ignored) {}

        if (isDeviceRooted()) {
            issues.add(new DiagnosticIssue(
                    "Root Access Detected (su binary)",
                    "Banking/UPI apps root ki wajah se block ho sakte hain.",
                    "Report",
                    DiagnosticIssue.SEVERITY_WARN,
                    new Runnable() { @Override public void run() { switchTab(TAB_TESTS); } }));
        }

        if (Build.TAGS != null && Build.TAGS.contains("test-keys")) {
            score -= 6;
            issues.add(new DiagnosticIssue(
                    "Unofficial Firmware (test-keys)",
                    "Device custom ya unofficial ROM build par chal raha hai.",
                    "Report",
                    DiagnosticIssue.SEVERITY_WARN,
                    new Runnable() { @Override public void run() { switchTab(TAB_TESTS); } }));
        }

        // 4. Animation scale check
        try {
            float winScale = Settings.Global.getFloat(getContentResolver(), Settings.Global.WINDOW_ANIMATION_SCALE, 1.0f);
            float transScale = Settings.Global.getFloat(getContentResolver(), Settings.Global.TRANSITION_ANIMATION_SCALE, 1.0f);
            if (winScale > 0.5f || transScale > 0.5f) {
                score -= 6;
                issues.add(new DiagnosticIssue(
                        "UI Speed Boost Available (" + winScale + "x)",
                        "Developer Options mein animation scale 0.5x karke phone fast feel hoga.",
                        "Open",
                        DiagnosticIssue.SEVERITY_WARN,
                        new Runnable() { @Override public void run() { safeOpenSettings(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS); } }));
            } else {
                issues.add(new DiagnosticIssue(
                        "Animation Speed Optimized (" + winScale + "x)",
                        "Fast UI transitions already active.",
                        "OK",
                        DiagnosticIssue.SEVERITY_OK,
                        null));
            }
        } catch (Exception ignored) {}

        // 5. Auto Date & Time check
        try {
            int autoTime = Settings.Global.getInt(getContentResolver(), Settings.Global.AUTO_TIME, 1);
            if (autoTime == 0) {
                score -= 10;
                issues.add(new DiagnosticIssue(
                        "Auto Date & Time is OFF",
                        "Galat date/time se SSL errors, Play Store aur WhatsApp fail hote hain.",
                        "Fix",
                        DiagnosticIssue.SEVERITY_WARN,
                        new Runnable() { @Override public void run() { safeOpenSettings(Settings.ACTION_DATE_SETTINGS); } }));
            }
        } catch (Exception ignored) {}

        // 6. Unknown Sources check (Android < 8)
        if (Build.VERSION.SDK_INT < 26) {
            try {
                int unknown = Settings.Secure.getInt(getContentResolver(), Settings.Secure.INSTALL_NON_MARKET_APPS, 0);
                if (unknown == 0) {
                    score -= 6;
                    issues.add(new DiagnosticIssue(
                            "Unknown Sources is OFF",
                            "Third-party APK install karne ke liye Security settings mein Unknown Sources ON karo.",
                            "Enable",
                            DiagnosticIssue.SEVERITY_WARN,
                            new Runnable() { @Override public void run() { safeOpenSettings(Settings.ACTION_SECURITY_SETTINGS); } }));
                }
            } catch (Exception ignored) {}
        }

        // 6b. Device Uptime check (phone hang / lag after many days without restart)
        long uptimeHours = SystemClock.elapsedRealtime() / (1000L * 60L * 60L);
        long uptimeDays = uptimeHours / 24L;
        if (uptimeDays >= 7) {
            score -= 8;
            issues.add(new DiagnosticIssue(
                    "Phone Not Restarted in " + uptimeDays + " Days",
                    "Lambe uptime se RAM fragment aur background lag badhta hai. Ek baar restart karo!",
                    "Tests",
                    DiagnosticIssue.SEVERITY_WARN,
                    new Runnable() { @Override public void run() { switchTab(TAB_TESTS); } }));
        } else {
            issues.add(new DiagnosticIssue(
                    "Uptime Healthy (" + uptimeDays + "d " + (uptimeHours % 24L) + "h)",
                    "Recent restart se system fresh hai.",
                    "OK",
                    DiagnosticIssue.SEVERITY_OK,
                    null));
        }

        // 6c. Media Volume / Speaker check
        try {
            AudioManager audio = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            if (audio != null) {
                int curVol = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
                int maxVol = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                int volPct = maxVol > 0 ? (curVol * 100) / maxVol : 100;
                if (volPct < 60) {
                    issues.add(new DiagnosticIssue(
                            "Low Media Volume (" + volPct + "%)",
                            "Awaaz slow lag rahi hai? Max volume set karo ya Speaker Dust Cleaner chalao.",
                            "Clean",
                            DiagnosticIssue.SEVERITY_WARN,
                            new Runnable() { @Override public void run() { switchTab(TAB_TESTS); } }));
                }
            }
        } catch (Exception ignored) {}

        // 7. Android OS compatibility advisory
        if (Build.VERSION.SDK_INT < 26) {
            score -= 12;
            issues.add(new DiagnosticIssue(
                    "Legacy Android " + Build.VERSION.RELEASE + " Detected",
                    "Is OS par kai naye apps (YouTube, Play Services) support band kar chuke hain. APK Doctor se compatible apps check karo.",
                    "APKs",
                    DiagnosticIssue.SEVERITY_WARN,
                    new Runnable() { @Override public void run() { switchTab(TAB_APKS); } }));
        }

        // 8. Leftover APKs & ColorOS LayerDrawable Bug check (non-blocking async!)
        final int baseScore = score;
        final List<DiagnosticIssue> baseIssues = new ArrayList<DiagnosticIssue>(issues);
        new Thread(new Runnable() {
            @Override public void run() {
                final List<ApkEntry> scanned = collectApkEntries();
                int bugApks = 0;
                long apkBytes = 0;
                for (ApkEntry e : scanned) {
                    apkBytes += e.fileSize;
                    if (e.hasLayerIconBug) bugApks++;
                }
                final int fBugApks = bugApks;
                final long fApkBytes = apkBytes;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        updateApkListUi(scanned, fBugApks);
                        int finalScore = baseScore;
                        issues.clear();
                        issues.addAll(baseIssues);
                        if (fBugApks > 0) {
                            finalScore -= 10;
                            issues.add(new DiagnosticIssue(
                                    fBugApks + " APK(s) with LayerDrawable Bug",
                                    "Older ColorOS/Oppo installers in APKs par bina error dikhaye band ho jate hain. APKs tab dekho.",
                                    "View",
                                    DiagnosticIssue.SEVERITY_CRITICAL,
                                    new Runnable() { @Override public void run() { switchTab(TAB_APKS); } }));
                        }
                        if (!scanned.isEmpty()) {
                            issues.add(new DiagnosticIssue(
                                    scanned.size() + " Leftover APK(s) (" + formatSize(fApkBytes) + ")",
                                    "Install hone ke baad purani APK files delete karke storage bacha sakte ho.",
                                    "Manage",
                                    DiagnosticIssue.SEVERITY_WARN,
                                    new Runnable() { @Override public void run() { switchTab(TAB_APKS); } }));
                        }
                        applyScoreUi(finalScore);
                        issueAdapter.notifyDataSetChanged();
                        if (showPopup) {
                            showScanCompleteDialog(finalScore, scanned.size(), fBugApks);
                        }
                    }
                });
            }
        }).start();

        applyScoreUi(score);
        issueAdapter.notifyDataSetChanged();
        scanJunkAsync();
    }

    private void showScanCompleteDialog(int finalScore, int apkCount, int bugApks) {
        int actionCount = 0;
        for (DiagnosticIssue d : issues) {
            if (d.severity != DiagnosticIssue.SEVERITY_OK) actionCount++;
        }
        String title = actionCount == 0
                ? "Everything Looks Great!"
                : "Scan Complete (" + finalScore + "/100)";
        String msg;
        if (actionCount == 0) {
            msg = "Health Score: " + finalScore + "/100\n\n"
                    + "Your device is healthy, smooth, and running properly.\n"
                    + "• RAM: " + tvStatRam.getText() + "\n"
                    + "• Storage: " + tvStatStorage.getText() + "\n"
                    + "• Battery: " + tvStatBattery.getText();
        } else {
            msg = "Health Score: " + finalScore + "/100\n"
                    + actionCount + " item(s) need attention:\n\n"
                    + "• RAM: " + tvStatRam.getText() + "\n"
                    + "• Storage: " + tvStatStorage.getText() + "\n"
                    + "• Battery: " + tvStatBattery.getText() + "\n"
                    + "• APKs checked: " + apkCount
                    + (bugApks > 0 ? " (" + bugApks + " LayerDrawable bug)" : "");
        }
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(msg)
                .setPositiveButton("Got It", null)
                .show();
    }

    private void applyScoreUi(int rawScore) {
        int score = Math.max(0, Math.min(100, rawScore));
        int scoreColor;
        String label;
        if (score >= 80) {
            scoreColor = Color.parseColor("#4CAF50");
            label = "Good Health";
        } else if (score >= 55) {
            scoreColor = Color.parseColor("#FFA726");
            label = "Needs Attention";
        } else {
            scoreColor = Color.parseColor("#EF5350");
            label = "Action Needed";
        }
        scoreRing.setScore(score, scoreColor);
        tvScoreLabel.setText(label);

        int actionCount = 0;
        for (DiagnosticIssue d : issues) {
            if (d.severity != DiagnosticIssue.SEVERITY_OK) actionCount++;
        }
        tvIssueSummary.setText(actionCount == 0
                ? "No major issues found!"
                : actionCount + " issue(s) need attention");
    }

    private void scanJunkAsync() {
        tvJunkStatus.setText("Scanning temp, logs, thumbs & empty folders...");
        new Thread(new Runnable() {
            @Override public void run() {
                final JunkScanner.JunkReport report = JunkScanner.scan();
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        lastJunkReport = report;
                        int items = report.getTotalItems();
                        if (items == 0) {
                            tvJunkStatus.setText("Clean! No junk found.");
                            btnCleanJunk.setText("Clean");
                            if (liquidJunk != null) liquidJunk.setFillPercent(10);
                        } else {
                            tvJunkStatus.setText(items + " items • " + formatSize(report.getTotalBytes()));
                            btnCleanJunk.setText("Clean Junk");
                            if (liquidJunk != null) liquidJunk.setFillPercent(Math.min(88, 22 + items));
                        }
                    }
                });
            }
        }).start();
    }

    private void showJunkCleanDialog() {
        if (lastJunkReport == null || lastJunkReport.getTotalItems() == 0) {
            scanJunkAsync();
            Toast.makeText(this, "No junk found — rescanning...", Toast.LENGTH_SHORT).show();
            return;
        }
        final JunkScanner.JunkReport r = lastJunkReport;
        String msg = "Safe junk detected (photos, chats & documents untouched):\n\n"
                + "• Temp / Log files: " + r.tempAndLogFiles.size() + " (" + formatSize(r.tempBytes) + ")\n"
                + "• Thumbnail cache: " + r.thumbnailFiles.size() + " (" + formatSize(r.thumbBytes) + ")\n"
                + "• Empty folders: " + r.emptyDirs.size() + "\n"
                + "• Leftover APKs: " + r.leftoverApks.size() + " (" + formatSize(r.apkBytes) + ")";

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("Deep Junk Cleaner")
                .setMessage(msg)
                .setPositiveButton("Clean Safe Junk", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        performJunkClean(r, false);
                    }
                })
                .setNegativeButton("Cancel", null);

        if (!r.leftoverApks.isEmpty()) {
            b.setNeutralButton("Clean + APKs", new DialogInterface.OnClickListener() {
                @Override public void onClick(DialogInterface dialog, int which) {
                    performJunkClean(r, true);
                }
            });
        }
        b.show();
    }

    private void performJunkClean(final JunkScanner.JunkReport report, final boolean deleteApks) {
        tvJunkStatus.setText("Cleaning junk safely...");
        new Thread(new Runnable() {
            @Override public void run() {
                final long freed = JunkScanner.clean(report, deleteApks);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        Toast.makeText(MainActivity.this,
                                "Cleaned! Freed " + formatSize(freed),
                                Toast.LENGTH_LONG).show();
                        scanApks();
                        scanJunkAsync();
                    }
                });
            }
        }).start();
    }

    private void loadAppsAsync() {
        tvAppsSummary.setText("Scanning installed apps...");
        if (skeletonApps != null) {
            skeletonApps.setVisibility(View.VISIBLE);
            listApps.setVisibility(View.GONE);
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                final PackageManager pm = getPackageManager();
                final List<ApplicationInfo> installed = pm.getInstalledApplications(0);
                final List<AppEntry> result = new ArrayList<AppEntry>();

                for (ApplicationInfo ai : installed) {
                    AppEntry e = new AppEntry();
                    e.packageName = ai.packageName;
                    CharSequence lbl = pm.getApplicationLabel(ai);
                    e.label = lbl != null ? lbl.toString() : ai.packageName;
                    e.isSystem = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
                    e.isBloat = isKnownBloat(ai.packageName);
                    try {
                        PackageInfo pi = pm.getPackageInfo(ai.packageName, 0);
                        e.versionName = pi.versionName != null ? pi.versionName : "1.0";
                    } catch (Exception ex) {
                        e.versionName = "";
                    }
                    try {
                        e.icon = pm.getApplicationIcon(ai);
                    } catch (Exception ignored) {}
                    result.add(e);
                }

                Collections.sort(result, new Comparator<AppEntry>() {
                    @Override
                    public int compare(AppEntry a, AppEntry b) {
                        return a.label.compareToIgnoreCase(b.label);
                    }
                });

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        allApps.clear();
                        allApps.addAll(result);
                        applyAppFilter();
                        if (skeletonApps != null) skeletonApps.setVisibility(View.GONE);
                        listApps.setAlpha(0f);
                        listApps.setVisibility(View.VISIBLE);
                        listApps.animate().alpha(1f).setDuration(220).start();
                    }
                });
            }
        }).start();
    }

    private boolean isKnownBloat(String pkg) {
        if (pkg == null) return false;
        for (String prefix : KNOWN_BLOAT_PREFIXES) {
            if (pkg.startsWith(prefix)) return true;
        }
        return false;
    }

    private void setAppFilter(int filter) {
        currentAppFilter = filter;
        btnFilterUser.setBackgroundResource(filter == FILTER_USER ? R.drawable.btn_teal : R.drawable.btn_dark);
        btnFilterBloat.setBackgroundResource(filter == FILTER_BLOAT ? R.drawable.btn_teal : R.drawable.btn_dark);
        btnFilterSystem.setBackgroundResource(filter == FILTER_SYSTEM ? R.drawable.btn_teal : R.drawable.btn_dark);
        applyAppFilter();
    }

    private void applyAppFilter() {
        filteredApps.clear();
        for (AppEntry e : allApps) {
            if (currentAppFilter == FILTER_USER && !e.isSystem) {
                filteredApps.add(e);
            } else if (currentAppFilter == FILTER_BLOAT && e.isBloat) {
                filteredApps.add(e);
            } else if (currentAppFilter == FILTER_SYSTEM && e.isSystem) {
                filteredApps.add(e);
            }
        }
        appAdapter.notifyDataSetChanged();
        tvAppsSummary.setText(filteredApps.size() + " app(s) shown  |  Tap to Clear Cache, Force Stop, or Uninstall");
    }

    private void scanApks() {
        tvApkSummary.setText("Scanning APK files...");
        if (skeletonApks != null) {
            skeletonApks.setVisibility(View.VISIBLE);
            listApks.setVisibility(View.GONE);
            tvApkEmpty.setVisibility(View.GONE);
        }
        new Thread(new Runnable() {
            @Override public void run() {
                final List<ApkEntry> scanned = collectApkEntries();
                int bugs = 0;
                for (ApkEntry e : scanned) {
                    if (e.hasLayerIconBug) bugs++;
                }
                final int fBugs = bugs;
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        updateApkListUi(scanned, fBugs);
                    }
                });
            }
        }).start();
    }

    private List<ApkEntry> collectApkEntries() {
        List<ApkEntry> out = new ArrayList<ApkEntry>();
        List<File> files = new ArrayList<File>();
        collectApks(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), files);
        collectApks(Environment.getExternalStorageDirectory(), files);

        File[] arr = files.toArray(new File[files.size()]);
        Arrays.sort(arr, new Comparator<File>() {
            @Override
            public int compare(File a, File b) {
                return Long.compare(b.lastModified(), a.lastModified());
            }
        });

        for (File f : arr) {
            out.add(inspectApk(f));
        }
        return out;
    }

    private void updateApkListUi(List<ApkEntry> scanned, int bugs) {
        if (skeletonApks != null) skeletonApks.setVisibility(View.GONE);
        apkList.clear();
        apkList.addAll(scanned);
        apkAdapter.notifyDataSetChanged();
        if (apkList.isEmpty()) {
            listApks.setVisibility(View.GONE);
            tvApkEmpty.setVisibility(View.VISIBLE);
            tvApkSummary.setText("0 APK files found.");
        } else {
            listApks.setAlpha(0f);
            listApks.setVisibility(View.VISIBLE);
            listApks.animate().alpha(1f).setDuration(220).start();
            tvApkEmpty.setVisibility(View.GONE);
            tvApkSummary.setText(apkList.size() + " APK(s) found  |  " + bugs + " with LayerDrawable bug");
        }
    }

    private void collectApks(File dir, List<File> out) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return;
        File[] list = dir.listFiles();
        if (list == null) return;
        for (File f : list) {
            if (f.isFile() && f.getName().toLowerCase(Locale.US).endsWith(".apk")) {
                out.add(f);
            }
        }
    }

    private ApkEntry inspectApk(File file) {
        ApkEntry e = new ApkEntry();
        e.file = file;
        e.appName = file.getName();
        e.fileSize = file.length();
        e.valid = false;
        e.hasLayerIconBug = false;

        try {
            PackageManager pm = getPackageManager();
            PackageInfo pi = pm.getPackageArchiveInfo(file.getAbsolutePath(), 0);
            if (pi != null && pi.applicationInfo != null) {
                ApplicationInfo ai = pi.applicationInfo;
                ai.sourceDir = file.getAbsolutePath();
                ai.publicSourceDir = file.getAbsolutePath();
                CharSequence lbl = pm.getApplicationLabel(ai);
                e.appName = lbl != null ? lbl.toString() : file.getName();
                e.packageName = pi.packageName;
                e.versionName = pi.versionName != null ? pi.versionName : "1.0";
                e.valid = true;

                Drawable icon = pm.getApplicationIcon(ai);
                e.icon = icon;
                if (icon != null) {
                    e.iconClassName = icon.getClass().getSimpleName();
                    if (!(icon instanceof BitmapDrawable)) {
                        e.hasLayerIconBug = true;
                    }
                }
            }
        } catch (Throwable t) {
            e.valid = false;
            e.iconClassName = t.getClass().getSimpleName();
        }
        return e;
    }

    private void handleApkInstall(final ApkEntry e) {
        if (!e.valid) {
            new AlertDialog.Builder(this)
                    .setTitle("Corrupt / Invalid APK")
                    .setMessage("Ye file Android parse nahi kar pa raha:\n\n" + e.file.getName())
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }
        if (e.hasLayerIconBug && Build.VERSION.SDK_INT <= 23) {
            new AlertDialog.Builder(this)
                    .setTitle("ColorOS / Old Installer Bug")
                    .setMessage("Is APK ka icon \"" + e.iconClassName + "\" hai.\n\n" +
                            "Purane Android/ColorOS installers (especially Oppo F1s) is icon par bina error dikhaye band ho jate hain.\n\n" +
                            "PC USB (ADB) se install karne par ye problem bypass ho jati hai.")
                    .setPositiveButton("Close", null)
                    .setNegativeButton("Try Anyway", new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface dialog, int which) { launchSystemInstaller(e.file); }
                    })
                    .show();
            return;
        }
        launchSystemInstaller(e.file);
    }

    private void launchSystemInstaller(File file) {
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                try {
                    android.os.StrictMode.VmPolicy.Builder builder = new android.os.StrictMode.VmPolicy.Builder();
                    android.os.StrictMode.setVmPolicy(builder.build());
                } catch (Throwable ignored) {}
            }
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.fromFile(file), "application/vnd.android.package-archive");
            if (Build.VERSION.SDK_INT <= 23) {
                intent.setComponent(new ComponentName(
                        "com.android.packageinstaller",
                        "com.android.packageinstaller.PackageInstallerActivity"));
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception ex) {
            try {
                Intent fallback = new Intent(Intent.ACTION_VIEW);
                fallback.setDataAndType(Uri.fromFile(file), "application/vnd.android.package-archive");
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(fallback);
            } catch (Exception ex2) {
                Toast.makeText(this, "Installer error: " + ex2.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void handleIncomingIntent(Intent intent) {
        if (intent == null || intent.getData() == null) return;
        String action = intent.getAction();
        if (!Intent.ACTION_VIEW.equals(action) && !Intent.ACTION_INSTALL_PACKAGE.equals(action)) return;

        Uri data = intent.getData();
        File target = null;
        if ("file".equalsIgnoreCase(data.getScheme()) && data.getPath() != null) {
            target = new File(data.getPath());
        } else if ("content".equalsIgnoreCase(data.getScheme())) {
            target = copyContentToCache(data);
        }
        if (target != null && target.exists()) {
            switchTab(TAB_APKS);
            handleApkInstall(inspectApk(target));
        }
    }

    private File copyContentToCache(Uri uri) {
        InputStream in = null;
        FileOutputStream out = null;
        try {
            File outFile = new File(getExternalCacheDir(), "incoming.apk");
            in = getContentResolver().openInputStream(uri);
            if (in == null) return null;
            out = new FileOutputStream(outFile);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.flush();
            return outFile;
        } catch (Exception e) {
            return null;
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) {}
            try { if (out != null) out.close(); } catch (Exception ignored) {}
        }
    }

    private void loadHardwareReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DEVICE & HARDWARE ===\n");
        sb.append("Model: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n");
        sb.append("Device: ").append(Build.DEVICE).append("  |  Product: ").append(Build.PRODUCT).append("\n");
        sb.append("Board: ").append(Build.BOARD).append("  |  Hardware: ").append(Build.HARDWARE).append("\n");
        sb.append("CPU Cores: ").append(Runtime.getRuntime().availableProcessors()).append("\n");
        if (Build.SUPPORTED_ABIS != null) {
            sb.append("ABIs: ").append(Arrays.toString(Build.SUPPORTED_ABIS)).append("\n");
        }

        // Display info
        DisplayMetrics dm = getResources().getDisplayMetrics();
        Display disp = getWindowManager().getDefaultDisplay();
        float hz = disp != null ? disp.getRefreshRate() : 60f;
        sb.append("Display: ").append(dm.widthPixels).append("x").append(dm.heightPixels)
                .append(" px  |  ").append(dm.densityDpi).append(" dpi  |  ")
                .append(String.format(Locale.US, "%.0f Hz", hz)).append("\n");

        sb.append("\n=== SOFTWARE & SECURITY ===\n");
        sb.append("Android: ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                sb.append("Security Patch: ").append(Build.VERSION.SECURITY_PATCH).append("\n");
            } catch (Throwable ignored) {}
        }
        sb.append("Build: ").append(Build.DISPLAY).append("\n");
        sb.append("Build Tags: ").append(Build.TAGS).append("\n");
        sb.append("Rooted (su check): ").append(isDeviceRooted() ? "YES" : "NO").append("\n");
        sb.append("Kernel: ").append(readKernelVersion()).append("\n");
        long upH = SystemClock.elapsedRealtime() / (1000L * 60L * 60L);
        sb.append("Uptime: ").append(upH / 24L).append("d ").append(upH % 24L).append("h\n");

        // Battery hidden info
        sb.append("\n=== BATTERY ===\n");
        Intent bat = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (bat != null) {
            int lvl = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int volt = bat.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0);
            float temp = bat.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10.0f;
            int health = bat.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN);
            int plug = bat.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
            String tech = bat.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY);
            sb.append("Level: ").append(lvl).append("%  |  Health: ").append(batteryHealthLabel(health)).append("\n");
            sb.append("Voltage: ").append(volt).append(" mV  |  Temp: ").append(temp).append("°C\n");
            sb.append("Tech: ").append(tech != null ? tech : "Unknown")
                    .append("  |  Source: ").append(plugLabel(plug)).append("\n");
        }

        // Storage partitions
        sb.append("\n=== STORAGE ===\n");
        try {
            StatFs dataFs = new StatFs(Environment.getDataDirectory().getPath());
            double dFree = (dataFs.getAvailableBlocksLong() * dataFs.getBlockSizeLong()) / (1024.0 * 1024.0 * 1024.0);
            double dTot = (dataFs.getBlockCountLong() * dataFs.getBlockSizeLong()) / (1024.0 * 1024.0 * 1024.0);
            sb.append(String.format(Locale.US, "Internal (/data): %.2f GB free / %.2f GB\n", dFree, dTot));
            StatFs sysFs = new StatFs(Environment.getRootDirectory().getPath());
            double sFree = (sysFs.getAvailableBlocksLong() * sysFs.getBlockSizeLong()) / (1024.0 * 1024.0);
            double sTot = (sysFs.getBlockCountLong() * sysFs.getBlockSizeLong()) / (1024.0 * 1024.0);
            sb.append(String.format(Locale.US, "System (/system): %.0f MB free / %.0f MB\n", sFree, sTot));
        } catch (Throwable ignored) {}

        // Sensors
        sb.append("\n=== SENSORS ===\n");
        SensorManager sm = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sm != null) {
            List<Sensor> sensors = sm.getSensorList(Sensor.TYPE_ALL);
            if (sensors.isEmpty()) {
                sb.append("• None reported\n");
            } else {
                sb.append("Total: ").append(sensors.size()).append(" sensor(s)\n");
                for (Sensor s : sensors) {
                    sb.append("• ").append(s.getName()).append("\n");
                }
            }
        }
        lastReportText = sb.toString();
        tvSensorsInfo.setText(lastReportText);
    }

    private boolean isDeviceRooted() {
        String[] paths = new String[] {
                "/system/bin/su",
                "/system/xbin/su",
                "/sbin/su",
                "/su/bin/su",
                "/system/app/Superuser.apk"
        };
        for (String p : paths) {
            try {
                if (new File(p).exists()) return true;
            } catch (Throwable ignored) {}
        }
        return false;
    }

    private String readKernelVersion() {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader("/proc/version"));
            String line = br.readLine();
            if (line != null && line.length() > 80) {
                return line.substring(0, 80) + "...";
            }
            return line != null ? line : "Unknown";
        } catch (Throwable t) {
            return System.getProperty("os.version", "Restricted");
        } finally {
            try { if (br != null) br.close(); } catch (Exception ignored) {}
        }
    }

    private String batteryHealthLabel(int health) {
        switch (health) {
            case BatteryManager.BATTERY_HEALTH_GOOD: return "Good";
            case BatteryManager.BATTERY_HEALTH_OVERHEAT: return "Overheat";
            case BatteryManager.BATTERY_HEALTH_DEAD: return "Dead";
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE: return "Over Voltage";
            case BatteryManager.BATTERY_HEALTH_COLD: return "Cold";
            default: return "Unknown";
        }
    }

    private String plugLabel(int plug) {
        if (plug == BatteryManager.BATTERY_PLUGGED_AC) return "AC Charger";
        if (plug == BatteryManager.BATTERY_PLUGGED_USB) return "USB";
        if (plug == BatteryManager.BATTERY_PLUGGED_WIRELESS) return "Wireless";
        return "Battery";
    }

    private void toggleTorch() {
        if (Build.VERSION.SDK_INT < 23) {
            Toast.makeText(this, "Flashlight toggle requires Android 6.0+.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            String[] ids = cm != null ? cm.getCameraIdList() : null;
            if (ids == null || ids.length == 0) {
                Toast.makeText(this, "No camera flash detected.", Toast.LENGTH_SHORT).show();
                return;
            }
            torchOn = !torchOn;
            cm.setTorchMode(ids[0], torchOn);
            btnTestTorch.setText(torchOn ? "Flashlight: ON" : "Flashlight: OFF");
        } catch (Throwable t) {
            torchOn = false;
            btnTestTorch.setText("Flashlight: OFF");
            Toast.makeText(this, "Flash error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void runSecurityScanDialog() {
        final AlertDialog loading = new AlertDialog.Builder(this)
                .setTitle("Virus & Security Scan")
                .setMessage("Scanning installed apps, permissions, accessibility & files...")
                .setCancelable(false)
                .show();
        new Thread(new Runnable() {
            @Override public void run() {
                final SecurityScanner.Report report = SecurityScanner.scan(MainActivity.this);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        try { loading.dismiss(); } catch (Throwable ignored) {}
                        StringBuilder sb = new StringBuilder();
                        sb.append("Apps scanned: ").append(report.appsScanned).append("\n");
                        sb.append("Files scanned: ").append(report.filesScanned).append("\n");
                        sb.append("High risk: ").append(report.highRiskCount)
                                .append("  |  Warnings: ").append(report.mediumRiskCount).append("\n");

                        if (report.findings.isEmpty()) {
                            sb.append("\nNo high-risk malware patterns, disguised APKs, or suspicious files found!");
                        } else {
                            sb.append("\nFindings:\n");
                            int limit = Math.min(8, report.findings.size());
                            for (int i = 0; i < limit; i++) {
                                SecurityScanner.Finding f = report.findings.get(i);
                                sb.append("\n").append(f.title).append("\n").append(f.detail).append("\n");
                            }
                            if (report.findings.size() > limit) {
                                sb.append("\n...and ").append(report.findings.size() - limit).append(" more.");
                            }
                        }

                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle(report.highRiskCount > 0 ? "Threats / Risks Found!" : "Security Scan Complete")
                                .setMessage(sb.toString())
                                .setPositiveButton("OK", null)
                                .setNeutralButton("Manage Apps", new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dialog, int which) {
                                        switchTab(TAB_APPS);
                                    }
                                })
                                .show();
                    }
                });
            }
        }).start();
    }

    private void runNetworkDoctorDialog() {
        final AlertDialog loading = new AlertDialog.Builder(this)
                .setTitle("Network Doctor")
                .setMessage("Checking Wi-Fi signal, IP & DNS latency...")
                .setCancelable(false)
                .show();
        new Thread(new Runnable() {
            @Override public void run() {
                final String report = NetworkDoctor.runReport(MainActivity.this);
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        try { loading.dismiss(); } catch (Throwable ignored) {}
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle("Network Doctor Report")
                                .setMessage(report)
                                .setPositiveButton("OK", null)
                                .show();
                    }
                });
            }
        }).start();
    }

    private void runLargeFilesDialog() {
        final AlertDialog loading = new AlertDialog.Builder(this)
                .setTitle("Large & Duplicate Files")
                .setMessage("Scanning /sdcard for files >= 25 MB & duplicates...")
                .setCancelable(false)
                .show();
        new Thread(new Runnable() {
            @Override public void run() {
                final StorageFinder.Result res = StorageFinder.scan();
                runOnUiThread(new Runnable() {
                    @Override public void run() {
                        try { loading.dismiss(); } catch (Throwable ignored) {}
                        StringBuilder sb = new StringBuilder();
                        sb.append("Large Files (>= 25 MB): ").append(res.largeFiles.size()).append("\n");
                        int shown = Math.min(8, res.largeFiles.size());
                        for (int i = 0; i < shown; i++) {
                            File f = res.largeFiles.get(i);
                            sb.append("• ").append(f.getName()).append(" (").append(formatSize(f.length())).append(")\n");
                        }
                        sb.append("\nDuplicate Candidates: ").append(res.duplicates.size()).append("\n");
                        int dShown = Math.min(6, res.duplicates.size());
                        for (int i = 0; i < dShown; i++) {
                            File f = res.duplicates.get(i);
                            sb.append("• ").append(f.getName()).append(" (").append(formatSize(f.length())).append(")\n");
                        }
                        if (res.largeFiles.isEmpty() && res.duplicates.isEmpty()) {
                            sb.append("\nStorage looks clean! No huge or duplicate files found.");
                        }
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle("Large & Duplicate Report")
                                .setMessage(sb.toString())
                                .setPositiveButton("OK", null)
                                .setNeutralButton("Open Storage", new DialogInterface.OnClickListener() {
                                    @Override public void onClick(DialogInterface dialog, int which) {
                                        safeOpenSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
                                    }
                                })
                                .show();
                    }
                });
            }
        }).start();
    }

    private void runPrivacyAuditDialog() {
        PackageManager pm = getPackageManager();
        int cam = 0, mic = 0, loc = 0, con = 0, sms = 0;
        StringBuilder risky = new StringBuilder();
        List<PackageInfo> pkgs = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);
        for (PackageInfo pi : pkgs) {
            if (pi.applicationInfo == null) continue;
            if ((pi.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) continue;
            String[] perms = pi.requestedPermissions;
            if (perms == null) continue;
            boolean hC = false, hM = false, hL = false;
            for (String p : perms) {
                if ("android.permission.CAMERA".equals(p)) { cam++; hC = true; }
                else if ("android.permission.RECORD_AUDIO".equals(p)) { mic++; hM = true; }
                else if ("android.permission.ACCESS_FINE_LOCATION".equals(p)) { loc++; hL = true; }
                else if ("android.permission.READ_CONTACTS".equals(p)) con++;
                else if ("android.permission.READ_SMS".equals(p)) sms++;
            }
            if (hC && hM && hL) {
                CharSequence lbl = pm.getApplicationLabel(pi.applicationInfo);
                risky.append("• ").append(lbl != null ? lbl.toString() : pi.packageName).append("\n");
            }
        }
        String msg = "User apps requesting sensitive permissions:\n\n"
                + "• Camera: " + cam + " app(s)\n"
                + "• Microphone: " + mic + " app(s)\n"
                + "• Fine Location: " + loc + " app(s)\n"
                + "• Contacts: " + con + " app(s)\n"
                + "• Read SMS: " + sms + " app(s)\n\n"
                + "Apps with Camera + Mic + Location:\n"
                + (risky.length() > 0 ? risky.toString() : "• None");
        new AlertDialog.Builder(this)
                .setTitle("Privacy Auditor")
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .setNeutralButton("Manage Apps", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        switchTab(TAB_APPS);
                    }
                })
                .show();
    }

    private void showPowerModeDialog() {
        final String cmds = "# Speed up UI animations (2x faster)\n"
                + "adb shell settings put global window_animation_scale 0.5\n"
                + "adb shell settings put global transition_animation_scale 0.5\n"
                + "adb shell settings put global animator_duration_scale 0.5\n\n"
                + "# Force-install LayerDrawable APK (Oppo/ColorOS bypass)\n"
                + "adb install -r -d -t YourApp.apk\n\n"
                + "# Safely remove bloatware for user 0\n"
                + "adb shell pm uninstall --user 0 <package.name>";
        new AlertDialog.Builder(this)
                .setTitle("Power Mode (ADB / Shizuku)")
                .setMessage(cmds)
                .setPositiveButton("Copy Commands", new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface dialog, int which) {
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("ADB Commands", cmds));
                            Toast.makeText(MainActivity.this, "ADB commands copied!", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void applyAppLangLabels() {
        if (btnAppLang != null) {
            btnAppLang.setText("Language: " + appLangNames[appLangIdx] + " (Tap to Change)");
        }
        if (appLangIdx == 2) {
            navScanText.setText("स्कैन");
            navAppsText.setText("ऐप्स");
            navApksText.setText("APK");
            navTestsText.setText("टेस्ट");
            btnCleanJunk.setText("जंक साफ़");
            btnCopyReport.setText("कॉपी");
            btnShareReport.setText("शेयर");
        } else {
            navScanText.setText("Scan");
            navAppsText.setText("Apps");
            navApksText.setText("APKs");
            navTestsText.setText("Tests");
            btnCleanJunk.setText("Clean Junk");
            btnCopyReport.setText("Copy Report");
            btnShareReport.setText("Share Report");
        }
    }

    private void toggleTorchOffQuietly() {
        if (torchOn && Build.VERSION.SDK_INT >= 23) {
            try {
                CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
                if (cm != null && cm.getCameraIdList().length > 0) {
                    cm.setTorchMode(cm.getCameraIdList()[0], false);
                }
            } catch (Throwable ignored) {}
            torchOn = false;
        }
    }

    private void safeOpenSettings(String action) {
        try {
            startActivity(new Intent(action));
        } catch (Exception e) {
            Toast.makeText(this, "Settings screen available nahi hai.", Toast.LENGTH_SHORT).show();
        }
    }

    private void openAppInfo(String pkg) {
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.parse("package:" + pkg));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "App info open nahi ho paya.", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    // ---------------- ADAPTERS (ViewHolder cached for 60/120fps scrolling) ----------------

    private static class IssueVH {
        View sev; TextView title, desc; Button btn;
    }

    private class IssueAdapter extends BaseAdapter {
        @Override public int getCount() { return issues.size(); }
        @Override public Object getItem(int p) { return issues.get(p); }
        @Override public long getItemId(int p) { return p; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            IssueVH h;
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this).inflate(R.layout.item_issue, parent, false);
                h = new IssueVH();
                h.sev = convertView.findViewById(R.id.viewSeverity);
                h.title = (TextView) convertView.findViewById(R.id.tvIssueTitle);
                h.desc = (TextView) convertView.findViewById(R.id.tvIssueDesc);
                h.btn = (Button) convertView.findViewById(R.id.btnIssueFix);
                convertView.setTag(h);
            } else {
                h = (IssueVH) convertView.getTag();
            }
            final DiagnosticIssue d = issues.get(position);
            if (isLightTheme) {
                convertView.setBackgroundResource(R.drawable.card_bg_light);
                h.title.setTextColor(Color.parseColor("#111111"));
                h.desc.setTextColor(Color.parseColor("#66666E"));
            }
            h.title.setText(d.title);
            h.desc.setText(d.description);
            h.btn.setText(d.actionLabel);

            if (d.severity == DiagnosticIssue.SEVERITY_CRITICAL) {
                h.sev.setBackgroundResource(R.drawable.ic_status_crit);
                h.btn.setBackgroundResource(R.drawable.btn_danger);
            } else if (d.severity == DiagnosticIssue.SEVERITY_WARN) {
                h.sev.setBackgroundResource(R.drawable.ic_status_warn);
                h.btn.setBackgroundResource(R.drawable.btn_warn);
            } else {
                h.sev.setBackgroundResource(R.drawable.ic_status_ok);
                h.btn.setBackgroundResource(R.drawable.btn_dark);
            }

            h.btn.setVisibility(d.action != null ? View.VISIBLE : View.INVISIBLE);
            h.btn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (d.action != null) d.action.run();
                }
            });
            return convertView;
        }
    }

    private static class AppVH {
        ImageView icon; TextView lbl, pkg, badge; Button btn;
    }

    private class AppAdapter extends BaseAdapter {
        @Override public int getCount() { return filteredApps.size(); }
        @Override public Object getItem(int p) { return filteredApps.get(p); }
        @Override public long getItemId(int p) { return p; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            AppVH h;
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this).inflate(R.layout.item_app, parent, false);
                h = new AppVH();
                h.icon = (ImageView) convertView.findViewById(R.id.imgAppIcon);
                h.lbl = (TextView) convertView.findViewById(R.id.tvAppLabel);
                h.pkg = (TextView) convertView.findViewById(R.id.tvAppPkg);
                h.badge = (TextView) convertView.findViewById(R.id.tvAppBadge);
                h.btn = (Button) convertView.findViewById(R.id.btnAppManage);
                convertView.setTag(h);
            } else {
                h = (AppVH) convertView.getTag();
            }
            final AppEntry a = filteredApps.get(position);
            if (isLightTheme) {
                convertView.setBackgroundResource(R.drawable.card_bg_light);
                h.lbl.setTextColor(Color.parseColor("#111111"));
                h.pkg.setTextColor(Color.parseColor("#66666E"));
                h.btn.setBackgroundResource(R.drawable.btn_dark_light);
                h.btn.setTextColor(Color.parseColor("#111111"));
            }
            if (a.icon != null) h.icon.setImageDrawable(a.icon);
            else h.icon.setImageResource(R.drawable.ic_launcher);
            h.lbl.setText(a.label);
            h.pkg.setText(a.packageName + (a.versionName.isEmpty() ? "" : "  •  v" + a.versionName));

            if (a.isBloat) {
                h.badge.setText("KNOWN BLOATWARE / TELEMETRY");
                h.badge.setTextColor(Color.parseColor("#FFA726"));
            } else if (a.isSystem) {
                h.badge.setText("SYSTEM APP");
                h.badge.setTextColor(Color.parseColor("#8E8E93"));
            } else {
                h.badge.setText("USER APP");
                h.badge.setTextColor(Color.parseColor("#3B82F6"));
            }

            View.OnClickListener open = new View.OnClickListener() {
                @Override public void onClick(View v) { openAppInfo(a.packageName); }
            };
            h.btn.setOnClickListener(open);
            convertView.setOnClickListener(open);
            return convertView;
        }
    }

    private static class ApkVH {
        ImageView icon; TextView name, meta, status; Button btnInstall, btnDelete;
    }

    private class ApkAdapter extends BaseAdapter {
        @Override public int getCount() { return apkList.size(); }
        @Override public Object getItem(int p) { return apkList.get(p); }
        @Override public long getItemId(int p) { return p; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ApkVH h;
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this).inflate(R.layout.item_apk, parent, false);
                h = new ApkVH();
                h.icon = (ImageView) convertView.findViewById(R.id.imgApkIcon);
                h.name = (TextView) convertView.findViewById(R.id.tvApkName);
                h.meta = (TextView) convertView.findViewById(R.id.tvApkMeta);
                h.status = (TextView) convertView.findViewById(R.id.tvApkStatus);
                h.btnInstall = (Button) convertView.findViewById(R.id.btnApkInstall);
                h.btnDelete = (Button) convertView.findViewById(R.id.btnApkDelete);
                convertView.setTag(h);
            } else {
                h = (ApkVH) convertView.getTag();
            }
            final ApkEntry e = apkList.get(position);
            if (isLightTheme) {
                convertView.setBackgroundResource(R.drawable.card_bg_light);
                h.name.setTextColor(Color.parseColor("#111111"));
                h.meta.setTextColor(Color.parseColor("#66666E"));
            }
            if (e.icon != null) h.icon.setImageDrawable(e.icon);
            else h.icon.setImageResource(R.drawable.ic_launcher);
            h.name.setText(e.appName);
            h.meta.setText(formatSize(e.fileSize) + (e.valid ? "  •  v" + e.versionName + "  •  " + e.packageName : "  •  " + e.file.getName()));

            if (!e.valid) {
                h.status.setText("INVALID / CORRUPT APK");
                h.status.setTextColor(Color.parseColor("#EF5350"));
                h.btnInstall.setText("Info");
                h.btnInstall.setBackgroundResource(R.drawable.btn_dark);
            } else if (e.hasLayerIconBug) {
                h.status.setText("LAYER ICON BUG (" + e.iconClassName + ")");
                h.status.setTextColor(Color.parseColor("#FFA726"));
                h.btnInstall.setText("Details");
                h.btnInstall.setBackgroundResource(R.drawable.btn_warn);
            } else {
                h.status.setText("OK - READY TO INSTALL");
                h.status.setTextColor(Color.parseColor("#4CAF50"));
                h.btnInstall.setText("Install");
                h.btnInstall.setBackgroundResource(R.drawable.btn_teal);
            }

            h.btnInstall.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { handleApkInstall(e); }
            });
            h.btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Delete APK?")
                            .setMessage("Delete " + e.file.getName() + " (" + formatSize(e.fileSize) + ")?")
                            .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                                @Override public void onClick(DialogInterface dialog, int which) {
                                    if (e.file.delete()) {
                                        Toast.makeText(MainActivity.this, "Deleted!", Toast.LENGTH_SHORT).show();
                                        scanApks();
                                        runFullScan();
                                    } else {
                                        Toast.makeText(MainActivity.this, "Delete failed.", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                }
            });
            return convertView;
        }
    }
}
