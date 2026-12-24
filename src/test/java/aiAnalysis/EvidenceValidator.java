package aiAnalysis;

import java.util.ArrayList;
import java.util.List;

public class EvidenceValidator {

    public List<String> validate(TestReport report) {
        List<String> issues = new ArrayList<>();
        issues.addAll(report.getParsingErrors());

        compare("tests", report.getDeclaredTests(), report.getParsedTests(), issues);
        compare("failures", report.getDeclaredFailures(), report.getParsedFailures(), issues);
        compare("errors", report.getDeclaredErrors(), report.getParsedErrors(), issues);
        compare("skipped", report.getDeclaredSkipped(), report.getParsedSkipped(), issues);

        return issues;
    }

    private void compare(String field, int declared, int parsed, List<String> issues) {
        if (declared != parsed) {
            issues.add(field + " count mismatch: XML summary=" + declared
                    + ", parsed test cases=" + parsed);
        }
    }
}
