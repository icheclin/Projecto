package edu.upc.prop.cluster43_2.presentation.ui;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import edu.upc.prop.cluster43_2.presentation.controllers.Constants;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Panel del dashboard: resumen del sistema, próximo golpe recomendado y rankings.
 *
 * @author Wanghan Marc Cui
 */
public class DashboardPanel {
    // ==================== Añadidos por Designer ====================
    private JPanel root;
    private JPanel mainPanel;
    private JPanel summarySection;
    private JPanel nextHeistSection;
    private JPanel rankingsSection;
    private JPanel balanceBlock;
    private JPanel missionBlock;
    private JPanel heistBlock;
    private JPanel henchmanBlock;
    private JLabel titleLabel;
    private JLabel summaryHeader;
    private JLabel rankingsHeader;
    private JLabel showAmountLabel;
    private JLabel nextHeistHeader;
    private JLabel nextHeistLabel;
    private JTabbedPane rankingTabs;
    private JComboBox<Integer> showAmountComboBox;

    // =========================== Resumen ===========================
    // Balance
    private JLabel obtainedLootValue, lootAtStakeValue, successRateValue;
    // Misiones
    private JLabel availableValue, blockedValue, failedValue, completedValue;
    // Operaciones
    private JLabel roundsValue, attemptsValue;
    // Secuaces
    private JLabel activeHenchmenValue, driverValue, gunnerValue, hackerValue, lockpickerValue, negotiatorValue;

    private Consumer<Integer> onShowAmountChange;

    // =========================== Rankings ==========================
    private RankingPanel hotspotsRanking, historicHitsRanking, operativesRanking;

    // ===============================================================
    // Constructor
    // ===============================================================
    /**
     * Crea el panel con el resumen vacío y los rankings.
     */
    public DashboardPanel() {
        $$$setupUI$$$();
        initComponents();
        initSummaryBlocks();
        initRankings();
        initListeners();
    }

    // ===============================================================
    // Funciones Init
    // ===============================================================

    /**
     * Configura el titulo
     */
    private void initComponents() {
        // Title:
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, Constants.TITLE_SIZE));

        // Headers:
        summaryHeader.setFont(summaryHeader.getFont().deriveFont(Font.BOLD, Constants.SECTION_HEADER_SIZE));
        rankingsHeader.setFont(rankingsHeader.getFont().deriveFont(Font.BOLD, Constants.SECTION_HEADER_SIZE));
        nextHeistHeader.setFont(nextHeistHeader.getFont().deriveFont(Font.BOLD, Constants.SECTION_HEADER_SIZE));

        // Amount Selector:
        showAmountComboBox.setModel(new DefaultComboBoxModel<>(new Integer[]{5, 10, 20}));

        // Next Heist:
        nextHeistLabel.setText(Constants.EMPTY_VALUE);
    }

    private void initSummaryBlocks() {
        // 1. Inicializamos los bloques:
        configureBlock(balanceBlock);
        configureBlock(missionBlock);
        configureBlock(heistBlock);
        configureBlock(henchmanBlock);

        // 2. Le añadimos las estadisticas a cada bloque:
        // Balance:
        obtainedLootValue = addStat(balanceBlock, "Botín obtenido:");
        lootAtStakeValue = addStat(balanceBlock, "Botín en juego:");
        successRateValue = addStat(balanceBlock, "Tasa de éxito:");

        // Mission:
        availableValue = addStat(missionBlock, "Disponibles:");
        blockedValue = addStat(missionBlock, "Bloqueadas:");
        failedValue = addStat(missionBlock, "Fallidas:");
        completedValue = addStat(missionBlock, "Completadas:");

        // Heist:
        roundsValue = addStat(heistBlock, "Rondas realizadas:");
        attemptsValue = addStat(heistBlock, "Intentos totales:");

        // Henchman:
        activeHenchmenValue = addStat(henchmanBlock, "Totales:");
        driverValue = addStat(henchmanBlock, "Conductor:");
        gunnerValue = addStat(henchmanBlock, "Asalto:");
        hackerValue = addStat(henchmanBlock, "Hacker:");
        lockpickerValue = addStat(henchmanBlock, "Cerrajero:");
        negotiatorValue = addStat(henchmanBlock, "Negociador:");

    }

    private void initRankings() {
        hotspotsRanking = RankingPanel.builder()
                .columns("Misión", "Fracasos")
                .keys("name", "failures")
                .highlight(3, RankingPanel.Highlight.BOLD, RankingPanel.Highlight.SEPARATOR, RankingPanel.Highlight.BACKGROUND)
                .build();
        historicHitsRanking = RankingPanel.builder()
                .columns("Misión", "Botín")
                .keys("name", "loot")
                .highlight(3, RankingPanel.Highlight.BOLD, RankingPanel.Highlight.SEPARATOR, RankingPanel.Highlight.BACKGROUND)
                .build();

        operativesRanking = RankingPanel.builder()
                .columns("Secuaz", "Misiones")
                .keys("name", "missions")
                .highlight(3, RankingPanel.Highlight.BOLD, RankingPanel.Highlight.SEPARATOR, RankingPanel.Highlight.BACKGROUND)
                .build();

        rankingTabs.add("Puntos Calientes", hotspotsRanking.getRoot());
        rankingTabs.add("Golpes Históricos", historicHitsRanking.getRoot());
        rankingTabs.add("Operativos", operativesRanking.getRoot());
    }

    private void initListeners() {
        showAmountComboBox.addActionListener(e -> {
            if (onShowAmountChange != null) onShowAmountChange.accept((Integer) showAmountComboBox.getSelectedItem());
        });
    }

    // ===============================================================
    // Métodos privados
    // ===============================================================
    private void configureBlock(JPanel block) {
        block.setLayout(new GridLayout(0, 2, 1, 2));
    }

    private JLabel addStat(JPanel block, String name) {
        // Creamos las label:
        JLabel nameLabel = new JLabel(name);
        JLabel valueLabel = new JLabel(Constants.EMPTY_VALUE);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, valueLabel.getFont().getSize()));
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        // Las añadimos al bloque:
        block.add(nameLabel);
        block.add(valueLabel);

        // Devolvemos la label del valor:
        return valueLabel;
    }

    private String formatNumber(Number n) {
        if (n == null) return Constants.EMPTY_VALUE;
        else return Constants.createNumberFormat().format(n);
    }

    private String formatPercent(Double rate) {
        if (rate == null) return Constants.EMPTY_VALUE;
        else return NumberFormat.getPercentInstance().format(rate);
    }

    // ===============================================================
    // Métodos públicos
    // ===============================================================
    // =========================== Resumen ===========================
    /**
     * Muestra el balance.
     *
     * @param obtainedLoot botín obtenido
     * @param lootAtStake botín en juego
     * @param successRate tasa de éxito entre 0 y 1, o null si no hay intentos
     */
    public void updateBalanceSummary(
            double obtainedLoot,
            double lootAtStake,
            Double successRate
    ) {
        obtainedLootValue.setText(formatNumber(obtainedLoot) + " €");
        lootAtStakeValue.setText(formatNumber(lootAtStake) + " €");
        successRateValue.setText(formatPercent(successRate));
    }

    /**
     * Muestra el número de misiones de cada estado.
     */
    public void updateMissionSummary(
            int available,
            int blocked,
            int failed,
            int completed
    ) {
        availableValue.setText(formatNumber(available));
        blockedValue.setText(formatNumber(blocked));
        failedValue.setText(formatNumber(failed));
        completedValue.setText(formatNumber(completed));
    }

    /**
     * Muestra las rondas y los intentos realizados.
     */
    public void updateHeistSummary(
            int rounds,
            int attempts
    ) {
        roundsValue.setText(formatNumber(rounds));
        attemptsValue.setText(formatNumber(attempts));
    }

    /**
     * Muestra los secuaces activos, en total y por rol.
     */
    public void updateHenchmanSummary(
            int total,
            int driver,
            int gunner,
            int hacker,
            int lockpicker,
            int negotiator
    ) {
        activeHenchmenValue.setText(formatNumber(total));
        driverValue.setText(formatNumber(driver));
        gunnerValue.setText(formatNumber(gunner));
        hackerValue.setText(formatNumber(hacker));
        lockpickerValue.setText(formatNumber(lockpicker));
        negotiatorValue.setText(formatNumber(negotiator));
    }

    /**
     * Muestra el próximo golpe recomendado.
     *
     * @param recommended nombre de la misión, o null si no hay
     */
    public void updateNextHeist(String recommended) {
        nextHeistLabel.setText(Objects.requireNonNullElse(recommended, Constants.EMPTY_VALUE));
    }

    /**
     * Define la acción al cambiar el número de entradas de los rankings.
     *
     * @param handler acción que recibe el nuevo número
     */
    public void setOnShowAmountChange(Consumer<Integer> handler) {
        this.onShowAmountChange = handler;
    }

    /**
     * @return número de entradas seleccionado
     */
    public int getShowAmount() {
        return showAmountComboBox.getItemAt(showAmountComboBox.getSelectedIndex());
    }

    // =========================== Rankings ==========================
    /**
     * Muestra el ranking de puntos calientes.
     *
     * @param input datos de cada misión, con claves name y failures
     */
    public void setHotspots(List<Map<String, String>> input) {
        hotspotsRanking.setEntries(input);
    }

    /**
     * Muestra el ranking de golpes históricos.
     *
     * @param input datos de cada misión, con claves name y loot
     */
    public void setHistoricHits(List<Map<String, String>> input) {
        historicHitsRanking.setEntries(input);
    }

    /**
     * Muestra el ranking de operativos.
     *
     * @param input datos de cada secuaz, con claves name y missions
     */
    public void setOperatives(List<Map<String, String>> input) {
        operativesRanking.setEntries(input);
    }

    // ============================ Otros  ===========================
    /**
     * Devuelve el panel raiz para añadirlo a la ventana principal.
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
        root.setLayout(new GridLayoutManager(2, 1, new Insets(12, 24, 12, 24), -1, -1));
        titleLabel = new JLabel();
        titleLabel.setText("Dashboard");
        root.add(titleLabel, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        root.add(scrollPane1, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        scrollPane1.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), null, TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        mainPanel = new JPanel();
        mainPanel.setLayout(new GridLayoutManager(3, 1, new Insets(0, 0, 0, 0), -1, -1));
        scrollPane1.setViewportView(mainPanel);
        summarySection = new JPanel();
        summarySection.setLayout(new GridLayoutManager(3, 4, new Insets(0, 0, 0, 0), -1, -1, true, false));
        mainPanel.add(summarySection, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        summaryHeader = new JLabel();
        summaryHeader.setText("Resumen");
        summarySection.add(summaryHeader, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JSeparator separator1 = new JSeparator();
        separator1.setEnabled(true);
        summarySection.add(separator1, new GridConstraints(1, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        balanceBlock = new JPanel();
        balanceBlock.setLayout(new BorderLayout(0, 0));
        summarySection.add(balanceBlock, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        balanceBlock.setBorder(BorderFactory.createTitledBorder(null, "Balance", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        missionBlock = new JPanel();
        missionBlock.setLayout(new BorderLayout(0, 0));
        summarySection.add(missionBlock, new GridConstraints(2, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        missionBlock.setBorder(BorderFactory.createTitledBorder(null, "Misiones", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        heistBlock = new JPanel();
        heistBlock.setLayout(new BorderLayout(0, 0));
        summarySection.add(heistBlock, new GridConstraints(2, 2, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        heistBlock.setBorder(BorderFactory.createTitledBorder(null, "Operaciones", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        henchmanBlock = new JPanel();
        henchmanBlock.setLayout(new BorderLayout(0, 0));
        summarySection.add(henchmanBlock, new GridConstraints(2, 3, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        henchmanBlock.setBorder(BorderFactory.createTitledBorder(null, "Secuaces", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        rankingsSection = new JPanel();
        rankingsSection.setLayout(new GridLayoutManager(4, 4, new Insets(0, 0, 0, 0), -1, -1));
        mainPanel.add(rankingsSection, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, null, null, 0, false));
        rankingTabs = new JTabbedPane();
        rankingTabs.setToolTipText("");
        rankingsSection.add(rankingTabs, new GridConstraints(2, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_WANT_GROW, null, new Dimension(200, 200), null, 0, false));
        rankingTabs.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), null, TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, null, null));
        rankingsHeader = new JLabel();
        rankingsHeader.setText("Rankings");
        rankingsSection.add(rankingsHeader, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        showAmountComboBox = new JComboBox();
        rankingsSection.add(showAmountComboBox, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        rankingsSection.add(spacer1, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        showAmountLabel = new JLabel();
        showAmountLabel.setText("Mostrar:");
        rankingsSection.add(showAmountLabel, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JSeparator separator2 = new JSeparator();
        separator2.setEnabled(true);
        rankingsSection.add(separator2, new GridConstraints(1, 0, 1, 4, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        nextHeistSection = new JPanel();
        nextHeistSection.setLayout(new GridLayoutManager(3, 1, new Insets(0, 0, 0, 0), -1, -1));
        mainPanel.add(nextHeistSection, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        nextHeistHeader = new JLabel();
        nextHeistHeader.setText("Próximo golpe recomendado");
        nextHeistSection.add(nextHeistHeader, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        nextHeistLabel = new JLabel();
        nextHeistLabel.setText("Label");
        nextHeistSection.add(nextHeistLabel, new GridConstraints(2, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 2, false));
        final JSeparator separator3 = new JSeparator();
        separator3.setEnabled(true);
        nextHeistSection.add(separator3, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return root;
    }

}