package com.docproc.api;
/**
 * @brief Base abstracta para estrategias Java que procesan un Document y devuelven ProcessingResult.
 */
public abstract class AbstractDocumentStrategy<I, O> implements Strategy<I, O> {

    private final String strategyId;

    protected AbstractDocumentStrategy(String strategyId) {
        if (strategyId == null || strategyId.isBlank()) {
            throw new IllegalArgumentException("El id de la estrategia no puede estar vacio");
        }
        this.strategyId = strategyId;
    }

    @Override
    public String id() {
        return strategyId;
    }

    protected void validateInput(I input) {
        if (input == null) {
            throw new IllegalArgumentException("La entrada no puede ser nula");
        }
    }
    /**
     * @brief Procesa un documento aplicando la logica concreta de la subclase.
     * @param doc Documento de entrada a analizar o resumir.
     * @return Resultado con el identificador del documento, la estrategia y el resumen.
     */
    @Override
    public abstract O execute(I input);
}