package org.howard.edu.lsp.finalexam.question2;

/** Creates Text documents. */
final class TextDocumentCreator implements DocumentCreator {
    /** {@inheritDoc} */
    @Override
    public Document createDocument() {
        return new TextDocument();
    }
}
