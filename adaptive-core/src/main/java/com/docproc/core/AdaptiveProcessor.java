package com.docproc.core;

import com.docproc.api.Strategy;
import com.docproc.domain.Document;
import com.docproc.domain.DocumentMetrics;
import com.docproc.domain.ProcessingResult;
import java.util.List;
import java.util.Objects;
/**
 * @brief Selecciona y ejecuta dinamicamente la estrategia adecuada segun las metricas del documento.
 */
public class AdaptiveProcessor {

    private final List<Strategy<Document, ProcessingResult>> strategies;
    private final DocumentAnalyzer analyzer;

    public AdaptiveProcessor(List<Strategy<Document, ProcessingResult>> strategies) {
        this.strategies = List.copyOf(Objects.requireNonNull(strategies, "La lista de estrategias no puede ser nula"));
        this.analyzer = new DocumentAnalyzer();
    }
    
    /**
     * @brief Evalua las reglas adaptativas mediante Stream y lambdas y procesa el documento.
     * @param doc Documento a procesar.
     * @return Resultado generado por la estrategia seleccionada.
     */
    
    public ProcessingResult process(Document doc) {
        Objects.requireNonNull(doc, "El documento no puede ser nulo");
        if (strategies.isEmpty()) {
            throw new IllegalStateException("No hay estrategias registradas para: " + doc.id());
        }
        DocumentMetrics metrics = analyzer.analyze(doc);
        Strategy<Document, ProcessingResult> selected = selectStrategy(metrics);
        return selected.execute(doc);
    }

    private Strategy<Document, ProcessingResult> selectStrategy(DocumentMetrics metrics) {
        String targetId;

        // Regla 1: documento corto y de carga ligera -> estrategia rapida
        if (metrics.wordCount() <= 12 && metrics.estimatedLoad() <= 55.0) {
            targetId = "FastSummary";
        }
        // Regla 2: documento intermedio -> palabras clave; extenso/alta carga -> analisis en Scala
        else if (metrics.wordCount() <= 25 && metrics.estimatedLoad() <= 65.0) {
            targetId = "KeywordExtract";
        } else {
            targetId = "ScalaDeepAnalytics";
        }

        return strategies.stream()
                .filter(s -> s.id().equalsIgnoreCase(targetId))
                .findFirst()
                .orElse(strategies.get(0));
    }
}