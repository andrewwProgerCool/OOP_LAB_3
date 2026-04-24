package app.catalog;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

import app.domain.MediaItem;
import app.serialization.bson.BsonDocument;

/**
 * Describes one editable and serializable property of a media item.
 */
public final class PropertyDefinition {
    private final String fieldName;
    private final String label;
    private final String hint;
    private final Function<MediaItem, String> formatter;
    private final BiConsumer<BsonDocument, MediaItem> writer;
    private final BiConsumer<BsonDocument, MediaItem> reader;
    private final BiConsumer<MediaItem, String> parser;

    /**
     * Creates a fully configured property definition.
     *
     * @param fieldName serialized field name
     * @param label user-facing field name
     * @param hint input hint
     * @param formatter value formatter
     * @param writer BSON writer
     * @param reader BSON reader
     * @param parser console parser
     */
    private PropertyDefinition(
            String fieldName,
            String label,
            String hint,
            Function<MediaItem, String> formatter,
            BiConsumer<BsonDocument, MediaItem> writer,
            BiConsumer<BsonDocument, MediaItem> reader,
            BiConsumer<MediaItem, String> parser
    ) {
        this.fieldName = Objects.requireNonNull(fieldName);
        this.label = Objects.requireNonNull(label);
        this.hint = Objects.requireNonNull(hint);
        this.formatter = Objects.requireNonNull(formatter);
        this.writer = Objects.requireNonNull(writer);
        this.reader = Objects.requireNonNull(reader);
        this.parser = Objects.requireNonNull(parser);
    }

    /**
     * Creates a property definition for a concrete item type and field type.
     *
     * @param fieldName serialized field name
     * @param label user-facing field name
     * @param codec typed value codec
     * @param getter typed getter
     * @param setter typed setter
     * @return configured property definition
     * @param <T> concrete item type
     * @param <V> property value type
     */
    @SuppressWarnings("unchecked")
    static <T extends MediaItem, V> PropertyDefinition of(
            String fieldName,
            String label,
            ValueCodec<V> codec,
            Function<T, V> getter,
            BiConsumer<T, V> setter
    ) {
        Objects.requireNonNull(codec);
        Objects.requireNonNull(getter);
        Objects.requireNonNull(setter);
        return new PropertyDefinition(
                fieldName,
                label,
                codec.hint(),
                item -> codec.format(getter.apply((T) item)),
                (document, item) -> codec.write(document, fieldName, getter.apply((T) item)),
                (document, item) -> setter.accept((T) item, codec.read(document, fieldName)),
                (item, rawText) -> setter.accept((T) item, codec.parse(rawText))
        );
    }

    /**
     * Returns the user-facing field name.
     *
     * @return field label
     */
    public String label() {
        return label;
    }

    /**
     * Returns the console hint for this property.
     *
     * @return input hint
     */
    public String hint() {
        return hint;
    }

    /**
     * Formats the property value of the provided item.
     *
     * @param item source item
     * @return printable value
     */
    public String format(MediaItem item) {
        return formatter.apply(item);
    }

    /**
     * Writes the property value of the provided item into a document.
     *
     * @param document target document
     * @param item source item
     */
    void writeTo(BsonDocument document, MediaItem item) {
        writer.accept(document, item);
    }

    /**
     * Reads the property value of the provided item from a document.
     *
     * @param document source document
     * @param item target item
     */
    void readFrom(BsonDocument document, MediaItem item) {
        reader.accept(document, item);
    }

    /**
     * Updates the property from raw console input.
     *
     * @param item target item
     * @param rawText raw console text
     */
    public void updateFromText(MediaItem item, String rawText) {
        parser.accept(item, rawText);
    }
}
