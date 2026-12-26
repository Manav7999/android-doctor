package com.androiddoctor.app;

import android.graphics.drawable.Drawable;
import java.io.File;

public class ApkEntry {
    public File file;
    public String appName;
    public String packageName;
    public String versionName;
    public long fileSize;
    public Drawable icon;
    public String iconClassName;
    public boolean valid;
    public boolean hasLayerIconBug;
}
