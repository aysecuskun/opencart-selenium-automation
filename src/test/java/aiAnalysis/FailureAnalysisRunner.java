package aiAnalysis;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class FailureAnalysisRunner {

    public static void main(String[] args) throws IOException {
        Path reportsDirectory = args.length > 0
                ? Paths.get(args[0])
                : Paths.get("target", "surefire-reports");
        Path outputFile = args.length > 1
                ? Paths.get(args[1])
                : Paths.get("target", "ai-analysis", "failure-analysis.md");

        TestReport report = new TestReportReader().read(reportsDirectory);
        List<String> validationIssues = new EvidenceValidator().validate(report);

        System.out.println("Surefire suites: " + report.getSuiteCount());
        System.out.println("Tests: " + report.getParsedTests());
        System.out.println("Failures: " + report.getParsedFailures());
        System.out.println("Errors: " + report.getParsedErrors());
        System.out.println("Skipped: " + report.getParsedSkipped());

        String markdown;
        if (!validationIssues.isEmpty()) {
            System.out.println("Evidence validation failed. OpenAI analysis was not started.");
            markdown = validationFailureReport(report, validationIssues);
        } else if (report.getFailures().isEmpty()) {
            System.out.println("No failed tests. OpenAI API call was skipped.");
            markdown = "# Test Failure Analysis\n\nNo failed or errored test cases were found. "
                    + "No OpenAI API call was made.\n";
        } else {
            System.out.println("Evidence validation passed. Starting OpenAI failure analysis...");
            String analysis = new FailureAnalyzer().analyze(report);
            markdown = "# AI-Assisted Test Failure Analysis\n\n"
                    + "## Validated test summary\n\n"
                    + "- Tests: " + report.getParsedTests() + "\n"
                    + "- Failures: " + report.getParsedFailures() + "\n"
                    + "- Errors: " + report.getParsedErrors() + "\n"
                    + "- Skipped: " + report.getParsedSkipped() + "\n\n"
                    + "## Analysis\n\n" + analysis + "\n";
        }

        if (outputFile.getParent() != null) {
            Files.createDirectories(outputFile.getParent());
        }
        Files.write(outputFile, markdown.getBytes(StandardCharsets.UTF_8));
        System.out.println("Report written to: " + outputFile.toAbsolutePath());
    }

    private static String validationFailureReport(TestReport report, List<String> issues) {
        StringBuilder markdown = new StringBuilder("# AI Failure Analysis Blocked\n\n");
        markdown.append("The evidence validation gate detected inconsistencies. ")
                .append("No OpenAI API call was made.\n\n")
                .append("## Validation issues\n");
        for (String issue : issues) {
            markdown.append("- ").append(issue).append("\n");
        }
        markdown.append("\n## Parsed summary\n\n")
                .append("- Tests: ").append(report.getParsedTests()).append("\n")
                .append("- Failures: ").append(report.getParsedFailures()).append("\n")
                .append("- Errors: ").append(report.getParsedErrors()).append("\n")
                .append("- Skipped: ").append(report.getParsedSkipped()).append("\n");
        return markdown.toString();
    }
}
