package org.howard.edu.lsp.finalexam.question2;

/** Creates Word documents. */
final class WordDocumentCreator implements DocumentCreator {
    /** {@inheritDoc} */
    @Override
    public Document createDocument() {
        return new WordDocument();
    }
}
