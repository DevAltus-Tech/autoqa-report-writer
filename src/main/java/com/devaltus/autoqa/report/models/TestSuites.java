package com.devaltus.autoqa.report.models;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the root testsuites element from JUnit XML report.
 */
@Getter
@Setter
public class TestSuites {
    private String name;
    private int totalTests;
    private double totalTime;
    private int totalFailures;
    private int totalErrors;
    private int totalSkipped;
    private List<TestSuite> testSuites = new ArrayList<>();
    private String generatedAt;

    public void addTestSuite(TestSuite testSuite) {
        this.testSuites.add(testSuite);
    }

    public int getTotalPassed() {
        return totalTests - totalFailures - totalErrors - totalSkipped;
    }

    public double getPassRate() {
        if (totalTests == 0) return 0;
        return Math.round((double) getTotalPassed() / totalTests * 10000) / 100.0;
    }

    public String getFormattedTime() {
        return String.format("%.3f", totalTime);
    }
}
