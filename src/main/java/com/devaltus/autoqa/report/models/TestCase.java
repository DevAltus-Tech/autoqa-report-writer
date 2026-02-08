package com.devaltus.autoqa.report.models;

import lombok.Getter;
import lombok.Setter;

/**
 * Represents a single testcase element from JUnit XML report.
 */
@Getter
@Setter
public class TestCase {
    private String name;
    private String className;
    private double time;
    private String failureMessage;
    private String failureType;
    private String failureText;
    private String errorMessage;
    private String errorType;
    private String errorText;
    private boolean skipped;
    private String skipMessage;

    public String getStatus() {
        if (errorMessage != null || errorText != null) return "error";
        if (failureMessage != null || failureText != null) return "failed";
        if (skipped) return "skipped";
        return "passed";
    }

    public String getStatusClass() {
        return "status-" + getStatus();
    }

    public String getStatusIcon() {
        switch (getStatus()) {
            case "passed": return "✓";
            case "failed": return "✗";
            case "error": return "⚠";
            case "skipped": return "⊘";
            default: return "?";
        }
    }

    public String getFormattedTime() {
        return String.format("%.3f", time);
    }

    public boolean hasFailed() {
        return failureMessage != null || failureText != null;
    }

    public boolean hasError() {
        return errorMessage != null || errorText != null;
    }

    /**
     * Extract the test case ID (e.g., TC1001) from the name
     */
    public String getTestCaseId() {
        if (name != null && name.contains("[")) {
            int start = name.indexOf("[");
            int end = name.indexOf("]");
            if (start >= 0 && end > start) {
                return name.substring(start + 1, end);
            }
        }
        return "";
    }
}
