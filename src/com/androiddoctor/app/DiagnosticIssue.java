package com.androiddoctor.app;

public class DiagnosticIssue {
    public static final int SEVERITY_OK = 0;
    public static final int SEVERITY_WARN = 1;
    public static final int SEVERITY_CRITICAL = 2;

    public String title;
    public String description;
    public String actionLabel;
    public int severity;
    public Runnable action;

    public DiagnosticIssue(String title, String description, String actionLabel, int severity, Runnable action) {
        this.title = title;
        this.description = description;
        this.actionLabel = actionLabel;
        this.severity = severity;
        this.action = action;
    }
}
