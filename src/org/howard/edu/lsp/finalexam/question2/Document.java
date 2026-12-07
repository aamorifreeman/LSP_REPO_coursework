package org.howard.edu.lsp.finalexam.question2;

/** Represents a document format that can produce a generation message. */
interface Document {
    /** @return the message for generating this document */
    String generate();
}
