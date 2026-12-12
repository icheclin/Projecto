package edu.upc.prop.cluster43_2.presentation.ui;
import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import edu.upc.prop.cluster43_2.presentation.controllers.HeistPresentationController;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HeistPanel {
    private final HeistPresentationController ctrl;
    private JPanel root;
    private JComboBox comboBox1;
    private JCheckBox añadirFallidasCheckBox;
    private JButton planearGolpeButton;
    private JButton autoAsignarButton;
    private JList<Map<String, String>> listaMisiones;
    private JLabel NameLbl;
    private JLabel BountyLbl;
    private JLabel StatusLbl;
    private JLabel SuccessLbl;
    private JLabel TriesLbl;
    private JPanel detailPanel;
    private JSplitPane splitPane;
    private JPanel rolePanel;
    private JButton assignButton;
    private JPanel assignedPanel;
    private final DefaultListModel<Map<String, String>> modeloMisiones;

    public static final Map<String, String> STATUS_TEXT = Map.of(
            "AVAILABLE", "Disponible",
            "BLOCKED", "Bloqueada",
            "FAILED", "Fallida",
            "COMPLETED", "Completada");

    public HeistPanel(HeistPresentationController hpc) {
        this.ctrl = hpc;
        modeloMisiones = new DefaultListModel<>();
        initializeComponents();
    }

    private void initializeComponents() {
        listaMisiones.setModel(modeloMisiones);
        detailPanel.setVisible(false);
        rolePanel.setLayout(new BoxLayout(rolePanel, BoxLayout.Y_AXIS));
        assignedPanel.setLayout(new BoxLayout(assignedPanel, BoxLayout.Y_AXIS));
        assignButton.addActionListener(e -> asignar());
        //modeloMisiones.addElement(Map.of("name", "Prueba"));

        añadirFallidasCheckBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent event) {
                loadMisions();
            }
        });

        listaMisiones.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                @SuppressWarnings("unchecked")
                Map<String, String> m = (Map<String, String>) value;
                return super.getListCellRendererComponent(
                        list, m.get("name"), index, isSelected, cellHasFocus);
            }
        });

        listaMisiones.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    showDetail();
                }
            }
        });

    }

    public void loadMisions() {
        boolean incluirFallidas = añadirFallidasCheckBox.isSelected();
        modeloMisiones.clear();
        for (Map<String, String> m : ctrl.getLaunchableMissions(incluirFallidas)) {
            modeloMisiones.addElement(m);
        }
    }

    private void showDetail() {
        Map<String, String> m = listaMisiones.getSelectedValue();
        detailPanel.setVisible(m != null);
        if (m == null && splitPane.getDividerLocation() > splitPane.getWidth() * 0.9) {
            return;
        } else {
            splitPane.setDividerLocation(0.5);
        }
        int a = splitPane.getDividerLocation();
        NameLbl.setText(m.get("name"));
        //TODO Mirar lo de numeros grandes
        BountyLbl.setText(m.get("loot"));
        StatusLbl.setText(STATUS_TEXT.getOrDefault(m.get("status"), m.get("status")));
        SuccessLbl.setText(m.get("failureProb"));
        TriesLbl.setText(m.get("attempts"));
    }

    private void refrescarAsignacion(Map<String, String> m) {
        String mision = m.get("name");
        List<Map<String, String>> asig = ctrl.getAssignments(mision);
        Map<String, Integer> libres = ctrl.getRemainingRoles(mision);

        rolePanel.removeAll();
        for (Map.Entry<String, Integer> e : libres.entrySet()) {
            long n = asig.stream().filter(a -> a.get("role").equals(e.getKey())).count();
            rolePanel.add(new JLabel(e.getKey() + "  " + n + "/" + (n + e.getValue())));
        }

        assignedPanel.removeAll();
        for (Map<String, String> a : asig) {
            String secuaz = a.get("henchman");
            JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT));
            fila.add(new JLabel(secuaz + " — " + a.get("role")
                    + (a.get("specialist").equals("false") ? " (sustituto)" : "")));
            JButton quitar = new JButton("Quitar");
            quitar.addActionListener(ev -> desasignar(mision, secuaz));
            fila.add(quitar);
            assignedPanel.add(fila);
        }

        rolePanel.revalidate();
        rolePanel.repaint();
        assignedPanel.revalidate();
        assignedPanel.repaint();
    }


    //TODO Obtener de mejor manera los roles
    private Map<String, Integer> rolesRequeridos(Map<String, String> m) {
        Map<String, Integer> res = new LinkedHashMap<>();
        String txt = m.get("requiredRoles").replace("{", "").replace("}", "");
        if (txt.isBlank()) return res;
        for (String par : txt.split(",\\s*")) {
            String[] kv = par.split("=");
            res.put(kv[0].trim(), Integer.parseInt(kv[1].trim()));
        }
        return res;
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
        root = new JPanel();
        root.setLayout(new GridLayoutManager(3, 1, new Insets(10, 10, 10, 10), -1, -1));
        final JLabel label1 = new JLabel();
        label1.setText("Planificador");
        root.add(label1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        root.add(panel1, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_NORTH, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, 1, null, null, null, 0, false));
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        panel1.add(panel2);
        añadirFallidasCheckBox = new JCheckBox();
        añadirFallidasCheckBox.setText("Añadir Fallidas");
        panel2.add(añadirFallidasCheckBox);
        comboBox1 = new JComboBox();
        panel2.add(comboBox1);
        final Spacer spacer1 = new Spacer();
        panel1.add(spacer1);
        final JPanel panel3 = new JPanel();
        panel3.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        panel1.add(panel3);
        planearGolpeButton = new JButton();
        planearGolpeButton.setText("Planear Golpe");
        panel3.add(planearGolpeButton);
        final JPanel panel4 = new JPanel();
        panel4.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        panel1.add(panel4);
        autoAsignarButton = new JButton();
        autoAsignarButton.setText("Auto Asignar");
        panel4.add(autoAsignarButton);
        splitPane = new JSplitPane();
        root.add(splitPane, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, new Dimension(200, 200), null, 0, false));
        detailPanel = new JPanel();
        detailPanel.setLayout(new GridLayoutManager(4, 1, new Insets(0, 0, 0, 0), -1, -1));
        detailPanel.setEnabled(true);
        splitPane.setRightComponent(detailPanel);
        final JPanel panel5 = new JPanel();
        panel5.setLayout(new GridLayoutManager(5, 2, new Insets(0, 0, 0, 0), -1, -1));
        detailPanel.add(panel5, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("Nombre");
        panel5.add(label2, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("Botín");
        panel5.add(label3, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("Estado");
        panel5.add(label4, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("Probabilidad exito");
        panel5.add(label5, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label6 = new JLabel();
        label6.setText("Intentos");
        panel5.add(label6, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        SuccessLbl = new JLabel();
        SuccessLbl.setText("");
        panel5.add(SuccessLbl, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        TriesLbl = new JLabel();
        TriesLbl.setText("");
        panel5.add(TriesLbl, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        BountyLbl = new JLabel();
        BountyLbl.setText("");
        panel5.add(BountyLbl, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        StatusLbl = new JLabel();
        StatusLbl.setText("");
        panel5.add(StatusLbl, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        NameLbl = new JLabel();
        NameLbl.setText("");
        panel5.add(NameLbl, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        rolePanel = new JPanel();
        rolePanel.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        detailPanel.add(rolePanel, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        detailPanel.add(scrollPane1, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        assignedPanel = new JPanel();
        assignedPanel.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        scrollPane1.setViewportView(assignedPanel);
        assignButton = new JButton();
        assignButton.setText("Asignar Secuaz");
        detailPanel.add(assignButton, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane2 = new JScrollPane();
        splitPane.setLeftComponent(scrollPane2);
        listaMisiones = new JList();
        scrollPane2.setViewportView(listaMisiones);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return root;
    }


    /**
     * Devuelve el panel raiz para anadirlo a la ventana principal.
     */
    public JPanel getRoot() {
        return root;
    }

    /*
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new HeistPanel().setVisible(true));
    }
*/
}
