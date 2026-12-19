package edu.upc.prop.cluster43_2.presentation.ui.LogPresentation;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.StyleContext;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.List;
import java.util.regex.Pattern;

import static edu.upc.prop.cluster43_2.presentation.controllers.Constants.*;

/**
 * Diálogo con el detalle de una ronda: datos generales, intentos y participantes del intento seleccionado.
 *
 * @author Wanghan Marc Cui
 */
public class RoundDetailDialog extends JDialog {
    private JPanel contentPane;
    private JButton buttonClose;
    private JTable attemptTable;
    private JTable participationTable;
    private JLabel generalInfoLabel;
    private JLabel attemptLabel;
    private JLabel participationLabel;
    private JPanel exitPanel;
    private JPanel detailPanel;
    private JLabel roundValue;
    private JLabel dateValue;
    private JLabel lootValue;
    private JLabel attemptCountValue;
    private JPanel generalInfoPanel;
    private JLabel succesCountValue;
    private JLabel donShareValue;

    // ============================ Tabla ============================
    /**
     * Misiones y Secuaces són ocultos.
     */
    private final DefaultTableModel attemptModel = new DefaultTableModel(
            new Object[]{"Misión", "Intento", "Resultado", "Prob. éxito (%)", "Botín", "Parte del Don"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return switch (c) {
                case 0, 2 -> String.class;
                case 1 -> Integer.class;
                case 3, 4, 5 -> Double.class;
                default -> Object.class;
            };
        }
    };

    /**
     * Misiones y Secuaces són ocultos.
     */
    private final DefaultTableModel participationModel = new DefaultTableModel(
            new Object[]{"Misión", "Secuaz", "Rol", "En su rol", "Pago"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return switch (c) {
                case 0, 1, 2, 3 -> String.class;
                case 4 -> Double.class;
                default -> Object.class;
            };
        }
    };

    /**
     * Ordena la tabla al pulsar una columna y aplica los filtros.
     */
    private final TableRowSorter<DefaultTableModel> participationSorter = new TableRowSorter<>(participationModel);
    // ===============================================================
    // Constructor
    // ===============================================================
    /**
     * @param owner ventana padre
     */
    public RoundDetailDialog(Window owner) {
        super(owner, "Detalles de ronda", ModalityType.APPLICATION_MODAL);
        setContentPane(contentPane);
        getRootPane().setDefaultButton(buttonClose);

        initComponent();
        initTable();
        initListener();

        setPreferredSize(new Dimension(750, 550));

        buttonClose.addActionListener(e -> onClose());
    }

    // ===============================================================
    // Funciones Init
    // ===============================================================

    private void initComponent() {
        generalInfoLabel.setFont(generalInfoLabel.getFont().deriveFont(Font.BOLD, SECTION_HEADER_SIZE));
        attemptLabel.setFont(attemptLabel.getFont().deriveFont(Font.BOLD, SECTION_HEADER_SIZE));
        participationLabel.setFont(participationLabel.getFont().deriveFont(Font.BOLD, SECTION_HEADER_SIZE));

    }

    private void initTable() {
        // AttemptTable
        attemptTable.setModel(attemptModel);
        attemptTable.setAutoCreateRowSorter(true);
        attemptTable.setRowHeight(26);
        attemptTable.setFillsViewportHeight(true);
        attemptTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        attemptTable.getTableHeader().setReorderingAllowed(false);

        // Definimos los renderers (Para que los numeros se vean bonitos)
        DefaultTableCellRenderer numberRenderer = createNumberRenderer();
        attemptTable.getColumnModel().getColumn(1).setCellRenderer(numberRenderer);
        attemptTable.getColumnModel().getColumn(3).setCellRenderer(numberRenderer);
        attemptTable.getColumnModel().getColumn(4).setCellRenderer(numberRenderer);
        attemptTable.getColumnModel().getColumn(5).setCellRenderer(numberRenderer);

        // ParticipationTable
        participationTable.setModel(participationModel);
        participationTable.setRowSorter(participationSorter);
        participationTable.setRowHeight(26);
        participationTable.setFillsViewportHeight(true);
        participationTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        participationTable.getTableHeader().setReorderingAllowed(false);

        // Ocultamos Misión para que sean utilizadas solo para sort.
        participationTable.removeColumn(participationTable.getColumnModel().getColumn(0));

        // Definimos los renderers (Para que los números se vean bonitos)
        participationTable.getColumnModel().getColumn(3).setCellRenderer(numberRenderer);
    }

    private void initListener() {
        attemptTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) filterParticipation();
        });
    }

    private void filterParticipation() {
        int row = attemptTable.getSelectedRow();
        // Si no hay nada seleccionado, dejamos la tabla vacia.
        if (row < 0) {
            participationSorter.setRowFilter(RowFilter.regexFilter("^$", 0));
            return;
        }
        String mission = (String) attemptModel.getValueAt(attemptTable.convertRowIndexToModel(row), 0);
        participationSorter.setRowFilter(RowFilter.regexFilter("^" + Pattern.quote(mission) + "$", 0));
        participationLabel.setText("Participantes de «" + mission + "»");
    }
    // ===============================================================
    // Métodos privados
    // ===============================================================
    private void onClose() {
        dispose();
    }

    // ===============================================================
    // Métodos públicos
    // ===============================================================
    /**
     * Muestra el diálogo centrado sobre su ventana.
     */
    public void open() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    /**
     * Muestra los datos generales de la ronda.
     *
     * @param info datos de la ronda
     */
    public void setRound(Map<String, String> info) {
        roundValue.setText(info.get("number"));
        dateValue.setText(LocalDateTime.parse(info.get("timestamp")).format(DATE_TIME));
        lootValue.setText(createNumberFormat().format(Double.parseDouble(info.get("loot"))) + " €");
        attemptCountValue.setText(info.get("attempts"));
        succesCountValue.setText(info.get("succeeded"));
        donShareValue.setText(createNumberFormat().format(Double.parseDouble(info.get("donshare"))) + " €");
    }


    /**
     * Muestra los intentos y selecciona el primero.
     *
     * @param attempts datos de cada intento
     */
    public void setAttempts(List<Map<String, String>> attempts) {
        attemptModel.setRowCount(0);
        for (Map<String, String> a : attempts) {
            attemptModel.addRow(new Object[]{
                    a.get("missionname"),
                    Integer.parseInt(a.get("number")),
                    ATTEMPT_STATUS_TEXT.getOrDefault(a.get("status"), a.get("status")),
                    Double.parseDouble(a.get("successrate")),
                    Double.parseDouble(a.get("loot")),
                    Double.parseDouble(a.get("donshare"))});
        }
        // Por defecto, si hay attempts, seleccionamos el primer attempt para mostrar sus participaciones.
        if (attemptModel.getRowCount() > 0) attemptTable.setRowSelectionInterval(0, 0);
    }

    /**
     * Muestra los participantes.
     *
     * @param participations datos de cada participación
     */
    public void setParticipation(List<Map<String, String>> participations) {
        participationModel.setRowCount(0);
        for (Map<String, String> p : participations) {
            participationModel.addRow(new Object[]{
                    p.get("missionname"),
                    p.get("henchman"),
                    ROLE_TEXT.get(p.get("role")),
                    Boolean.parseBoolean(p.get("specialist")) ? "Sí" : "No",
                    Double.parseDouble(p.get("payout"))
            });
        }
    }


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
        contentPane = new JPanel();
        contentPane.setLayout(new GridLayoutManager(3, 1, new Insets(10, 10, 10, 10), -1, -1));
        exitPanel = new JPanel();
        exitPanel.setLayout(new GridLayoutManager(1, 2, new Insets(0, 0, 0, 0), -1, -1));
        contentPane.add(exitPanel, new GridConstraints(1, 0, 2, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, 1, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        exitPanel.add(spacer1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        exitPanel.add(panel1, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        buttonClose = new JButton();
        buttonClose.setText("Cerrar");
        panel1.add(buttonClose, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        detailPanel = new JPanel();
        detailPanel.setLayout(new GridLayoutManager(6, 1, new Insets(0, 0, 0, 0), -1, -1));
        contentPane.add(detailPanel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, new Dimension(158, 323), null, 0, false));
        generalInfoLabel = new JLabel();
        generalInfoLabel.setText("Información General");
        detailPanel.add(generalInfoLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        generalInfoPanel = new JPanel();
        generalInfoPanel.setLayout(new GridLayoutManager(3, 4, new Insets(0, 0, 0, 0), -1, -1));
        detailPanel.add(generalInfoPanel, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JLabel label1 = new JLabel();
        label1.setText("Ronda");
        generalInfoPanel.add(label1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("Fecha y hora");
        generalInfoPanel.add(label2, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("Botín obtenido");
        generalInfoPanel.add(label3, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        roundValue = new JLabel();
        Font roundValueFont = this.$$$getFont$$$(null, Font.BOLD, -1, roundValue.getFont());
        if (roundValueFont != null) roundValue.setFont(roundValueFont);
        roundValue.setText("Label");
        generalInfoPanel.add(roundValue, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        dateValue = new JLabel();
        Font dateValueFont = this.$$$getFont$$$(null, Font.BOLD, -1, dateValue.getFont());
        if (dateValueFont != null) dateValue.setFont(dateValueFont);
        dateValue.setText("Label");
        generalInfoPanel.add(dateValue, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lootValue = new JLabel();
        Font lootValueFont = this.$$$getFont$$$(null, Font.BOLD, -1, lootValue.getFont());
        if (lootValueFont != null) lootValue.setFont(lootValueFont);
        lootValue.setText("Label");
        generalInfoPanel.add(lootValue, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("Intentos");
        generalInfoPanel.add(label4, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("Éxitos");
        generalInfoPanel.add(label5, new GridConstraints(1, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label6 = new JLabel();
        label6.setText("Parte del Don");
        generalInfoPanel.add(label6, new GridConstraints(2, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        attemptCountValue = new JLabel();
        Font attemptCountValueFont = this.$$$getFont$$$(null, Font.BOLD, -1, attemptCountValue.getFont());
        if (attemptCountValueFont != null) attemptCountValue.setFont(attemptCountValueFont);
        attemptCountValue.setText("Label");
        generalInfoPanel.add(attemptCountValue, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        succesCountValue = new JLabel();
        Font succesCountValueFont = this.$$$getFont$$$(null, Font.BOLD, -1, succesCountValue.getFont());
        if (succesCountValueFont != null) succesCountValue.setFont(succesCountValueFont);
        succesCountValue.setText("Label");
        generalInfoPanel.add(succesCountValue, new GridConstraints(1, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        donShareValue = new JLabel();
        Font donShareValueFont = this.$$$getFont$$$(null, Font.BOLD, -1, donShareValue.getFont());
        if (donShareValueFont != null) donShareValue.setFont(donShareValueFont);
        donShareValue.setText("Label");
        generalInfoPanel.add(donShareValue, new GridConstraints(2, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        participationLabel = new JLabel();
        participationLabel.setText("Participantes");
        detailPanel.add(participationLabel, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        detailPanel.add(scrollPane1, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        attemptTable = new JTable();
        scrollPane1.setViewportView(attemptTable);
        attemptLabel = new JLabel();
        attemptLabel.setText("Intentos");
        detailPanel.add(attemptLabel, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane2 = new JScrollPane();
        detailPanel.add(scrollPane2, new GridConstraints(5, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        participationTable = new JTable();
        scrollPane2.setViewportView(participationTable);
    }

    /**
     * @noinspection ALL
     */
    private Font $$$getFont$$$(String fontName, int style, int size, Font currentFont) {
        if (currentFont == null) return null;
        String resultName;
        if (fontName == null) {
            resultName = currentFont.getName();
        } else {
            Font testFont = new Font(fontName, Font.PLAIN, 10);
            if (testFont.canDisplay('a') && testFont.canDisplay('1')) {
                resultName = fontName;
            } else {
                resultName = currentFont.getName();
            }
        }
        Font font = new Font(resultName, style >= 0 ? style : currentFont.getStyle(), size >= 0 ? size : currentFont.getSize());
        boolean isMac = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH).startsWith("mac");
        Font fontWithFallback = isMac ? new Font(font.getFamily(), font.getStyle(), font.getSize()) : new StyleContext().getFont(font.getFamily(), font.getStyle(), font.getSize());
        return fontWithFallback instanceof FontUIResource ? fontWithFallback : new FontUIResource(fontWithFallback);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return contentPane;
    }

}