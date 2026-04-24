package app.ui.swing;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import app.catalog.ItemDescriptor;
import app.catalog.MediaCatalog;
import app.catalog.PropertyDefinition;
import app.domain.MediaItem;

/**
 * Edits one media item inside a modal dialog.
 */
final class ItemDialog extends JDialog {
    private final MediaCatalog catalog;
    private final JComboBox<String> typeComboBox;
    private final CardLayout cardLayout;
    private final JPanel cardsPanel;
    private final Map<String, DescriptorForm> formsByTypeId;

    private MediaItem result;

    /**
     * Creates the dialog used for adding or editing one item.
     *
     * @param owner parent frame
     * @param title dialog title
     * @param catalog descriptor registry
     * @param initialDescriptor initially selected descriptor
     * @param initialItem item to preload or null for empty creation
     * @param typeSelectionEnabled whether the descriptor can be changed
     */
    private ItemDialog(
            Frame owner,
            String title,
            MediaCatalog catalog,
            ItemDescriptor initialDescriptor,
            MediaItem initialItem,
            boolean typeSelectionEnabled
    ) {
        super(owner, title, true);
        this.catalog = catalog;
        this.typeComboBox = new JComboBox<>(descriptorLabels(catalog.descriptors()));
        this.cardLayout = new CardLayout();
        this.cardsPanel = new JPanel(cardLayout);
        this.formsByTypeId = createForms(catalog.descriptors());

        buildWindow(initialDescriptor, initialItem, typeSelectionEnabled);
    }

    /**
     * Opens the add-item dialog and returns the created item.
     *
     * @param owner parent frame
     * @param catalog descriptor registry
     * @return created item or null when cancelled
     */
    static MediaItem showCreateDialog(Frame owner, MediaCatalog catalog) {
        ItemDescriptor descriptor = catalog.descriptors().get(0);
        ItemDialog dialog = new ItemDialog(owner, "Add Item", catalog, descriptor, null, true);
        dialog.setVisible(true);
        return dialog.result;
    }

    /**
     * Opens the edit-item dialog and returns the modified item.
     *
     * @param owner parent frame
     * @param catalog descriptor registry
     * @param item item to edit
     * @return modified item or null when cancelled
     */
    static MediaItem showEditDialog(Frame owner, MediaCatalog catalog, MediaItem item) {
        ItemDescriptor descriptor = catalog.descriptorOf(item);
        MediaItem copy = descriptor.fromDocument(descriptor.toDocument(item));
        ItemDialog dialog = new ItemDialog(owner, "Edit Item", catalog, descriptor, copy, false);
        dialog.setVisible(true);
        return dialog.result;
    }

    /**
     * Builds the whole dialog content.
     *
     * @param initialDescriptor initially selected descriptor
     * @param initialItem item to preload or null for empty creation
     * @param typeSelectionEnabled whether the descriptor can be changed
     */
    private void buildWindow(ItemDescriptor initialDescriptor, MediaItem initialItem, boolean typeSelectionEnabled) {
        setLayout(new BorderLayout(12, 12));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(createTypePanel(typeSelectionEnabled), BorderLayout.NORTH);
        add(new JScrollPane(cardsPanel), BorderLayout.CENTER);
        add(createButtonsPanel(), BorderLayout.SOUTH);

        int initialIndex = catalog.descriptors().indexOf(initialDescriptor);
        typeComboBox.setSelectedIndex(initialIndex);
        showSelectedForm();

        if (initialItem != null) {
            formsByTypeId.get(initialDescriptor.typeId()).fillFrom(initialItem);
        }

        typeComboBox.addActionListener(event -> showSelectedForm());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(560, 420);
        setLocationRelativeTo(getOwner());
    }

    /**
     * Creates the descriptor selection panel.
     *
     * @param typeSelectionEnabled whether the descriptor can be changed
     * @return descriptor selection panel
     */
    private JPanel createTypePanel(boolean typeSelectionEnabled) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JLabel label = new JLabel("Item type:");
        typeComboBox.setEnabled(typeSelectionEnabled);
        panel.add(label, BorderLayout.WEST);
        panel.add(typeComboBox, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Creates the bottom button panel.
     *
     * @return button panel
     */
    private JPanel createButtonsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(event -> saveResult());

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(event -> dispose());

        panel.add(saveButton);
        panel.add(cancelButton);
        getRootPane().setDefaultButton(saveButton);
        return panel;
    }

    /**
     * Creates a dynamic form for every registered descriptor.
     *
     * @param descriptors registered descriptors
     * @return forms mapped by type identifier
     */
    private Map<String, DescriptorForm> createForms(List<ItemDescriptor> descriptors) {
        Map<String, DescriptorForm> result = new LinkedHashMap<>();
        for (ItemDescriptor descriptor : descriptors) {
            DescriptorForm form = new DescriptorForm(descriptor);
            result.put(descriptor.typeId(), form);
            cardsPanel.add(form.panel(), descriptor.typeId());
        }
        return result;
    }

    /**
     * Shows the form of the currently selected descriptor.
     */
    private void showSelectedForm() {
        cardLayout.show(cardsPanel, selectedDescriptor().typeId());
    }

    /**
     * Validates the current form and closes the dialog on success.
     */
    private void saveResult() {
        try {
            result = currentForm().buildItem();
            dispose();
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Invalid Value",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Returns the descriptor selected in the combo box.
     *
     * @return selected descriptor
     */
    private ItemDescriptor selectedDescriptor() {
        return catalog.descriptors().get(typeComboBox.getSelectedIndex());
    }

    /**
     * Returns the currently visible descriptor form.
     *
     * @return visible descriptor form
     */
    private DescriptorForm currentForm() {
        return formsByTypeId.get(selectedDescriptor().typeId());
    }

    /**
     * Converts descriptor labels into combo-box options.
     *
     * @param descriptors registered descriptors
     * @return descriptor labels
     */
    private static String[] descriptorLabels(List<ItemDescriptor> descriptors) {
        String[] labels = new String[descriptors.size()];
        for (int index = 0; index < descriptors.size(); index++) {
            labels[index] = descriptors.get(index).label();
        }
        return labels;
    }

    /**
     * Stores one descriptor-specific form.
     */
    private static final class DescriptorForm {
        private final ItemDescriptor descriptor;
        private final JPanel panel;
        private final Map<PropertyDefinition, JTextField> fields;

        /**
         * Creates a form for one concrete descriptor.
         *
         * @param descriptor descriptor of the edited type
         */
        private DescriptorForm(ItemDescriptor descriptor) {
            this.descriptor = descriptor;
            this.panel = new JPanel(new GridBagLayout());
            this.fields = new LinkedHashMap<>();
            buildFields();
        }

        /**
         * Returns the panel that contains all text fields.
         *
         * @return form panel
         */
        private JPanel panel() {
            return panel;
        }

        /**
         * Copies item values into the visible text fields.
         *
         * @param item source item
         */
        private void fillFrom(MediaItem item) {
            for (PropertyDefinition property : descriptor.properties()) {
                fields.get(property).setText(property.format(item));
            }
        }

        /**
         * Builds a new item instance from the entered text fields.
         *
         * @return created or edited item
         */
        private MediaItem buildItem() {
            MediaItem item = descriptor.newItem();
            for (PropertyDefinition property : descriptor.properties()) {
                property.updateFromText(item, fields.get(property).getText());
            }
            return item;
        }

        /**
         * Creates all text fields defined by the descriptor.
         */
        private void buildFields() {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = 0;
            constraints.insets = new Insets(6, 6, 6, 6);
            constraints.anchor = GridBagConstraints.WEST;
            constraints.fill = GridBagConstraints.HORIZONTAL;

            for (PropertyDefinition property : descriptor.properties()) {
                JLabel label = new JLabel(property.label() + " (" + property.hint() + "):");
                JTextField field = new JTextField(24);
                field.setToolTipText("Expected value: " + property.hint());
                fields.put(property, field);

                constraints.gridx = 0;
                constraints.weightx = 0.0;
                panel.add(label, constraints);

                constraints.gridx = 1;
                constraints.weightx = 1.0;
                panel.add(field, constraints);

                constraints.gridy++;
            }

            constraints.gridx = 0;
            constraints.gridy++;
            constraints.weighty = 1.0;
            constraints.fill = GridBagConstraints.BOTH;
            panel.add(new JPanel(), constraints);
        }
    }
}
