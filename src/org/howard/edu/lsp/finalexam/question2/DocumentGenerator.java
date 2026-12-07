package org.howard.edu.lsp.finalexam.question2;

import java.util.Locale;
import java.util.Map;

/** Generates requested document formats and records successful generations. */
public class DocumentGenerator {
    private static final Map<String, DocumentCreator> CREATORS = Map.of(
            "PDF", new PdfDocumentCreator(),
            "WORD", new WordDocumentCreator(),
            "TEXT", new TextDocumentCreator()
    );

    private final DocumentRegistry registry = DocumentRegistry.getInstance();

    /** Creates a generator that uses the shared document registry. */
    public DocumentGenerator() {
    }

    /**
     * Generates the requested document and records the success.
     *
     * @param type a case-insensitive PDF, WORD, or TEXT identifier
     * @return the document's generation message
     * @throws IllegalArgumentException if the document type is unsupported
     */
    public String generate(String type) {
        DocumentCreator creator = type == null
                ? null
                : CREATORS.get(type.toUpperCase(Locale.ROOT));
        if (creator == null) {
            throw new IllegalArgumentException("Unsupported document type");
        }

        String result = creator.createDocument().generate();
        registry.recordDocument();
        return result;
    }

    /** @return the total number of documents generated across all generators */
    public int getDocumentCount() {
        return registry.getDocumentCount();
    }
}
