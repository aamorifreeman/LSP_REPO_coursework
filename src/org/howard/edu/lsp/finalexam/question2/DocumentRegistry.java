package org.howard.edu.lsp.finalexam.question2;

import java.util.concurrent.atomic.AtomicInteger;

/** Maintains the application-wide count of generated documents. */
public final class DocumentRegistry {
    private static final DocumentRegistry INSTANCE = new DocumentRegistry();

    private final AtomicInteger documentCount = new AtomicInteger();

    private DocumentRegistry() {
    }

    /** @return the shared registry instance */
    public static DocumentRegistry getInstance() {
        return INSTANCE;
    }

    /** Records one successful document generation. */
    public void recordDocument() {
        documentCount.incrementAndGet();
    }

    /** @return the total number of successfully generated documents */
    public int getDocumentCount() {
        return documentCount.get();
    }
}
