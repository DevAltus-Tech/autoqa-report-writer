package com.devaltus.autoqa.report.services;

import com.devaltus.autoqa.report.models.TestStatus;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileOutputStream;
import java.io.StringWriter;
import java.util.Collection;
import java.util.List;
import java.util.Properties;

/**
 * Generates HTML reports using Velocity templates.
 */
public class HtmlReportWriter {

    private static final Logger logger = LoggerFactory.getLogger(HtmlReportWriter.class);
    private final VelocityEngine velocityEngine;

    public HtmlReportWriter() {
        this.velocityEngine = new VelocityEngine();
        Properties props = new Properties();
        props.setProperty("resource.loader", "class");
        props.setProperty("class.resource.loader.class", "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
        this.velocityEngine.init(props);
    }

    /**
     * Generates an HTML report string.
     *
     * @param globalStatus   The overall status of the test run
     * @param completedTests Collection of completed tests
     * @param pendingTests   Collection of pending tests
     * @param logs           Relevant log entries
     * @param templatePath   Path to the Velocity template in the classpath
     * @return HTML report string
     */
    public String generateHtmlReport(
            TestStatus globalStatus,
            Collection<TestStatus> completedTests,
            Collection<TestStatus> pendingTests,
            List<String> logs,
            String templatePath) {

        VelocityContext context = new VelocityContext();
        context.put("globalStatus", globalStatus);
        context.put("completedTests", completedTests);
        context.put("pendingTests", pendingTests);
        context.put("logs", logs);

        Template template = velocityEngine.getTemplate(templatePath);
        StringWriter writer = new StringWriter();
        template.merge(context, writer);
        return writer.toString();
    }

    /**
     * Writes an HTML report to a file.
     *
     * @param reportContent The HTML content
     * @param filePath      The file path to write to
     * @return The written file path, or null if failed
     */
    public String writeHtmlReport(String reportContent, String filePath) {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            fos.write(reportContent.getBytes());
            logger.info("HTML report written to: {}", filePath);
            return filePath;
        } catch (Exception e) {
            logger.error("Error writing HTML report to {}", filePath, e);
            return null;
        }
    }
}
