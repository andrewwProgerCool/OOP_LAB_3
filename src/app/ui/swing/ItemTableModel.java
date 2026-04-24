package app.ui.swing;

import java.util.List;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Function;

import javax.swing.table.AbstractTableModel;

import app.catalog.ItemDescriptor;
import app.catalog.MediaCatalog;
import app.catalog.PropertyDefinition;
import app.domain.MediaItem;
import app.storage.MediaLibrary;

/**
 * Displays media items inside a table model.
 */
final class ItemTableModel extends AbstractTableModel {
    private static final Set<String> COMMON_LABELS = Set.of("ID", "Title", "Creator", "Year");

    private final MediaCatalog catalog;
    private final MediaLibrary library;
    private final List<String> columnNames;
    private final List<Function<MediaItem, Object>> columnExtractors;

    /**
     * Creates the table model used by the Swing interface.
     *
     * @param catalog descriptor registry
     * @param library item storage
     */
    ItemTableModel(MediaCatalog catalog, MediaLibrary library) {
        this.catalog = catalog;
        this.library = library;
        this.columnNames = List.of("Type", "ID", "Title", "Creator", "Year", "Details");
        this.columnExtractors = List.of(
                item -> catalog.descriptorOf(item).label(),
                MediaItem::getId,
                MediaItem::getTitle,
                MediaItem::getCreator,
                MediaItem::getYear,
                this::buildDetails
        );
    }

    /**
     * Returns the number of visible rows.
     *
     * @return row count
     */
    @Override
    public int getRowCount() {
        return library.size();
    }

    /**
     * Returns the number of table columns.
     *
     * @return column count
     */
    @Override
    public int getColumnCount() {
        return columnNames.size();
    }

    /**
     * Returns the column header text.
     *
     * @param column column index
     * @return column header text
     */
    @Override
    public String getColumnName(int column) {
        return columnNames.get(column);
    }

    /**
     * Returns the value displayed in one table cell.
     *
     * @param rowIndex row index
     * @param columnIndex column index
     * @return cell value
     */
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return columnExtractors.get(columnIndex).apply(library.get(rowIndex));
    }

    /**
     * Refreshes the whole table after the storage changes.
     */
    void refresh() {
        fireTableDataChanged();
    }

    /**
     * Builds a compact summary of type-specific properties.
     *
     * @param item source item
     * @return formatted detail string
     */
    private String buildDetails(MediaItem item) {
        ItemDescriptor descriptor = catalog.descriptorOf(item);
        StringJoiner joiner = new StringJoiner(", ");
        for (PropertyDefinition property : descriptor.properties()) {
            if (!COMMON_LABELS.contains(property.label())) {
                joiner.add(property.label() + "=" + property.format(item));
            }
        }
        return joiner.toString();
    }
}
