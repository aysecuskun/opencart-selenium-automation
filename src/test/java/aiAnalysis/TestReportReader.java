package aiAnalysis;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class TestReportReader {

    public TestReport read(Path reportsDirectory) throws IOException {
        if (!Files.isDirectory(reportsDirectory)) {
            throw new IOException("Surefire report directory not found: " + reportsDirectory);
        }

        List<Path> reportFiles = new ArrayList<>();
        try (Stream<Path> paths = Files.list(reportsDirectory)) {
            paths.filter(path -> path.getFileName().toString().startsWith("TEST-")
                    && path.getFileName().toString().endsWith(".xml"))
                 .sorted()
                 .forEach(reportFiles::add);
        }

        if (reportFiles.isEmpty()) {
            throw new IOException("No TEST-*.xml Surefire reports found in: " + reportsDirectory);
        }

        Counters counters = new Counters();
        List<TestReport.FailureEvidence> failures = new ArrayList<>();
        List<String> parsingErrors = new ArrayList<>();

        for (Path reportFile : reportFiles) {
            try {
                parseReport(reportFile, counters, failures);
            } catch (Exception exception) {
                parsingErrors.add(reportFile.getFileName() + ": " + exception.getMessage());
            }
        }

        return new TestReport(counters.suites, counters.declaredTests,
                counters.declaredFailures, counters.declaredErrors, counters.declaredSkipped,
                counters.tests, counters.failures, counters.errors, counters.skipped,
                failures, parsingErrors);
    }

    private void parseReport(Path reportFile, Counters counters,
                             List<TestReport.FailureEvidence> failures) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

        Document document = factory.newDocumentBuilder().parse(reportFile.toFile());
        Element root = document.getDocumentElement();
        List<Element> suites = new ArrayList<>();

        if ("testsuite".equals(root.getTagName())) {
            suites.add(root);
        } else {
            NodeList suiteNodes = root.getElementsByTagName("testsuite");
            for (int i = 0; i < suiteNodes.getLength(); i++) {
                suites.add((Element) suiteNodes.item(i));
            }
        }

        for (Element suite : suites) {
            counters.suites++;
            counters.declaredTests += intAttribute(suite, "tests");
            counters.declaredFailures += intAttribute(suite, "failures");
            counters.declaredErrors += intAttribute(suite, "errors");
            counters.declaredSkipped += intAttribute(suite, "skipped");

            NodeList testCases = suite.getElementsByTagName("testcase");
            for (int i = 0; i < testCases.getLength(); i++) {
                Element testCase = (Element) testCases.item(i);
                counters.tests++;

                Element failure = directChild(testCase, "failure");
                Element error = directChild(testCase, "error");
                Element skipped = directChild(testCase, "skipped");

                if (error != null) {
                    counters.errors++;
                    failures.add(toEvidence(testCase, error, "ERROR"));
                } else if (failure != null) {
                    counters.failures++;
                    failures.add(toEvidence(testCase, failure, "FAILURE"));
                } else if (skipped != null) {
                    counters.skipped++;
                }
            }
        }
    }

    private TestReport.FailureEvidence toEvidence(Element testCase, Element issue, String outcome) {
        String className = testCase.getAttribute("classname");
        String testName = testCase.getAttribute("name");
        String message = issue.getAttribute("message");
        String stackTrace = issue.getTextContent();
        return new TestReport.FailureEvidence(className, testName, outcome, message, stackTrace);
    }

    private Element directChild(Element parent, String tagName) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element && tagName.equals(child.getNodeName())) {
                return (Element) child;
            }
        }
        return null;
    }

    private int intAttribute(Element element, String name) {
        String value = element.getAttribute(name);
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        return Integer.parseInt(value);
    }

    private static class Counters {
        int suites;
        int declaredTests;
        int declaredFailures;
        int declaredErrors;
        int declaredSkipped;
        int tests;
        int failures;
        int errors;
        int skipped;
    }
}
