package com.docproc.app;

import com.docproc.api.Strategy;
import com.docproc.core.AdaptiveProcessor;
import com.docproc.core.DocumentAnalyzer;
import com.docproc.domain.Document;
import com.docproc.domain.DocumentMetrics;
import com.docproc.domain.ProcessingResult;
import com.docproc.persistence.SqlServerResultRepository;
import com.docproc.plugins.FastSummaryStrategy;
import com.docproc.plugins.KeywordExtractStrategy;
import com.docproc.plugins.ScalaDeepAnalyticsStrategy;
import java.util.List;

public class MainApp {

    public static void main(String[] args) {
        List<Strategy<Document, ProcessingResult>> strategies = List.of(
                new FastSummaryStrategy(),
                new KeywordExtractStrategy(),
                new ScalaDeepAnalyticsStrategy()
        );
        AdaptiveProcessor processor = new AdaptiveProcessor(strategies);
        DocumentAnalyzer analyzer = new DocumentAnalyzer();

        // Escenario 1: documento corto (cae en FastSummary)
        Document docCorto = new Document(
                "DOC-001",
                "Aviso breve",
                "Reunion de equipo manana a las nueve."
        );

        // Escenario 2: documento mediano (cae en KeywordExtract)
        Document docMediano = new Document(
                "DOC-002",
                "Resumen de sprint",
                "El equipo reviso las tareas del sprint, ajusto los tiempos de entrega y valoro los cambios en la arquitectura del modulo."
        );

        // Escenario 3: documento extenso (cae en ScalaDeepAnalytics)
        Document docExtenso = new Document(
                "DOC-003",
                "Arquitectura Modular",
                "La arquitectura adaptativa permite seleccionar dinamicamente algoritmos de procesamiento "
                + "de texto combinando interoperabilidad entre Java y Scala sobre la maquina virtual "
                + "con persistencia relacional en SQL Server para trazabilidad y metricas de rendimiento."
        );

        SqlServerResultRepository repository = new SqlServerResultRepository();

        for (Document doc : List.of(docCorto, docMediano, docExtenso)) {
            DocumentMetrics metrics = analyzer.analyze(doc);
            ProcessingResult res = processor.process(doc);
            System.out.println("Documento: " + res.documentId()
                    + " | Estrategia: " + res.strategyId()
                    + " | Palabras: " + metrics.wordCount()
                    + " | Carga: " + metrics.estimatedLoad()
                    + " | Resumen: " + res.summary());

            if (repository.isConfigured()) {
                try {
                    repository.initSchema();
                    repository.save(doc, res);
                    System.out.println(" -> Guardado en SQL Server.");
                } catch (Exception e) {
                    System.err.println(" -> Error al guardar en SQL Server: " + e.getMessage());
                }
            }
        }
    }
}