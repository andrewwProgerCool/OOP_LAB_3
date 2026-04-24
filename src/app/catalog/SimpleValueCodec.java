package app.catalog;

import java.util.Objects;
import java.util.function.Function;

import app.serialization.bson.BsonDocument;

/**
 * Implements a property codec from reusable functional blocks.
 *
 * @param <T> property value type
 */
final class SimpleValueCodec<T> implements ValueCodec<T> {
    private final BsonFieldWriter<T> writer;
    private final BsonFieldReader<T> reader;
    private final Function<String, T> parser;
    private final Function<T, String> formatter;
    private final String hint;

    /**
     * Creates a codec with complete read, write, parse, and format behavior.
     *
     * @param writer BSON field writer
     * @param reader BSON field reader
     * @param parser text parser
     * @param formatter value formatter
     * @param hint human-readable input hint
     */
    SimpleValueCodec(
            BsonFieldWriter<T> writer,
            BsonFieldReader<T> reader,
            Function<String, T> parser,
            Function<T, String> formatter,
            String hint
    ) {
        this.writer = Objects.requireNonNull(writer);
        this.reader = Objects.requireNonNull(reader);
        this.parser = Objects.requireNonNull(parser);
        this.formatter = Objects.requireNonNull(formatter);
        this.hint = Objects.requireNonNull(hint);
    }

    /**
     * Writes a typed value into a BSON document.
     *
     * @param document target document
     * @param fieldName field name
     * @param value property value
     */
    @Override
    public void write(BsonDocument document, String fieldName, T value) {
        writer.write(document, fieldName, value);
    }

    /**
     * Reads a typed value from a BSON document.
     *
     * @param document source document
     * @param fieldName field name
     * @return decoded value
     */
    @Override
    public T read(BsonDocument document, String fieldName) {
        return reader.read(document, fieldName);
    }

    /**
     * Converts raw console text into a typed value.
     *
     * @param rawText raw console text
     * @return parsed value
     */
    @Override
    public T parse(String rawText) {
        return parser.apply(rawText);
    }

    /**
     * Converts a typed value into display text.
     *
     * @param value property value
     * @return printable text
     */
    @Override
    public String format(T value) {
        return formatter.apply(value);
    }

    /**
     * Returns a short human-readable input hint.
     *
     * @return input hint
     */
    @Override
    public String hint() {
        return hint;
    }
}

/**
 * Writes one typed value to a BSON field.
 *
 * @param <T> property value type
 */
@FunctionalInterface
interface BsonFieldWriter<T> {

    /**
     * Stores one value inside the provided document.
     *
     * @param document target document
     * @param fieldName field name
     * @param value property value
     */
    void write(BsonDocument document, String fieldName, T value);
}

/**
 * Reads one typed value from a BSON field.
 *
 * @param <T> property value type
 */
@FunctionalInterface
interface BsonFieldReader<T> {

    /**
     * Extracts one value from the provided document.
     *
     * @param document source document
     * @param fieldName field name
     * @return decoded property value
     */
    T read(BsonDocument document, String fieldName);
}
