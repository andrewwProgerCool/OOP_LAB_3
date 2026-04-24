package app.catalog;

import app.serialization.bson.BsonDocument;

/**
 * Describes how one property type is parsed, formatted, written, and read.
 *
 * @param <T> property value type
 */
interface ValueCodec<T> {

    /**
     * Writes one property value into a BSON document.
     *
     * @param document target document
     * @param fieldName field name
     * @param value property value
     */
    void write(BsonDocument document, String fieldName, T value);

    /**
     * Reads one property value from a BSON document.
     *
     * @param document source document
     * @param fieldName field name
     * @return decoded property value
     */
    T read(BsonDocument document, String fieldName);

    /**
     * Parses user input into a strongly typed value.
     *
     * @param rawText raw console text
     * @return parsed value
     */
    T parse(String rawText);

    /**
     * Formats a value for console output.
     *
     * @param value property value
     * @return printable text
     */
    String format(T value);

    /**
     * Returns a short hint shown in the console editor.
     *
     * @return input hint
     */
    String hint();
}
