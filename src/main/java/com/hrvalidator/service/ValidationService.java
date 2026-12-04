package com.hrvalidator.service;

import com.hrvalidator.model.DashboardSummary;
import com.hrvalidator.model.ValidationResult;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class ValidationService {
    private static final List<String> REQUIRED_COLUMNS = List.of(
            "Name", "Email", "Phone", "Aadhaar", "Date of Joining", "Department", "Employee ID"
    );
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\d{10}$");
    private static final Pattern AADHAAR = Pattern.compile("^\\d{12}$");
    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("MM/dd/uuuu").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("d-M-uuuu").withResolverStyle(ResolverStyle.STRICT)
    );

    public List<ValidationResult> validate(List<Map<String, String>> rows) {
        Set<String> available = new HashSet<>();
        if (!rows.isEmpty()) {
            rows.get(0).keySet().forEach(key -> available.add(normalize(key)));
        }

        Map<String, Integer> idCounts = new HashMap<>();
        for (Map<String, String> row : rows) {
            String id = get(row, "Employee ID");
            if (!id.isBlank()) idCounts.merge(id.toLowerCase(Locale.ROOT), 1, Integer::sum);
        }

        List<ValidationResult> results = new ArrayList<>();
        for (Map<String, String> row : rows) {
            List<String> errors = new ArrayList<>();

            for (String required : REQUIRED_COLUMNS) {
                if (!available.contains(normalize(required))) {
                    errors.add("Missing required column: " + required);
                }
            }

            if (available.contains(normalize("Name")) && get(row, "Name").isBlank()) {
                errors.add("Name is required");
            }
            if (available.contains(normalize("Email")) && !EMAIL.matcher(get(row, "Email")).matches()) {
                errors.add("Email format is invalid");
            }
            if (available.contains(normalize("Phone")) && !PHONE.matcher(get(row, "Phone")).matches()) {
                errors.add("Phone must contain exactly 10 digits");
            }
            if (available.contains(normalize("Aadhaar")) && !AADHAAR.matcher(get(row, "Aadhaar")).matches()) {
                errors.add("Aadhaar must contain exactly 12 digits");
            }
            if (available.contains(normalize("Date of Joining")) && !isValidDate(get(row, "Date of Joining"))) {
                errors.add("Date of Joining is invalid (accepted: yyyy-MM-dd, dd/MM/yyyy, MM/dd/yyyy, dd-MM-yyyy)");
            }
            if (available.contains(normalize("Department")) && get(row, "Department").isBlank()) {
                errors.add("Department is required");
            }
            if (available.contains(normalize("Employee ID"))) {
                String id = get(row, "Employee ID");
                if (id.isBlank()) errors.add("Employee ID is required");
                else if (idCounts.getOrDefault(id.toLowerCase(Locale.ROOT), 0) > 1) {
                    errors.add("Duplicate Employee ID: " + id);
                }
            }
            results.add(new ValidationResult(new LinkedHashMap<>(row), errors));
        }
        return results;
    }

    public DashboardSummary summarize(List<ValidationResult> results) {
        int valid = 0;
        Map<String, Integer> departments = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (ValidationResult result : results) {
            if (result.isValid()) valid++;
            String department = get(result.getValues(), "Department");
            if (!department.isBlank()) departments.merge(department, 1, Integer::sum);
        }
        int total = results.size();
        int invalid = total - valid;
        double quality = total == 0 ? 0 : Math.round(valid * 1000.0 / total) / 10.0;
        return new DashboardSummary(total, valid, invalid, quality, departments);
    }

    public List<String> getHeaders(List<Map<String, String>> rows) {
        return rows.isEmpty() ? new ArrayList<>() : new ArrayList<>(rows.get(0).keySet());
    }

    private String get(Map<String, String> row, String expected) {
        for (Map.Entry<String, String> entry : row.entrySet()) {
            if (normalize(entry.getKey()).equals(normalize(expected))) {
                return entry.getValue() == null ? "" : entry.getValue().trim();
            }
        }
        return "";
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private boolean isValidDate(String value) {
        if (value == null || value.isBlank()) return false;
        for (DateTimeFormatter formatter : DATE_FORMATS) {
            try {
                LocalDate.parse(value.trim(), formatter);
                return true;
            } catch (DateTimeParseException ignored) {
                // Try the next supported date pattern.
            }
        }
        return false;
    }
}
