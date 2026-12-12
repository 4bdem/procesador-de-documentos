package com.docproc.persistence;

import com.docproc.core.DocumentAnalyzer;
import com.docproc.domain.Document;
import com.docproc.domain.DocumentMetrics;
import com.docproc.domain.ProcessingResult;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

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
}