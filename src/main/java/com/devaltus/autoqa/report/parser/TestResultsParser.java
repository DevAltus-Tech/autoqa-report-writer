package com.devaltus.autoqa.report.parser;

import com.devaltus.autoqa.report.models.TestCase;
import com.devaltus.autoqa.report.models.TestSuite;
import com.devaltus.autoqa.report.models.TestSuites;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Parses JUnit XML test results into Java objects.
 */
public class TestResultsParser {

    /**
     * Parse the JUnit XML file and return a TestSuites object.
     */
    public TestSuites parse(String xmlFilePath) throws Exception {
        File xmlFile = new File(xmlFilePath);
        if (!xmlFile.exists()) {
            throw new IllegalArgumentException("XML file not found: " + xmlFilePath);
        }

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(xmlFile);
        document.getDocumentElement().normalize();

        TestSuites testSuites = new TestSuites();
        Element root = document.getDocumentElement();

        // Set generation timestamp
        testSuites.setGeneratedAt(ZonedDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z")));

        // Parse root testsuites element
        if ("testsuites".equals(root.getTagName())) {
            testSuites.setName(getAttributeOrDefault(root, "name", "Test Results"));
            testSuites.setTotalTests(parseIntAttribute(root, "tests", 0));
            testSuites.setTotalTime(parseDoubleAttribute(root, "time", 0.0));
            testSuites.setTotalFailures(parseIntAttribute(root, "failures", 0));
            testSuites.setTotalErrors(parseIntAttribute(root, "errors", 0));
            testSuites.setTotalSkipped(parseIntAttribute(root, "skipped", 0));

            // Parse child testsuite elements
            NodeList suiteNodes = root.getElementsByTagName("testsuite");
            for (int i = 0; i < suiteNodes.getLength(); i++) {
                Node node = suiteNodes.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element suiteElement = (Element) node;
                    TestSuite testSuite = parseTestSuite(suiteElement);
                    testSuites.addTestSuite(testSuite);
                }
            }

            // Calculate totals from suites if not specified at root level
            if (testSuites.getTotalTests() == 0) {
                int totalTests = 0;
                int totalFailures = 0;
                int totalErrors = 0;
                int totalSkipped = 0;
                double totalTime = 0;
                for (TestSuite suite : testSuites.getTestSuites()) {
                    totalTests += suite.getTests();
                    totalFailures += suite.getFailures();
                    totalErrors += suite.getErrors();
                    totalSkipped += suite.getSkipped();
                    totalTime += suite.getTime();
                }
                testSuites.setTotalTests(totalTests);
                testSuites.setTotalFailures(totalFailures);
                testSuites.setTotalErrors(totalErrors);
                testSuites.setTotalSkipped(totalSkipped);
                testSuites.setTotalTime(totalTime);
            }
        } else if ("testsuite".equals(root.getTagName())) {
            // Single testsuite at root
            testSuites.setName("Test Results");
            TestSuite testSuite = parseTestSuite(root);
            testSuites.addTestSuite(testSuite);
            testSuites.setTotalTests(testSuite.getTests());
            testSuites.setTotalFailures(testSuite.getFailures());
            testSuites.setTotalErrors(testSuite.getErrors());
            testSuites.setTotalSkipped(testSuite.getSkipped());
            testSuites.setTotalTime(testSuite.getTime());
        }

        return testSuites;
    }

    private TestSuite parseTestSuite(Element suiteElement) {
        TestSuite testSuite = new TestSuite();
        testSuite.setName(getAttributeOrDefault(suiteElement, "name", "Unknown Suite"));
        testSuite.setId(getAttributeOrDefault(suiteElement, "id", ""));
        testSuite.setTimestamp(getAttributeOrDefault(suiteElement, "timestamp", ""));
        testSuite.setTests(parseIntAttribute(suiteElement, "tests", 0));
        testSuite.setFailures(parseIntAttribute(suiteElement, "failures", 0));
        testSuite.setErrors(parseIntAttribute(suiteElement, "errors", 0));
        testSuite.setSkipped(parseIntAttribute(suiteElement, "skipped", 0));
        testSuite.setTime(parseDoubleAttribute(suiteElement, "time", 0.0));

        // Parse child testcase elements
        NodeList caseNodes = suiteElement.getElementsByTagName("testcase");
        for (int i = 0; i < caseNodes.getLength(); i++) {
            Node node = caseNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element caseElement = (Element) node;
                TestCase testCase = parseTestCase(caseElement);
                testSuite.addTestCase(testCase);
            }
        }

        return testSuite;
    }

    private TestCase parseTestCase(Element caseElement) {
        TestCase testCase = new TestCase();
        testCase.setName(getAttributeOrDefault(caseElement, "name", "Unknown Test"));
        testCase.setClassName(getAttributeOrDefault(caseElement, "classname", ""));
        testCase.setTime(parseDoubleAttribute(caseElement, "time", 0.0));

        // Check for failure element
        NodeList failureNodes = caseElement.getElementsByTagName("failure");
        if (failureNodes.getLength() > 0) {
            Element failure = (Element) failureNodes.item(0);
            testCase.setFailureMessage(getAttributeOrDefault(failure, "message", ""));
            testCase.setFailureType(getAttributeOrDefault(failure, "type", ""));
            testCase.setFailureText(failure.getTextContent());
        }

        // Check for error element
        NodeList errorNodes = caseElement.getElementsByTagName("error");
        if (errorNodes.getLength() > 0) {
            Element error = (Element) errorNodes.item(0);
            testCase.setErrorMessage(getAttributeOrDefault(error, "message", ""));
            testCase.setErrorType(getAttributeOrDefault(error, "type", ""));
            testCase.setErrorText(error.getTextContent());
        }

        // Check for skipped element
        NodeList skippedNodes = caseElement.getElementsByTagName("skipped");
        if (skippedNodes.getLength() > 0) {
            testCase.setSkipped(true);
            Element skipped = (Element) skippedNodes.item(0);
            testCase.setSkipMessage(getAttributeOrDefault(skipped, "message", skipped.getTextContent()));
        }

        return testCase;
    }

    private String getAttributeOrDefault(Element element, String attributeName, String defaultValue) {
        String value = element.getAttribute(attributeName);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    private int parseIntAttribute(Element element, String attributeName, int defaultValue) {
        String value = element.getAttribute(attributeName);
        if (value != null && !value.isEmpty()) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private double parseDoubleAttribute(Element element, String attributeName, double defaultValue) {
        String value = element.getAttribute(attributeName);
        if (value != null && !value.isEmpty()) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
}
