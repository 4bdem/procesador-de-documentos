package com.docproc.persistence;

import com.docproc.core.DocumentAnalyzer;
import com.docproc.domain.Document;
import com.docproc.domain.DocumentMetrics;
import com.docproc.domain.ProcessingResult;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqlServerResultRepository {

    private final String url;
    private final String user;
    private final String password;
    private final DocumentAnalyzer analyzer;

    public SqlServerResultRepository() {
        this.url = System.getenv("DB_URL");
        this.user = System.getenv("DB_USER");
        this.password = System.getenv("DB_PASSWORD");
        this.analyzer = new DocumentAnalyzer();
    }

    public boolean isConfigured() {
        return url != null && !url.isBlank() && user != null && password != null;
    }

    public void initSchema() throws SQLException {
        String ddl = """
            IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='processing_results' AND xtype='U')
            CREATE TABLE processing_results (
                id INT IDENTITY(1,1) PRIMARY KEY,
                document_id VARCHAR(100) NOT NULL,
                strategy_id VARCHAR(100) NOT NULL,
                word_count INT NOT NULL,
                estimated_load FLOAT NOT NULL,
                summary NVARCHAR(MAX),
                created_at DATETIME2 DEFAULT SYSDATETIME()
            )
            """;
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            stmt.execute(ddl);
        }
    }

    // CREATE
    public void save(Document doc, ProcessingResult result) throws SQLException {
        DocumentMetrics metrics = analyzer.analyze(doc);
        String sql = """
            INSERT INTO processing_results
            (document_id, strategy_id, word_count, estimated_load, summary)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, result.documentId());
            ps.setString(2, result.strategyId());
            ps.setInt(3, metrics.wordCount());
            ps.setDouble(4, metrics.estimatedLoad());
            ps.setString(5, result.summary());
            ps.executeUpdate();
        }
    }

    // READ (por document_id)
    public Optional<ProcessingResult> findByDocumentId(String documentId) throws SQLException {
        String sql = """
            SELECT TOP 1 document_id, strategy_id, summary
            FROM processing_results
            WHERE document_id = ?
            ORDER BY id DESC
            """;
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, documentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new ProcessingResult(
                            rs.getString("document_id"),
                            rs.getString("strategy_id"),
                            rs.getString("summary")
                    ));
                }
            }
        }
        return Optional.empty();
    }

    // READ (todos los registros)
    public List<ProcessingResult> findAll() throws SQLException {
        String sql = """
            SELECT document_id, strategy_id, summary
            FROM processing_results
            ORDER BY id DESC
            """;
        List<ProcessingResult> results = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new ProcessingResult(
                        rs.getString("document_id"),
                        rs.getString("strategy_id"),
                        rs.getString("summary")
                ));
            }
        }
        return results;
    }

    // UPDATE
    public int updateSummary(String documentId, String newSummary) throws SQLException {
        String sql = """
            UPDATE processing_results
            SET summary = ?
            WHERE document_id = ?
            """;
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newSummary);
            ps.setString(2, documentId);
            return ps.executeUpdate();
        }
    }

    // DELETE
    public int deleteByDocumentId(String documentId) throws SQLException {
        String sql = """
            DELETE FROM processing_results
            WHERE document_id = ?
            """;
        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, documentId);
            return ps.executeUpdate();
        }
    }
}