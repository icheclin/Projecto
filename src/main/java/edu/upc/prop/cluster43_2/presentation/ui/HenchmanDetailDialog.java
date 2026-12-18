package edu.upc.prop.cluster43_2.presentation.ui;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import edu.upc.prop.cluster43_2.presentation.controllers.Constants;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Ficha de un secuaz: sus datos, su cómplice habitual, los golpes en los que ha participado, sus compañeros
 * y un botón para liquidarlo.
 *
 * @author Marc Guardi Porras
 */
public class HenchmanDetailDialog extends JDialog {
    // ===============================================================
    //  Componentes del designer
    // ===============================================================
    private JPanel root;
    private JPanel namePanel;
    private JPanel dataPanel;
    private JPanel buttonPanel;
    private JLabel nameLabel;
    private JLabel roleLabel;
    private JLabel separatorLabel;
    private JLabel statusLabel;
    private JLabel ageLabel;
    private JLabel phoneLabel;
    private JLabel balanceLabel;
    private JLabel missionsLabel;
    private JLabel successFailuresLabel;
    private JLabel habitualAccompliceLabel;
    private JTabbedPane tablesTabbedPane;
    private JScrollPane tableScrollPane;
    private JTable participationsTable;
    private JButton liquidateButton;
    private JButton closeButton;

    // ===============================================================
    //  Constantes
    // ===============================================================

    // Texto del cómplice habitual cuando no ha compartido ninguna misión
    private static final String NO_ACCOMPLICE_TEXT = "Nadie";

    // Máximo de cómplices empatados que se muestran en la etiqueta
    private static final int MAX_SHOWN_ACCOMPLICES = 3;

    // Ancho de la columna de fecha
    private static final int DATE_COLUMN_WIDTH = 140;

    // Posición de cada columna en la tabla
    private static final int DATE_COLUMN = 0;
    private static final int ATTEMPT_COLUMN = 2;
    private static final int PAYOUT_COLUMN = 5;

    // Posición de cada pestaña
    private static final int PARTICIPATIONS_TAB = 0;
    private static final int ACCOMPLICES_TAB = 1;

    // ===============================================================
    //  Tabla
    // ===============================================================

    // Columnas de la tabla, no editables y con su tipo para ordenar
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Fecha", "Misión", "Intento", "Rol jugado", "En su rol", "Pago", "Resultado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case ATTEMPT_COLUMN -> Integer.class;
                case DATE_COLUMN -> LocalDateTime.class;
                case PAYOUT_COLUMN -> Double.class;
                default -> String.class;
            };
        }
    };

    // Tabla de la pestaña Compañeros; el primero es el cómplice habitual
    private RankingPanel accomplicesRanking;

    // ===============================================================
    //  Estado
    // ===============================================================

    // Nombre del secuaz que se está mostrando
    private String henchmanName;

    // Se ejecuta tras confirmar "Liquidar"; lo pasa el controlador
    private Runnable onLiquidate = () -> {
    };

    // ===============================================================
    //  Constructor
    // ===============================================================

    /**
     * Crea la ficha vacía. Bloquea la ventana indicada mientras está abierta.
     *
     * @param owner ventana sobre la que se abre la ficha
     */
    public HenchmanDetailDialog(Window owner) {
        super(owner, "Ficha del secuaz", ModalityType.APPLICATION_MODAL);
        setContentPane(root);
        getRootPane().setDefaultButton(closeButton);
        initComponents();
        initTable();
        initListeners();
    }

    // ===============================================================
    //  Métodos públicos
    // ===============================================================

    /**
     * Guarda la acción a ejecutar cuando el usuario confirma que quiere liquidar al secuaz.
     * Si lanza una excepción, se muestra el error y la ficha sigue abierta.
     *
     * @param handler acción del controlador
     */
    public void setOnLiquidate(Runnable handler) {
        onLiquidate = handler;
    }

    /**
     * Muestra los datos del secuaz. El botón de liquidar se desactiva si ya está liquidado.
     *
     * @param henchman datos del secuaz, con las claves de {@code DomainController.getHenchmanInfo}
     */
    public void setHenchman(Map<String, String> henchman) {
        henchmanName = henchman.get("name");
        boolean liquidated = Boolean.parseBoolean(henchman.get("liquidated"));
        setTitle("Ficha de \"" + henchmanName + "\"");
        nameLabel.setText(henchmanName);
        roleLabel.setText(HenchmanPanel.roleText(henchman.get("role")));
        statusLabel.setText(Constants.henchmanStatusText(liquidated));
        ageLabel.setText(HenchmanPanel.textOrEmpty(henchman.get("age")));
        phoneLabel.setText(HenchmanPanel.textOrEmpty(henchman.get("phone")));
        balanceLabel.setText(Constants.createNumberFormat().format(Double.parseDouble(henchman.get("balance"))));
        liquidateButton.setEnabled(!liquidated);
    }

    /**
     * Rellena la tabla con las participaciones del secuaz y cuenta sus éxitos y fallos.
     *
     * @param participations datos de cada participación, con las claves de
     *                       {@code DomainController.getHenchmanParticipations}
     */
    public void setParticipations(List<Map<String, String>> participations) {
        int successes = 0;
        tableModel.setRowCount(0);
        for (Map<String, String> participation : participations) {
            String status = participation.get("status");
            if (status.equals("SUCCEEDED")) {
                successes++;
            }
            tableModel.addRow(new Object[]{
                    LocalDateTime.parse(participation.get("timestamp")),
                    participation.get("missionname"),
                    Integer.parseInt(participation.get("number")),
                    HenchmanPanel.roleText(participation.get("role")),
                    Boolean.parseBoolean(participation.get("specialist")) ? "Sí" : "No",
                    Double.parseDouble(participation.get("payout")),
                    Constants.ATTEMPT_STATUS_TEXT.getOrDefault(status, status)
            });
        }
        successFailuresLabel.setText(successes + " / " + (participations.size() - successes));
        tablesTabbedPane.setTitleAt(PARTICIPATIONS_TAB, "Participaciones (" + participations.size() + ")");
    }

    /**
     * Muestra la hoja de servicios del secuaz en los datos.
     *
     * @param serviceRecord número de misiones distintas, de {@code DomainController.getServiceRecord}
     */
    public void setServiceRecord(int serviceRecord) {
        missionsLabel.setText(String.valueOf(serviceRecord));
    }

    /**
     * Rellena la pestaña Compañeros, pone el número de compañeros en su título y muestra los cómplices
     * habituales.
     *
     * @param accomplices compañeros con las claves {@code name} y {@code shared}, de más a menos misiones
     *                    compartidas; vacía si no ha coincidido con nadie
     */
    public void setAccomplices(List<Map<String, String>> accomplices) {
        accomplicesRanking.setEntries(accomplices);
        tablesTabbedPane.setTitleAt(ACCOMPLICES_TAB, "Compañeros (" + accomplices.size() + ")");
        setHabitualAccomplices(accomplices);
    }

    /**
     * Ajusta el tamaño y abre la ficha centrada. Bloquea hasta que se cierra.
     */
    public void open() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    // ===============================================================
    //  Métodos privados
    // ===============================================================

    // Pone el nombre en grande y añade la pestaña de compañeros, con el cómplice habitual en negrita
    private void initComponents() {
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, Constants.SECTION_HEADER_SIZE));
        accomplicesRanking = RankingPanel.builder()
                .columns("Secuaz", "Misiones compartidas")
                .keys("name", "shared")
                .highlight(1, RankingPanel.Highlight.BOLD, RankingPanel.Highlight.SEPARATOR)
                .build();
        tablesTabbedPane.addTab("Compañeros", accomplicesRanking.getRoot());
    }

    // Muestra los compañeros con más misiones compartidas, o "Nadie"
    private void setHabitualAccomplices(List<Map<String, String>> accomplices) {
        if (accomplices.isEmpty()) {
            habitualAccompliceLabel.setText(NO_ACCOMPLICE_TEXT);
            habitualAccompliceLabel.setToolTipText(null);
            return;
        }
        String shared = accomplices.getFirst().get("shared");
        List<String> names = new ArrayList<>();
        for (Map<String, String> accomplice : accomplices) {
            if (accomplice.get("shared").equals(shared)) {
                names.add(accomplice.get("name"));
            }
        }
        String missions = shared.equals("1") ? " misión)" : " misiones)";
        String shown = String.join(", ", names.subList(0, Math.min(names.size(), MAX_SHOWN_ACCOMPLICES)));
        if (names.size() > MAX_SHOWN_ACCOMPLICES) {
            shown += " y " + (names.size() - MAX_SHOWN_ACCOMPLICES) + " más";
        }
        habitualAccompliceLabel.setText(shown + " (" + shared + missions);
        habitualAccompliceLabel.setToolTipText(String.join(", ", names));
    }

    // Asigna el modelo a la tabla y configura su aspecto
    private void initTable() {
        participationsTable.setModel(tableModel);
        participationsTable.setRowSorter(new TableRowSorter<>(tableModel));
        participationsTable.setFillsViewportHeight(true);
        participationsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        participationsTable.getTableHeader().setReorderingAllowed(false);
        participationsTable.getColumnModel().getColumn(DATE_COLUMN).setCellRenderer(Constants.createDateRenderer());
        participationsTable.getColumnModel().getColumn(DATE_COLUMN).setPreferredWidth(DATE_COLUMN_WIDTH);
        participationsTable.getColumnModel().getColumn(PAYOUT_COLUMN).setCellRenderer(Constants.createNumberRenderer());
    }

    // Conecta los botones; Cerrar, la X y Escape cierran la ficha
    private void initListeners() {
        closeButton.addActionListener(e -> dispose());
        liquidateButton.addActionListener(e -> liquidate());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        root.registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

    // Pide confirmación y, si el usuario acepta, ejecuta la acción del controlador; si falla, muestra el error
    private void liquidate() {
        if (!HenchmanPanel.confirmLiquidation(this, henchmanName)) {
            return;
        }
        try {
            onLiquidate.run();
        } catch (RuntimeException ex) {
            HenchmanPanel.showError(this, ex.getMessage());
        }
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
        root.setLayout(new GridLayoutManager(5, 1, new Insets(12, 24, 12, 24), -1, -1));
        root.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), null, TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        namePanel = new JPanel();
        namePanel.setLayout(new GridLayoutManager(1, 5, new Insets(0, 0, 0, 0), -1, -1));
        root.add(namePanel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        namePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), null, TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        nameLabel = new JLabel();
        nameLabel.setText("Nombre");
        namePanel.add(nameLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        namePanel.add(spacer1, new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        roleLabel = new JLabel();
        roleLabel.setText("Rol");
        namePanel.add(roleLabel, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        statusLabel = new JLabel();
        statusLabel.setText("Estado");
        namePanel.add(statusLabel, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        separatorLabel = new JLabel();
        separatorLabel.setText("-");
        namePanel.add(separatorLabel, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        dataPanel = new JPanel();
        dataPanel.setLayout(new GridLayoutManager(4, 3, new Insets(0, 0, 0, 0), -1, -1));
        root.add(dataPanel, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        dataPanel.setBorder(BorderFactory.createTitledBorder(null, "Datos", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        final JLabel label1 = new JLabel();
        label1.setText("Edad");
        dataPanel.add(label1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        ageLabel = new JLabel();
        ageLabel.setText("0");
        dataPanel.add(ageLabel, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("Misiones");
        dataPanel.add(label2, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        missionsLabel = new JLabel();
        missionsLabel.setText("0");
        dataPanel.add(missionsLabel, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("Teléfono");
        dataPanel.add(label3, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        phoneLabel = new JLabel();
        phoneLabel.setText("0");
        dataPanel.add(phoneLabel, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("Éxitos / Fallidas");
        dataPanel.add(label4, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        successFailuresLabel = new JLabel();
        successFailuresLabel.setText("0 / 0");
        dataPanel.add(successFailuresLabel, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("Saldo");
        dataPanel.add(label5, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        balanceLabel = new JLabel();
        balanceLabel.setText("0");
        dataPanel.add(balanceLabel, new GridConstraints(1, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label6 = new JLabel();
        label6.setText("Cómplice habitual");
        dataPanel.add(label6, new GridConstraints(2, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        habitualAccompliceLabel = new JLabel();
        habitualAccompliceLabel.setText("Nadie");
        dataPanel.add(habitualAccompliceLabel, new GridConstraints(3, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayoutManager(1, 3, new Insets(0, 0, 0, 0), -1, -1));
        root.add(buttonPanel, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        closeButton = new JButton();
        closeButton.setText("Cerrar");
        buttonPanel.add(closeButton, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        liquidateButton = new JButton();
        liquidateButton.setBackground(new Color(-45238));
        liquidateButton.setText("Liquidar");
        buttonPanel.add(liquidateButton, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer2 = new Spacer();
        buttonPanel.add(spacer2, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        final Spacer spacer3 = new Spacer();
        root.add(spacer3, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, 1, GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        tablesTabbedPane = new JTabbedPane();
        root.add(tablesTabbedPane, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(600, 220), null, 0, false));
        tableScrollPane = new JScrollPane();
        tablesTabbedPane.addTab("Participaciones", tableScrollPane);
        participationsTable = new JTable();
        tableScrollPane.setViewportView(participationsTable);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return root;
    }

}
