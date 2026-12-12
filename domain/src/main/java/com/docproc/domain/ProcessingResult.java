package com.docproc.domain;
/**
 * @brief Representa el resultado producido al procesar un documento con una estrategia.
 */
public record ProcessingResult(String documentId, String strategyId, String summary) {
}