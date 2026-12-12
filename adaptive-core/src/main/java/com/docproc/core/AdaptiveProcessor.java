package com.docproc.core;

import com.docproc.api.Strategy;
import com.docproc.domain.Document;
import com.docproc.domain.DocumentMetrics;
import com.docproc.domain.ProcessingResult;
import java.util.List;

public class AdaptiveProcessor {

    private final List<Strategy<Document, ProcessingResult>> strategies;
    private final DocumentAnalyzer analyzer;

    public AdaptiveProcessor(List<Strategy<Document, ProcessingResult>> strategies) {
        this.strategies = List.copyOf(strategies);
        this.analyzer = new DocumentAnalyzer();
    }

    public ProcessingResult process(Document doc) {
        if (strategies.isEmpty()) {
            throw new IllegalStateException("No hay estrategias registradas para: " + doc.id());
        }
        DocumentMetrics metrics = analyzer.analyze(doc);
        Strategy<Document, ProcessingResult> selected = selectStrategy(metrics);
        return selected.execute(doc);
    }

    private Strategy<Document, ProcessingResult> selectStrategy(DocumentMetrics metrics) {
        boolean esComplejo = metrics.wordCount() > 20 || metrics.estimatedLoad() > 45.0;
        if (esComplejo && strategies.size() > 1) {
            return strategies.get(1);
        }
        return strategies.get(0);
    }
}