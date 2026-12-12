package com.docproc.domain;
/**
 * @brief Representa un documento de entrada con su identificador, titulo y contenido.
 */
public record Document(String id, String title, String content) {
    public int length() {
        return content == null ? 0 : content.length();
    }
}