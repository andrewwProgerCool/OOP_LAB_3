package app.serialization;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import app.catalog.ItemDescriptor;
import app.catalog.MediaCatalog;
import app.domain.MediaItem;
import app.serialization.bson.BsonArray;
import app.serialization.bson.BsonBinary;
import app.serialization.bson.BsonDocument;

public final class LibraryBsonSerializer {
    private static final String SCHEMA_NAME = "media-library-bson-v1";

    private final MediaCatalog catalog;

    public LibraryBsonSerializer(MediaCatalog catalog) {
        this.catalog = Objects.requireNonNull(catalog);
    }

    public void save(Path path, List<MediaItem> items) throws IOException {
        BsonArray array = new BsonArray();
        for (MediaItem item : items) {
            array.addDocument(catalog.descriptorOf(item).toDocument(item));
        }

        BsonDocument root = new BsonDocument();
        root.putString("schema", SCHEMA_NAME);
        root.putArray("items", array);
        BsonBinary.write(path, root);
    }

    public List<MediaItem> load(Path path) throws IOException {
        BsonDocument root = BsonBinary.read(path);
        validateSchema(root.getString("schema"));

        List<MediaItem> result = new ArrayList<>();
        for (BsonDocument document : root.getArray("items").documents()) {
            String typeId = document.getString("typeId");
            ItemDescriptor descriptor = catalog.require(typeId);
            result.add(descriptor.fromDocument(document));
        }
        return List.copyOf(result);
    }

    private void validateSchema(String schemaName) {
        if (!SCHEMA_NAME.equals(schemaName)) {
            throw new IllegalStateException("Unsupported BSON schema: " + schemaName);
        }
    }
}
