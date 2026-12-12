package edu.upc.prop.cluster43_2.presentation.ui;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.NumberFormatter;
import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.util.*;
import java.util.List;

/**
 * Dialgo para crear una mision: formulario con nombre, botin, % de fracaso, roles y prerrequisitos.
 *
 * @author Patricio André Rojas Condori
 */
public class CreateMissionDialog extends JDialog {

    // ===============================================================
    //  Componentes pues desde el designer
    // ===============================================================
    private JPanel contentPane;
    private JButton buttonOK;
    private JButton buttonCancel;
    private JTextField nameField;
    private JSpinner lootSpinner;
    private JSpinner failureSpinner;
    private JPanel rolesPanel;
    private JTextField prereqSearchField;
    private JButton addPrereqBtn;
    private JButton removePrereqBtn;
    private JPanel prereqPanel;
    private JScrollPane availableScroll;
    private JScrollPane selectedScroll;
    private JList<String> availableList;
    private JList<String> selectedList;
    private JLabel searchMissionLabel;

    // ===============================================================
    //  Constantes
    // ===============================================================

    /**
     * Texto de cada rol en el formulario.
     * TODO i18n: sacar estos textos del fichero de idioma.
     */
    private static final Map<String, String> ROLE_TEXT = Map.of(
            "DRIVER", "Conductor",
            "GUNNER", "Asalto",
            "HACKER", "Hacker",
            "LOCKPICKER", "Cerrajero",
            "NEGOTIATOR", "Negociador");

    /**
     * Valor de ejemplo para que la lista de misiones del dialog
     */
    private static final String PROTOTYPE_CELL = "Nombre_de_mision_reeeelargo_largo (Completada)";

    // ===============================================================
    //  Estado
    // ===============================================================

    /**
     * Mapa del spinner segun rol que representa
     */
    private final Map<String, JSpinner> roleSpinners = new LinkedHashMap<>();

    /**
     * Texto del estado de cada mision que se puede elegir como prerrequisito
     */
    private final Map<String, String> statusByName = new HashMap<>();

    /**
     * Misiones que se pueden elegir y aun no se han elegido, (con buscador)
     */
    private final DefaultListModel<String> availableModel = new DefaultListModel<>();

    /**
     * Todas las misiones que se pueden elegir como prerrequisito
     */
    private List<String> allPrereqNames = List.of();

    /**
     * Misiones elegidas como prerrequisito
     */
    private final DefaultListModel<String> selectedModel = new DefaultListModel<>();

    /**
     * Funcion que nos pasa el controlador con los pasos para crear la mision,
     * se ejecuta al pulsar Crear.
     */
    private Runnable onCreate = () -> {
    };

    // ===============================================================
    // Constructor
    // ===============================================================

    /**
     * @param owner ventana sobre la que se abre el dialogo
     */
    public CreateMissionDialog(Window owner) {
        super(owner, "Crear misión", ModalityType.APPLICATION_MODAL);
        setContentPane(contentPane);
        getRootPane().setDefaultButton(buttonOK);

        initComponents();
        initPrereqLists();
        initListeners();
    }

    // ===============================================================
    // Metodos publicos
    // ===============================================================

    /**
     * Guarda la funcion a ejecutar cuando el usuario pulsa Crear.
     * Si lanza una excepcion, se muestra el error y el dialogo sigue abierto.
     */
    public void setOnCreate(Runnable handler) {
        this.onCreate = handler;
    }

    /**
     * Crea un spinner por cada rol.
     *
     * @param roles nombres de los roles (DRIVER, GUNNER...)
     */
    public void setRoles(List<String> roles) {
        rolesPanel.removeAll();
        roleSpinners.clear();
        for (String role : roles) {
            // Hace falta al menos un conductor, asi que empieza en 1 y ese tambien es su minimo
            int initial = role.equals("DRIVER") ? 1 : 0;
            int minVal = role.equals("DRIVER") ? 1 : 0;

            JSpinner spinner = new JSpinner(new SpinnerNumberModel(initial, minVal, 99, 1));
            onlyValidValues(spinner);
            roleSpinners.put(role, spinner);
            rolesPanel.add(new JLabel(ROLE_TEXT.getOrDefault(role, role)));
            rolesPanel.add(spinner);
        }
        rolesPanel.revalidate();
    }

    /**
     * Misiones que se pueden elegir como prerrequisito.
     *
     * @param missions misiones con al menos "name" y "status", mismo formato que MissionPanel.setMissions
     */
    public void setPrereqOptions(List<Map<String, String>> missions) {
        statusByName.clear();
        selectedModel.clear();
        List<String> names = new ArrayList<>(missions.size());
        for (Map<String, String> m : missions) {
            String status = m.get("status");
            names.add(m.get("name"));
            statusByName.put(m.get("name"), MissionPanel.STATUS_TEXT.getOrDefault(status, status));
        }
        allPrereqNames = names;
        refreshAvailable();
    }

    /**
     * Ajusta el tamano y abre el dialogo centrado. Bloquea hasta que se cierra.
     */
    public void open() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    public String getMissionName() {
        return nameField.getText().trim();
    }

    public double getLoot() {
        return ((Number) lootSpinner.getValue()).doubleValue();
    }

    /**
     * @return probabilidad de fracaso en porcentaje [0, 100]
     */
    public double getFailurePercent() {
        return ((Number) failureSpinner.getValue()).doubleValue();
    }

    /**
     * @return rol -> cantidad, solo los roles con cantidad mayor que 0
     */
    public Map<String, Integer> getRequiredRoles() {
        Map<String, Integer> roles = new LinkedHashMap<>();
        for (Map.Entry<String, JSpinner> entry : roleSpinners.entrySet()) {
            int count = (Integer) entry.getValue().getValue();
            if (count > 0) roles.put(entry.getKey(), count);
        }
        return roles;
    }

    /**
     * @return nombres de las misiones elegidas como prerrequisito
     */
    public List<String> getPrerequisites() {
        return Collections.list(selectedModel.elements());
    }

    // ===============================================================
    // Funciones Init
    // ===============================================================

    /**
     * Configura los spinners y el panel de roles.
     */
    private void initComponents() {
        // Solo enteros: el dominio guarda double, pero en el formulario no hacen falta decimales
        lootSpinner.setModel(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
        failureSpinner.setModel(new SpinnerNumberModel(0, 0, 100, 1));
        integerFormat(lootSpinner);
        integerFormat(failureSpinner);
        onlyValidValues(lootSpinner);
        onlyValidValues(failureSpinner);

        rolesPanel.setLayout(new GridLayout(0, 2, 8, 4));
    }

    /**
     * Para las listas de prerrequisitos
     */
    private void initPrereqLists() {
        availableList.setModel(availableModel);
        selectedList.setModel(selectedModel);

        for (JList<String> list : List.of(availableList, selectedList)) {
            list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
            list.setPrototypeCellValue(PROTOTYPE_CELL);
            list.setVisibleRowCount(8);
            list.setCellRenderer(createPrereqRenderer());
        }
    }

    /**
     * Para que cada misione muestre su nombre_mision (Mission status)
     */
    private ListCellRenderer<Object> createPrereqRenderer() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                String status = statusByName.get(value);
                String text;
                if (value == null) text = "null : algo salio muy mal";
                else text = value + " (" + status + ")";

                return super.getListCellRendererComponent(list, text, index, isSelected, cellHasFocus);
            }
        };
    }

    /**
     * Conecta botones, buscador y el doble clic para seleccionas misiones
     */
    private void initListeners() {
        buttonOK.addActionListener(e -> onOK());
        buttonCancel.addActionListener(e -> onCancel());

        addPrereqBtn.addActionListener(e -> addSelectedPrereqs());
        removePrereqBtn.addActionListener(e -> removeSelectedPrereqs());

        availableList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) addSelectedPrereqs();
            }
        });
        selectedList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) removeSelectedPrereqs();
            }
        });

        prereqSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                refreshAvailable();
            }

            public void removeUpdate(DocumentEvent e) {
                refreshAvailable();
            }

            public void changedUpdate(DocumentEvent e) {
                refreshAvailable();
            }
        });

        // Cerrar popup o aprentar ESC es como cancelar
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                onCancel();
            }
        });
        contentPane.registerKeyboardAction(e -> onCancel(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

    // ===============================================================
    // metodos privados
    // ===============================================================

    /**
     * Ejecuta la funcion del controlador. Si va bien cierra el dialogo,
     * si falla muestra el error y deja el formulario como estaba para corregirlo.
     */
    private void onOK() {
        try {
            commitSpinners();
        } catch (ParseException ex) {
            // TODO texto para multiidioma aqui ??
            JOptionPane.showMessageDialog(this, "Hay un valor numérico no válido", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            onCreate.run();
            dispose();
        } catch (RuntimeException ex) {
            // TODO texto para multiidioma aqui ??
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onCancel() {
        dispose();
    }

    /**
     * Muestra el numero del spinner como entero y sin separador de miles (70000000),
     * y no deja escribir decimales.
     */
    private static void integerFormat(JSpinner spinner) {
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinner, "0");
        editor.getFormat().setParseIntegerOnly(true);
        spinner.setEditor(editor);
    }

    /**
     * Hace que en el spinner solo se puedan escribir numeros dentro de su rango (min/max).
     */
    private static void onlyValidValues(JSpinner spinner) {
        JFormattedTextField field = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        ((NumberFormatter) field.getFormatter()).setAllowsInvalid(false);
    }

    /**
     * Guarda lo que se haya escrito a mano en los spinners.
     */
    private void commitSpinners() throws ParseException {
        lootSpinner.commitEdit();
        failureSpinner.commitEdit();
        for (JSpinner spinner : roleSpinners.values()) spinner.commitEdit();
    }

    /**
     * Pasa las misiones seleccionadas de "disponibles" a "elegidas".
     */
    private void addSelectedPrereqs() {
        for (String name : availableList.getSelectedValuesList()) {
            if (!selectedModel.contains(name)) selectedModel.addElement(name);
        }
        refreshAvailable();
    }

    /**
     * Devuelve las misiones seleccionadas de "elegidas" a "disponibles".
     */
    private void removeSelectedPrereqs() {
        for (String name : selectedList.getSelectedValuesList()) {
            selectedModel.removeElement(name);
        }
        refreshAvailable();
    }

    /**
     * Vuelve a filtrar las disponibles con el texto del buscador, sin las ya elegidas.
     */
    private void refreshAvailable() {
        String query = prereqSearchField.getText().trim().toLowerCase(Locale.ROOT);
        Set<String> chosen = new HashSet<>(Collections.list(selectedModel.elements()));

        List<String> filtered = new ArrayList<>();
        for (String name : allPrereqNames) {
            if (!chosen.contains(name) && name.toLowerCase(Locale.ROOT).contains(query)) filtered.add(name);
        }

        availableModel.clear();
        availableModel.addAll(filtered);
    }

    // ===============================================================
    // !!!!!!!!!!!! NO  TOCAR LO DE AQUI, ES DEL INTELIJ !!!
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
        buttonOK.setText("Crear");
        panel2.add(buttonOK, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        buttonCancel = new JButton();
        buttonCancel.setText("Cancelar");
        panel2.add(buttonCancel, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JPanel panel3 = new JPanel();
        panel3.setLayout(new GridLayoutManager(7, 2, new Insets(0, 0, 0, 0), -1, -1));
        contentPane.add(panel3, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JLabel label1 = new JLabel();
        label1.setText("Nombre");
        panel3.add(label1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer2 = new Spacer();
        panel3.add(spacer2, new GridConstraints(6, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, 1, GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        nameField = new JTextField();
        panel3.add(nameField, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("Botín");
        panel3.add(label2, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lootSpinner = new JSpinner();
        panel3.add(lootSpinner, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("% fracaso");
        panel3.add(label3, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        failureSpinner = new JSpinner();
        panel3.add(failureSpinner, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("Roles");
        panel3.add(label4, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        rolesPanel = new JPanel();
        rolesPanel.setLayout(new GridLayoutManager(1, 1, new Insets(0, 0, 0, 0), -1, -1));
        panel3.add(rolesPanel, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("Prerequisitos");
        panel3.add(label5, new GridConstraints(5, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        prereqPanel = new JPanel();
        prereqPanel.setLayout(new GridLayoutManager(3, 3, new Insets(0, 0, 0, 0), -1, -1));
        panel3.add(prereqPanel, new GridConstraints(5, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JPanel panel4 = new JPanel();
        panel4.setLayout(new GridLayoutManager(3, 1, new Insets(0, 0, 0, 0), -1, -1));
        prereqPanel.add(panel4, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        addPrereqBtn = new JButton();
        addPrereqBtn.setText("Añadir →");
        panel4.add(addPrereqBtn, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer3 = new Spacer();
        panel4.add(spacer3, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, 1, GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        removePrereqBtn = new JButton();
        removePrereqBtn.setText("← Quitar");
        panel4.add(removePrereqBtn, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        availableScroll = new JScrollPane();
        prereqPanel.add(availableScroll, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        availableList = new JList();
        availableScroll.setViewportView(availableList);
        selectedScroll = new JScrollPane();
        prereqPanel.add(selectedScroll, new GridConstraints(2, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        selectedList = new JList();
        selectedScroll.setViewportView(selectedList);
        prereqSearchField = new JTextField();
        prereqPanel.add(prereqSearchField, new GridConstraints(1, 0, 1, 3, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        searchMissionLabel = new JLabel();
        searchMissionLabel.setText("Buscar mision");
        prereqPanel.add(searchMissionLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer4 = new Spacer();
        panel3.add(spacer4, new GridConstraints(4, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, 1, GridConstraints.SIZEPOLICY_WANT_GROW, new Dimension(-1, 25), null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return contentPane;
    }

}
