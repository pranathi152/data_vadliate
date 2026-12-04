package com.hrvalidator.service;

import com.hrvalidator.model.ValidationResult;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class CsvService {
    public List<Map<String, String>> read(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please choose a non-empty CSV file.");
        }

        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreEmptyLines(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {

            List<String> headers = new ArrayList<>(parser.getHeaderNames());
            if (headers.isEmpty()) throw new IllegalArgumentException("The CSV file must contain a header row.");

            // Remove a UTF-8 BOM and whitespace from column names.
            for (int i = 0; i < headers.size(); i++) {
                headers.set(i, headers.get(i).replace("\uFEFF", "").trim());
            }

            List<Map<String, String>> rows = new ArrayList<>();
            for (CSVRecord record : parser) {
                Map<String, String> row = new LinkedHashMap<>();
                for (int i = 0; i < headers.size(); i++) {
                    String header = headers.get(i);
                    String value = i < record.size() ? record.get(i).trim() : "";
                    row.put(header, value);
                }
                if (row.values().stream().anyMatch(value -> !value.isBlank())) {
                    rows.add(row);
                }
            }
            return rows;
        }
    }

    public byte[] write(List<String> headers, List<ValidationResult> rows,
                        boolean includeErrors) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (Writer writer = new OutputStreamWriter(output, StandardCharsets.UTF_8);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
            List<String> outputHeaders = new ArrayList<>(headers);
            if (includeErrors) {
                outputHeaders.add("Validation Status");
                outputHeaders.add("Error Reasons");
            }
            printer.printRecord(outputHeaders);

            for (ValidationResult result : rows) {
                List<String> values = new ArrayList<>();
                for (String header : headers) {
                    String value = result.getValues().getOrDefault(header, "");
                    if (header.equalsIgnoreCase("Aadhaar")) value = result.getMaskedAadhaar();
                    values.add(safeSpreadsheetValue(value));
                }
                if (includeErrors) {
                    values.add(result.getStatus());
                    values.add(safeSpreadsheetValue(String.join("; ", result.getErrors())));
                }
                printer.printRecord(values);
            }
        }
        return output.toByteArray();
    }

    // Prevent exported text from being interpreted as a spreadsheet formula.
    private String safeSpreadsheetValue(String value) {
        if (value != null && !value.isEmpty() && "=+-@".indexOf(value.charAt(0)) >= 0) {
            return "'" + value;
        }
        return value == null ? "" : value;
    }
}
