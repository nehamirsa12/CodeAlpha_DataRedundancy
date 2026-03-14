package com.codealpha.redundancy.service;

import com.codealpha.redundancy.model.DataRecord;
import java.util.List;

/**
 * Core engine for detecting and classifying data redundancy.
 * Uses exact match and fuzzy matching to identify duplicates.
 */
public class RedundancyService {

    private final DatabaseService dbService;

    public RedundancyService(DatabaseService dbService) {
        this.dbService = dbService;
    }

    // ── Full Scan: Detect All Duplicates ──
    public int scanAllDuplicates() {
        return dbService.scanAndMarkDuplicates();
    }

    // ── Classify A Single Record ──
    public String classify(DataRecord record) {
        if (dbService.emailExists(record.getEmail())) {
            return "DUPLICATE — Email already exists";
        }
        if (dbService.phoneExists(record.getPhone())) {
            return "DUPLICATE — Phone already exists";
        }
        return "UNIQUE";
    }

    // ── Generate Redundancy Report ──
    public void printReport() {
        int total     = dbService.getTotalCount();
        int unique    = dbService.getUniqueCount();
        int duplicate = dbService.getDuplicateCount();
        double dupPct = total > 0 ? (duplicate * 100.0 / total) : 0;
        double uniPct = total > 0 ? (unique    * 100.0 / total) : 0;

        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║         DATA REDUNDANCY REPORT           ║");
        System.out.println("  ╠══════════════════════════════════════════╣");
        System.out.printf ("  ║  Total Records    : %-21d ║%n", total);
        System.out.printf ("  ║  Unique Records   : %-21d ║%n", unique);
        System.out.printf ("  ║  Duplicate Records: %-21d ║%n", duplicate);
        System.out.printf ("  ║  Unique Rate      : %-18.1f%%  ║%n", uniPct);
        System.out.printf ("  ║  Redundancy Rate  : %-18.1f%%  ║%n", dupPct);
        System.out.println("  ╠══════════════════════════════════════════╣");

        if (duplicate == 0) {
            System.out.println("  ║  STATUS: ✓ DATABASE IS CLEAN             ║");
        } else {
            System.out.println("  ║  STATUS: ⚠ DUPLICATES FOUND              ║");
            System.out.println("  ║  ACTION: Use option 5 to remove them     ║");
        }

        System.out.println("  ╚══════════════════════════════════════════╝");
        System.out.println();

        // Show duplicates list
        if (duplicate > 0) {
            List<DataRecord> dups = dbService.getDuplicateRecords();
            System.out.println("  Duplicate Records Detected:");
            System.out.println("  " + DataRecord.tableDivider());
            System.out.println("  " + DataRecord.tableHeader());
            System.out.println("  " + DataRecord.tableDivider());
            for (DataRecord r : dups) {
                System.out.println("  " + r);
            }
            System.out.println("  " + DataRecord.tableDivider());
        }
    }
}
