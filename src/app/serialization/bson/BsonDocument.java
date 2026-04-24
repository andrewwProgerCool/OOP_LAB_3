package app.serialization.bson;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Represents one BSON document backed by named fields.
 */
public final class BsonDocument {
    private final Map<String, Object> values = new LinkedHashMap<>();

    /**
     * Stores a string field.
     *
     * @param fieldName field name
     * @param value field value
     */
    public void putString(String fieldName, String value) {
        put(fieldName, value);
    }

    /**
     * Stores a 32-bit integer field.
     *
     * @param fieldName field name
     * @param value field value
     */
    public void putInt(String fieldName, int value) {
        put(fieldName, value);
    }

    /**
     * Stores a 64-bit integer field.
     *
     * @param fieldName field name
     * @param value field value
     */
    public void putLong(String fieldName, long value) {
        put(fieldName, value);
    }

    /**
     * Stores a double field.
     *
     * @param fieldName field name
     * @param value field value
     */
    public void putDouble(String fieldName, double value) {
        put(fieldName, value);
    }

    /**
     * Stores a boolean field.
     *
     * @param fieldName field name
     * @param value field value
     */
    public void putBoolean(String fieldName, boolean value) {
        put(fieldName, value);
    }

    /**
     * Stores a nested BSON document.
     *
     * @param fieldName field name
     * @param value nested document
     */
    public void putDocument(String fieldName, BsonDocument value) {
        put(fieldName, value);
    }

    /**
     * Stores a BSON array.
     *
     * @param fieldName field name
     * @param value array value
     */
    public void putArray(String fieldName, BsonArray value) {
        put(fieldName, value);
    }

    /**
     * Reads a string field.
     *
     * @param fieldName field name
     * @return stored string
     */
    public String getString(String fieldName) {
        return read(fieldName, String.class);
    }

    /**
     * Reads a 32-bit integer field.
     *
     * @param fieldName field name
     * @return stored integer
     */
    public int getInt(String fieldName) {
        return read(fieldName, Integer.class);
    }

    /**
     * Reads a 64-bit integer field.
     *
     * @param fieldName field name
     * @return stored long value
     */
    public long getLong(String fieldName) {
        return read(fieldName, Long.class);
    }

    /**
     * Reads a double field.
     *
     * @param fieldName field name
     * @return stored double value
     */
    public double getDouble(String fieldName) {
        return read(fieldName, Double.class);
    }

    /**
     * Reads a boolean field.
     *
     * @param fieldName field name
     * @return stored boolean
     */
    public boolean getBoolean(String fieldName) {
        return read(fieldName, Boolean.class);
    }

    /**
     * Reads a nested document field.
     *
     * @param fieldName field name
     * @return nested BSON document
     */
    public BsonDocument getDocument(String fieldName) {
        return read(fieldName, BsonDocument.class);
    }

    /**
     * Reads a BSON array field.
     *
     * @param fieldName field name
     * @return array value
     */
    public BsonArray getArray(String fieldName) {
        return read(fieldName, BsonArray.class);
    }

    /**
     * Returns the ordered field entries used by the binary codec.
     *
     * @return ordered entry set
     */
    public Set<Map.Entry<String, Object>> entries() {
        return values.entrySet();
    }

    /**
     * Stores a raw field value during BSON decoding.
     *
     * @param fieldName field name
     * @param value decoded value
     */
    public void putRaw(String fieldName, Object value) {
        put(fieldName, value);
    }

    /**
     * Stores a validated field value.
     *
     * @param fieldName field name
     * @param value field value
     */
    private void put(String fieldName, Object value) {
        values.put(Objects.requireNonNull(fieldName), Objects.requireNonNull(value));
    }

    /**
     * Reads and validates a value against its expected type.
     *
     * @param fieldName field name
     * @param type expected Java type
     * @return typed field value
     * @param <T> expected type
     */
    private <T> T read(String fieldName, Class<T> type) {
        Object value = values.get(fieldName);
        if (value == null) {
            throw new IllegalStateException("Missing BSON field: " + fieldName);
        }
        if (!type.isInstance(value)) {
            throw new IllegalStateException(
                    "Field '" + fieldName + "' has unsupported type " + value.getClass().getSimpleName()
            );
        }
        return type.cast(value);
    }
}
