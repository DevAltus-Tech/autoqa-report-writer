package com.devaltus.autoqa.report.models;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single testsuite element from JUnit XML report.
 */
@Getter
@Setter
public class TestSuite {
    private String name;
    private String id;
    private String timestamp;
    private int tests;
    private int failures;
    private int errors;
    private int skipped;
    private double time;
    private List<TestCase> testCases = new ArrayList<>();

    public void addTestCase(TestCase testCase) {
        this.testCases.add(testCase);
    }

    public String getStatus() {
        if (errors > 0) return "error";
        if (failures > 0) return "failed";
        if (skipped > 0 && skipped == tests) return "skipped";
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

    /**
     * Extract the test case ID (e.g., TC1001) from the suite name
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

    /**
     * Extract the category from the suite name (text before the /)
     */
    public String getCategory() {
        if (name != null && name.contains("/")) {
            return name.substring(0, name.indexOf("/")).trim();
        }
        return name != null ? name : "";
    }

    /**
     * Extract the test description from the suite name (text after the test ID)
     */
    public String getDescription() {
        if (name != null && name.contains("]")) {
            return name.substring(name.indexOf("]") + 1).trim();
        }
        return name != null ? name : "";
    }
}
