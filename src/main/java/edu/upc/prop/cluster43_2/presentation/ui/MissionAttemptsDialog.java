package edu.upc.prop.cluster43_2.presentation.ui;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;

import edu.upc.prop.cluster43_2.presentation.controllers.Constants;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static edu.upc.prop.cluster43_2.presentation.controllers.Constants.ATTEMPT_STATUS_TEXT;
import static edu.upc.prop.cluster43_2.presentation.controllers.Constants.ROLE_TEXT;

/**
 * Ventana con los intentos de una mision.
 *
 * @author Patricio André Rojas Condori
 */
public class MissionAttemptsDialog extends JDialog {
    private JPanel contentPane;
    private JButton buttonOK;
    private JLabel summaryLabel;
    private JTable missionAttemptsTable;

    /**
     * Columnas de la tabla no editables y con su tipo para ordenar.
     */
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"#", "Ronda", "Fecha", "Resultado", "Prob. éxito (%)", "Botín", "Parte Don", "Equipo"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return switch (c) {
                case 0, 1 -> Integer.class;
                case 4, 5, 6 -> Double.class;
                default -> String.class;
            };
        }
    };

    // ===============================================================
    // Constructor
    // ===============================================================

    /**
     * Crea el dialogo modal, se cierra con el boton OK.
     *
     * @param owner ventana sobre la que se abre
     */
    public MissionAttemptsDialog(Window owner) {
        super(owner, "Intentos", ModalityType.APPLICATION_MODAL);
        setContentPane(contentPane);
        getRootPane().setDefaultButton(buttonOK);
        buttonOK.addActionListener(e -> dispose());

        // aprentar ESC es como cerrar
        contentPane.registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);

        initTable();
    }

    // ===============================================================
    // Metodos publicos
    // ===============================================================

    /**
     * Rellena la ventana con los intentos de una mision.
     *
     * @param missionName nombre de la mision
     * @param attempts datos de cada intento, en orden cronologico
     * @param teams equipo de cada intento, en la misma posicion que attempts
     */
    public void setMissionAttempts(String missionName, List<Map<String, String>> attempts,
                                   List<List<Map<String, String>>> teams) {
        setTitle("Intentos de \"" + missionName + "\"");
        int failures = 0;
        model.setRowCount(0);
        for (int i = 0; i < attempts.size(); i++) {
            Map<String, String> a = attempts.get(i);
            if (a.get("status").equals("FAILED")) failures++;
            model.addRow(new Object[]{
                    Integer.parseInt(a.get("number")),
                    Integer.parseInt(a.get("round")),
                    LocalDateTime.parse(a.get("timestamp")).format(Constants.DATE_TIME),
                    ATTEMPT_STATUS_TEXT.getOrDefault(a.get("status"), a.get("status")),
                    Double.parseDouble(a.get("successrate")),
                    Double.parseDouble(a.get("loot")),
                    Double.parseDouble(a.get("donshare")),
                    teamText(teams.get(i))
            });
        }

        // preparamos resumen en singular o plurar
        summaryLabel.setText(missionName + " - " + attempts.size() + (attempts.size() == 1 ? " intento, " : " intentos, ")
                + failures + (failures == 1 ? " fracaso" : " fracasos"));
    }

    /**
     * Ajusta el tamaño de la ventana y la muestra.
     */
    public void open() {
        setMinimumSize(new Dimension(500, 300));
        pack();
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(getWidth(), screen.width - 100),
                Math.min(getHeight(), screen.height - 100));
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    // ===============================================================
    // Metodos privados
    // ===============================================================

    /**
     * Pone el modelo, el orden y el formato de las columnas de la tabla.
     */
    private void initTable() {
        summaryLabel.setFont(summaryLabel.getFont().deriveFont(Font.BOLD));

        missionAttemptsTable.setModel(model);
        missionAttemptsTable.setRowSorter(new TableRowSorter<>(model));
        missionAttemptsTable.setFillsViewportHeight(true);
        missionAttemptsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        missionAttemptsTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer numberRenderer = Constants.createNumberRenderer();
        for (int c = 4; c <= 6; c++) missionAttemptsTable.getColumnModel().getColumn(c).setCellRenderer(numberRenderer);

        // fix de fontanero: ponemos un tooltip para ver el equipo entero al pasar raton por encima
        missionAttemptsTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                super.setValue(value);
                setToolTipText(value == null ? null : value.toString());
            }
        });

        missionAttemptsTable.getColumnModel().getColumn(0).setMaxWidth(40);
        missionAttemptsTable.getColumnModel().getColumn(1).setMaxWidth(60);
        missionAttemptsTable.getColumnModel().getColumn(7).setPreferredWidth(260);
    }

    /**
     * Texto del equipo de un intento: "secuaz - Rol" separados por comas, con "(sustituto)" si el secuaz
     * ejercio un rol que no es su especialidad.
     */
    private static String teamText(List<Map<String, String>> team) {
        List<String> members = new ArrayList<>();
        for (Map<String, String> m : team) {
            members.add(m.get("henchman") + " - " + ROLE_TEXT.getOrDefault(m.get("role"), m.get("role"))
                    + (m.get("specialist").equals("false") ? " (sustituto)" : ""));
        }
        return String.join(", ", members);
    }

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
        contentPane.setLayout(new GridLayoutManager(2, 1, new Insets(10, 10, 10, 10), -1, -1));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new GridLayoutManager(1, 2, new Insets(0, 0, 0, 0), -1, -1));
        contentPane.add(panel1, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, 1, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        panel1.add(spacer1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        panel1.add(panel2, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        buttonOK = new JButton();
        buttonOK.setText("Cerrar");
        panel2.add(buttonOK, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JPanel panel3 = new JPanel();
        panel3.setLayout(new GridLayoutManager(2, 1, new Insets(0, 0, 0, 0), -1, -1));
        contentPane.add(panel3, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        summaryLabel = new JLabel();
        summaryLabel.setText("");
        panel3.add(summaryLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        panel3.add(scrollPane1, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(720, 220), null, 0, false));
        missionAttemptsTable = new JTable();
        scrollPane1.setViewportView(missionAttemptsTable);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return contentPane;
    }

}
