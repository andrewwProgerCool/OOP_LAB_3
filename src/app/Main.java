package app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import app.catalog.MediaCatalog;
import app.serialization.LibraryBsonSerializer;
import app.storage.MediaLibrary;
import app.ui.swing.MediaLibraryFrame;

/**
 * Starts the Swing application.
 */
public final class Main {

    /**
     * Launches the media library program.
     *
     * @param args command-line arguments that are not used by this program
     */
    public static void main(String[] args) {
        configureLookAndFeel();
        SwingUtilities.invokeLater(Main::showMainWindow);
    }

    /**
     * Applies the system look and feel when it is available.
     */
    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    /**
     * Creates dependencies and opens the main frame.
     */
    private static void showMainWindow() {
        MediaCatalog catalog = MediaCatalog.createDefault();
        MediaLibrary library = new MediaLibrary();
        LibraryBsonSerializer serializer = new LibraryBsonSerializer(catalog);
        MediaLibraryFrame frame = new MediaLibraryFrame(catalog, library, serializer);
        frame.setVisible(true);
    }
}
