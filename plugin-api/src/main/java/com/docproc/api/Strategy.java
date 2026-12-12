package com.docproc.api;
/**
 * @brief Contrato generico para estrategias de procesamiento de documentos.
 * @param <I> Tipo de entrada (por ejemplo, Document).
 * @param <O> Tipo de salida (por ejemplo, ProcessingResult).
 */
public interface Strategy<I, O> {
    /**
     * @brief Obtiene el identificador unico de la estrategia.
     * @return Identificador textual de la estrategia.
     */
    String id();
    /**
     * @brief Ejecuta el procesamiento sobre la entrada recibida.
     * @param input Objeto de entrada a procesar.
     * @return Resultado del procesamiento.
     */
    O execute(I input);
}