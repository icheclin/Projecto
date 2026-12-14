package edu.upc.prop.cluster43_2.presentation.ui;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Diálogo para contratar un secuaz: formulario con nombre, rol, edad y teléfono.
 * <p>
 * La edad y el teléfono son opcionales. El resto de comprobaciones (edad mínima, nombre repetido...) las hace
 * el dominio; si falla, se muestra el error y el diálogo sigue abierto para corregirlo.
 *
 * @author Marc Guardi Porras
 */
public class HireHenchmanDialog extends JDialog {
    // ===============================================================
    //  Componentes del designer
    // ===============================================================
    private JPanel root;
    private JPanel fieldsPanel;
    private JPanel buttonPanel;
    private JLabel nameLabel;
    private JLabel roleLabel;
    private JLabel ageLabel;
    private JLabel phoneLabel;
    private JTextField nameField;
    private JComboBox<String> roleComboBox;
    private JTextField ageField;
    private JTextField phoneField;
    private JButton hireButton;
    private JButton cancelButton;

    // ===============================================================
    //  Estado
    // ===============================================================

    // Nombre en inglés de cada rol, en la misma posición que en el combo
    private final List<String> roleNames = new ArrayList<>();

    // Edad leída del formulario al pulsar Contratar, o null si se ha dejado vacía
    private Integer age;

    // Se ejecuta al pulsar Contratar; lo pasa el controlador
    private Runnable onHire = () -> {
    };

    // ===============================================================
    //  Constructor
    // ===============================================================

    /**
     * Crea el diálogo vacío. Bloquea la ventana indicada mientras está abierto.
     *
     * @param owner ventana sobre la que se abre el diálogo
     */
    public HireHenchmanDialog(Window owner) {
        super(owner, "Contratar secuaz", ModalityType.APPLICATION_MODAL);
        setContentPane(root);
        getRootPane().setDefaultButton(hireButton);
        initListeners();
    }

    // ===============================================================
    //  Métodos públicos
    // ===============================================================

    /**
     * Guarda la acción a ejecutar cuando el usuario pulsa Contratar.
     * Si lanza una excepción, se muestra el error y el diálogo sigue abierto.
     *
     * @param handler acción del controlador
     */
    public void setOnHire(Runnable handler) {
        onHire = handler;
    }

    /**
     * Rellena el combo de rol con los roles indicados, en castellano.
     *
     * @param roles nombres de los roles ({@code DRIVER}, {@code GUNNER}...)
     */
    public void setRoles(List<String> roles) {
        roleNames.clear();
        roleNames.addAll(roles);
        DefaultComboBoxModel<String> roleComboBoxModel = new DefaultComboBoxModel<>();
        for (String role : roles) {
            roleComboBoxModel.addElement(HenchmanPanel.roleText(role));
        }
        roleComboBox.setModel(roleComboBoxModel);
    }

    /**
     * Ajusta el tamaño y abre el diálogo centrado. Bloquea hasta que se cierra.
     */
    public void open() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    /**
     * Devuelve el nombre escrito, sin espacios al principio ni al final.
     *
     * @return el nombre
     */
    public String getHenchmanName() {
        return nameField.getText().trim();
    }

    /**
     * Devuelve el rol elegido.
     *
     * @return nombre del rol en inglés ({@code DRIVER}...), o {@code null} si no hay ninguno elegido
     */
    public String getRole() {
        int index = roleComboBox.getSelectedIndex();
        return index < 0 ? null : roleNames.get(index);
    }

    /**
     * Devuelve la edad escrita.
     *
     * @return la edad, o {@code null} si se ha dejado vacía
     */
    public Integer getAge() {
        return age;
    }

    /**
     * Devuelve el teléfono escrito.
     *
     * @return el teléfono, o {@code null} si se ha dejado vacío
     */
    public String getPhone() {
        String phone = phoneField.getText().trim();
        return phone.isEmpty() ? null : phone;
    }

    // ===============================================================
    //  Métodos privados
    // ===============================================================

    // Conecta los botones; la X y Escape también cancelan
    private void initListeners() {
        hireButton.addActionListener(e -> hire());
        cancelButton.addActionListener(e -> dispose());

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        root.registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
    }

    // Lee la edad y ejecuta la acción del controlador; si va bien cierra, y si falla muestra el error
    private void hire() {
        try {
            age = readAge();
        } catch (NumberFormatException ex) {
            HenchmanPanel.showError(this, "La edad tiene que ser un número entero.");
            return;
        }
        try {
            onHire.run();
            dispose();
        } catch (RuntimeException ex) {
            HenchmanPanel.showError(this, ex.getMessage());
        }
    }

    // Convierte el texto de la edad en número; null si está vacío
    private Integer readAge() {
        String text = ageField.getText().trim();
        return text.isEmpty() ? null : Integer.valueOf(text);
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
        root.setLayout(new GridLayoutManager(3, 1, new Insets(12, 24, 12, 24), -1, -1));
        fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new GridLayoutManager(4, 2, new Insets(0, 0, 0, 0), -1, -1));
        root.add(fieldsPanel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        nameLabel = new JLabel();
        nameLabel.setText("Nombre");
        fieldsPanel.add(nameLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        nameField = new JTextField();
        fieldsPanel.add(nameField, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        roleLabel = new JLabel();
        roleLabel.setText("Rol");
        fieldsPanel.add(roleLabel, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        ageLabel = new JLabel();
        ageLabel.setText("Edad (opcional)");
        fieldsPanel.add(ageLabel, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        ageField = new JTextField();
        fieldsPanel.add(ageField, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(60, -1), null, 0, false));
        phoneLabel = new JLabel();
        phoneLabel.setText("Teléfono (opcional)");
        fieldsPanel.add(phoneLabel, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        phoneField = new JTextField();
        fieldsPanel.add(phoneField, new GridConstraints(3, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        roleComboBox = new JComboBox();
        fieldsPanel.add(roleComboBox, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        root.add(spacer1, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_VERTICAL, 1, GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayoutManager(1, 3, new Insets(0, 0, 0, 0), -1, -1));
        root.add(buttonPanel, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        cancelButton = new JButton();
        cancelButton.setText("Cancelar");
        buttonPanel.add(cancelButton, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer2 = new Spacer();
        buttonPanel.add(spacer2, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        hireButton = new JButton();
        hireButton.setText("Contratar");
        buttonPanel.add(hireButton, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return root;
    }
}
