package com.hrvalidator.service;

import com.hrvalidator.model.ValidationResult;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ValidationServiceTest {
    private final ValidationService service = new ValidationService();

    @Test
    void acceptsValidRecord() {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("Name", "Aarav Sharma");
        row.put("Email", "aarav@example.com");
        row.put("Phone", "9876543210");
        row.put("Aadhaar", "123456789012");
        row.put("Date of Joining", "2024-01-15");
        row.put("Department", "Engineering");
        row.put("Employee ID", "EMP001");

        List<ValidationResult> results = service.validate(List.of(row));
        assertTrue(results.get(0).isValid());
        assertEquals("XXXX-XXXX-9012", results.get(0).getMaskedAadhaar());
    }

    @Test
    void detectsDuplicateEmployeeIds() {
        Map<String, String> first = validRow("EMP001");
        Map<String, String> second = validRow("EMP001");

        List<ValidationResult> results = service.validate(List.of(first, second));
        assertFalse(results.get(0).isValid());
        assertTrue(results.get(0).getErrors().stream().anyMatch(error -> error.contains("Duplicate Employee ID")));
    }

    private Map<String, String> validRow(String id) {
        Map<String, String> row = new LinkedHashMap<>();
        row.put("Name", "Test User");
        row.put("Email", "test@example.com");
        row.put("Phone", "9876543210");
        row.put("Aadhaar", "123456789012");
        row.put("Date of Joining", "2024-01-15");
        row.put("Department", "Engineering");
        row.put("Employee ID", id);
        return row;
    }
}
