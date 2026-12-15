package lk.ijse.drras.service.assistant;

/**
 * Optional narration of an already redacted decision-support answer.
 * A missing token or a failed call must return null so the caller keeps the Java answer.
 */
public interface ModelNarrator {

    boolean configured();

    String narrate(String redactedBrief, String userMessage);
}
