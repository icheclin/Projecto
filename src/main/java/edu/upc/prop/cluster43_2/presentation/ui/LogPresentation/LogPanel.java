package edu.upc.prop.cluster43_2.presentation.ui.LogPresentation;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import edu.upc.prop.cluster43_2.presentation.controllers.Constants;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import static edu.upc.prop.cluster43_2.presentation.controllers.Constants.*;

/**
 * Panel del historial: tabla de rondas con filtros por misión, secuaz y fechas.
 *
 * @author Wanghan Marc Cui
 */
public class LogPanel {
    private JPanel root;
    private JTable roundsTable;
    private JPanel filtersBar;
    private JTextField missionFilterInput;
    private JTextField henchmanFilterInput;
    private JLabel missionFilterLabel;
    private JLabel henchmanFilterLabel;
    private JLabel titleLabel;
    private JLabel resultsLabel;
    private JScrollPane tableScroll;
    private JSpinner fromFilterInput;
    private JSpinner toFilterInput;
    private JLabel fromFilterLabel;
    private JLabel toFilterLabel;

    // ============================ Tabla ============================
    /**
     * Misiones y Secuaces són ocultos.
     */
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Ronda", "Fecha y hora", "Intentos", "Éxitos", "Misiones", "Secuaces"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return switch (c) {
                case 0, 2, 3 -> Integer.class;
                case 1 -> LocalDateTime.class;
                case 4, 5 -> String.class;
                default -> Object.class;
            };
        }
    };

    /**
     * Ordena la tabla al pulsar una columna y aplica los filtros.
     */
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final DecimalFormat numberFormat = Constants.createNumberFormat();

    // ========================== Listeners ==========================
    private Consumer<Integer> onShowRoundDetails = n -> {
    };
    // ===============================================================
    // Constructor
    // ===============================================================

    /**
     * Crea el panel y configura la tabla y los filtros.
     */
    public LogPanel() {
        $$$setupUI$$$();
        initComponents();
        initTable();
        initListeners();
    }


    // ===============================================================
    // Funciones Init
    // ===============================================================

    private void initComponents() {
        // Title:
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, Constants.TITLE_SIZE));

        // Spinners:
        configureDateSpinner(fromFilterInput);
        configureDateSpinner(toFilterInput);
    }

    private void initTable() {
        roundsTable.setModel(model);
        roundsTable.setRowSorter(sorter);
        roundsTable.setRowHeight(26);
        roundsTable.setFillsViewportHeight(true);
        roundsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roundsTable.getTableHeader().setReorderingAllowed(false);

        // Ocultamos Mision y secuaz para que sean utilzadas solo para sort.
        roundsTable.removeColumn(roundsTable.getColumnModel().getColumn(5));
        roundsTable.removeColumn(roundsTable.getColumnModel().getColumn(4));

        // Definimos los renderers (Para que los numeros se vean bonitos)
        DefaultTableCellRenderer dateRenderer = createDateRenderer();
        DefaultTableCellRenderer numberRenderer = createNumberRenderer();
        roundsTable.getColumnModel().getColumn(0).setCellRenderer(numberRenderer);
        roundsTable.getColumnModel().getColumn(1).setCellRenderer(dateRenderer);
        roundsTable.getColumnModel().getColumn(2).setCellRenderer(numberRenderer);
        roundsTable.getColumnModel().getColumn(3).setCellRenderer(numberRenderer);
    }

    private void initListeners() {
        fromFilterInput.addChangeListener(e -> applyFilters());
        toFilterInput.addChangeListener(e -> applyFilters());
        DocumentListener docList = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent documentEvent) {
                applyFilters();
            }

            @Override
            public void removeUpdate(DocumentEvent documentEvent) {
                applyFilters();
            }

            @Override
            public void changedUpdate(DocumentEvent documentEvent) {
                applyFilters();
            }
        };
        missionFilterInput.getDocument().addDocumentListener(docList);
        henchmanFilterInput.getDocument().addDocumentListener(docList);

        roundsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2 || !SwingUtilities.isLeftMouseButton(e)) return;
                int row = roundsTable.rowAtPoint(e.getPoint());
                if (row < 0) return;
                int number = (Integer) model.getValueAt(roundsTable.convertRowIndexToModel(row), 0);
                onShowRoundDetails.accept(number);
            }
        });
    }

    // ============================ AUXILIAR =============================
    private void configureDateSpinner(JSpinner spinner) {
        spinner.setModel(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinner, Constants.DATE_PATTERN);
        dateEditor.getFormat().setLenient(false);
        spinner.setEditor(dateEditor);
    }

    // ===============================================================
    // Métodos privados
    // ===============================================================

    private void resetDateRange() {
        LocalDateTime min, max;
        if (model.getRowCount() == 0) {
            min = LocalDate.now().atStartOfDay();
            max = LocalDate.now().atTime(23, 59);
        } else {
            // empezar con la fecha de la fila 0 en min y max, y recorrer el resto actualizándolos
            min = max = (LocalDateTime) model.getValueAt(0, 1);
            for (int i = 1; i < model.getRowCount(); i++) {
                if (min.isAfter((LocalDateTime) model.getValueAt(i, 1))) {
                    min = (LocalDateTime) model.getValueAt(i, 1);
                }
                if (max.isBefore((LocalDateTime) model.getValueAt(i, 1))) {
                    max = (LocalDateTime) model.getValueAt(i, 1);
                }
            }
        }
        // poner en los spinners min.toLocalDate().atStartOfDay() y max.toLocalDate().atTime(23, 59)
        fromFilterInput.setValue(toDate(min.toLocalDate().atStartOfDay()));
        toFilterInput.setValue(toDate(max.toLocalDate().atTime(23, 59)));
    }
    // ============================ SORT =============================

    /**
     * Aplica los filtros a la tabla y actualiza el contador de resultados.
     */
    private void applyFilters() {
        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        // Filtros para mostrar las rondas donde se hizo la misión mission.
        String mission = missionFilterInput.getText().trim();
        if (!mission.isEmpty())
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(mission), 4));

        // Lo mismo pero para henchman
        String henchman = henchmanFilterInput.getText().trim();
        if (!henchman.isEmpty())
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(henchman), 5));

        // Rango de fechas (columna 1)
        LocalDateTime from = toLocalDateTime((Date) fromFilterInput.getValue()).withSecond(0).withNano(0);
        LocalDateTime to = toLocalDateTime((Date) toFilterInput.getValue()).withSecond(59).withNano(999_999_999);
        filters.add(new RowFilter<>() {
            @Override
            public boolean include(Entry<?, ?> entry) {
                LocalDateTime t = (LocalDateTime) entry.getValue(1);
                return !t.isBefore(from) && !t.isAfter(to);
            }
        });

        // Aplicamos los filtros.
        sorter.setRowFilter(RowFilter.andFilter(filters));
        resultsLabel.setText(roundsTable.getRowCount() + " de " + model.getRowCount() + " rondas");
    }

    // ===============================================================
    // Métodos públicos
    // ===============================================================
    /**
     * Define la acción al hacer doble clic en una ronda.
     *
     * @param handler acción que recibe el número de la ronda
     */
    public void setOnShowRoundDetails(Consumer<Integer> handler) {
        this.onShowRoundDetails = handler;
    }

    /**
     * Muestra las rondas y reinicia el filtro de fechas.
     *
     * @param info datos de cada ronda
     */
    public void setRounds(List<Map<String, String>> info) {
        model.setRowCount(0);
        for (Map<String, String> r : info) {
            model.addRow(new Object[]{
                    Integer.parseInt(r.get("number")),
                    LocalDateTime.parse(r.get("timestamp")),
                    Integer.parseInt(r.get("attempts")),
                    Integer.parseInt(r.get("succeeded")),
                    r.get("missions"),
                    r.get("henchmans")});
        }
        resetDateRange();
        applyFilters();
    }


    /**
     * Devuelve el panel raíz para añadirlo a la ventana principal.
     */
    public JPanel getRoot() {
        return root;
    }
    // ===============================================================
    // !!!!!!!!!!!! NO  TOCAR LO DE AQUÍ, ES DEL INTELIJ !!!!!!!!!!!!!
    // ===============================================================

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
        titleLabel = new JLabel();
        titleLabel.setText("Historial");
        root.add(titleLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        filtersBar = new JPanel();
        filtersBar.setLayout(new GridLayoutManager(1, 8, new Insets(0, 0, 0, 0), 8, -1));
        root.add(filtersBar, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        missionFilterLabel = new JLabel();
        missionFilterLabel.setText("Misión:");
        filtersBar.add(missionFilterLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        missionFilterInput = new JTextField();
        filtersBar.add(missionFilterInput, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        henchmanFilterLabel = new JLabel();
        henchmanFilterLabel.setText("Secuaz:");
        filtersBar.add(henchmanFilterLabel, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        henchmanFilterInput = new JTextField();
        filtersBar.add(henchmanFilterInput, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        fromFilterLabel = new JLabel();
        fromFilterLabel.setText("Desde:");
        filtersBar.add(fromFilterLabel, new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        toFilterLabel = new JLabel();
        toFilterLabel.setText("Hasta:");
        filtersBar.add(toFilterLabel, new GridConstraints(0, 6, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        fromFilterInput = new JSpinner();
        filtersBar.add(fromFilterInput, new GridConstraints(0, 5, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        toFilterInput = new JSpinner();
        filtersBar.add(toFilterInput, new GridConstraints(0, 7, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        tableScroll = new JScrollPane();
        root.add(tableScroll, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        roundsTable = new JTable();
        tableScroll.setViewportView(roundsTable);
        resultsLabel = new JLabel();
        resultsLabel.setText("X de Y rondas");
        root.add(resultsLabel, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_EAST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return root;
    }

}