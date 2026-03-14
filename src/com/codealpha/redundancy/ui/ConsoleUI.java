package com.codealpha.redundancy.ui;

import com.codealpha.redundancy.model.DataRecord;
import com.codealpha.redundancy.service.DatabaseService;
import com.codealpha.redundancy.service.RedundancyService;
import com.codealpha.redundancy.service.ValidationService;

import java.util.List;
import java.util.Scanner;

/**
 * Interactive console menu for the Data Redundancy Removal System.
 * Provides full CRUD operations with duplicate detection and removal.
 */
public class ConsoleUI {

    private final DatabaseService   dbService;
    private final ValidationService validationService;
    private final RedundancyService redundancyService;
    private final Scanner           scanner;

    public ConsoleUI(DatabaseService dbService) {
        this.dbService         = dbService;
        this.validationService = new ValidationService(dbService);
        this.redundancyService = new RedundancyService(dbService);
        this.scanner           = new Scanner(System.in);
    }

    // ── Start ──
    public void start() {
        System.out.println("  Type the number of an option and press Enter.");
        System.out.println();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addRecord();
                case "2" -> viewAllRecords();
                case "3" -> detectDuplicates();
                case "4" -> viewDuplicates();
                case "5" -> removeDuplicates();
                case "6" -> viewUniqueRecords();
                case "7" -> generateReport();
                case "8" -> deleteRecord();
                case "9" -> loadSampleData();
                case "0" -> {
                    System.out.println();
                    System.out.println("  Thank you for using Data Redundancy Removal System.");
                    System.out.println("  CodeAlpha Internship — Neha Mirsa Sajid");
                    System.out.println("  Goodbye! 👋");
                    dbService.close();
                    running = false;
                }
                default -> System.out.println("\n  [!] Invalid option. Please enter a number 0–9.\n");
            }
        }
    }

    // ── Print Menu ──
    private void printMenu() {
        int total  = dbService.getTotalCount();
        int unique = dbService.getUniqueCount();
        int dups   = dbService.getDuplicateCount();

        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.printf ("│  MENU          Total: %-5d Unique: %-5d Dups: %-4d │%n",
                           total, unique, dups);
        System.out.println("├─────────────────────────────────────────────────────┤");
        System.out.println("│  1. Add New Record                                  │");
        System.out.println("│  2. View All Records                                │");
        System.out.println("│  3. Detect Duplicates (Scan Database)               │");
        System.out.println("│  4. View Duplicate Records                          │");
        System.out.println("│  5. Remove All Duplicates                           │");
        System.out.println("│  6. View Unique Records Only                        │");
        System.out.println("│  7. Generate Redundancy Report                      │");
        System.out.println("│  8. Delete a Record by ID                           │");
        System.out.println("│  9. Load Sample Data (for testing)                  │");
        System.out.println("│  0. Exit                                            │");
        System.out.println("└─────────────────────────────────────────────────────┘");
        System.out.print("  Enter your choice: ");
    }

    // ── Option 1: Add Record ──
    private void addRecord() {
        System.out.println("\n  ── ADD NEW RECORD ─────────────────────────────");

        System.out.print("  Name     : ");
        String name = scanner.nextLine().trim();

        System.out.print("  Email    : ");
        String email = scanner.nextLine().trim();

        System.out.print("  Phone    : ");
        String phone = scanner.nextLine().trim();

        System.out.println("  Category (Customer / Employee / Supplier / Partner / Other)");
        System.out.print("  Category : ");
        String category = scanner.nextLine().trim();

        DataRecord record = new DataRecord(name, email, phone, category);

        // Validate
        ValidationService.ValidationResult result = validationService.validate(record);

        if (!result.isValid()) {
            System.out.println("\n  [✗] Validation Failed — Record NOT saved:");
            result.getErrors().forEach(e -> System.out.println("      • " + e));
            System.out.println();
            return;
        }

        if (result.hasWarnings()) {
            System.out.println("\n  [⚠] Warnings:");
            result.getWarnings().forEach(w -> System.out.println("      • " + w));

            // Mark as duplicate if email exists
            String classification = redundancyService.classify(record);
            if (classification.startsWith("DUPLICATE")) {
                record.setStatus("DUPLICATE");
                System.out.println("  [!] Record will be saved and marked as DUPLICATE.");
            }
        }

        boolean saved = dbService.addRecord(record);
        if (saved) {
            System.out.println("\n  [✓] Record saved successfully!");
            if (record.getStatus().equals("UNIQUE")) {
                System.out.println("  [✓] Status: UNIQUE — data integrity maintained.");
            } else {
                System.out.println("  [!] Status: DUPLICATE — flagged for review.");
            }
        } else {
            System.out.println("\n  [✗] Failed to save record.");
        }
        System.out.println();
    }

    // ── Option 2: View All Records ──
    private void viewAllRecords() {
        System.out.println("\n  ── ALL RECORDS ────────────────────────────────");
        List<DataRecord> records = dbService.getAllRecords();

        if (records.isEmpty()) {
            System.out.println("  No records found. Use option 9 to load sample data.");
        } else {
            System.out.println("  " + DataRecord.tableDivider());
            System.out.println("  " + DataRecord.tableHeader());
            System.out.println("  " + DataRecord.tableDivider());
            for (DataRecord r : records) {
                System.out.println("  " + r);
            }
            System.out.println("  " + DataRecord.tableDivider());
            System.out.printf("  Total: %d records%n", records.size());
        }
        System.out.println();
    }

    // ── Option 3: Detect Duplicates ──
    private void detectDuplicates() {
        System.out.println("\n  ── SCANNING FOR DUPLICATES ────────────────────");
        System.out.println("  Scanning database for redundant entries...");

        int found = redundancyService.scanAllDuplicates();

        if (found == 0) {
            System.out.println("  [✓] Scan complete — No duplicates found!");
            System.out.println("  [✓] Database is clean and accurate.");
        } else {
            System.out.printf("  [!] Scan complete — %d duplicate(s) detected and marked.%n", found);
            System.out.println("  [!] Use option 4 to view them.");
            System.out.println("  [!] Use option 5 to remove them.");
        }
        System.out.println();
    }

    // ── Option 4: View Duplicates ──
    private void viewDuplicates() {
        System.out.println("\n  ── DUPLICATE RECORDS ──────────────────────────");
        List<DataRecord> dups = dbService.getDuplicateRecords();

        if (dups.isEmpty()) {
            System.out.println("  [✓] No duplicate records found.");
            System.out.println("  [✓] Run option 3 first to scan the database.");
        } else {
            System.out.println("  " + DataRecord.tableDivider());
            System.out.println("  " + DataRecord.tableHeader());
            System.out.println("  " + DataRecord.tableDivider());
            for (DataRecord r : dups) {
                System.out.println("  " + r);
            }
            System.out.println("  " + DataRecord.tableDivider());
            System.out.printf("  Found: %d duplicate(s)%n", dups.size());
        }
        System.out.println();
    }

    // ── Option 5: Remove Duplicates ──
    private void removeDuplicates() {
        System.out.println("\n  ── REMOVE DUPLICATES ──────────────────────────");

        int dupCount = dbService.getDuplicateCount();
        if (dupCount == 0) {
            System.out.println("  [✓] No duplicates to remove.");
            System.out.println("  [✓] Run option 3 first to detect duplicates.");
            System.out.println();
            return;
        }

        System.out.printf("  [!] %d duplicate record(s) will be permanently deleted.%n", dupCount);
        System.out.print("  Are you sure? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("y")) {
            int removed = dbService.deleteDuplicates();
            System.out.printf("%n  [✓] %d duplicate record(s) successfully removed!%n", removed);
            System.out.println("  [✓] Database now contains only unique, verified data.");
            System.out.printf("  [✓] Remaining unique records: %d%n", dbService.getUniqueCount());
        } else {
            System.out.println("\n  [!] Operation cancelled. No records deleted.");
        }
        System.out.println();
    }

    // ── Option 6: View Unique Records ──
    private void viewUniqueRecords() {
        System.out.println("\n  ── UNIQUE RECORDS ONLY ────────────────────────");
        List<DataRecord> records = dbService.getUniqueRecords();

        if (records.isEmpty()) {
            System.out.println("  No unique records found.");
        } else {
            System.out.println("  " + DataRecord.tableDivider());
            System.out.println("  " + DataRecord.tableHeader());
            System.out.println("  " + DataRecord.tableDivider());
            for (DataRecord r : records) {
                System.out.println("  " + r);
            }
            System.out.println("  " + DataRecord.tableDivider());
            System.out.printf("  Clean records: %d%n", records.size());
        }
        System.out.println();
    }

    // ── Option 7: Generate Report ──
    private void generateReport() {
        System.out.println("\n  ── GENERATING REPORT ──────────────────────────");

        // Run scan first
        redundancyService.scanAllDuplicates();

        // Print report
        redundancyService.printReport();
    }

    // ── Option 8: Delete by ID ──
    private void deleteRecord() {
        System.out.println("\n  ── DELETE RECORD BY ID ────────────────────────");
        System.out.print("  Enter Record ID to delete: ");
        String input = scanner.nextLine().trim();

        try {
            int id = Integer.parseInt(input);
            System.out.printf("  Delete record ID %d? (yes/no): ", id);
            String confirm = scanner.nextLine().trim().toLowerCase();

            if (confirm.equals("yes") || confirm.equals("y")) {
                boolean deleted = dbService.deleteById(id);
                if (deleted) {
                    System.out.printf("%n  [✓] Record ID %d deleted successfully.%n", id);
                } else {
                    System.out.printf("%n  [✗] Record ID %d not found.%n", id);
                }
            } else {
                System.out.println("\n  [!] Cancelled. No record deleted.");
            }
        } catch (NumberFormatException e) {
            System.out.println("\n  [✗] Invalid ID. Please enter a number.");
        }
        System.out.println();
    }

    // ── Option 9: Load Sample Data ──
    private void loadSampleData() {
        System.out.println("\n  ── LOADING SAMPLE DATA ────────────────────────");
        System.out.println("  This will add 10 sample records (including duplicates).");
        System.out.print("  Continue? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("y")) {
            dbService.seedSampleData();
            System.out.println("  [✓] Sample data loaded!");
            System.out.println("  [✓] Now run option 3 to detect duplicates.");
        } else {
            System.out.println("  [!] Cancelled.");
        }
        System.out.println();
    }
}
