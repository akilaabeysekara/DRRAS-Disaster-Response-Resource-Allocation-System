package lk.ijse.drras.service.document;

import lk.ijse.drras.enums.document.DocumentType;

/**
 * An in-memory document. Callers attach or download the bytes. Nothing is written to disk.
 */
public record GeneratedDocument(
        DocumentType type,
        String filename,
        String contentType,
        byte[] content) {

    public static final String PDF_CONTENT_TYPE = "application/pdf";

    public GeneratedDocument {
        if (type == null) {
            throw new IllegalArgumentException("Document type is required");
        }
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Document filename is required");
        }
        if (contentType == null || contentType.isBlank()) {
            throw new IllegalArgumentException("Document content type is required");
        }
        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("Document content is required");
        }
        content = content.clone();
    }

    @Override
    public byte[] content() {
        return content.clone();
    }
}
