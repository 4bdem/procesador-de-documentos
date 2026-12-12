package com.docproc.core;

import com.docproc.domain.Document;
import com.docproc.domain.DocumentMetrics;
import java.util.Arrays;
/**
 * @brief Calcula metricas de longitud y carga estimada a partir de un Document.
 */
public class DocumentAnalyzer {
    
    /**
     * @brief Analiza el contenido del documento y devuelve sus metricas.
     * @param doc Documento a evaluar.
     * @return Metricas resultantes (conteo de palabras y carga estimada).
     */
    
    public DocumentMetrics analyze(Document doc) {
        String text = doc.content() == null ? "" : doc.content().trim();
        int characterCount = doc.length();
        int wordCount = text.isEmpty() ? 0 : text.split("\\s+").length;
        double uniqueRatio = wordCount == 0 ? 0.0 :
                (double) Arrays.stream(text.toLowerCase().split("\\s+")).distinct().count() / wordCount;
        double estimatedLoad = Math.round(((wordCount * 0.4) + (uniqueRatio * 50.0)) * 100.0) / 100.0;
        return new DocumentMetrics(characterCount, wordCount, estimatedLoad);
    }
}