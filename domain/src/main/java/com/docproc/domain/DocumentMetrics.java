package com.docproc.domain;
/**
 * @brief Almacena las metricas calculadas para un documento.
 */
public record DocumentMetrics(int characterCount, int wordCount, double estimatedLoad) {
}