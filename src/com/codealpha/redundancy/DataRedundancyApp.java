package com.codealpha.redundancy;

import com.codealpha.redundancy.service.DatabaseService;
import com.codealpha.redundancy.ui.ConsoleUI;

/**
 * ╔══════════════════════════════════════════════════════╗
 * ║     DATA REDUNDANCY REMOVAL SYSTEM                   ║
 * ║     CodeAlpha Cloud Computing Internship — Task 1    ║
 * ║     Intern: Fathimath Neha Mirsa Sajid               ║
 * ║     ID: CA/DF1/33895                                 ║
 * ╚══════════════════════════════════════════════════════╝
 */
public class DataRedundancyApp {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║       DATA REDUNDANCY REMOVAL SYSTEM                 ║");
        System.out.println("║       CodeAlpha Cloud Computing Internship           ║");
        System.out.println("║       Intern : Fathimath Neha Mirsa Sajid            ║");
        System.out.println("║       ID     : CA/DF1/33895                          ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println();

        // Initialize database
        DatabaseService dbService = new DatabaseService();
        dbService.initializeDatabase();

        // Start UI
        ConsoleUI ui = new ConsoleUI(dbService);
        ui.start();
    }
}
