package app.serialization.bson;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a BSON array of item documents.
 */
public final class BsonArray {
    private final List<BsonDocument> documents = new ArrayList<>();

    /**
     * Appends a document to the array.
     *
     * @param document document to append
     */
    public void addDocument(BsonDocument document) {
        documents.add(Objects.requireNonNull(document));
    }

    /**
     * Returns one document by zero-based index.
     *
     * @param index document index
     * @return stored document
     */
    public BsonDocument getDocument(int index) {
        return documents.get(index);
    }

    /**
     * Returns the number of stored documents.
     *
     * @return array size
     */
    public int size() {
        return documents.size();
    }

    /**
     * Returns an immutable snapshot of array elements.
     *
     * @return stored documents
     */
    public List<BsonDocument> documents() {
        return List.copyOf(documents);
    }
}
