package com.codealpha.redundancy.service;

import com.codealpha.redundancy.model.DataRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all SQLite database operations.
 * Creates and manages the records table.
 */
public class DatabaseService {

    private static final String DB_URL = "jdbc:sqlite:data_redundancy.db";
    private Connection connection;

    // ── Initialize Database ──
    public void initializeDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTable();
            System.out.println("  [OK] Database connected: data_redundancy.db");
        } catch (SQLException e) {
            System.out.println("  [ERROR] Database connection failed: " + e.getMessage());
        }
    }

    private void createTable() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS records (
                id         INTEGER PRIMARY KEY AUTOINCREMENT,
                name       TEXT    NOT NULL,
                email      TEXT    NOT NULL,
                phone      TEXT    NOT NULL,
                category   TEXT    NOT NULL,
                status     TEXT    DEFAULT 'UNIQUE',
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            )
            """;
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    // ── Add Record ──
    public boolean addRecord(DataRecord record) {
        String sql = "INSERT INTO records (name, email, phone, category, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, record.getName());
            stmt.setString(2, record.getEmail());
            stmt.setString(3, record.getPhone());
            stmt.setString(4, record.getCategory());
            stmt.setString(5, record.getStatus());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("  [ERROR] Failed to add record: " + e.getMessage());
            return false;
        }
    }

    // ── Get All Records ──
    public List<DataRecord> getAllRecords() {
        List<DataRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM records ORDER BY id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        return list;
    }

    // ── Get Only Unique Records ──
    public List<DataRecord> getUniqueRecords() {
        List<DataRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM records WHERE status = 'UNIQUE' ORDER BY id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        return list;
    }

    // ── Get Only Duplicate Records ──
    public List<DataRecord> getDuplicateRecords() {
        List<DataRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM records WHERE status = 'DUPLICATE' ORDER BY id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        return list;
    }

    // ── Check If Email Already Exists ──
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM records WHERE LOWER(email) = LOWER(?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email.trim());
            ResultSet rs = stmt.executeQuery();
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // ── Check If Phone Already Exists ──
    public boolean phoneExists(String phone) {
        String sql = "SELECT COUNT(*) FROM records WHERE phone = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, phone.trim());
            ResultSet rs = stmt.executeQuery();
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // ── Mark Record As Duplicate ──
    public void markAsDuplicate(int id) {
        String sql = "UPDATE records SET status = 'DUPLICATE' WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
    }

    // ── Delete All Duplicate Records ──
    public int deleteDuplicates() {
        String sql    = "DELETE FROM records WHERE status = 'DUPLICATE'";
        String sqlCount = "SELECT COUNT(*) FROM records WHERE status = 'DUPLICATE'";
        int count = 0;
        try {
            // Count first
            Statement countStmt = connection.createStatement();
            ResultSet rs = countStmt.executeQuery(sqlCount);
            count = rs.getInt(1);

            // Delete
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
        return count;
    }

    // ── Delete Record By ID ──
    public boolean deleteById(int id) {
        String sql = "DELETE FROM records WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // ── Get Total Count ──
    public int getTotalCount() {
        return getCount("SELECT COUNT(*) FROM records");
    }

    public int getUniqueCount() {
        return getCount("SELECT COUNT(*) FROM records WHERE status='UNIQUE'");
    }

    public int getDuplicateCount() {
        return getCount("SELECT COUNT(*) FROM records WHERE status='DUPLICATE'");
    }

    private int getCount(String sql) {
        try (Statement stmt = connection.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) {
            return 0;
        }
    }

    // ── Scan And Mark All Duplicates ──
    public int scanAndMarkDuplicates() {
        // Reset all to UNIQUE first
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("UPDATE records SET status = 'UNIQUE'");
        } catch (SQLException e) {
            System.out.println("  [ERROR] " + e.getMessage());
            return 0;
        }

        // Find duplicates by email
        String sql = """
            UPDATE records SET status = 'DUPLICATE'
            WHERE id NOT IN (
                SELECT MIN(id) FROM records GROUP BY LOWER(email)
            )
            """;
        int marked = 0;
        try (Statement stmt = connection.createStatement()) {
            marked = stmt.executeUpdate(sql);
        } catch (SQLException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }

        // Also find duplicates by phone (if not already marked)
        String sqlPhone = """
            UPDATE records SET status = 'DUPLICATE'
            WHERE status = 'UNIQUE'
            AND id NOT IN (
                SELECT MIN(id) FROM records WHERE status = 'UNIQUE' GROUP BY phone
            )
            AND phone != ''
            """;
        try (Statement stmt = connection.createStatement()) {
            marked += stmt.executeUpdate(sqlPhone);
        } catch (SQLException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }

        return marked;
    }

    // ── Seed Sample Data ──
    public void seedSampleData() {
        String[][] samples = {
            {"Alice Johnson",  "alice@email.com",   "0501234567", "Customer"},
            {"Bob Smith",      "bob@email.com",     "0507654321", "Employee"},
            {"Carol White",    "carol@email.com",   "0509876543", "Customer"},
            {"Alice Johnson",  "alice@email.com",   "0501234567", "Customer"},  // exact duplicate
            {"Bob Smith",      "bob.smith@email.com","0507654321","Employee"},  // phone duplicate
            {"David Lee",      "david@email.com",   "0501111222", "Supplier"},
            {"Eve Turner",     "eve@email.com",     "0502222333", "Customer"},
            {"Carol White",    "carol@email.com",   "0509876543", "Customer"},  // exact duplicate
            {"Frank Brown",    "frank@email.com",   "0503333444", "Employee"},
            {"Alice Johnson",  "alice2@email.com",  "0504444555", "Customer"},  // name duplicate
        };

        for (String[] s : samples) {
            DataRecord r = new DataRecord(s[0], s[1], s[2], s[3]);
            addRecord(r);
        }
        System.out.println("  [OK] 10 sample records loaded into database.");
    }

    // ── Map ResultSet Row to DataRecord ──
    private DataRecord mapRow(ResultSet rs) throws SQLException {
        DataRecord r = new DataRecord();
        r.setId(rs.getInt("id"));
        r.setName(rs.getString("name"));
        r.setEmail(rs.getString("email"));
        r.setPhone(rs.getString("phone"));
        r.setCategory(rs.getString("category"));
        r.setStatus(rs.getString("status"));
        r.setCreatedAt(rs.getString("created_at"));
        return r;
    }

    // ── Close Connection ──
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        }
    }
}
