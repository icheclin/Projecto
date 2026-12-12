package edu.upc.prop.cluster43_2.presentation.controllers;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Map;

public class Constants {
    /**
     * Patron de los numeros sin separador de miles y como mucho 2 decimales.
     */
    static final String NUMBER_PATTERN = "0.##";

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
            "DEFAULT", "Por defecto",
            "LOOT", "Botín");


    /**
     * Crea el formato de los numeros: sin separador de miles y con '.' para los decimales
     * TODO : formato de numeros depende del idioma ?? español 12,99 ingles 12.99
     */
    public static DecimalFormat createNumberFormat() {
        return new DecimalFormat(NUMBER_PATTERN, DecimalFormatSymbols.getInstance(Locale.ROOT));
    }
}
