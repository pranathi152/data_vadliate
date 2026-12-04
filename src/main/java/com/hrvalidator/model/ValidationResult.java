package com.hrvalidator.model;

import java.util.List;
import java.util.Map;

public class ValidationResult {
    private final Map<String, String> values;
    private final List<String> errors;

    public ValidationResult(Map<String, String> values, List<String> errors) {
        this.values = values;
        this.errors = errors;
    }

    public Map<String, String> getValues() { return values; }
    public List<String> getErrors() { return errors; }
    public boolean isValid() { return errors.isEmpty(); }

    public String getStatus() {
        return isValid() ? "VALID" : "INVALID";
    }

    public String getMaskedAadhaar() {
        String value = values.getOrDefault("Aadhaar", "").replaceAll("\\D", "");
        if (value.isBlank()) return "";
        String lastFour = value.length() <= 4 ? value : value.substring(value.length() - 4);
        return "XXXX-XXXX-" + lastFour;
    }
}
