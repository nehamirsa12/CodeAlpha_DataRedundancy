package com.codealpha.redundancy.model;

/**
 * Represents a single data record in the system.
 * Each record has an ID, name, email, phone, and category.
 */
public class DataRecord {

    private int id;
    private String name;
    private String email;
    private String phone;
    private String category;
    private String status; // UNIQUE or DUPLICATE
    private String createdAt;

    // ── Constructors ──
    public DataRecord() {}

    public DataRecord(String name, String email, String phone, String category) {
        this.name     = name.trim();
        this.email    = email.trim().toLowerCase();
        this.phone    = phone.trim();
        this.category = category.trim();
        this.status   = "UNIQUE";
    }

    // ── Getters & Setters ──
    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public String getName()               { return name; }
    public void setName(String name)      { this.name = name; }

    public String getEmail()              { return email; }
    public void setEmail(String email)    { this.email = email; }

    public String getPhone()              { return phone; }
    public void setPhone(String phone)    { this.phone = phone; }

    public String getCategory()           { return category; }
    public void setCategory(String c)     { this.category = c; }

    public String getStatus()             { return status; }
    public void setStatus(String status)  { this.status = status; }

    public String getCreatedAt()          { return createdAt; }
    public void setCreatedAt(String d)    { this.createdAt = d; }

    // ── Display ──
    @Override
    public String toString() {
        return String.format(
            "| %-4d | %-20s | %-28s | %-14s | %-12s | %-9s |",
            id, name, email, phone, category, status
        );
    }

    public static String tableHeader() {
        return String.format(
            "| %-4s | %-20s | %-28s | %-14s | %-12s | %-9s |",
            "ID", "Name", "Email", "Phone", "Category", "Status"
        );
    }

    public static String tableDivider() {
        return "+------+----------------------+------------------------------+----------------+--------------+-----------+";
    }
}
