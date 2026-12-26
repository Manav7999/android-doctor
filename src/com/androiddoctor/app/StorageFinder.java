package com.androiddoctor.app;

import android.os.Environment;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StorageFinder {

    public static class Result {
        public final List<File> largeFiles = new ArrayList<File>();
        public final List<File> duplicates = new ArrayList<File>();
    }

    private static final long LARGE_THRESHOLD = 25L * 1024L * 1024L; // 25 MB

    public static Result scan() {
        Result res = new Result();
        File root = Environment.getExternalStorageDirectory();
        if (root == null || !root.exists()) return res;

        Map<String, List<File>> byKey = new HashMap<String, List<File>>();
        walk(root, 0, 3, res, byKey);

        Collections.sort(res.largeFiles, new Comparator<File>() {
            @Override public int compare(File a, File b) {
                return Long.compare(b.length(), a.length());
            }
        });

        for (List<File> group : byKey.values()) {
            if (group.size() > 1) {
                for (int i = 1; i < group.size(); i++) {
                    res.duplicates.add(group.get(i));
                }
            }
        }
        return res;
    }

    private static void walk(File dir, int depth, int maxDepth, Result res, Map<String, List<File>> byKey) {
        if (depth > maxDepth || dir == null || !dir.isDirectory()) return;
        String dName = dir.getName().toLowerCase(Locale.US);
        if ("android".equals(dName) && depth == 1) return;

        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isFile()) {
                long len = f.length();
                if (len >= LARGE_THRESHOLD) {
                    res.largeFiles.add(f);
                }
                if (len >= 512L * 1024L) { // duplicate check for files >= 512 KB
                    String key = f.getName().toLowerCase(Locale.US) + "|" + len;
                    List<File> grp = byKey.get(key);
                    if (grp == null) {
                        grp = new ArrayList<File>();
                        byKey.put(key, grp);
                    }
                    grp.add(f);
                }
            } else if (f.isDirectory()) {
                walk(f, depth + 1, maxDepth, res, byKey);
            }
        }
    }
}
