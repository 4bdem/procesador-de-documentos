package com.docproc.api;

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

    @Override
    public abstract O execute(I input);
}