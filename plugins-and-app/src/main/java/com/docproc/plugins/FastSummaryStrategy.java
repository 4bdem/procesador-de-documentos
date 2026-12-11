package com.docproc.plugins;

import com.docproc.api.Strategy;
import com.docproc.domain.Document;
import com.docproc.domain.ProcessingResult;

public class FastSummaryStrategy implements Strategy<Document, ProcessingResult> {

    @Override
    public String id() {
        return "JavaFastSummary";
    }

    @Override
    public ProcessingResult execute(Document doc) {
        String text = doc.content() == null ? "" : doc.content().trim().replaceAll("\\s+", " ");
        return new ProcessingResult(doc.id(), id(), "[RESUMEN RAPIDO] " + text);
    }
}