package com.devaltus.autoqa.report.services;





import com.devaltus.autoqa.report.models.TestSuite;
import com.devaltus.autoqa.report.models.TestSuites;
import com.devaltus.autoqa.report.parser.TestResultsParser;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.io.File;
import java.io.FileWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;





/**
 * Generates HTML reports from test results using Velocity templates.
 */
public class HtmlReportGenerator {

    private final VelocityEngine velocityEngine;





    public HtmlReportGenerator() {
        velocityEngine = new VelocityEngine();
        velocityEngine.setProperty(RuntimeConstants.RESOURCE_LOADERS, "classpath");
        velocityEngine.setProperty("resource.loader.classpath.class", ClasspathResourceLoader.class.getName());
        velocityEngine.init();
    }





    /**
     * Generate an HTML report from the test results.
     *
     * @param testSuites The parsed test results
     * @param outputPath The path to write the HTML report to
     */
    public void generateReport(TestSuites testSuites, String outputPath) throws Exception {
        Template template = velocityEngine.getTemplate("templates/test-report.vm");

        VelocityContext context = new VelocityContext();
        context.put("report", testSuites);
        context.put("suites", testSuites.getTestSuites());

        StringWriter writer = new StringWriter();
        template.merge(context, writer);

        // Ensure output directory exists
        Path outputFile = Paths.get(outputPath);
        Files.createDirectories(outputFile.getParent());

        // Write the HTML file
        try (FileWriter fileWriter = new FileWriter(outputPath)) {
            fileWriter.write(writer.toString());
        }

        System.out.println("HTML report generated: " + outputPath);
    }





    /**
     * Merge multiple TestSuites into a single combined TestSuites object.
     *
     * @param testSuitesList List of TestSuites to merge
     * @param combinedName   Name for the combined report
     * @return Combined TestSuites object
     */
    public TestSuites mergeTestSuites(List<TestSuites> testSuitesList, String combinedName) {
        TestSuites combined = new TestSuites();
        combined.setName(combinedName);
        combined.setGeneratedAt(ZonedDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z")));

        int totalTests = 0;
        int totalFailures = 0;
        int totalErrors = 0;
        int totalSkipped = 0;
        double totalTime = 0;

        for (TestSuites ts : testSuitesList) {
            // Add all test suites from each TestSuites object
            for (TestSuite suite : ts.getTestSuites()) {
                combined.addTestSuite(suite);
            }
            totalTests += ts.getTotalTests();
            totalFailures += ts.getTotalFailures();
            totalErrors += ts.getTotalErrors();
            totalSkipped += ts.getTotalSkipped();
            totalTime += ts.getTotalTime();
        }

        combined.setTotalTests(totalTests);
        combined.setTotalFailures(totalFailures);
        combined.setTotalErrors(totalErrors);
        combined.setTotalSkipped(totalSkipped);
        combined.setTotalTime(totalTime);

        return combined;
    }





    /**
     * Parse multiple XML files and generate a combined HTML report.
     *
     * @param xmlFiles   List of XML file paths to parse
     * @param outputPath The path to write the HTML report to
     * @param reportName Name for the combined report
     */
    public void generateCombinedReport(List<String> xmlFiles, String outputPath, String reportName) throws Exception {
        TestResultsParser parser = new TestResultsParser();
        List<TestSuites> allTestSuites = new ArrayList<>();

        for (String xmlFile : xmlFiles) {
            File file = new File(xmlFile);
            if (file.exists()) {
                System.out.println("Parsing: " + xmlFile);
                TestSuites ts = parser.parse(xmlFile);
                allTestSuites.add(ts);
            }
            else {
                System.err.println("Warning: XML file not found, skipping: " + xmlFile);
            }
        }

        if (allTestSuites.isEmpty()) {
            throw new IllegalArgumentException("No valid XML files found to process");
        }

        TestSuites combined = mergeTestSuites(allTestSuites, reportName);
        generateReport(combined, outputPath);
    }





    /**
     * Main entry point for the report generator.
     * Usage: java com.devaltus.autoqa.azdo.report.HtmlReportGenerator <output-html> <input-xml1> [input-xml2] [input-xml3] ...
     * Or:    java com.devaltus.autoqa.azdo.report.HtmlReportGenerator <input-xml> <output-html>  (legacy 2-arg mode)
     */
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: java com.devaltus.autoqa.azdo.report.HtmlReportGenerator <output-html> <input-xml1> [input-xml2] ...");
            System.err.println("   Or: java com.devaltus.autoqa.azdo.report.HtmlReportGenerator <input-xml> <output-html> (legacy mode)");
            System.err.println();
            System.err.println("Examples:");
            System.err.println("  Single file (legacy):  java ... test-results/test-results.xml test-results/test-report.html");
            System.err.println("  Multiple files:        java ... test-results/report.html test-results/api-tests.xml target/surefire-reports/TEST-*.xml");
            System.exit(1);
        }

        try {
            TestResultsParser parser = new TestResultsParser();
            HtmlReportGenerator generator = new HtmlReportGenerator();
            TestSuites testSuites;

            if (args.length == 2) {
                // Legacy mode: detect based on file extensions
                // If first arg ends with .xml and second ends with .html, use legacy mode
                if (args[0].endsWith(".xml") && args[1].endsWith(".html")) {
                    // Legacy mode: <input-xml> <output-html>
                    String inputXml = args[0];
                    String outputHtml = args[1];
                    System.out.println("Running in legacy mode (single XML file)");
                    testSuites = parser.parse(inputXml);
                    generator.generateReport(testSuites, outputHtml);
                }
                else {
                    // New mode with 2 args: <output-html> <input-xml>
                    String outputHtml = args[0];
                    String inputXml = args[1];
                    testSuites = parser.parse(inputXml);
                    generator.generateReport(testSuites, outputHtml);
                }
            }
            else {
                // Multiple files mode: <output-html> <input-xml1> [input-xml2] ...
                String outputHtml = args[0];
                List<String> xmlFiles = new ArrayList<>();

                for (int i = 1; i < args.length; i++) {
                    String arg = args[i];
                    // Support glob patterns by checking if the arg contains wildcards
                    if (arg.contains("*")) {
                        // Expand glob pattern
                        List<String> expandedFiles = expandGlob(arg);
                        xmlFiles.addAll(expandedFiles);
                    }
                    else {
                        xmlFiles.add(arg);
                    }
                }

                System.out.println("Processing " + xmlFiles.size() + " XML file(s)...");
                generator.generateCombinedReport(xmlFiles, outputHtml, "Combined Test Results");

                // Recalculate for summary - parse again to get combined results
                List<TestSuites> allTestSuites = new ArrayList<>();
                for (String xmlFile : xmlFiles) {
                    File file = new File(xmlFile);
                    if (file.exists()) {
                        allTestSuites.add(parser.parse(xmlFile));
                    }
                }
                testSuites = generator.mergeTestSuites(allTestSuites, "Combined Test Results");
            }

            // Print summary
            System.out.println();
            System.out.println("=== Test Results Summary ===");
            System.out.println("Total Tests: " + testSuites.getTotalTests());
            System.out.println("Passed: " + testSuites.getTotalPassed());
            System.out.println("Failed: " + testSuites.getTotalFailures());
            System.out.println("Errors: " + testSuites.getTotalErrors());
            System.out.println("Skipped: " + testSuites.getTotalSkipped());
            System.out.println("Pass Rate: " + testSuites.getPassRate() + "%");
            System.out.println("Total Time: " + testSuites.getFormattedTime() + "s");

            // Exit with non-zero code if there are failures
            if (testSuites.getTotalFailures() > 0 || testSuites.getTotalErrors() > 0) {
                System.exit(1);
            }

        }
        catch (Exception e) {
            System.err.println("Error generating report: " + e.getMessage());
            e.printStackTrace();
            System.exit(2);
        }
    }





    /**
     * Expand a glob pattern to a list of matching file paths.
     */
    private static List<String> expandGlob(String pattern) {
        List<String> result = new ArrayList<>();

        try {
            // Find the base directory (everything before the first wildcard)
            int wildcardIndex = pattern.indexOf('*');
            if (wildcardIndex == -1) {
                result.add(pattern);
                return result;
            }

            String basePath = pattern.substring(0, pattern.lastIndexOf(File.separator, wildcardIndex) + 1);
            String globPattern = pattern.substring(basePath.length());

            if (basePath.isEmpty()) {
                basePath = ".";
            }

            File baseDir = new File(basePath);
            if (!baseDir.exists() || !baseDir.isDirectory()) {
                System.err.println("Warning: Base directory does not exist: " + basePath);
                return result;
            }

            // Convert glob to regex
            String regex = globToRegex(globPattern);

            // Find matching files
            findMatchingFiles(baseDir, "", regex, result);

        }
        catch (Exception e) {
            System.err.println("Warning: Error expanding glob pattern '" + pattern + "': " + e.getMessage());
        }

        return result;
    }





    /**
     * Convert a simple glob pattern to regex.
     */
    private static String globToRegex(String glob) {
        StringBuilder regex = new StringBuilder("^");
        for (char c : glob.toCharArray()) {
            switch (c) {
                case '*':
                    regex.append(".*");
                    break;
                case '?':
                    regex.append(".");
                    break;
                case '.':
                    regex.append("\\.");
                    break;
                default:
                    regex.append(c);
            }
        }
        regex.append("$");
        return regex.toString();
    }





    /**
     * Recursively find files matching the regex pattern.
     */
    private static void findMatchingFiles(File dir, String relativePath, String regex, List<String> result) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            String filePath = relativePath.isEmpty() ? file.getName() : relativePath + File.separator + file.getName();

            if (file.isFile() && filePath.matches(regex)) {
                result.add(file.getAbsolutePath());
            }
            else if (file.isDirectory()) {
                findMatchingFiles(file, filePath, regex, result);
            }
        }
    }
}
