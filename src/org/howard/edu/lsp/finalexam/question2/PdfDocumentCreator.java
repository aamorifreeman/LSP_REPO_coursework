package org.howard.edu.lsp.finalexam.question2;

/** Creates PDF documents. */
final class PdfDocumentCreator implements DocumentCreator {
    /** {@inheritDoc} */
    @Override
    public Document createDocument() {
        return new PdfDocument();
    }
}
