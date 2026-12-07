package org.howard.edu.lsp.finalexam.question2;

/** Defines the factory method implemented by each format-specific creator. */
interface DocumentCreator {
    /** @return a new document of the creator's format */
    Document createDocument();
}
