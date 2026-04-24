package app.catalog;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.domain.AudioBook;
import app.domain.Book;
import app.domain.DigitalItem;
import app.domain.EBook;
import app.domain.Magazine;
import app.domain.MediaItem;
import app.domain.PrintedItem;

/**
 * Stores all available media item descriptors.
 */
public final class MediaCatalog {
    private final List<ItemDescriptor> descriptors;
    private final Map<String, ItemDescriptor> descriptorsByTypeId;

    /**
     * Creates a registry from a fixed descriptor list.
     *
     * @param descriptors registered descriptors
     */
    private MediaCatalog(List<ItemDescriptor> descriptors) {
        this.descriptors = List.copyOf(descriptors);
        this.descriptorsByTypeId = buildTypeIndex(descriptors);
    }

    /**
     * Creates the default registry used by the application.
     *
     * @return configured media catalog
     */
    public static MediaCatalog createDefault() {
        List<PropertyDefinition> mediaProperties = List.of(
                PropertyDefinition.of("id", "ID", ValueCodecs.STRING, MediaItem::getId, MediaItem::setId),
                PropertyDefinition.of("title", "Title", ValueCodecs.STRING, MediaItem::getTitle, MediaItem::setTitle),
                PropertyDefinition.of("creator", "Creator", ValueCodecs.STRING, MediaItem::getCreator, MediaItem::setCreator),
                PropertyDefinition.of("year", "Year", ValueCodecs.INTEGER, MediaItem::getYear, MediaItem::setYear)
        );

        List<PropertyDefinition> printedProperties = merge(
                mediaProperties,
                List.of(
                        PropertyDefinition.of("pageCount", "Page count", ValueCodecs.INTEGER,
                                PrintedItem::getPageCount, PrintedItem::setPageCount),
                        PropertyDefinition.of("hardcover", "Hardcover", ValueCodecs.BOOLEAN,
                                PrintedItem::isHardcover, PrintedItem::setHardcover)
                )
        );

        List<PropertyDefinition> digitalProperties = merge(
                mediaProperties,
                List.of(
                        PropertyDefinition.of("fileSizeMb", "File size (MB)", ValueCodecs.DOUBLE,
                                DigitalItem::getFileSizeMb, DigitalItem::setFileSizeMb),
                        PropertyDefinition.of("downloadable", "Downloadable", ValueCodecs.BOOLEAN,
                                DigitalItem::isDownloadable, DigitalItem::setDownloadable)
                )
        );

        List<ItemDescriptor> descriptors = List.of(
                new ItemDescriptor(
                        "book",
                        "Book",
                        Book::new,
                        merge(
                                printedProperties,
                                List.of(
                                        PropertyDefinition.of("genre", "Genre", ValueCodecs.STRING,
                                                Book::getGenre, Book::setGenre),
                                        PropertyDefinition.of("isbn", "ISBN", ValueCodecs.STRING,
                                                Book::getIsbn, Book::setIsbn)
                                )
                        )
                ),
                new ItemDescriptor(
                        "magazine",
                        "Magazine",
                        Magazine::new,
                        merge(
                                printedProperties,
                                List.of(
                                        PropertyDefinition.of("issueNumber", "Issue number", ValueCodecs.INTEGER,
                                                Magazine::getIssueNumber, Magazine::setIssueNumber),
                                        PropertyDefinition.of("monthly", "Monthly", ValueCodecs.BOOLEAN,
                                                Magazine::isMonthly, Magazine::setMonthly)
                                )
                        )
                ),
                new ItemDescriptor(
                        "ebook",
                        "E-Book",
                        EBook::new,
                        merge(
                                digitalProperties,
                                List.of(
                                        PropertyDefinition.of("format", "Format", ValueCodecs.STRING,
                                                EBook::getFormat, EBook::setFormat),
                                        PropertyDefinition.of("drmProtected", "DRM protected", ValueCodecs.BOOLEAN,
                                                EBook::isDrmProtected, EBook::setDrmProtected)
                                )
                        )
                ),
                new ItemDescriptor(
                        "audiobook",
                        "Audio Book",
                        AudioBook::new,
                        merge(
                                digitalProperties,
                                List.of(
                                        PropertyDefinition.of("durationMinutes", "Duration (minutes)", ValueCodecs.INTEGER,
                                                AudioBook::getDurationMinutes, AudioBook::setDurationMinutes),
                                        PropertyDefinition.of("narrator", "Narrator", ValueCodecs.STRING,
                                                AudioBook::getNarrator, AudioBook::setNarrator)
                                )
                        )
                )
        );
        return new MediaCatalog(descriptors);
    }

    /**
     * Returns the registered descriptors in menu order.
     *
     * @return descriptor list
     */
    public List<ItemDescriptor> descriptors() {
        return descriptors;
    }

    /**
     * Resolves the descriptor of one concrete item instance.
     *
     * @param item source item
     * @return matching descriptor
     */
    public ItemDescriptor descriptorOf(MediaItem item) {
        return require(item.typeId());
    }

    /**
     * Resolves a descriptor by its type identifier.
     *
     * @param typeId registered type identifier
     * @return matching descriptor
     */
    public ItemDescriptor require(String typeId) {
        ItemDescriptor descriptor = descriptorsByTypeId.get(typeId);
        if (descriptor == null) {
            throw new IllegalArgumentException("Unknown item type: " + typeId);
        }
        return descriptor;
    }

    /**
     * Builds a fast lookup table keyed by type identifier.
     *
     * @param descriptors descriptor list
     * @return indexed descriptor map
     */
    private static Map<String, ItemDescriptor> buildTypeIndex(List<ItemDescriptor> descriptors) {
        Map<String, ItemDescriptor> result = new LinkedHashMap<>();
        for (ItemDescriptor descriptor : descriptors) {
            result.put(descriptor.typeId(), descriptor);
        }
        return Map.copyOf(result);
    }

    /**
     * Creates a new list that contains inherited properties followed by new ones.
     *
     * @param base base properties
     * @param extra new properties
     * @return merged property list
     */
    private static List<PropertyDefinition> merge(List<PropertyDefinition> base, List<PropertyDefinition> extra) {
        List<PropertyDefinition> result = new ArrayList<>(base);
        result.addAll(extra);
        return List.copyOf(result);
    }
}
