package edu.upc.prop.cluster43_2.presentation.ui;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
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
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import static edu.upc.prop.cluster43_2.presentation.controllers.Constants.STATUS_TEXT;

/**
 * Panel de misiones: tabla con las misiones del sistema, filtros y boton de importar.
 * El controlador le pasa los datos y le indica que hacer, no conoce clases de dominio
 *
 * @author Patricio André Rojas Condori
 */
public class MissionPanel {

    // ===============================================================
    //  Componentes pues desde el designer
    // ===============================================================
    private JPanel root;
    private JLabel titleLabel;
    private JPanel filtersBar;
    private JLabel stateLabel, nameLabel, lootLabel, lootValue, resultsLabel;
    private JComboBox<String> stateFilter;
    private JTextField nameFilter;
    private JSlider lootSlider;
    private JScrollPane tableScroll;
    private JTable table;
    private JButton importBtn;
    private JButton createBtn;
    private JFileChooser fileChooser;

    /**
     * Menu que sale al hacer clic derecho sobre una mision de la tabla.
     */
    private JPopupMenu tablePopup;

    /**
     * Tabla con las misiones que se desbloquearian al completar la mision elegida.
     */
    private RankingPanel unlocksRanking;

    /**
     * Tabla con todos los prerrequisitos, directos e indirectos, de la mision elegida.
     */
    private RankingPanel prerequisitesRanking;

    /**
     * Tabla con los roles y la cantidad de secuaces que necesita la mision elegida.
     */
    private RankingPanel requiredRolesRanking;

    /**
     * Tabla con los prerrequisitos directos de la mision elegida y su probabilidad de fallo.
     */
    private RankingPanel directPrerequisitesRanking;

    // ===============================================================
    //  Constantes
    // ===============================================================

    /**
     * Tamaño de las tablas que salen en ventana (desbloqueos potenciales y prerrequisitos).
     */
    private static final Dimension POPUP_TABLE_SIZE = new Dimension(380, 220);

    /**
     * Texto que se muestra como estado de una mision archivada.
     */
    private static final String ARCHIVED_TEXT = "Archivada";

    /**
     * Numero maximo de umbrales del slider de botin minimo
     */
    private static final int MAX_LOOT_THRESHOLDS = 18;

    /**
     * Ancho fijo del slider de botin minimo (sin esto al cambiar el tag se vuelve loco)
     */
    private static final int LOOT_SLIDER_WIDTH = 200;

    /**
     * Botin minimo de cada posicion del slider,
     * se recalcula en setMissions segun el botin maximo de los datos en la tabla
     */
    private long[] lootThresholds = {0};

    /**
     * Formato de los numeros (reutilizamos el de Constants xd)
     */
    private final DecimalFormat numberFormat = Constants.createNumberFormat();

    // ===============================================================
    // Tabla config
    // ===============================================================

    /**
     * Columnas de la tabla: no editables y con su tipo para ordenar bien.
     */
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Nombre", "Estado", "Botín", "% fracaso", "Intentos"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return switch (c) {
                case 0, 1 -> String.class;
                case 2, 3 -> Double.class;
                case 4 -> Integer.class;
                default -> null;
            };
        }
    };

    /**
     * Ordena la tabla al pulsar una columna y aplica los filtros.
     */
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    /**
     * Funcion que nos pasa el controlador con los pasos
     * para importar, se ejecuta con el fichero elegido al pulsar Import
     *
     */
    private Consumer<Path> onImport = path -> {
    };

    /**
     * Funcion que nos pasa el controlador con los pasos
     * para crear una mision, se ejecuta al pulsar Create mission
     */
    private Runnable onCreate = () -> {
    };

    /**
     * Funcion que nos pasa el controlador con los pasos para mostrar los desbloqueos
     * potenciales, se ejecuta con el nombre de la mision elegida en el menu del clic derecho
     */
    private Consumer<String> onShowUnlocks = name -> {
    };

    /**
     * Funcion que nos pasa el controlador con los pasos para mostrar cadena de prerrequisitos,
     * se ejecuta con el nombre de la mision elegida en el menu del clic derecho
     */
    private Consumer<String> onShowPrerequisiteChain = name -> {
    };

    /**
     * Funcion que nos pasa el controlador con los pasos para mostrar los intentos,
     * se ejecuta con el nombre de la mision elegida en el menu del clic derecho
     */
    private Consumer<String> onShowMissionAttempts = name -> {
    };

    /**
     * Funcion que nos pasa el controlador con los pasos para mostrar la plantilla necesaria,
     * se ejecuta con el nombre de la mision elegida en el menu del clic derecho
     */
    private Consumer<String> onShowRequiredRoles = name -> {
    };

    /**
     * Funcion que nos pasa el controlador con los pasos para mostrar los prerrequisitos directos,
     * se ejecuta con el nombre de la mision elegida en el menu del clic derecho
     */
    private Consumer<String> onShowDirectPrerequisites = name -> {
    };

    // ===============================================================
    // Constructor
    // ===============================================================

    /**
     * Crea el panel con la tabla, los filtros y el menu del clic derecho.
     */
    public MissionPanel() {
        $$$setupUI$$$();
        initComponents();
        initTable();
        initListeners();
        initPopupMenu();
        applyFilters();
    }

    // ===============================================================
    // Metodos publicos
    // ===============================================================

    /**
     * Devuelve el panel raiz para añadirlo a la ventana principal.
     */
    public JPanel getRoot() {
        return root;
    }

    /**
     * Guarda la funcion a ejecutar cuando el usuario elige un fichero con Import.
     */
    public void setOnImport(Consumer<Path> handler) {
        this.onImport = handler;
    }

    /**
     * Guarda la funcion a ejecutar cuando el usuario pulsa Create.
     */
    public void setOnCreate(Runnable handler) {
        this.onCreate = handler;
    }

    /**
     * Guarda la funcion a ejecutar cuando el usuario elige "Mostrar desbloqueos potenciales"
     * en el menu del clic derecho. Recibe el nombre de la mision.
     */
    public void setOnShowUnlocks(Consumer<String> handler) {
        this.onShowUnlocks = handler;
    }

    /**
     * Guarda la funcion a ejecutar cuando el usuario elige "Mostrar cadena de prerrequisitos"
     * en el menu del clic derecho. Recibe el nombre de la mision.
     */
    public void setOnShowPrerequisiteChain(Consumer<String> handler) {
        this.onShowPrerequisiteChain = handler;
    }

    /**
     * Guarda la funcion a ejecutar cuando el usuario elige "Ver intentos"
     * en el menu del clic derecho. Recibe el nombre de la mision.
     */
    public void setOnShowMissionAttempts(Consumer<String> handler) {
        this.onShowMissionAttempts = handler;
    }

    /**
     * Guarda la funcion a ejecutar cuando el usuario elige "Ver plantilla necesaria"
     * en el menu del clic derecho. Recibe el nombre de la mision.
     */
    public void setOnShowRequiredRoles(Consumer<String> handler) {
        this.onShowRequiredRoles = handler;
    }

    /**
     * Guarda la funcion a ejecutar cuando el usuario elige "Ver prerrequisitos directos"
     * en el menu del clic derecho. Recibe el nombre de la mision.
     */
    public void setOnShowDirectPrerequisites(Consumer<String> handler) {
        this.onShowDirectPrerequisites = handler;
    }

    /**
     * Muestra en una ventana los intentos de la mision indicada.
     * Si todavia no se ha intentado muestra un aviso.
     *
     * @param missionName nombre de la mision elegida
     * @param attempts datos de cada intento en orden cronologico
     * @param teams equipo de cada attempt en orden
     */
    public void showMissionAttempts(String missionName, List<Map<String, String>> attempts,
                                    List<List<Map<String, String>>> teams) {
        if (attempts.isEmpty()) {
            JOptionPane.showMessageDialog(root,
                    "\"" + missionName + "\" todavía no se ha intentado.",
                    "Intentos", JOptionPane.INFORMATION_MESSAGE);

        } else {
            MissionAttemptsDialog dialog = new MissionAttemptsDialog(SwingUtilities.getWindowAncestor(root));
            dialog.setMissionAttempts(missionName, attempts, teams);
            dialog.open();
        }
    }

    /**
     * Muestra en una ventana las misiones que se desbloquearian al completar la mision indicada.
     * Si no se desbloquearia ninguna, muestra un aviso.
     *
     * @param missionName nombre de la mision elegida
     * @param unlocks misiones que se desbloquearian, en el orden en el que se quieren mostrar
     */
    public void showPotentialUnlocks(String missionName, List<Map<String, String>> unlocks) {
        if (unlocks.isEmpty()) {
            JOptionPane.showMessageDialog(root,
                    "Completar \"" + missionName + "\" no desbloquearía ninguna misión.",
                    "Desbloqueos potenciales", JOptionPane.INFORMATION_MESSAGE);

        } else {
            unlocksRanking.setEntries(unlocks);
            JOptionPane.showMessageDialog(
                    root,
                    unlocksRanking.getRoot(),
                    "Desbloqueos potenciales",
                    JOptionPane.PLAIN_MESSAGE
            );
        }
    }

    /**
     * Muestra en una ventana todos los prerrequisitos, directos e indirectos, de la mision indicada
     * junto con su estado. Si no tiene ninguno, muestra un aviso.
     *
     * @param missionName nombre de la mision elegida
     * @param prerequisites prerrequisitos de la mision, en el orden en el que se quieren mostrar
     */
    public void showPrerequisiteChain(String missionName, List<Map<String, String>> prerequisites) {
        if (prerequisites.isEmpty()) {
            JOptionPane.showMessageDialog(root,
                    "\"" + missionName + "\" no tiene prerrequisitos.",
                    "Cadena de prerrequisitos", JOptionPane.INFORMATION_MESSAGE);

        } else {
            // pasamos el estado al texto que se ve en la tabla
            List<Map<String, String>> rows = new ArrayList<>();
            for (Map<String, String> m : prerequisites) {
                rows.add(Map.of("name", m.get("name"), "status", statusText(m)));
            }
            prerequisitesRanking.setEntries(rows);
            JOptionPane.showMessageDialog(
                    root,
                    prerequisitesRanking.getRoot(),
                    "Cadena de prerrequisitos de \"" + missionName + "\"",
                    JOptionPane.PLAIN_MESSAGE
            );
        }
    }

    /**
     * Muestra en una ventana los roles y la cantidad de secuaces que necesita la mision indicada.
     *
     * @param missionName nombre de la mision elegida
     * @param roles rol (key "role") y cantidad (key "amount"), en el orden en el que se quieren mostrar
     */
    public void showRequiredRoles(String missionName, List<Map<String, String>> roles) {
        // pasamos el rol al texto que se ve en la tabla
        List<Map<String, String>> rows = new ArrayList<>();
        for (Map<String, String> r : roles) {
            rows.add(Map.of("role", Constants.ROLE_TEXT.getOrDefault(r.get("role"), r.get("role")),
                    "amount", r.get("amount")));
        }
        requiredRolesRanking.setEntries(rows);
        JOptionPane.showMessageDialog(
                root,
                requiredRolesRanking.getRoot(),
                "Plantilla de \"" + missionName + "\"",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    /**
     * Muestra en una ventana los prerrequisitos directos de la mision indicada
     * junto con su probabilidad de fallo. Si no tiene ninguno, muestra un aviso.
     *
     * @param missionName nombre de la mision elegida
     * @param prerequisites prerrequisitos directos, con las claves "name" y "failureProb" (en %)
     */
    public void showDirectPrerequisites(String missionName, List<Map<String, String>> prerequisites) {
        if (prerequisites.isEmpty()) {
            JOptionPane.showMessageDialog(root,
                    "\"" + missionName + "\" no tiene prerrequisitos directos.",
                    "Prerrequisitos directos", JOptionPane.INFORMATION_MESSAGE);

        } else {
            directPrerequisitesRanking.setEntries(prerequisites);
            JOptionPane.showMessageDialog(
                    root,
                    directPrerequisitesRanking.getRoot(),
                    "Prerrequisitos directos de \"" + missionName + "\"",
                    JOptionPane.PLAIN_MESSAGE
            );
        }
    }

    /**
     * Sustituye el contenido de la tabla por las misiones del argumento
     *
     * @param missions lista de nuevas misiones a mostrar
     */
    public void setMissions(List<Map<String, String>> missions) {
        // Quitamos filtro y orden mientras se rellena
        List<? extends RowSorter.SortKey> sortKeys = sorter.getSortKeys();
        sorter.setRowFilter(null);
        sorter.setSortKeys(null);

        model.setRowCount(0);
        for (Map<String, String> m : missions) {
            model.addRow(new Object[]{
                    m.get("name"),
                    statusText(m),
                    Double.parseDouble(m.get("loot")),
                    Double.parseDouble(m.get("failureProb")),
                    Integer.parseInt(m.get("attempts"))
            });
        }
        sorter.setSortKeys(sortKeys);
        updateLootSlider();
        applyFilters();
    }

    // ===============================================================
    // Funciones Init
    // ===============================================================

    /**
     * Configura el titulo, el selector de ficheros, los filtros y las opciones individuales de mision
     */
    private void initComponents() {
        fileChooser = new JFileChooser();

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 22f));

        // archivar no esta en la interfaz
        stateFilter.setModel(new DefaultComboBoxModel<>(new String[]{
                "Todos", "Disponible", "Bloqueada", "Fallida", "Completada", "Archivada"}));

        // FIX RAPIDO: Slider se vuelve loco si no controlamos los tamaños del step ni del tag que muestra los datos
        // hace saltos raros, con esto ya deberia ser mas estable
        configSliderMinimunLoot();

        // todas las filas iguales
        unlocksRanking = RankingPanel.builder()
                .columns("Misión", "Botín")
                .keys("name", "loot")
                .showPosition(false)
                .build();
        unlocksRanking.getRoot().setPreferredSize(POPUP_TABLE_SIZE);

        prerequisitesRanking = RankingPanel.builder()
                .columns("Misión", "Estado")
                .keys("name", "status")
                .showPosition(false)
                .build();
        prerequisitesRanking.getRoot().setPreferredSize(POPUP_TABLE_SIZE);

        requiredRolesRanking = RankingPanel.builder()
                .columns("Rol", "Cantidad")
                .keys("role", "amount")
                .showPosition(false)
                .build();
        requiredRolesRanking.getRoot().setPreferredSize(POPUP_TABLE_SIZE);

        directPrerequisitesRanking = RankingPanel.builder()
                .columns("Misión", "% fracaso")
                .keys("name", "failureProb")
                .showPosition(false)
                .build();
        directPrerequisitesRanking.getRoot().setPreferredSize(POPUP_TABLE_SIZE);
    }

    /**
     * Deja el slider de botin minimo sin umbrales, estos se ponen en setMissions.
     */
    private void configSliderMinimunLoot() {
        // el valor del slider es la posicion en lootThresholds k se ajusta en setMissions

        lootSlider.setMinimum(0);
        lootSlider.setMaximum(0);
        lootSlider.setValue(0);
        lootSlider.setMinorTickSpacing(1);
        lootSlider.setSnapToTicks(true);
        lootSlider.setPaintTicks(true);

        Dimension sliderSize = new Dimension(LOOT_SLIDER_WIDTH, lootSlider.getPreferredSize().height);
        lootSlider.setMinimumSize(sliderSize);
        lootSlider.setPreferredSize(sliderSize);
        lootValue.setHorizontalAlignment(SwingConstants.RIGHT);
    }

    /**
     * Asigna el modelo a la tabla y configura su aspecto.
     */
    private void initTable() {
        table.setModel(model);
        table.setRowSorter(sorter);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer numberRenderer = Constants.createNumberRenderer();
        for (int c = 2; c <= 4; c++) table.getColumnModel().getColumn(c).setCellRenderer(numberRenderer);
    }

    /**
     * Conecta los filtros y el boton Import con sus acciones.
     */
    private void initListeners() {
        stateFilter.addActionListener(e -> applyFilters());
        lootSlider.addChangeListener(e -> applyFilters());
        nameFilter.getDocument().addDocumentListener(new DocumentListener() {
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

        importBtn.addActionListener(e -> importFile());
        createBtn.addActionListener(e -> onCreate.run());
    }

    /**
     * Crea el menu del clic derecho de la tabla y lo conecta con sus acciones.
     */
    private void initPopupMenu() {
        tablePopup = new JPopupMenu();
        JMenuItem showUnlocksItem = new JMenuItem("Mostrar desbloqueos potenciales…");
        showUnlocksItem.addActionListener(e -> runOnSelected(onShowUnlocks));
        tablePopup.add(showUnlocksItem);

        JMenuItem showPrerequisiteChainItem = new JMenuItem("Mostrar cadena de prerrequisitos…");
        showPrerequisiteChainItem.addActionListener(e -> runOnSelected(onShowPrerequisiteChain));
        tablePopup.add(showPrerequisiteChainItem);

        JMenuItem showDirectPrerequisitesItem = new JMenuItem("Ver prerrequisitos directos…");
        showDirectPrerequisitesItem.addActionListener(e -> runOnSelected(onShowDirectPrerequisites));
        tablePopup.add(showDirectPrerequisitesItem);

        JMenuItem showRequiredRolesItem = new JMenuItem("Ver plantilla necesaria…");
        showRequiredRolesItem.addActionListener(e -> runOnSelected(onShowRequiredRoles));
        tablePopup.add(showRequiredRolesItem);

        JMenuItem showMissionAttemptsItem = new JMenuItem("Ver intentos…");
        showMissionAttemptsItem.addActionListener(e -> runOnSelected(onShowMissionAttempts));
        tablePopup.add(showMissionAttemptsItem);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) showPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) showPopup(e);
            }
        });
    }

    // ===============================================================
    // metodos privados
    // ===============================================================

    /**
     * Abre el selector de ficheros y pasa el fichero elegido al controlador.
     * Si el import falla, muestra el mensaje de error.
     */
    private void importFile() {
        if (fileChooser.showOpenDialog(root) != JFileChooser.APPROVE_OPTION) return;

        Path path = fileChooser.getSelectedFile().toPath();
        try {
            onImport.accept(path);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(root, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Selecciona la fila pulsada y abre el menu.
     * Si se pulsa fuera de las filas no sale nada
     */
    private void showPopup(MouseEvent e) {
        int row = table.rowAtPoint(e.getPoint());
        if (row < 0) return;
        table.setRowSelectionInterval(row, row);
        tablePopup.show(table, e.getX(), e.getY());
    }

    /**
     * Pasa a la accion del menu el nombre de la mision seleccionada.
     * Si falla muestra el mensaje de error.
     *
     * @param action funcion del controlador que recibe el nombre de la mision
     */
    private void runOnSelected(Consumer<String> action) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return;

        String name = (String) model.getValueAt(table.convertRowIndexToModel(viewRow), 0);
        try {
            action.accept(name);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(root, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Texto del estado de una mision tal como se ve en las tablas.
     * Si esta archivada se indica, porque un prerrequisito archivado no se podra completar nunca.
     */
    private String statusText(Map<String, String> mission) {
        if (Boolean.parseBoolean(mission.get("archived"))) return ARCHIVED_TEXT;
        return STATUS_TEXT.getOrDefault(mission.get("status"), mission.get("status"));
    }

    /**
     * Ajusta el slider de botin minimo a la tabla actual
     * y fija el ancho de la etiqueta del valor para que no mueva el slider al arrastrar.
     */
    private void updateLootSlider() {
        long previous = lootThresholds[lootSlider.getValue()];

        double maxLoot = 0;
        for (int r = 0; r < model.getRowCount(); r++) {
            maxLoot = Math.max(maxLoot, (Double) model.getValueAt(r, 2));
        }

        // primero el array pq setMaximum y setValue avisan a applyFilters
        lootThresholds = buildLootThresholds(maxLoot);
        lootSlider.setMaximum(lootThresholds.length - 1);

        int index = 0;
        while (index + 1 < lootThresholds.length && lootThresholds[index + 1] <= previous) index++;
        lootSlider.setValue(index);

        // ancho del texto mas largo posible + un chiqui margen
        String widest = "≥ " + numberFormat.format(lootThresholds[lootThresholds.length - 1]);
        int width = lootValue.getFontMetrics(lootValue.getFont()).stringWidth(widest) + 8;
        Dimension labelSize = new Dimension(width, lootValue.getPreferredSize().height);
        lootValue.setMinimumSize(labelSize);
        lootValue.setPreferredSize(labelSize);
        filtersBar.revalidate();
    }

    /**
     * Calcula los umbrales del slider de botin minimo: 0 y continua como 1, 2, 5, 10, 20, 50, etcetc
     * hasta el botin maximo, quedandose con los MAX_LOOT_THRESHOLDS mas altos.
     */
    private long[] buildLootThresholds(double maxLoot) {
        List<Long> values = new ArrayList<>();
        for (long base = 1; base <= maxLoot; base *= 10) {
            for (int m : new int[]{1, 2, 5}) {
                if (base * m <= maxLoot) values.add(base * m);
            }
        }

        int from = Math.max(0, values.size() - MAX_LOOT_THRESHOLDS);
        long[] thresholds = new long[values.size() - from + 1];
        for (int i = from; i < values.size(); i++) thresholds[i - from + 1] = values.get(i);
        return thresholds;
    }

    /**
     * Aplica los filtros a la tabla y actualiza el contador de resultados.
     */
    private void applyFilters() {
        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        if (stateFilter.getSelectedIndex() > 0) {
            String state = (String) stateFilter.getSelectedItem();
            filters.add(RowFilter.regexFilter(Pattern.quote(state), 1));
        }
        if (!nameFilter.getText().isBlank()) {
            // el (?i) es para que no tenga en cuenta mayusculas ni minusculas
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(nameFilter.getText().trim()), 0));
        }
        long minLoot = lootThresholds[lootSlider.getValue()];
        lootValue.setText("≥ " + numberFormat.format(minLoot));
        if (minLoot > 0) {
            filters.add(RowFilter.numberFilter(RowFilter.ComparisonType.AFTER, minLoot - 1, 2));
        }

        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        resultsLabel.setText(table.getRowCount() + " de " + model.getRowCount() + " misiones");
    }

    // ===============================================================
    // !!!!!!!!!!!! NO  TOCAR LO DE AQUI, ES DEL INTELIJ !!!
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
        titleLabel.setText("Misiones");
        root.add(titleLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        filtersBar = new JPanel();
        filtersBar.setLayout(new GridLayoutManager(1, 10, new Insets(0, 0, 0, 0), 8, -1));
        root.add(filtersBar, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        stateLabel = new JLabel();
        stateLabel.setText("Estado:");
        filtersBar.add(stateLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        stateFilter = new JComboBox();
        filtersBar.add(stateFilter, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        nameLabel = new JLabel();
        nameLabel.setText("Nombre:");
        filtersBar.add(nameLabel, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        nameFilter = new JTextField();
        filtersBar.add(nameFilter, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        lootLabel = new JLabel();
        lootLabel.setText("Botín mínimo:");
        filtersBar.add(lootLabel, new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        lootValue = new JLabel();
        lootValue.setText(">= 0");
        filtersBar.add(lootValue, new GridConstraints(0, 6, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        filtersBar.add(spacer1, new GridConstraints(0, 7, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        lootSlider = new JSlider();
        filtersBar.add(lootSlider, new GridConstraints(0, 5, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        importBtn = new JButton();
        importBtn.setText("Importar");
        filtersBar.add(importBtn, new GridConstraints(0, 9, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        createBtn = new JButton();
        createBtn.setText("Crear");
        filtersBar.add(createBtn, new GridConstraints(0, 8, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        tableScroll = new JScrollPane();
        root.add(tableScroll, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        table = new JTable();
        tableScroll.setViewportView(table);
        resultsLabel = new JLabel();
        resultsLabel.setHorizontalAlignment(4);
        resultsLabel.setText("6 misiones");
        root.add(resultsLabel, new GridConstraints(3, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        titleLabel.setLabelFor(tableScroll);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return root;
    }

}