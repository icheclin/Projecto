package edu.upc.prop.cluster43_2.presentation.ui;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import edu.upc.prop.cluster43_2.presentation.controllers.Constants;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dialogo para escoger las misiones, los secuaces y el algoritmo de la asignacion automatica
 *
 * @author Ángel Espinosa Corrales
 *
 *
 */
public class AutoAssignDialog extends JDialog {
    /**
     * Panel principal del dialogo
     */
    private JPanel contentPane;
    /**
     * Boton para aceptar
     */
    private JButton buttonOK;
    /**
     * Boton para cancelar
     */
    private JButton buttonCancel;
    /**
     * Tabla de misiones con casilla para marcar
     */
    private JTable missionTable;
    /**
     * Tabla de secuaces con casilla para marcar
     */
    private JTable henchmenTable;
    /**
     * Casilla para mostrar tambien las misiones fallidas
     */
    private JCheckBox includeFailedCheck;
    /**
     * Selector de algoritmo
     */
    private JComboBox strategyCombo;
    private JLabel MisionLbl;
    private JLabel HenchmanLbl;
    /**
     * Indica si se ha aceptado el dialogo
     */
    private boolean accepted = false;
    /**
     * Todas las misiones recibidas, se filtran segun includeFailedCheck
     */
    private List<Map<String, String>> allMissions = new ArrayList<>();

    /**
     * Modelo de la tabla de misiones
     */
    private final DefaultTableModel missionModel = new CheckModel("", "Misión", "Botín", "Estado");
    /**
     * Modelo de la tabla de secuaces
     */
    private final DefaultTableModel henchmenModel = new CheckModel("", "Secuaz", "Rol");

    /**
     * Modelo de tabla con la primera columna como casilla, la unica editable
     */
    private static class CheckModel extends DefaultTableModel {
        CheckModel(Object... columns) {
            super(columns, 0);
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == 0 ? Boolean.class : String.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return c == 0;
        }
    }

    /**
     * Crea el dialogo modal
     *
     * @param owner Ventana sobre la que se abre
     */
    public AutoAssignDialog(Window owner) {
        super(owner, "Asignación automática", ModalityType.APPLICATION_MODAL);
        setContentPane(contentPane);
        getRootPane().setDefaultButton(buttonOK);
        MisionLbl.setFont(MisionLbl.getFont().deriveFont(Font.BOLD));
        HenchmanLbl.setFont(HenchmanLbl.getFont().deriveFont(Font.BOLD));
        missionTable.setModel(missionModel);
        henchmenTable.setModel(henchmenModel);
        includeFailedCheck.addActionListener(e -> fillMissions());

        buttonOK.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onOK();
            }
        });

        buttonCancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onCancel();
            }
        });

        // call onCancel() when cross is clicked
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                onCancel();
            }
        });

        // call onCancel() on ESCAPE
        contentPane.registerKeyboardAction(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                onCancel();
            }
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);

    }

    /**
     * Acepta si hay al menos una mision y un secuaz marcados, si no avisa y deja la ventana abierta
     */
    private void onOK() {
        if (getSelectedMissions().isEmpty() || getSelectedHenchmen().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Marca al menos una misión y un secuaz.");
            return;                      // la ventana sigue abierta
        }
        accepted = true;
        dispose();
    }

    /**
     * Cierra el dialogo sin aceptar
     */
    private void onCancel() {
        accepted = false;
        dispose();
    }

    /**
     * Pone las misiones que se pueden escoger, todas marcadas
     *
     * @param missions Informacion de las misiones
     */
    public void setMissions(List<Map<String, String>> missions) {
        allMissions = missions;
        fillMissions();
    }

    /**
     * Rellena la tabla de misiones, las fallidas solo si esta marcada includeFailedCheck
     */
    private void fillMissions() {
        DecimalFormat f = Constants.createNumberFormat();
        missionModel.setRowCount(0);
        for (Map<String, String> m : allMissions) {
            boolean failed = m.get("status").equals("FAILED");
            if (failed && !includeFailedCheck.isSelected()) continue;
            missionModel.addRow(new Object[]{true, m.get("name"),
                    f.format(Double.parseDouble(m.get("loot"))),
                    Constants.STATUS_TEXT.getOrDefault(m.get("status"), m.get("status"))});
        }
    }

    /**
     * Pone los secuaces que se pueden escoger, todos marcados
     *
     * @param henchmen Informacion de los secuaces
     */
    public void setHenchmen(List<Map<String, String>> henchmen) {
        henchmenModel.setRowCount(0);
        for (Map<String, String> h : henchmen) {
            henchmenModel.addRow(new Object[]{true, h.get("name"), Constants.ROLE_TEXT.getOrDefault(h.get("role"), h.get("role"))});
        }
    }

    /**
     * Pone los algoritmos que se pueden escoger
     *
     * @param strategies Nombres de los algoritmos
     */
    public void setStrategy(List<String> strategies) {
        List<String> strats = new ArrayList<>(strategies.size());
        for (int i = 0; i < strategies.size(); i++) {
            strats.add(i, Constants.STRATEGY_TEXT.getOrDefault(strategies.get(i), strategies.get(i)));
        }
        strategyCombo.setModel(new DefaultComboBoxModel<>(strats.toArray(new String[0])));
    }

    /**
     * @return Devuelve los nombres de las misiones marcadas
     */
    public List<String> getSelectedMissions() {
        return selected(missionModel);
    }

    /**
     * @return Devuelve los nombres de los secuaces marcados
     */
    public List<String> getSelectedHenchmen() {
        return selected(henchmenModel);
    }

    /**
     * @return Devuelve el indice del algoritmo escogido
     */
    public int getSelectedStrategy() {
        return strategyCombo.getSelectedIndex();
    }

    /**
     * Nombres de las filas marcadas
     *
     * @param m Modelo de la tabla
     * @return Devuelve el nombre de cada fila marcada
     */
    private static List<String> selected(DefaultTableModel m) {
        List<String> res = new ArrayList<>();
        for (int r = 0; r < m.getRowCount(); r++) {
            if ((Boolean) m.getValueAt(r, 0))
                res.add((String) m.getValueAt(r, 1));
        }
        return res;
    }

    /**
     * Abre el dialogo centrado, se queda bloqueado hasta que se cierra
     */
    public void open() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    /**
     * @return Devuelve true si el usuario ha aceptado
     */
    public boolean isAccepted() {
        return accepted;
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
        panel2.setLayout(new GridLayoutManager(1, 2, new Insets(0, 0, 0, 0), -1, -1, true, false));
        panel1.add(panel2, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        buttonOK = new JButton();
        buttonOK.setText("OK");
        panel2.add(buttonOK, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buttonCancel = new JButton();
        buttonCancel.setText("Cancelar");
        panel2.add(buttonCancel, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JPanel panel3 = new JPanel();
        panel3.setLayout(new GridLayoutManager(2, 2, new Insets(0, 0, 0, 0), -1, -1));
        contentPane.add(panel3, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JPanel panel4 = new JPanel();
        panel4.setLayout(new GridLayoutManager(2, 2, new Insets(0, 0, 0, 0), -1, -1));
        panel3.add(panel4, new GridConstraints(1, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        MisionLbl = new JLabel();
        MisionLbl.setText("Misiones lanzables");
        panel4.add(MisionLbl, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 1, false));
        HenchmanLbl = new JLabel();
        HenchmanLbl.setText("Secuaces disponibles");
        panel4.add(HenchmanLbl, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        panel4.add(scrollPane1, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        missionTable = new JTable();
        scrollPane1.setViewportView(missionTable);
        final JScrollPane scrollPane2 = new JScrollPane();
        panel4.add(scrollPane2, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        henchmenTable = new JTable();
        scrollPane2.setViewportView(henchmenTable);
        final JPanel panel5 = new JPanel();
        panel5.setLayout(new GridLayoutManager(1, 3, new Insets(0, 0, 0, 0), -1, -1));
        panel3.add(panel5, new GridConstraints(0, 0, 1, 2, GridConstraints.ANCHOR_NORTH, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, 1, null, null, null, 0, false));
        panel5.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Opciones Algoritmo", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        includeFailedCheck = new JCheckBox();
        includeFailedCheck.setSelected(true);
        includeFailedCheck.setText("Incluir Misiones Fallidas");
        panel5.add(includeFailedCheck, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        strategyCombo = new JComboBox();
        panel5.add(strategyCombo, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label1 = new JLabel();
        label1.setText("Estrategia");
        panel5.add(label1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return contentPane;
    }

}
