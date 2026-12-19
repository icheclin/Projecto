package edu.upc.prop.cluster43_2.domain.model;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;

import java.util.Locale;

/**
 * Clase que representa los estados de una mision del sistema.
 * El estado de una mision solo depende de sus prerrequisitos directos y de sus intentos:
 * BLOCKED -> AVAILABLE cuando todos sus prerrequisitos estan COMPLETED (si no esta archivada),
 * AVAILABLE/FAILED -> COMPLETED si un intento tiene exito y AVAILABLE/FAILED -> FAILED si falla.
 *
 * @author Patricio André Rojas Condori
 */
public enum MissionStatus {
    /** Le falta algun prerrequisito por completar */
    BLOCKED,
    /** Se puede intentar */
    AVAILABLE,
    /** Se ha completado con exito */
    COMPLETED,
    /** El ultimo intento ha fallado pero se puede volver a intentar */
    FAILED;

    /**
     * Convierte un texto en un MissionStatus. Acepta el nombre en ingles o en castellano,
     * sin distinguir mayusculas y sin tener en cuenta espacios al principio o al final.
     *
     * @param status texto del estado
     * @return estado correspondiente
     * @throws NullPointerException si status es null
     * @throws InvalidDataException si el texto no corresponde a ningun estado
     */
    public static MissionStatus parse(String status) {
        if (status == null) throw new NullPointerException("MissionStatus can't be null.");

        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            case "BLOCKED", "BLOQUEADA" -> BLOCKED;
            case "AVAILABLE", "DISPONIBLE" -> AVAILABLE;
            case "COMPLETED", "COMPLETADA" -> COMPLETED;
            case "FAILED", "FALLIDA" -> FAILED;
            default -> throw new InvalidDataException("Unknown MissionStatus: " + status);
        };
    }


}
