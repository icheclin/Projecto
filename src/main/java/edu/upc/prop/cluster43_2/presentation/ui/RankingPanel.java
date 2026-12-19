package edu.upc.prop.cluster43_2.presentation.ui;

import edu.upc.prop.cluster43_2.presentation.controllers.Constants;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * Panel reutilizable que muestra un ranking en forma de tabla de dos columnas
 * (elemento, valor rankeado), con una columna de posicion "#" opcional.
 * Las K primeras filas se resaltan segun el estilo configurado.
 * Se crea una sola vez mediante {@link #builder()} y se actualiza con
 * {@link #setEntries(List)}
 * Ejemplo de uso :
 * {@code
 * RankingPanel hotspots = RankingPanel.builder()
 *         .columns("Mision", "Fracasos")
 *         .keys("name", "failures")
 *         .highlight(3, Highlight.BOLD, Highlight.SEPARATOR)
 *         .build();
 * hotspots.setEntries(listaOrdenadaSegunCriterio);
 * }
 *
 * @author Patricio André Rojas Condori
 */
public class RankingPanel {

    /**
     * Formas de resaltar las K primeras filas. Se pueden combinar.
     */
    public enum Highlight {
        /** Texto en negrita */
        BOLD,
        /** Fuente mas grande */
        LARGER_FONT,
        /** Linea de separacion entre la fila K y el resto */
        SEPARATOR,
        /** Color de fondo difenrente */
        BACKGROUND
    }

    // textos y medidas de la tabla
    private static final String EMPTY_VALUE = "—";
    private static final String POSITION_HEADER = "#";
    private static final int ROW_HEIGHT = 26;
    private static final int POSITION_COLUMN_WIDTH = 40;
    private static final int CELL_PADDING = 6;
    private static final float TITLE_SIZE = 15f;
    private static final float LARGER_FONT_INCREMENT = 2f;
    private static final int LARGER_ROW_INCREMENT = 4;
    private static final int SEPARATOR_THICKNESS = 2;


    // configuracion que viene del builder
    private final String labelKey, valueKey;
    private final String labelHeader, valueHeader;
    private final boolean showPosition;
    private final int highlightCount;                 // K
    private final EnumSet<Highlight> highlightStyle;


    // componentes del panel
    private final JPanel root;
    private final JTable table;
    private final RankingTableModel model;

    // ===============================================================
    // Constructor (llamar al builder() pq esto es privado)
    // ===============================================================
    private RankingPanel(Builder b) {
        this.labelKey = b.labelKey;
        this.valueKey = b.valueKey;
        this.labelHeader = b.labelHeader;
        this.valueHeader = b.valueHeader;
        this.showPosition = b.showPosition;
        this.highlightCount = b.highlightCount;
        this.highlightStyle = EnumSet.copyOf(b.style);

        this.model = new RankingTableModel();
        this.table = new JTable(model);
        initTable();

        this.root = new JPanel(new BorderLayout(0, 6));
        if (b.title != null) root.add(createTitle(b.title), BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
    }

    // ===============================================================
    // Metodos publicos
    // ===============================================================

    /**
     * Crea un builder para configurar un nuevo ranking.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Sustituye los datos del ranking.
     *
     * @param entries filas del ranking; cada una con las claves configuradas en
     * {@link Builder#keys(String, String)}. null equivale a lista vacia.
     */
    public void setEntries(List<Map<String, String>> entries) {
        // si null lista vacia, sino las entries
        List<Map<String, String>> rows = (entries == null) ? Collections.emptyList()
                : entries;
        model.setRows(rows);

        for (int row = 0; row < rows.size(); row++) table.setRowHeight(row, rowHeightFor(row, rows.size()));
    }

    /**
     * Devuelve el panel raiz para anadirlo a otra vista.
     */
    public JComponent getRoot() {
        return root;
    }

    // ===============================================================
    // Metodos privados
    // ===============================================================
    /**
     * Configura el renderer, la altura de filas y la columna de posicion.
     */
    private void initTable() {
        table.setDefaultRenderer(Object.class, new RankingRenderer());
        table.setRowHeight(ROW_HEIGHT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        // si activams la columna de posicion e.g '#'
        if (showPosition) {
            TableColumn positionColumn = table.getColumnModel().getColumn(0);
            positionColumn.setMaxWidth(POSITION_COLUMN_WIDTH);
            positionColumn.setPreferredWidth(POSITION_COLUMN_WIDTH);
        }
    }

    /**
     * Etiqueta del titulo en negrita.
     */
    private JLabel createTitle(String title) {
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, TITLE_SIZE));
        return label;
    }

    /**
     * Altura de la fila, mas alta si esta resaltada con fuente grande o tiene separador debajo.
     */
    private int rowHeightFor(int row, int rowCount) {
        int height = ROW_HEIGHT;
        if (isHighlighted(row) && highlightStyle.contains(Highlight.LARGER_FONT)) height += LARGER_ROW_INCREMENT;
        if (hasSeparatorBelow(row, rowCount)) height += SEPARATOR_THICKNESS;
        return height;
    }

    /**
     * true si la fila es una de las K primeras.
     */
    private boolean isHighlighted(int row) {
        return row < highlightCount;
    }

    /**
     * Solo ponemos el separador entre primeros K elementos y el resto si existe mas de K elementos
     */
    private boolean hasSeparatorBelow(int row, int rowCount) {
        return highlightStyle.contains(Highlight.SEPARATOR)
                && row == highlightCount - 1
                && row < rowCount - 1;
    }

    /**
     * true si es la columna de posicion.
     */
    private boolean isPositionColumn(int column) {
        return showPosition && column == 0;
    }

    /**
     * true si es la columna de nombre.
     */
    private boolean isLabelColumn(int column) {
        return column == (showPosition ? 1 : 0);
    }

    /**
     * Metodo para mezclar los dos colores (no hardcodear colores de fondo por si el theme nimbus falla poder usar el
     * de swing automaticamente)
     */
    private static Color blend(Color a, Color b, float ratio) {
        float inv = 1f - ratio;

        return new Color(
                Math.round(a.getRed() * inv + b.getRed() * ratio),
                Math.round(a.getGreen() * inv + b.getGreen() * ratio),
                Math.round(a.getBlue() * inv + b.getBlue() * ratio));
    }

    // ===============================================================
    // Modelo de la tabla
    // ===============================================================
    /**
     * Modelo con las filas del ranking, la posicion se calcula con el numero de fila.
     */
    private class RankingTableModel extends AbstractTableModel {
        private List<Map<String, String>> rows = Collections.emptyList();

        // sustituye las filas y avisa a la tabla
        void setRows(List<Map<String, String>> rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return showPosition ? 3 : 2;
        }

        @Override
        public String getColumnName(int column) {
            if (isPositionColumn(column)) return POSITION_HEADER;
            return isLabelColumn(column) ? labelHeader : valueHeader;
        }

        @Override
        public Object getValueAt(int row, int column) {
            if (isPositionColumn(column)) return row + 1;
            Map<String, String> entry = rows.get(row);
            if (entry == null) return null;
            return entry.get(isLabelColumn(column) ? labelKey : valueKey);
        }
    }

    // ===============================================================
    // formato de valores y resaltado de las K primeras filas
    // ===============================================================
    /**
     * Renderer que formatea los numeros y resalta las K primeras filas.
     */
    private class RankingRenderer extends DefaultTableCellRenderer {
        private final NumberFormat numberFormat = Constants.createNumberFormat();

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            // setBackground(null) para que el renderer recalcule el fondo por defecto
            // (incluidas las filas alternas de Nimbus) en lugar de arrastrar el del resaltado.
            setBackground(null);
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            boolean highlighted = isHighlighted(row);

            // Texto
            setText(isLabelColumn(column) ? formatText(value) : formatNumber(value));
            setHorizontalAlignment(isLabelColumn(column) ? SwingConstants.LEFT : SwingConstants.RIGHT);

            // Fuente
            Font font = table.getFont();
            if (highlighted && highlightStyle.contains(Highlight.BOLD)) {
                font = font.deriveFont(Font.BOLD);
            }
            if (highlighted && highlightStyle.contains(Highlight.LARGER_FONT)) {
                font = font.deriveFont(font.getSize2D() + LARGER_FONT_INCREMENT);
            }
            setFont(font);

            // Fondo
            if (highlighted && !isSelected && highlightStyle.contains(Highlight.BACKGROUND)) {
                setBackground(blend(table.getBackground(), table.getSelectionBackground(), 0.2f));
            }

            // Borde: margen interior + linea de separacion bajo la ultima fila resaltada
            Border padding = BorderFactory.createEmptyBorder(0, CELL_PADDING, 0, CELL_PADDING);
            if (hasSeparatorBelow(row, table.getRowCount())) {
                Color lineColor = blend(table.getBackground(), table.getForeground(), 0.45f);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, SEPARATOR_THICKNESS, 0, lineColor),
                        padding));
            } else {
                setBorder(padding);
            }

            return this;
        }

        private String formatText(Object value) {
            if (value == null || value.toString().isBlank()) return EMPTY_VALUE;
            return value.toString();
        }

        /**
         * Muestra los numeros sin notacion cientifica (7.0E7 -> 70000000), sin separador de miles
         * y como mucho 2 decimales, igual que {@link MissionPanel}. Si el valor no es numerico se muestra tal cual.
         */
        private String formatNumber(Object value) {
            if (value instanceof Number n) return numberFormat.format(n);
            String text = formatText(value);
            if (text.equals(EMPTY_VALUE)) return text;
            try {
                return numberFormat.format(Double.parseDouble(text));
            } catch (NumberFormatException e) {
                return text;
            }
        }
    }

    // ===============================================================
    // Patron Builder
    // ===============================================================

    /**
     * Configuracion de un {@link RankingPanel}. Hay valores default pero se espera que se modifiquen
     * segun el uso de la tabla
     */
    public static final class Builder {
        private String title;
        private String labelHeader = "Elemento", valueHeader = "Valor";
        private String labelKey = "name", valueKey = "value";
        private int highlightCount = 0;
        private boolean showPosition = true;
        private EnumSet<Highlight> style = EnumSet.of(Highlight.BOLD, Highlight.SEPARATOR);

        private Builder() {
        }

        /**
         * Titulo que se muestra encima de la tabla. null (por defecto) = sin titulo,
         * util si el panel va dentro de una pestana que ya hace de titulo.
         */
        public Builder title(String title) {
            this.title = title;
            return this;
        }

        /**
         * Cabeceras de las columnas de nombre y de valor.
         */
        public Builder columns(String labelHeader, String valueHeader) {
            this.labelHeader = labelHeader;
            this.valueHeader = valueHeader;
            return this;
        }

        /**
         * Claves de cada Map recibido en setEntries() que contienen el nombre y el valor.
         */
        public Builder keys(String labelKey, String valueKey) {
            this.labelKey = labelKey;
            this.valueKey = valueKey;
            return this;
        }

        /**
         * Numero de primeras filas resaltadas (K) y como se resaltan.
         * Si la lista recibida tiene menos de K elementos, se resaltan todos.
         * Por defecto BOLD y SEPARATOR.
         */
        public Builder highlight(int k, Highlight... style) {
            this.highlightCount = k;
            if (style != null && style.length > 0) this.style = EnumSet.copyOf(Arrays.asList(style));
            return this;
        }

        /**
         * Si se muestra la columna "#" con la posicion (por defecto true).
         */
        public Builder showPosition(boolean showPosition) {
            this.showPosition = showPosition;
            return this;
        }

        /**
         * Crea el panel.
         *
         * @throws IllegalArgumentException si falta alguna cabecera o clave, o K < 0
         */
        public RankingPanel build() {
            if (labelHeader == null || valueHeader == null) {
                throw new IllegalArgumentException("Column headers can't be null");
            }
            if (labelKey == null || valueKey == null) {
                throw new IllegalArgumentException("Entry keys can't be null");
            }
            if (highlightCount < 0) {
                throw new IllegalArgumentException("K must be non-negative");
            }
            return new RankingPanel(this);
        }
    }

}
