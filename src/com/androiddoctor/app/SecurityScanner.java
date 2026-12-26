package com.androiddoctor.app;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Environment;
import android.provider.Settings;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class SecurityScanner {

    public static class Finding {
        public final String title;
        public final String detail;
        public final String packageName; // null for files/system
        public final File file;          // null for apps/system
        public final boolean isHighRisk;

        public Finding(String title, String detail, String packageName, File file, boolean isHighRisk) {
            this.title = title;
            this.detail = detail;
            this.packageName = packageName;
            this.file = file;
            this.isHighRisk = isHighRisk;
        }
    }

    public static class Report {
        public int appsScanned = 0;
        public int filesScanned = 0;
        public int highRiskCount = 0;
        public int mediumRiskCount = 0;
        public boolean suspiciousAccessibility = false;
        public final List<Finding> findings = new ArrayList<Finding>();
    }

    private static final String[] SUSPICIOUS_EXTS = new String[] {
            ".exe", ".bat", ".cmd", ".scr", ".vbs", ".ps1", ".sh", ".dex", ".jar"
    };

    private static final Set<String> TRUSTED_INSTALLERS = new HashSet<String>(Arrays.asList(
            "com.android.vending",
            "com.google.android.feedback",
            "com.amazon.venezia",
            "com.sec.android.app.samsungapps",
            "com.oppo.market",
            "com.heytap.market",
            "com.coloros.market"
    ));

    public static Report scan(Context context) {
        Report report = new Report();
        scanInstalledApps(context, report);
        scanFiles(report);
        scanAccessibility(context, report);
        return report;
    }

    private static void scanInstalledApps(Context context, Report report) {
        PackageManager pm = context.getPackageManager();
        String selfPkg = context.getPackageName();
        List<PackageInfo> pkgs = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS);

        for (PackageInfo pi : pkgs) {
            if (pi.applicationInfo == null) continue;
            if ((pi.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) continue;
            if (selfPkg.equals(pi.packageName)) continue;

            report.appsScanned++;
            String[] perms = pi.requestedPermissions;
            Set<String> pSet = new HashSet<String>();
            if (perms != null) {
                for (String p : perms) pSet.add(p);
            }

            boolean hasSms = pSet.contains("android.permission.READ_SMS") || pSet.contains("android.permission.RECEIVE_SMS");
            boolean hasSendSms = pSet.contains("android.permission.SEND_SMS");
            boolean hasMic = pSet.contains("android.permission.RECORD_AUDIO");
            boolean hasLoc = pSet.contains("android.permission.ACCESS_FINE_LOCATION");
            boolean hasOverlay = pSet.contains("android.permission.SYSTEM_ALERT_WINDOW");
            boolean hasInstall = pSet.contains("android.permission.REQUEST_INSTALL_PACKAGES");
            boolean hasCallLog = pSet.contains("android.permission.READ_CALL_LOG");
            boolean hasContacts = pSet.contains("android.permission.READ_CONTACTS");

            String installer = null;
            try {
                installer = pm.getInstallerPackageName(pi.packageName);
            } catch (Throwable ignored) {}
            boolean sideloaded = (installer == null || !TRUSTED_INSTALLERS.contains(installer));

            CharSequence lbl = pm.getApplicationLabel(pi.applicationInfo);
            String appName = lbl != null ? lbl.toString() : pi.packageName;

            List<String> reasons = new ArrayList<String>();
            boolean high = false;

            if (sideloaded && hasSms && hasSendSms) {
                reasons.add("Sideloaded app can read & send SMS (OTP/fraud risk)");
                high = true;
            }
            if (sideloaded && hasMic && hasLoc && (hasSms || hasCallLog)) {
                reasons.add("Sideloaded: Mic + Location + SMS/Calls (spyware risk)");
                high = true;
            }
            if (sideloaded && hasOverlay && hasInstall) {
                reasons.add("Sideloaded + Overlay + Install APKs (dropper risk)");
                high = true;
            }
            if (!high && !sideloaded && hasSms && hasSendSms && hasMic && hasLoc) {
                reasons.add("Play Store app with broad permissions (review if unused)");
            } else if (!high && sideloaded && (hasSms || hasCallLog || (hasMic && hasContacts))) {
                reasons.add("Sideloaded app requesting sensitive personal data");
            }

            if (!reasons.isEmpty()) {
                StringBuilder detail = new StringBuilder();
                detail.append(pi.packageName);
                if (sideloaded) detail.append(" (sideloaded)");
                for (String r : reasons) detail.append("\n• ").append(r);

                report.findings.add(new Finding(
                        (high ? "[HIGH] " : "[WARN] ") + appName,
                        detail.toString(),
                        pi.packageName,
                        null,
                        high));
                if (high) report.highRiskCount++;
                else report.mediumRiskCount++;
            }
        }
    }

    private static void scanFiles(Report report) {
        File root = Environment.getExternalStorageDirectory();
        if (root == null || !root.exists()) return;
        File download = new File(root, "Download");
        if (download.exists() && download.isDirectory()) {
            walkFiles(download, 0, 2, report);
        }
        walkFilesTopOnly(root, report);
    }

    private static void walkFilesTopOnly(File dir, Report report) {
        File[] list = dir.listFiles();
        if (list == null) return;
        for (File f : list) {
            if (f.isFile()) inspectFile(f, report);
        }
    }

    private static void walkFiles(File dir, int depth, int maxDepth, Report report) {
        if (depth > maxDepth || dir == null || !dir.isDirectory()) return;
        File[] list = dir.listFiles();
        if (list == null) return;
        for (File f : list) {
            if (f.isFile()) inspectFile(f, report);
            else if (f.isDirectory()) walkFiles(f, depth + 1, maxDepth, report);
        }
    }

    private static void inspectFile(File f, Report report) {
        report.filesScanned++;
        String raw = f.getName();
        String lower = raw.toLowerCase(Locale.US);

        // Hidden APK (common dropper trick)
        if (raw.startsWith(".") && lower.endsWith(".apk")) {
            report.findings.add(new Finding(
                    "[HIGH] Hidden APK: " + raw,
                    "Hidden installer file in " + f.getParent(),
                    null, f, true));
            report.highRiskCount++;
            return;
        }

        // Double extension masquerading (e.g., video.mp4.apk, bill.pdf.apk)
        if (lower.endsWith(".apk") && (lower.contains(".pdf.") || lower.contains(".jpg.") || lower.contains(".png.") || lower.contains(".mp4.") || lower.contains(".doc."))) {
            report.findings.add(new Finding(
                    "[HIGH] Fake Extension: " + raw,
                    "Disguised APK file trying to look like media/document.",
                    null, f, true));
            report.highRiskCount++;
            return;
        }

        // Unexpected executable/script files in Downloads
        for (String ext : SUSPICIOUS_EXTS) {
            if (lower.endsWith(ext)) {
                report.findings.add(new Finding(
                        "[WARN] Suspicious File: " + raw,
                        "Executable/script file found in storage (" + ext + ").",
                        null, f, false));
                report.mediumRiskCount++;
                return;
            }
        }
    }

    private static void scanAccessibility(Context context, Report report) {
        try {
            String enabled = Settings.Secure.getString(
                    context.getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (enabled != null && enabled.trim().length() > 0) {
                report.suspiciousAccessibility = true;
                report.mediumRiskCount++;
                report.findings.add(new Finding(
                        "[WARN] Active Accessibility Service",
                        "Active services: " + enabled + "\n• Unknown services can read screen content.",
                        null, null, false));
            }
        } catch (Throwable ignored) {}
    }
}
