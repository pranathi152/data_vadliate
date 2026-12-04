package com.hrvalidator.controller;

import com.hrvalidator.model.DashboardSummary;
import com.hrvalidator.model.ValidationResult;
import com.hrvalidator.service.CsvService;
import com.hrvalidator.service.ValidationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.*;

@Controller
public class DashboardController {
    private static final String ROWS_KEY = "validatedRows";
    private static final String HEADERS_KEY = "csvHeaders";

    private final CsvService csvService;
    private final ValidationService validationService;

    public DashboardController(CsvService csvService, ValidationService validationService) {
        this.csvService = csvService;
        this.validationService = validationService;
    }

    @GetMapping("/")
    public String dashboard(HttpSession session, Model model) {
        populateDashboard(session, model);
        return "index";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file,
                         HttpSession session, RedirectAttributes redirect) {
        try {
            process(csvService.read(file), session);
            redirect.addFlashAttribute("success", "CSV uploaded and validated successfully.");
        } catch (Exception exception) {
            redirect.addFlashAttribute("error", safeMessage(exception));
        }
        return "redirect:/";
    }

    @PostMapping("/sample")
    public String loadSample(HttpSession session, RedirectAttributes redirect) {
        List<Map<String, String>> sample = sampleRows();
        process(sample, session);
        redirect.addFlashAttribute("success", "Sample dataset loaded. It contains valid and intentionally messy records.");
        return "redirect:/";
    }

    @GetMapping("/download/clean")
    public ResponseEntity<byte[]> downloadClean(HttpSession session) throws IOException {
        List<ValidationResult> valid = getRows(session).stream().filter(ValidationResult::isValid).toList();
        return download(csvService.write(getHeaders(session), valid, false), "clean_records.csv");
    }

    @GetMapping("/download/errors")
    public ResponseEntity<byte[]> downloadErrors(HttpSession session) throws IOException {
        List<ValidationResult> invalid = getRows(session).stream().filter(row -> !row.isValid()).toList();
        return download(csvService.write(getHeaders(session), invalid, true), "error_report.csv");
    }

    private void process(List<Map<String, String>> rows, HttpSession session) {
        session.setAttribute(HEADERS_KEY, validationService.getHeaders(rows));
        session.setAttribute(ROWS_KEY, validationService.validate(rows));
    }

    @SuppressWarnings("unchecked")
    private List<ValidationResult> getRows(HttpSession session) {
        Object value = session.getAttribute(ROWS_KEY);
        return value == null ? List.of() : (List<ValidationResult>) value;
    }

    @SuppressWarnings("unchecked")
    private List<String> getHeaders(HttpSession session) {
        Object value = session.getAttribute(HEADERS_KEY);
        return value == null ? List.of() : (List<String>) value;
    }

    private void populateDashboard(HttpSession session, Model model) {
        List<ValidationResult> rows = getRows(session);
        DashboardSummary summary = validationService.summarize(rows);
        model.addAttribute("rows", rows);
        model.addAttribute("headers", getHeaders(session));
        model.addAttribute("summary", summary);
        model.addAttribute("hasData", !rows.isEmpty());
        model.addAttribute("departmentLabels", summary.getDepartments().keySet());
        model.addAttribute("departmentValues", summary.getDepartments().values());
    }

    private ResponseEntity<byte[]> download(byte[] content, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(content);
    }

    private String safeMessage(Exception exception) {
        String message = exception.getMessage();
        return (message == null || message.isBlank()) ? "The CSV could not be processed." : message;
    }

    private List<Map<String, String>> sampleRows() {
        String[][] data = {
                {"Aarav Sharma","aarav.sharma@example.com","9876543210","123456789012","2024-01-15","Engineering","EMP001"},
                {"Diya Patel","diya.patel@example.com","9876543211","234567890123","15/02/2024","Human Resources","EMP002"},
                {"Kabir Nair","kabir.example.com","98765432","345678901234","2024-03-10","Finance","EMP003"},
                {"Meera Iyer","meera.iyer@example.com","9876543213","45678901234","2024-04-01","Engineering","EMP004"},
                {"","rohan@example.com","9876543214","567890123456","2024-04-12","Sales","EMP005"},
                {"Ishaan Gupta","ishaan@example.com","9876543215","678901234567","not-a-date","Sales","EMP006"},
                {"Ananya Rao","ananya.rao@example.com","9876543216","789012345678","2024-05-20","","EMP007"},
                {"Vikram Das","vikram.das@example.com","9876543217","890123456789","2024-06-05","Operations","EMP002"},
                {"Sara Khan","sara.khan@example.com","9876543218","901234567890","2024-06-18","Finance","EMP009"},
                {"Neil Joseph","neil.joseph@example.com","9876543219","012345678901","2024-07-01","Engineering","EMP010"}
        };
        List<Map<String, String>> rows = new ArrayList<>();
        List<String> headers = List.of("Name", "Email", "Phone", "Aadhaar", "Date of Joining", "Department", "Employee ID");
        for (String[] values : data) {
            Map<String, String> row = new LinkedHashMap<>();
            for (int i = 0; i < headers.size(); i++) row.put(headers.get(i), values[i]);
            rows.add(row);
        }
        return rows;
    }
}
