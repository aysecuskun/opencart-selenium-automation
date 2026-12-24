# OpenCart Selenium Automation

## Project Overview

This project is a Java-based Selenium WebDriver automation framework for the OpenCart e-commerce application. It uses Maven and TestNG and follows the Page Object Model (POM) to keep page interactions separate from test scenarios.

The repository also includes an evidence-based, AI-assisted test failure analysis workflow. It reads Maven Surefire XML reports, validates the reported test counters against the parsed test cases, and sends only validated failed/error evidence to the OpenAI API.

## Technologies

- Java
- Selenium WebDriver
- TestNG
- Maven
- Page Object Model (POM)
- OpenAI Java SDK
- Git & GitHub

## Project Structure

```text
src/test/java
├── aiAnalysis
│   ├── OpenAIConnectionTest.java
│   ├── TestReport.java
│   ├── TestReportReader.java
│   ├── EvidenceValidator.java
│   ├── FailureAnalyzer.java
│   └── FailureAnalysisRunner.java
├── pages
├── testBase
└── testCases
```

## UI Automation Coverage

The Selenium/TestNG suite covers the main OpenCart user journeys:

- Authentication: positive and negative login scenarios
- Product and search: product search, product details, price/image checks
- Basket: add product, quantity, removal, basket totals and empty basket
- Checkout: page, address, shipping and payment validations
- Order: end-to-end checkout and order completion scenarios

The Page Object Model keeps locators and page actions in page classes. Test classes execute scenarios and assert expected behavior. TestNG DataProviders are used where multiple input sets are needed.

## AI-Assisted Failure Analysis

### Architecture

```text
Selenium / TestNG
       |
       v
Maven Surefire XML reports
       |
       v
TestReportReader
       |
       v
EvidenceValidator
       |
       +---- validation mismatch ---> Stop (no AI request)
       |
       v
FailureAnalyzer (OpenAI API)
       |
       v
Markdown failure analysis report
```

### How it works

1. TestNG executes the automated tests through Maven Surefire.
2. Surefire writes XML reports to `target/surefire-reports`.
3. `TestReportReader` parses suite summaries and individual test-case outcomes.
4. `EvidenceValidator` compares the declared test, failure, error and skipped counters with the parsed test cases.
5. If validation fails, the workflow stops before making an OpenAI API request.
6. If all tests pass, the OpenAI API is not called.
7. If validated failures or errors exist, only those failure details are sent to the OpenAI API for analysis.
8. The analysis is written to `target/ai-analysis/failure-analysis.md`.

The AI output is advisory. It separates observed evidence from hypotheses and unknowns and suggests follow-up checks. It does not replace QA verification or make release decisions.

### Configuration

Set your OpenAI API key as an environment variable. Do not commit API keys to the repository.

Windows Command Prompt:

```bat
set OPENAI_API_KEY=your_api_key
```

PowerShell:

```powershell
$env:OPENAI_API_KEY="your_api_key"
```

The integration uses the OpenAI Java SDK and the `GPT_6_2_SOL` model.

### Run the tests

Make sure the OpenCart application is running at the URL configured in `testBase/BaseClass.java`, then run:

```bash
mvn clean test
```

Surefire XML reports are generated under `target/surefire-reports`. If Maven reports test failures, the XML reports remain available for the separate analysis step.

### Run the AI failure analysis

From the project root:

```bat
mvn -DskipTests test-compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=aiAnalysis.FailureAnalysisRunner -Dexec.classpathScope=test
```

The runner uses `target/surefire-reports` by default and writes the Markdown result to:

```text
target/ai-analysis/failure-analysis.md
```

Optional command-line arguments can override the reports directory and output file:

```bat
mvn -DskipTests test-compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=aiAnalysis.FailureAnalysisRunner -Dexec.classpathScope=test -Dexec.args="target/surefire-reports target/ai-analysis/custom-report.md"
```

## GitHub Actions Validation

The GitHub Actions workflow currently runs a Maven compile validation with:

```bash
mvn --batch-mode -DskipTests test-compile
```

This checks that the Java production and test sources compile, but it does **not** execute the Selenium tests. The OpenCart application is currently hosted on the developer's local machine, so a standard GitHub-hosted runner cannot reach that local application. The full Selenium/TestNG suite and the subsequent AI failure analysis are therefore run locally. Running the browser suite automatically in CI will require a reachable test environment or a carefully configured self-hosted runner.

## Important Notes

- The report reader currently targets Maven Surefire `TEST-*.xml` files.
- Evidence validation is a gate: inconsistent counters prevent AI analysis.
- Passing tests are not sent to the model.
- Stack traces are limited before submission and common credential/email patterns are redacted, but report data should still be reviewed before sharing.
- AI-generated explanations are hypotheses until confirmed through debugging and test evidence.
- The OpenAI API key must be supplied through the environment and must never be committed.

## Project Status

The Selenium automation suite and the Java OpenAI API connection are in place. The AI-assisted failure-analysis workflow adds structured report parsing, evidence validation, conditional model analysis, and a Markdown output report.
