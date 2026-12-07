# Question 2 — Document generation

## Part C — Design patterns

**Factory Method.** The `DocumentCreator` interface declares `createDocument()`. Each concrete creator decides which product to instantiate. For example, `PdfDocumentCreator.createDocument()` returns a new `PdfDocument`. `DocumentGenerator` looks up a creator by format and uses the `Document` interface to generate the message. Each document class owns its message, and the generator works with the same interfaces for every format.

**Singleton.** `DocumentRegistry` has a private constructor and a single static instance exposed by `getInstance()`. Every `DocumentGenerator` gets its registry from that method. The registry uses an atomic counter so concurrent increments are counted individually.

**How they work together.** The creator handles construction and the document handles the generation message. After both steps succeed, `DocumentGenerator.generate()` records exactly one success with the shared registry. An unsupported format fails during lookup, before the counter is updated.

## Part D — Adding HTML and CSV

Add `HtmlDocument` and `CsvDocument`, each implementing `Document.generate()` with its format's message. Add `HtmlDocumentCreator` and `CsvDocumentCreator`, each implementing `DocumentCreator.createDocument()` to return a new document of the corresponding type. Register the two creators under `HTML` and `CSV` in `DocumentGenerator.CREATORS` and update the `generate` Javadoc to list both identifiers. All formats go through the existing generation and recording steps, using the same `DocumentRegistry.getInstance()`.
