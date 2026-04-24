package app.catalog;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import app.domain.MediaItem;
import app.serialization.bson.BsonDocument;

/**
 * Describes one concrete media item class for the UI and serializer.
 */
public final class ItemDescriptor {
    private final String typeId;
    private final String label;
    private final Supplier<? extends MediaItem> factory;
    private final List<PropertyDefinition> properties;

    /**
     * Creates a descriptor for one concrete media item type.
     *
     * @param typeId stable type identifier
     * @param label user-facing item name
     * @param factory concrete object factory
     * @param properties editable and serializable properties
     */
    ItemDescriptor(
            String typeId,
            String label,
            Supplier<? extends MediaItem> factory,
            List<PropertyDefinition> properties
    ) {
        this.typeId = Objects.requireNonNull(typeId);
        this.label = Objects.requireNonNull(label);
        this.factory = Objects.requireNonNull(factory);
        this.properties = List.copyOf(properties);
    }

    /**
     * Returns the stable type identifier.
     *
     * @return descriptor type identifier
     */
    public String typeId() {
        return typeId;
    }

    /**
     * Returns the user-facing type name.
     *
     * @return descriptor label
     */
    public String label() {
        return label;
    }

    /**
     * Returns the ordered list of editable properties.
     *
     * @return property definitions
     */
    public List<PropertyDefinition> properties() {
        return properties;
    }

    /**
     * Creates a new empty instance of the described type.
     *
     * @return new media item
     */
    public MediaItem newItem() {
        return factory.get();
    }

    /**
     * Converts one item into a BSON document.
     *
     * @param item source item
     * @return serialized BSON document
     */
    public BsonDocument toDocument(MediaItem item) {
        BsonDocument document = new BsonDocument();
        document.putString("typeId", typeId);
        for (PropertyDefinition property : properties) {
            property.writeTo(document, item);
        }
        return document;
    }

    /**
     * Creates one item instance from a BSON document.
     *
     * @param document source document
     * @return deserialized item
     */
    public MediaItem fromDocument(BsonDocument document) {
        MediaItem item = newItem();
        for (PropertyDefinition property : properties) {
            property.readFrom(document, item);
        }
        return item;
    }
}
