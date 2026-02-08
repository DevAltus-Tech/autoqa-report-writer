# AutoQA Report Writer Library

This library provides utilities for generating HTML and JUnit XML reports for automated QA testing.

## Features
- **JUnit XML Generation**: Compatible with Azure DevOps, Jenkins, and other CI/CD platforms.
- **HTML Reports**: Professional HTML reports using Velocity templates.
- **Easy Integration**: Simple models and service classes.

## Getting Started

### 1. Add Dependency
Since this library is not published to a public repository, you have several options:

#### Option A: Local Maven Repository (Development)
Run `mvn install` in the library directory. This will add it to your `~/.m2/repository`.
Then add the following to your project's `pom.xml`:
```xml
<dependency>
    <groupId>com.devaltus.autoqa</groupId>
    <artifactId>autoqa-report-writer</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

#### Option B: System Path (Not recommended for CI/CD)
```xml
<dependency>
    <groupId>com.devaltus.autoqa</groupId>
    <artifactId>autoqa-report-writer</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <scope>system</scope>
    <systemPath>${project.basedir}/libs/autoqa-report-writer-1.0.0-SNAPSHOT.jar</systemPath>
</dependency>
```

#### Option C: Private Maven Repository (Recommended for DevOps)
Use a service like Azure Artifacts, AWS CodeArtifact, or Sonatype Nexus. Publish the library there and add the repository URL to your `pom.xml` or `settings.xml`.

#### Option D: Git Dependency (JitPack)
If the project is on a private GitHub repo, you can use JitPack with an Auth Token.

### 2. Usage Examples

#### Generating JUnit XML
```java
JUnitXmlReportWriter writer = new JUnitXmlReportWriter();
List<TestStatus> completed = Arrays.asList(
    new TestStatus("test-1", "PASS", "Success"),
    new TestStatus("test-2", "FAIL", "Error message")
);
List<TestStatus> pending = Collections.emptyList();
long totalTimeMs = 5000;

String xml = writer.generateXmlReport(completed, pending, totalTimeMs);
writer.writeXmlReport(completed, pending, totalTimeMs, "reports/test-results.xml");
```

#### Generating HTML Report
```java
HtmlReportWriter writer = new HtmlReportWriter();
TestStatus globalStatus = new TestStatus("Overall", "PASS", "All tests completed");
List<String> logs = Arrays.asList("Log 1", "Log 2");

String html = writer.generateHtmlReport(
    globalStatus, 
    completedTests, 
    pendingTests, 
    logs, 
    "templates/report.vm"
);
writer.writeHtmlReport(html, "reports/report.html");
```

## Documentation for DevOps
To integrate this into an Azure DevOps pipeline:
1. Ensure the library is available (via private feed or building it in a previous step).
2. Run your tests and use the library to generate `test-results.xml`.
3. Use the `PublishTestResults@2` task:
```yaml
- task: PublishTestResults@2
  inputs:
    testResultsFormat: 'JUnit'
    testResultsFiles: '**/test-results.xml'
```
