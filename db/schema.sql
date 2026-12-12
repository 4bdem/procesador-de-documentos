-- Esquema de persistencia para resultados de procesamiento en SQL Server

IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='processing_results' AND xtype='U')
CREATE TABLE processing_results (
    id INT IDENTITY(1,1) PRIMARY KEY,
    document_id VARCHAR(100) NOT NULL,
    strategy_id VARCHAR(100) NOT NULL,
    word_count INT NOT NULL,
    estimated_load FLOAT NOT NULL,
    summary NVARCHAR(MAX),
    created_at DATETIME2 DEFAULT SYSDATETIME()
);