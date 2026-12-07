package org.howard.edu.lsp.finalexam.question2;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Verifies generation messages and the application-wide registry. */
public class DocumentGeneratorTest {
    /** Verifies generating PDF produces the expected message. */
    @Test void testPDFGeneration() {
        String result = new DocumentGenerator().generate("PDF");
        assertEquals("Generating PDF document", result);
    }

    /** Verifies generating Word produces the expected message. */
    @Test void testWordGeneration() {
        String result = new DocumentGenerator().generate("Word");
        assertEquals("Generating Word document", result);
    }

    /** Verifies generating Text produces the expected message. */
    @Test void testTextGeneration() {
        String result = new DocumentGenerator().generate("TEXT");
        assertEquals("Generating Text document", result);
    }

    /** Verifies repeated requests for the registry return the same object. */
    @Test void testSharedRegistryIdentity() {
        DocumentRegistry registry1 = DocumentRegistry.getInstance();
        DocumentRegistry registry2 = DocumentRegistry.getInstance();
        assertNotNull(registry1);
        assertSame(registry1, registry2);
    }

    /** Verifies that three successful requests advance the shared count by three. */
    @Test void testApplicationWideDocumentCount() {
        DocumentGenerator generator1 = new DocumentGenerator();
        DocumentGenerator generator2 = new DocumentGenerator();
        int initialCount = generator1.getDocumentCount();
        assertEquals(initialCount, generator2.getDocumentCount());

        generator1.generate("PDF");
        generator2.generate("WORD");
        generator1.generate("TEXT");
        assertThrows(IllegalArgumentException.class, () -> generator2.generate("UNKNOWN"));

        int finalCount = generator1.getDocumentCount();
        assertEquals(3, finalCount - initialCount);
        assertEquals(finalCount, generator2.getDocumentCount());
    }
}
