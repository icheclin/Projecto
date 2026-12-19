package edu.upc.prop.cluster43_2.presentation.ui;
import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import edu.upc.prop.cluster43_2.presentation.controllers.Constants;
import edu.upc.prop.cluster43_2.presentation.controllers.HeistPresentationController;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel de la pestaña de golpes: tabla de misiones lanzables, detalle con el equipo asignado
 * y botones de asignar, asignacion automatica, lanzar, descartar y plan recomendado
 *
 * @author Ángel Espinosa Corrales
 *
 *
 */
public class HeistPanel {
    private final HeistPresentationController ctrl;
    private JPanel root;
    private JComboBox criterionCombo;
    private JButton planHeistButton;
    private JButton autoAssignButton;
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
    private JButton launchButton;
    private JTable missionTable;
    private JButton discardButton;
    private JPanel emptyMissionPanel;
    private JLabel titleLabel;
    private JScrollPane scrollAssignPane;
    private JPanel misionInfoPanel;
    private DefaultTableModel tableModel;

    /**
     * Crea el panel
     *
     * @param hpc Controlador de presentacion de golpes
     */
    public HeistPanel(HeistPresentationController hpc) {
        this.ctrl = hpc;
        $$$setupUI$$$();
        initializeComponents();
    }

    /**
     * Secuaces asignados sobre el total de la mision, se ordena por proporcion
     */
    private record TeamCount(int assigned, int total) implements Comparable<TeamCount> {
        private double ratio() {
            return total == 0 ? 0 : (double) assigned / total;
        }

        @Override
        public int compareTo(TeamCount o) {
            return Double.compare(ratio(), o.ratio());
        }

        @Override
        public String toString() {
            return assigned + "/" + total;
        }
    }

    /**
     * Configura la tabla, los paneles de detalle y los listeners de los botones
     */
    private void initializeComponents() {
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, Constants.TITLE_SIZE));
        NameLbl.setFont(NameLbl.getFont().deriveFont(Font.BOLD));
        BountyLbl.setFont(BountyLbl.getFont().deriveFont(Font.BOLD));
        StatusLbl.setFont(StatusLbl.getFont().deriveFont(Font.BOLD));
        TriesLbl.setFont(TriesLbl.getFont().deriveFont(Font.BOLD));
        SuccessLbl.setFont(SuccessLbl.getFont().deriveFont(Font.BOLD));

        tableModel = new DefaultTableModel(
                new String[]{"Estado", "Misión", "Botín", "Intentos", "Equipo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int col) {
                return switch (col) {
                    case 2 -> Double.class;
                    case 3 -> Integer.class;
                    case 4 -> TeamCount.class;
                    default -> String.class;
                };
            }
        };
        missionTable.setModel(tableModel);
        missionTable.setAutoCreateRowSorter(true);
        missionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        missionTable.setRowHeight(26);
        missionTable.setFillsViewportHeight(true);
        missionTable.getTableHeader().setReorderingAllowed(false);
        missionTable.getColumnModel().getColumn(2).setCellRenderer(Constants.createNumberRenderer());
        missionTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetail();
        });
        detailPanel.setVisible(false);
        rolePanel.setLayout(new BoxLayout(rolePanel, BoxLayout.Y_AXIS));
        assignedPanel.setLayout(new BoxLayout(assignedPanel, BoxLayout.Y_AXIS));
        assignButton.addActionListener(e -> assign());
        for (String c : ctrl.getCriterionNames())
            criterionCombo.addItem(Constants.CRITERION_TEXT.getOrDefault(c, c));
        criterionCombo.addActionListener(e -> ctrl.setCriterion(criterionCombo.getSelectedIndex()));
        autoAssignButton.addActionListener(e -> autoAsignar());
        launchButton.addActionListener(e -> launchPending());
        planHeistButton.addActionListener(e -> planHeist());
        discardButton.addActionListener(e -> discardAssignments());
    }

    /**
     * Recarga la tabla con las misiones lanzables, si no hay muestra el panel de vacio
     */
    public void loadMisions() {
        tableModel.setRowCount(0);
        List<Map<String, String>> missions = ctrl.getLaunchableMissions(true);
        if (missions.isEmpty()) {
            emptyMissionPanel.setVisible(true);
            splitPane.setVisible(false);
        } else {
            emptyMissionPanel.setVisible(false);
            splitPane.setVisible(true);
            for (Map<String, String> m : missions) {
                String name = m.get("name");
                int assigned = ctrl.getAssignments(name).size();
                int missing = 0;
                for (int roleCount : ctrl.getRemainingRoles(name).values()) {
                    missing += roleCount;
                }
                tableModel.addRow(new Object[]{
                        Constants.STATUS_TEXT.getOrDefault(m.get("status"), m.get("status")),
                        name,
                        Double.parseDouble(m.get("loot")),
                        Integer.parseInt(m.get("attempts")),
                        new TeamCount(assigned, assigned + missing)
                });
            }
            if (tableModel.getRowCount() > 0 && missionTable.getSelectedRow() < 0) {
                missionTable.setRowSelectionInterval(0, 0);
            }
        }
    }

    /**
     * Muestra el detalle de la mision seleccionada
     */
    private void showDetail() {
        String mision = selectedMission();
        detailPanel.setVisible(mision != null);
        if (mision == null) return;
        if (splitPane.getDividerLocation() > splitPane.getWidth() * 0.9) {
            splitPane.setDividerLocation(0.5);
        }
        Map<String, String> m = missionInfo(mision);
        if (m == null) return;
        NameLbl.setText(mision);
        DecimalFormat f = Constants.createNumberFormat();

        BountyLbl.setText(f.format(Double.parseDouble(m.get("loot"))));
        StatusLbl.setText(Constants.STATUS_TEXT.getOrDefault(m.get("status"), m.get("status")));
        SuccessLbl.setText(f.format(ctrl.getSuccessProbability(mision) * 100) + " %");
        TriesLbl.setText(m.get("attempts"));
        refreshAssignments(m);
    }

    /**
     * Actualiza los roles que faltan y los secuaces asignados de la mision
     *
     * @param m Informacion de la mision
     */
    private void refreshAssignments(Map<String, String> m) {
        String mision = m.get("name");
        List<Map<String, String>> asig = ctrl.getAssignments(mision);
        Map<String, Integer> libres = ctrl.getRemainingRoles(mision);

        rolePanel.removeAll();
        for (Map.Entry<String, Integer> e : libres.entrySet()) {
            long n = asig.stream().filter(a -> a.get("role").equals(e.getKey())).count();
            rolePanel.add(new JLabel(Constants.ROLE_TEXT.getOrDefault(e.getKey(), e.getKey()) + "  " + n + "/" + (n + e.getValue())));
        }

        assignedPanel.removeAll();
        scrollAssignPane.setVisible(false);
        if (!asig.isEmpty())
            scrollAssignPane.setVisible(true);
        for (Map<String, String> a : asig) {
            String secuaz = a.get("henchman");
            JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JLabel rol = new JLabel(Constants.ROLE_TEXT.getOrDefault(a.get("role"), a.get("role")));
            rol.setFont(rol.getFont().deriveFont(Font.BOLD));

            fila.add(new JLabel(secuaz + " -"));
            fila.add(rol);
            if (a.get("specialist").equals("false")) {
                JLabel sust = new JLabel("(sustituto)");
                sust.setFont(sust.getFont().deriveFont(Font.BOLD));
                fila.add(sust);
            }

            JButton quitar = new JButton("Quitar");
            quitar.addActionListener(ev -> unasign(mision, secuaz));
            fila.add(quitar);
            fila.setAlignmentX(Component.LEFT_ALIGNMENT);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, fila.getPreferredSize().height));
            assignedPanel.add(fila);
        }
        rolePanel.revalidate();
        rolePanel.repaint();
        assignedPanel.revalidate();
        assignedPanel.repaint();
    }

    /**
     * Abre el dialogo de asignacion manual para la mision seleccionada
     */
    private void assign() {
        String mision = selectedMission();
        if (mision == null) return;

        List<String> roles = new ArrayList<>();
        Map<String, Integer> remainingRoles = ctrl.getRemainingRoles(mision);
        for (Map.Entry<String, Integer> role : remainingRoles.entrySet()) {
            if (role.getValue() > 0) roles.add(role.getKey());
        }

        if (roles.isEmpty()) {
            JOptionPane.showMessageDialog(root, "La misión ya tiene el equipo completo.");
            return;
        }
        List<Map<String, String>> secuaces = ctrl.getActiveHenchmen();
        if (secuaces.isEmpty()) {
            JOptionPane.showMessageDialog(root, "No hay secuaces activos.");
            return;
        }

        AssignDialog d = new AssignDialog(SwingUtilities.getWindowAncestor(root));
        d.setRoles(roles);
        d.setHenchmen(secuaces);
        d.open();
        if (!d.isAccepted()) return;

        try {
            boolean sustituto = ctrl.assignManual(mision, d.getHenchman(), d.getRole());
            reloadKeepingSelection();
            if (sustituto) {
                JOptionPane.showMessageDialog(root, d.getHenchman() + " no es especialista en " + Constants.ROLE_TEXT.getOrDefault(d.getRole(), d.getRole()) + ".\nSe asigna como sustituto y baja la probabilidad de éxito.", "Sustitución", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(root, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Quita un secuaz de la mision
     *
     * @param mision Nombre de la mision
     * @param secuaz Nombre del secuaz
     */
    private void unasign(String mision, String secuaz) {
        try {
            ctrl.unassignManual(mision, secuaz);
            reloadKeepingSelection();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(root, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Abre el dialogo de asignacion automatica y avisa de las misiones que se quedan sin equipo
     */
    private void autoAsignar() {
        List<Map<String, String>> misiones = ctrl.getLaunchableMissions(true);
        List<Map<String, String>> secuaces = ctrl.getActiveHenchmen();
        if (misiones.isEmpty() || secuaces.isEmpty()) {
            JOptionPane.showMessageDialog(root, "Hacen falta misiones lanzables y secuaces activos.");
            return;
        }

        AutoAssignDialog d = new AutoAssignDialog(SwingUtilities.getWindowAncestor(root));
        d.setMissions(misiones);
        d.setHenchmen(secuaces);
        d.setStrategy(ctrl.getStrategyNames());
        d.open();
        if (!d.isAccepted()) return;
        ctrl.setStrategy(d.getSelectedStrategy());
        List<String> elegidas = d.getSelectedMissions();
        int conEquipo = 0;
        for (String m : elegidas) {
            if (!ctrl.getAssignments(m).isEmpty()) conEquipo++;
        }
        if (conEquipo > 0) {
            int r = JOptionPane.showConfirmDialog(root, "Se desasignarán los secuaces de " + conEquipo + " de las misiones elegidas y se volverán a asignar.\n¿Continuar?","Asignación automática", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r != JOptionPane.YES_OPTION) return;
        }
        List<Map<String, String>> woTeam;
        try {
            woTeam = ctrl.proposeAutomatic(elegidas, d.getSelectedHenchmen());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(root, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            reloadKeepingSelection();
            return;
        }
        reloadKeepingSelection();

        if (!woTeam.isEmpty()) showUnstaffed(woTeam);
    }

    /**
     * Muestra las misiones que no se han podido asignar
     *
     * @param missions Informacion de las misiones
     */
    private void showUnstaffed(List<Map<String, String>> missions) {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Misión", "Botín", "Fallo %"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        NumberFormat nf = Constants.createNumberFormat();
        for (Map<String, String> m : missions) {
            model.addRow(new Object[]{m.get("name"), nf.format(Double.parseDouble(m.get("loot"))), m.get("failureProb")});
        }
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(2).setCellRenderer(Constants.createNumberRenderer());
        JScrollPane scroll = new JScrollPane(table);
        JOptionPane.showMessageDialog(root, new Object[]{"No se han asignado " + missions.size() + " misiones:", scroll}, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Pide confirmacion y lanza las misiones con el equipo completo, despues muestra la ronda
     */
    public void launchPending() {
        int completos = 0, incompletos = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            TeamCount t = (TeamCount) tableModel.getValueAt(i, 4);
            if (t.assigned() == 0) continue;
            if (t.assigned() == t.total()) completos++;
            else incompletos++;
        }
        if (completos == 0) {
            JOptionPane.showMessageDialog(root,
                    "No hay ninguna misión con el equipo completo que lanzar.",
                    "Nada que lanzar", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StringBuilder msg = new StringBuilder();
        msg.append("Se lanzarán ").append(completos).append(" misión(es) con el equipo completo.\n").append("Una vez lanzadas, las asignaciones se descartarán y no se podrá deshacer.");
        if (incompletos > 0) {
            msg.append("\n\n").append(incompletos).append(" misión(es) con el equipo incompleto no se lanzarán y también se descartarán.");
        }

        Object[] opciones = {"Lanzar", "Cancelar"};
        int r = JOptionPane.showOptionDialog(root, msg.toString(), "Confirmar lanzamiento", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opciones, opciones[1]);
        if (r != 0) return;
        try {
            int ronda = ctrl.launchPending();
            reloadKeepingSelection();
            ctrl.showRoundDetails(ronda);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(root, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Abre la ventana con el plan recomendado
     */
    private void planHeist() {
        List<String> plan = ctrl.planHeists();
        if (plan.isEmpty()) {
            JOptionPane.showMessageDialog(root, "No hay misiones pendientes que planificar.");
            return;
        }

        Map<String, Map<String, String>> porNombre = new HashMap<>();
        for (Map<String, String> m : ctrl.getAllMissions()) {
            porNombre.put(m.get("name"), m);
        }

        NumberFormat nf = Constants.createNumberFormat();
        List<Object[]> filas = new ArrayList<>();
        for (int i = 0; i < plan.size(); i++) {
            Map<String, String> m = porNombre.get(plan.get(i));
            filas.add(new Object[]{
                    i + 1,
                    plan.get(i),
                    nf.format(Double.parseDouble(m.get("loot"))),
                    Constants.STATUS_TEXT.getOrDefault(m.get("status"), m.get("status"))
            });
        }

        PlanDialog dialog = new PlanDialog(SwingUtilities.getWindowAncestor(root));
        dialog.setPlan(filas);
        dialog.setGraph(new PlanGraphXPanel(plan, porNombre, ctrl));
        dialog.open();
    }

    /**
     * @return Devuelve el nombre de la mision seleccionada, o null si no hay
     */
    private String selectedMission() {
        int row = missionTable.getSelectedRow();
        if (row < 0) return null;
        int modelRow = missionTable.convertRowIndexToModel(row);
        return (String) tableModel.getValueAt(modelRow, 1);
    }

    /**
     * @param name Nombre de la mision
     * @return Devuelve la informacion de la mision, o null si no existe
     */
    private Map<String, String> missionInfo(String name) {
        for (Map<String, String> m : ctrl.getAllMissions()) {
            if (m.get("name").equals(name)) return m;
        }
        return null;
    }

    /**
     * Recarga la tabla manteniendo la mision seleccionada
     */
    private void reloadKeepingSelection() {
        String sel = selectedMission();
        loadMisions();
        if (sel != null) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (tableModel.getValueAt(i, 1).equals(sel)) {
                    int viewRow = missionTable.convertRowIndexToView(i);
                    missionTable.setRowSelectionInterval(viewRow, viewRow);
                    break;
                }
            }
        }
        showDetail();
    }

    /**
     * Pide confirmacion y descarta todas las asignaciones
     */
    private void discardAssignments() {
        int r = JOptionPane.showConfirmDialog(root, "Se quitarán todas las asignaciones actuales. ¿Continuar?", "Descartar asignaciones", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        ctrl.discardPending();
        reloadKeepingSelection();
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
        root.setLayout(new GridLayoutManager(5, 1, new Insets(10, 10, 10, 10), -1, -1));
        titleLabel = new JLabel();
        titleLabel.setText("Planificador");
        root.add(titleLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        root.add(panel1, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_NORTH, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, 1, null, null, null, 0, false));
        panel1.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), null, TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        panel1.add(panel2);
        final JLabel label1 = new JLabel();
        label1.setText("Criterio");
        panel2.add(label1);
        criterionCombo = new JComboBox();
        panel2.add(criterionCombo);
        final Spacer spacer1 = new Spacer();
        panel1.add(spacer1);
        final JPanel panel3 = new JPanel();
        panel3.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        panel1.add(panel3);
        planHeistButton = new JButton();
        planHeistButton.setText("Planear Golpe");
        panel3.add(planHeistButton);
        final JPanel panel4 = new JPanel();
        panel4.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        panel1.add(panel4);
        autoAssignButton = new JButton();
        autoAssignButton.setText("Auto Asignar");
        panel4.add(autoAssignButton);
        splitPane = new JSplitPane();
        root.add(splitPane, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, new Dimension(200, 200), null, 0, false));
        detailPanel = new JPanel();
        detailPanel.setLayout(new GridLayoutManager(4, 1, new Insets(0, 0, 0, 0), -1, -1));
        detailPanel.setEnabled(true);
        splitPane.setRightComponent(detailPanel);
        scrollAssignPane = new JScrollPane();
        detailPanel.add(scrollAssignPane, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        scrollAssignPane.setBorder(BorderFactory.createTitledBorder(null, "Asignaciones", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        assignedPanel = new JPanel();
        assignedPanel.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        scrollAssignPane.setViewportView(assignedPanel);
        final Spacer spacer2 = new Spacer();
        detailPanel.add(spacer2, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, 1, GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        misionInfoPanel = new JPanel();
        misionInfoPanel.setLayout(new GridLayoutManager(2, 1, new Insets(0, 0, 0, 0), -1, -1));
        detailPanel.add(misionInfoPanel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        misionInfoPanel.setBorder(BorderFactory.createTitledBorder(null, "Información Misión", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        final JPanel panel5 = new JPanel();
        panel5.setLayout(new GridLayoutManager(5, 2, new Insets(0, 0, 0, 0), -1, -1));
        misionInfoPanel.add(panel5, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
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
        misionInfoPanel.add(rolePanel, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        assignButton = new JButton();
        assignButton.setText("Asignar Secuaz");
        detailPanel.add(assignButton, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        splitPane.setLeftComponent(scrollPane1);
        missionTable = new JTable();
        scrollPane1.setViewportView(missionTable);
        final JPanel panel6 = new JPanel();
        panel6.setLayout(new GridLayoutManager(1, 3, new Insets(0, 0, 0, 0), -1, -1));
        root.add(panel6, new GridConstraints(4, 0, 1, 1, GridConstraints.ANCHOR_NORTH, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, 1, null, null, null, 0, false));
        launchButton = new JButton();
        launchButton.setText("Lanzar Asignación");
        panel6.add(launchButton, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer3 = new Spacer();
        panel6.add(spacer3, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        discardButton = new JButton();
        discardButton.setBackground(new Color(-45238));
        discardButton.setText("Descartar Asignación");
        panel6.add(discardButton, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        emptyMissionPanel = new JPanel();
        emptyMissionPanel.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        root.add(emptyMissionPanel, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JLabel label7 = new JLabel();
        label7.setText("No hay misiones lanzables, crea algunas y luego vuelve aquí");
        emptyMissionPanel.add(label7, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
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
}
