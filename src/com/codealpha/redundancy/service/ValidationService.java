package com.codealpha.redundancy.service;

import com.codealpha.redundancy.model.DataRecord;
import java.util.ArrayList;
import java.util.List;

/**
 * Validates incoming data records before they are added to the database.
 * Checks format, completeness, and uniqueness.
 */
public class ValidationService {

    private final DatabaseService dbService;

    public ValidationService(DatabaseService dbService) {
        this.dbService = dbService;
    }

    // ── Main Validate Method ──
    public ValidationResult validate(DataRecord record) {
        List<String> errors   = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        // 1. Name validation
        if (record.getName() == null || record.getName().isBlank()) {
            errors.add("Name cannot be empty.");
        } else if (record.getName().length() < 2) {
            errors.add("Name must be at least 2 characters.");
        } else if (record.getName().length() > 50) {
            errors.add("Name must not exceed 50 characters.");
        } else if (!record.getName().matches("[a-zA-Z .'\\-]+")) {
            errors.add("Name contains invalid characters.");
        }

        // 2. Email validation
        if (record.getEmail() == null || record.getEmail().isBlank()) {
            errors.add("Email cannot be empty.");
        } else if (!record.getEmail().matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            errors.add("Invalid email format (example: name@domain.com).");
        } else if (dbService.emailExists(record.getEmail())) {
            warnings.add("Email already exists in database — this will be marked as DUPLICATE.");
        }

        // 3. Phone validation
        if (record.getPhone() == null || record.getPhone().isBlank()) {
            errors.add("Phone cannot be empty.");
        } else if (!record.getPhone().matches("^[0-9+\\-() ]{7,15}$")) {
            errors.add("Invalid phone format (digits only, 7–15 characters).");
        } else if (dbService.phoneExists(record.getPhone())) {
            warnings.add("Phone number already exists — this may be a duplicate.");
        }

        // 4. Category validation
        if (record.getCategory() == null || record.getCategory().isBlank()) {
            errors.add("Category cannot be empty.");
        } else {
            String cat = record.getCategory().toLowerCase();
            if (!cat.equals("customer") && !cat.equals("employee")
                    && !cat.equals("supplier") && !cat.equals("partner")
                    && !cat.equals("other")) {
                errors.add("Category must be: Customer, Employee, Supplier, Partner, or Other.");
            }
        }

        return new ValidationResult(errors, warnings);
    }

    // ── Inner Result Class ──
    public static class ValidationResult {
        private final List<String> errors;
        private final List<String> warnings;

        public ValidationResult(List<String> errors, List<String> warnings) {
            this.errors   = errors;
            this.warnings = warnings;
        }

        public boolean isValid()            { return errors.isEmpty(); }
        public boolean hasWarnings()        { return !warnings.isEmpty(); }
        public List<String> getErrors()     { return errors; }
        public List<String> getWarnings()   { return warnings; }
    }
}
