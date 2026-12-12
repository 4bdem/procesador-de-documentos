package com.docproc.plugins;

import com.docproc.api.AbstractDocumentStrategy;
import com.docproc.domain.Document;
import com.docproc.domain.ProcessingResult;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
/**
 * @brief Estrategia intermedia orientada a extraer palabras clave de documentos medianos.
 */
public class KeywordExtractStrategy extends AbstractDocumentStrategy<Document, ProcessingResult> {

    private static final int MAX_KEYWORDS = 5;

    public KeywordExtractStrategy() {
        super("KeywordExtract");
    }

    @Override
    public ProcessingResult execute(Document input) {
        validateInput(input);

        String text = input.content() == null ? "" : input.content().toLowerCase();
        Map<String, Long> frequencies = Arrays.stream(text.split("[^\\p{L}\\p{N}]+"))
                .map(String::trim)
                .filter(word -> word.length() >= 4)
                .collect(Collectors.groupingBy(word -> word, Collectors.counting()));

        String keywords = frequencies.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry::getKey))
                .limit(MAX_KEYWORDS)
                .collect(Collectors.mapping(entry -> entry.getKey() + "(" + entry.getValue() + ")", Collectors.joining(", ")));

        String summary = keywords.isBlank()
                ? "[PALABRAS CLAVE] Sin terminos relevantes"
                : "[PALABRAS CLAVE] " + keywords;

        return new ProcessingResult(input.id(), id(), summary);
    }
}