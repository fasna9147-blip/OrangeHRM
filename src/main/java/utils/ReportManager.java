package utils;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.testng.ITestResult;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

/**
 * Utility class to generate a PDF test report using OpenPDF.
 * Keeps only the latest PDF report in test-output/pdf-reports/.
 */
public class ReportManager {

    // Folder where the PDF report will be saved
    private static final String PDF_FOLDER = "test-output/pdf-reports/";

    // Stores test results {testName, status, details} for the PDF table
    private static final List<String[]> testResults = new ArrayList<>();

    // Timestamp string used in the PDF filename
    private static String currentTimestamp;

    // Prevents duplicate initialization/finalization when multiple BaseClasses share one suite
    private static boolean initialized = false;

    /**
     * Call once before the test suite starts (@BeforeSuite).
     * Creates the PDF folder and clears previous in-memory results.
     */
    public static void startReport() {
        if (initialized) {
            return;
        }
        initialized = true;

        // Ensure the PDF report folder exists
        new File(PDF_FOLDER).mkdirs();

        // Clear any leftover results from earlier runs
        testResults.clear();

        // Create a date-time stamp safe for filenames
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
        currentTimestamp = LocalDateTime.now().format(formatter);
    }

    /**
     * Call after each @Test method (@AfterMethod) to record PASS, FAIL, or SKIP.
     */
    public static void logResult(ITestResult result) {
        String testName = result.getMethod().getMethodName();

        if (result.getStatus() == ITestResult.SUCCESS) {
            testResults.add(new String[] { testName, "PASS", "Test executed successfully" });

        } else if (result.getStatus() == ITestResult.FAILURE) {
            String error = (result.getThrowable() != null && result.getThrowable().getMessage() != null)
                    ? result.getThrowable().getMessage()
                    : "Test Failed";
            testResults.add(new String[] { testName, "FAIL", error });

        } else if (result.getStatus() == ITestResult.SKIP) {
            String reason = (result.getThrowable() != null && result.getThrowable().getMessage() != null)
                    ? result.getThrowable().getMessage()
                    : "Test Skipped";
            testResults.add(new String[] { testName, "SKIP", reason });
        }
    }

    /**
     * Call once after all tests finish (@AfterSuite).
     * Deletes old PDFs and generates the latest timestamped PDF report.
     */
    public static void endReport() {
        if (!initialized) {
            return;
        }

        // Delete old PDF files so only the newest PDF report remains
        deleteOldReports(PDF_FOLDER);

        // Generate the new timestamped PDF report
        generatePdfReport();

        initialized = false;
    }

    /**
     * Builds the PDF report using OpenPDF with summary counts and a results table.
     */
    private static void generatePdfReport() {
        String pdfReportPath = PDF_FOLDER + "TestReport_" + currentTimestamp + ".pdf";
        Document document = new Document(PageSize.A4);

        try {
            PdfWriter.getInstance(document, new FileOutputStream(pdfReportPath));
            document.open();

            // Fonts for title, subtitle, and table text
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font infoFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);

            // Add report title
            Paragraph title = new Paragraph("Selenium Automation Test Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);

            // Count passed, failed, and skipped tests
            int passed = 0, failed = 0, skipped = 0;
            for (String[] row : testResults) {
                if ("PASS".equals(row[1])) passed++;
                else if ("FAIL".equals(row[1])) failed++;
                else if ("SKIP".equals(row[1])) skipped++;
            }

            // Add execution date/time and summary
            Paragraph meta = new Paragraph(
                    "Generated: " + currentTimestamp + "\n"
                    + "Total Tests: " + testResults.size()
                    + "   |   Passed: " + passed
                    + "   |   Failed: " + failed
                    + "   |   Skipped: " + skipped,
                    infoFont);
            meta.setSpacingAfter(15);
            document.add(meta);

            // Create a 3-column table: Test Name | Status | Details
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.setWidths(new float[] { 3.5f, 1.5f, 5.0f });

            // Add table header cells
            String[] headers = { "Test Name", "Status", "Details" };
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setBackgroundColor(new Color(44, 62, 80));
                cell.setPadding(8);
                table.addCell(cell);
            }

            // Add a row for each test result
            for (String[] row : testResults) {
                PdfPCell nameCell = new PdfPCell(new Phrase(row[0], infoFont));
                nameCell.setPadding(6);
                table.addCell(nameCell);

                // Color-code the status text
                Color statusColor = "PASS".equals(row[1]) ? new Color(39, 174, 96)
                        : ("FAIL".equals(row[1]) ? Color.RED : new Color(243, 156, 18));
                Font statusFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, statusColor);
                PdfPCell statusCell = new PdfPCell(new Phrase(row[1], statusFont));
                statusCell.setPadding(6);
                table.addCell(statusCell);

                PdfPCell detailsCell = new PdfPCell(new Phrase(row[2], infoFont));
                detailsCell.setPadding(6);
                table.addCell(detailsCell);
            }

            document.add(table);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }

    /**
     * Deletes all existing files inside the given report folder.
     */
    private static void deleteOldReports(String folderPath) {
        File folder = new File(folderPath);
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        file.delete();
                    }
                }
            }
        }
    }
}
