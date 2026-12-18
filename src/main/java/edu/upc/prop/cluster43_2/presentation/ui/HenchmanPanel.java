package edu.upc.prop.cluster43_2.presentation.ui;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import edu.upc.prop.cluster43_2.presentation.controllers.Constants;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * Panel de secuaces: tabla con los secuaces del sistema, filtros y botones de contratar e importar.
 *
 * @author Marc Guardi Porras
 */
public class HenchmanPanel {
    // ===============================================================
    //  Componentes del designer
    // ===============================================================
    private JPanel root;
    private JLabel titleLabel;
    private JPanel filtersPanel;
    private JLabel nameLabel;
    private JLabel roleLabel;
    private JLabel resultsLabel;
    private JTextField nameFilterField;
    private JComboBox<String> roleFilterComboBox;
    private JCheckBox showLiquidatedCheckBox;
    private JButton hireButton;
    private JButton importButton;
    private JScrollPane tableScrollPane;
    private JTable henchmenTable;

    // Selector del fichero a importar
    private JFileChooser fileChooser;

    // Menú que sale al hacer clic derecho sobre un secuaz de la tabla
    private JPopupMenu tablePopupMenu;

    // Opción "Liquidar…" del menú; se desactiva si el secuaz ya está liquidado
    private JMenuItem liquidateMenuItem;

    // ===============================================================
    //  Constantes
    // ===============================================================

    // Texto de la primera opción del filtro de rol
    private static final String ALL_ROLES_TEXT = "Todos";

    // Rojo de los botones que no se pueden deshacer, el mismo que Liquidar en la ficha y Descartar en el planificador
    private static final Color DANGER_COLOR = new Color(-45238);

    // Posición de cada columna en la tabla
    private static final int NAME_COLUMN = 0;
    private static final int ROLE_COLUMN = 1;
    private static final int AGE_COLUMN = 2;
    private static final int BALANCE_COLUMN = 4;
    private static final int MISSIONS_COLUMN = 5;
    private static final int STATUS_COLUMN = 6;

    // ===============================================================
    //  Tabla
    // ===============================================================

    // Columnas de la tabla, no editables y con su tipo para ordenar
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Nombre", "Rol", "Edad", "Teléfono", "Saldo", "Misiones", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case AGE_COLUMN, MISSIONS_COLUMN -> Integer.class;
                case BALANCE_COLUMN -> Double.class;
                default -> String.class;
            };
        }
    };

    // Ordena la tabla al pulsar una columna y aplica los filtros
    private final TableRowSorter<DefaultTableModel> tableSorter = new TableRowSorter<>(tableModel);

    // ===============================================================
    //  Acciones del controlador
    // ===============================================================

    // Se ejecuta al pulsar Contratar
    private Runnable onHire = () -> {
    };

    // Se ejecuta con el fichero elegido al pulsar Importar
    private Consumer<Path> onImport = path -> {
    };

    // Se ejecuta con el nombre del secuaz al hacer doble clic o elegir "Ver ficha…"
    private Consumer<String> onShowDetail = name -> {
    };

    // Se ejecuta con el nombre del secuaz tras confirmar "Liquidar…"
    private Consumer<String> onLiquidate = name -> {
    };

    // ===============================================================
    //  Constructor
    // ===============================================================

    /**
     * Crea el panel con la tabla vacía. El bloque del designer ya ha creado los componentes.
     */
    public HenchmanPanel() {
        initComponents();
        initTable();
        initListeners();
        initPopupMenu();
        applyFilters();
    }

    // ===============================================================
    //  Métodos públicos
    // ===============================================================

    /**
     * Devuelve el panel raíz para añadirlo a la ventana principal.
     *
     * @return el panel raíz
     */
    public JPanel getRoot() {
        return root;
    }

    /**
     * Guarda la acción a ejecutar cuando el usuario pulsa Contratar.
     *
     * @param handler acción del controlador
     */
    public void setOnHire(Runnable handler) {
        onHire = handler;
    }

    /**
     * Guarda la acción a ejecutar cuando el usuario elige un fichero con Importar.
     *
     * @param handler acción del controlador; recibe la ruta del fichero
     */
    public void setOnImport(Consumer<Path> handler) {
        onImport = handler;
    }

    /**
     * Guarda la acción a ejecutar cuando el usuario quiere ver la ficha de un secuaz.
     *
     * @param handler acción del controlador; recibe el nombre del secuaz
     */
    public void setOnShowDetail(Consumer<String> handler) {
        onShowDetail = handler;
    }

    /**
     * Guarda la acción a ejecutar cuando el usuario confirma que quiere liquidar un secuaz.
     *
     * @param handler acción del controlador; recibe el nombre del secuaz
     */
    public void setOnLiquidate(Consumer<String> handler) {
        onLiquidate = handler;
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param message texto del mensaje
     */
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(root, message, "Secuaces", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Rellena el filtro de rol con "Todos" y los roles indicados, en castellano.
     *
     * @param roles nombres de los roles ({@code DRIVER}, {@code GUNNER}...)
     */
    public void setRoles(List<String> roles) {
        DefaultComboBoxModel<String> roleComboBoxModel = new DefaultComboBoxModel<>();
        roleComboBoxModel.addElement(ALL_ROLES_TEXT);
        for (String role : roles) {
            roleComboBoxModel.addElement(roleText(role));
        }
        roleFilterComboBox.setModel(roleComboBoxModel);
    }

    /**
     * Sustituye el contenido de la tabla por los secuaces indicados.
     *
     * @param henchmen datos de cada secuaz, con las claves de {@code DomainController.getHenchmanInfo}
     */
    public void setHenchmen(List<Map<String, String>> henchmen) {
        // Se quitan el filtro y el orden mientras se rellena
        List<? extends RowSorter.SortKey> sortKeys = tableSorter.getSortKeys();
        tableSorter.setRowFilter(null);
        tableSorter.setSortKeys(null);

        tableModel.setRowCount(0);
        for (Map<String, String> henchman : henchmen) {
            String age = henchman.get("age");
            tableModel.addRow(new Object[]{
                    henchman.get("name"),
                    roleText(henchman.get("role")),
                    age.isEmpty() ? null : Integer.valueOf(age),
                    textOrEmpty(henchman.get("phone")),
                    Double.parseDouble(henchman.get("balance")),
                    Integer.parseInt(henchman.get("missions")),
                    Constants.henchmanStatusText(Boolean.parseBoolean(henchman.get("liquidated")))
            });
        }
        tableSorter.setSortKeys(sortKeys);
        applyFilters();
    }

    // ===============================================================
    //  Inicialización
    // ===============================================================

    // Configura el título, el selector de ficheros y el filtro de rol
    private void initComponents() {
        fileChooser = new JFileChooser();
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, Constants.TITLE_SIZE));
        roleFilterComboBox.setModel(new DefaultComboBoxModel<>(new String[]{ALL_ROLES_TEXT}));
    }

    // Asigna el modelo a la tabla y configura su aspecto
    private void initTable() {
        henchmenTable.setModel(tableModel);
        henchmenTable.setRowSorter(tableSorter);
        henchmenTable.setRowHeight(26);
        henchmenTable.setFillsViewportHeight(true);
        henchmenTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        henchmenTable.getTableHeader().setReorderingAllowed(false);
        henchmenTable.getColumnModel().getColumn(BALANCE_COLUMN).setCellRenderer(Constants.createNumberRenderer());
        henchmenTable.getColumnModel().getColumn(AGE_COLUMN).setCellRenderer(createAgeRenderer());
    }

    // Las edades desconocidas son null para poder ordenar la columna; se pintan con un guion
    private static DefaultTableCellRenderer createAgeRenderer() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? Constants.EMPTY_VALUE : value.toString());
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.RIGHT);
        return renderer;
    }

    // Conecta los filtros y los botones con sus acciones
    private void initListeners() {
        roleFilterComboBox.addActionListener(e -> applyFilters());
        showLiquidatedCheckBox.addActionListener(e -> applyFilters());
        nameFilterField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                applyFilters();
            }

            public void removeUpdate(DocumentEvent e) {
                applyFilters();
            }

            public void changedUpdate(DocumentEvent e) {
                applyFilters();
            }
        });

        hireButton.addActionListener(e -> onHire.run());
        importButton.addActionListener(e -> importFile());
    }

    // Crea el menú del clic derecho y el doble clic de la tabla
    private void initPopupMenu() {
        tablePopupMenu = new JPopupMenu();

        JMenuItem detailMenuItem = new JMenuItem("Ver ficha…");
        detailMenuItem.addActionListener(e -> runOnSelected(onShowDetail));
        tablePopupMenu.add(detailMenuItem);

        tablePopupMenu.addSeparator();

        liquidateMenuItem = new JMenuItem("Liquidar…");
        liquidateMenuItem.addActionListener(e -> confirmLiquidate());
        tablePopupMenu.add(liquidateMenuItem);

        henchmenTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    runOnSelected(onShowDetail);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showPopup(e);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showPopup(e);
                }
            }
        });
    }

    // ===============================================================
    //  Métodos privados
    // ===============================================================

    // Abre el selector de ficheros y pasa el fichero elegido al controlador; si falla, muestra el error
    private void importFile() {
        if (fileChooser.showOpenDialog(root) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = fileChooser.getSelectedFile().toPath();
        try {
            onImport.accept(path);
        } catch (RuntimeException ex) {
            showError(root, ex.getMessage());
        }
    }

    // Selecciona la fila pulsada y abre el menú; fuera de las filas no sale nada
    private void showPopup(MouseEvent e) {
        int row = henchmenTable.rowAtPoint(e.getPoint());
        if (row < 0) {
            return;
        }
        henchmenTable.setRowSelectionInterval(row, row);
        liquidateMenuItem.setEnabled(Constants.HENCHMAN_ACTIVE_TEXT.equals(selectedValue(STATUS_COLUMN)));
        tablePopupMenu.show(henchmenTable, e.getX(), e.getY());
    }

    // Pide confirmación y, si el usuario acepta, liquida el secuaz seleccionado
    private void confirmLiquidate() {
        String name = selectedValue(NAME_COLUMN);
        if (name != null && confirmLiquidation(root, name)) {
            runOnSelected(onLiquidate);
        }
    }

    // Pide confirmación para liquidar, con el botón de liquidar en rojo; también la usa la ficha
    static boolean confirmLiquidation(Component parent, String name) {
        JButton yesButton = new JButton("Sí, liquidar");
        yesButton.setBackground(DANGER_COLOR);
        JButton noButton = new JButton("No");
        JOptionPane pane = new JOptionPane(
                "¿Liquidar a \"" + name + "\"?\nNo podrá participar en más golpes y no se puede deshacer.",
                JOptionPane.WARNING_MESSAGE, JOptionPane.YES_NO_OPTION, null,
                new Object[]{yesButton, noButton}, noButton);
        yesButton.addActionListener(e -> pane.setValue(yesButton));
        noButton.addActionListener(e -> pane.setValue(noButton));
        JDialog dialog = pane.createDialog(parent, "Liquidar secuaz");
        dialog.setVisible(true);
        dialog.dispose();
        return pane.getValue() == yesButton;
    }

    // Pasa a la acción el nombre del secuaz seleccionado; si falla, muestra el error
    private void runOnSelected(Consumer<String> action) {
        String name = selectedValue(NAME_COLUMN);
        if (name == null) {
            return;
        }
        try {
            action.accept(name);
        } catch (RuntimeException ex) {
            showError(root, ex.getMessage());
        }
    }

    // Devuelve el texto de la columna indicada de la fila seleccionada, o null si no hay ninguna
    private String selectedValue(int column) {
        int viewRow = henchmenTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return (String) tableModel.getValueAt(henchmenTable.convertRowIndexToModel(viewRow), column);
    }

    // Muestra un mensaje en una ventana de error; también la usan los diálogos de secuaces
    static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Aplica los filtros a la tabla y actualiza el contador de resultados
    private void applyFilters() {
        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        if (roleFilterComboBox.getSelectedIndex() > 0) {
            filters.add(exactFilter((String) roleFilterComboBox.getSelectedItem(), ROLE_COLUMN));
        }
        if (!nameFilterField.getText().isBlank()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(nameFilterField.getText().trim()), NAME_COLUMN));
        }
        if (!showLiquidatedCheckBox.isSelected()) {
            filters.add(exactFilter(Constants.HENCHMAN_ACTIVE_TEXT, STATUS_COLUMN));
        }
        tableSorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        resultsLabel.setText(henchmenTable.getRowCount() + " de " + tableModel.getRowCount() + " secuaces");
    }

    // Filtro que deja las filas cuya columna es exactamente el texto indicado
    private static RowFilter<Object, Object> exactFilter(String text, int column) {
        return RowFilter.regexFilter("^" + Pattern.quote(text) + "$", column);
    }

    // Texto en castellano de un rol; si no se conoce, el propio nombre. También la usan los diálogos de secuaces
    static String roleText(String role) {
        return Constants.ROLE_TEXT.getOrDefault(role, role);
    }

    // Devuelve el texto, o el guion de valor vacío si no hay; también la usa la ficha
    static String textOrEmpty(String text) {
        return text.isEmpty() ? Constants.EMPTY_VALUE : text;
    }

    // ===============================================================
    //  !!! NO TOCAR LO DE AQUÍ, ES DEL INTELLIJ !!!
    // ===============================================================

    {
// GUI initializer generated by IntelliJ IDEA GUI Designer
// >>> IMPORTANT!! <<<
// DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        root = new JPanel();
        root.setLayout(new GridLayoutManager(4, 1, new Insets(12, 24, 12, 24), -1, -1));
        root.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        titleLabel = new JLabel();
        titleLabel.setText("Secuaces");
        root.add(titleLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        filtersPanel = new JPanel();
        filtersPanel.setLayout(new GridLayoutManager(1, 8, new Insets(0, 0, 0, 0), 8, -1));
        root.add(filtersPanel, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        nameLabel = new JLabel();
        nameLabel.setText("Nombre");
        filtersPanel.add(nameLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        nameFilterField = new JTextField();
        filtersPanel.add(nameFilterField, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        roleFilterComboBox = new JComboBox();
        filtersPanel.add(roleFilterComboBox, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        roleLabel = new JLabel();
        roleLabel.setText("Rol");
        filtersPanel.add(roleLabel, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        showLiquidatedCheckBox = new JCheckBox();
        showLiquidatedCheckBox.setText("Mostrar liquidados");
        filtersPanel.add(showLiquidatedCheckBox, new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        hireButton = new JButton();
        hireButton.setText("Contratar");
        filtersPanel.add(hireButton, new GridConstraints(0, 6, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        importButton = new JButton();
        importButton.setText("Importar");
        filtersPanel.add(importButton, new GridConstraints(0, 7, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        filtersPanel.add(spacer1, new GridConstraints(0, 5, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        tableScrollPane = new JScrollPane();
        root.add(tableScrollPane, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        henchmenTable = new JTable();
        tableScrollPane.setViewportView(henchmenTable);
        resultsLabel = new JLabel();
        resultsLabel.setText("0 de 0 secuaces");
        root.add(resultsLabel, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_EAST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return root;
    }

}
