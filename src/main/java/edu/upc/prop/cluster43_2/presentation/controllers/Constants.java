package edu.upc.prop.cluster43_2.presentation.controllers;

import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

/**
 * @author Wanghan Marc Cui
 */
public class Constants {

    // ============================= ENUMS =============================
    /**
     * Texto de cada rol en el formulario.
     * TODO: sacar estos textos del fichero de idioma.
     */
    public static final Map<String, String> ROLE_TEXT = Map.of(
            "DRIVER", "Conductor",
            "GUNNER", "Asalto",
            "HACKER", "Hacker",
            "LOCKPICKER", "Cerrajero",
            "NEGOTIATOR", "Negociador");

    /**
     * Texto que se muestra en la tabla.
     * TODO: Aqui se podra poner segun idioma.
     */
    public static final Map<String, String> STATUS_TEXT = Map.of(
            "AVAILABLE", "Disponible",
            "BLOCKED", "Bloqueada",
            "FAILED", "Fallida",
            "COMPLETED", "Completada");

    public static final Map<String, String> CRITERION_TEXT = Map.of(
            "DON_PROFIT", "Beneficio del Don",
            "LOOT", "Botín",
            "IMPACT","Impacto");
    public static final Map<String, String> ATTEMPT_STATUS_TEXT = Map.of(
            "PENDING", "Pendiente",
            "SUCCEEDED", "Exitosa",
            "FAILED", "Fallida");
    public static final Map<String, String> STRATEGY_TEXT = Map.of(
            "BEST_STEP", "Mejor por paso",
            "SORTED", "Ordenar",
            "DYNAMIC", "Dínamico");

    // ============================ NUMBERS ============================
    /**
     * Patron de los numeros sin separador de miles y como mucho 2 decimales.
     */
    static final String NUMBER_PATTERN = "0.##";

    /**
     * Crea el formato de los numeros: sin separador de miles y con '.' para los decimales
     * TODO : formato de numeros depende del idioma ?? español 12,99 ingles 12.99
     */
    public static DecimalFormat createNumberFormat() {
        return new DecimalFormat(NUMBER_PATTERN, DecimalFormatSymbols.getInstance(Locale.ROOT));
    }

    /**
     * Renderer para las columnas de fechas: alinea a la derecha y muestra los numeros
     * sin notacion cientifica (7.0E7 ????).
     */
    public static DefaultTableCellRenderer createDateRenderer() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof LocalDateTime date ? DATE_TIME.format(date) : Constants.EMPTY_VALUE);
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.LEFT);
        return renderer;
    }

    /**
     * Renderer para las columnas numericas: alinea a la derecha y muestra los numeros
     * sin notacion cientifica (7.0E7 ????).
     */
    public static DefaultTableCellRenderer createNumberRenderer() {
        DecimalFormat numberFormat = createNumberFormat();
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Number ? numberFormat.format(value) : String.valueOf(value));
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.RIGHT);
        return renderer;
    }

    // ============================= TEXT ==============================
    /**
     * Tamaño y valores por defecto de los labels.
     */
    public static float SECTION_HEADER_SIZE = 15f;
    public static float TITLE_SIZE = 22f;
    public static String EMPTY_VALUE = "—";

    // ============================= TIME ==============================
    public static final String DATE_PATTERN = "dd/MM/yyyy HH:mm";
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public static Date toDate(LocalDateTime t) {
        return Date.from(t.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static LocalDateTime toLocalDateTime(Date d) {
        return LocalDateTime.ofInstant(d.toInstant(), ZoneId.systemDefault());
    }


    /**
     * Texto del estado de un secuaz en la tabla y en su ficha.
     */
    public static final String HENCHMAN_ACTIVE_TEXT = "Activo";
    public static final String HENCHMAN_LIQUIDATED_TEXT = "Liquidado";

    /**
     * Devuelve el texto del estado de un secuaz.
     *
     * @param liquidated si el secuaz está liquidado
     * @return {@link #HENCHMAN_LIQUIDATED_TEXT} o {@link #HENCHMAN_ACTIVE_TEXT}
     */
    public static String henchmanStatusText(boolean liquidated) {
        return liquidated ? HENCHMAN_LIQUIDATED_TEXT : HENCHMAN_ACTIVE_TEXT;
    }
}
