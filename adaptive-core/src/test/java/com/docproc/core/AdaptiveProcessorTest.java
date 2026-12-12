package com.docproc.core;

import com.docproc.api.Strategy;
import com.docproc.domain.Document;
import com.docproc.domain.ProcessingResult;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AdaptiveProcessorTest {

    @Test
    void ejecutaEstrategiaConFirmaGenerica() {
        Strategy<Document, ProcessingResult> fastStrategy = new Strategy<>() {
            @Override
            public String id() {
                return "FastText";
            }

            @Override
            public ProcessingResult execute(Document input) {
                return new ProcessingResult(
                        input.id(),
                        id(),
                        input.content().toUpperCase()
                );
            }
        };

        AdaptiveProcessor processor = new AdaptiveProcessor(List.of(fastStrategy));
        ProcessingResult result = processor.process(
                new Document("DOC-1", "Nota", "Hola mundo Java")
        );

        assertEquals("FastText", result.strategyId());
        assertEquals("HOLA MUNDO JAVA", result.summary());
    }
}