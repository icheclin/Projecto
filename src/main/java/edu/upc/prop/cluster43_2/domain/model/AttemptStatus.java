package edu.upc.prop.cluster43_2.domain.model;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;

import java.util.Locale;

/**
 * @author  Wanghan marc cui
 */
public enum AttemptStatus {
    PENDING,
    SUCCEEDED,
    FAILED;

    public static AttemptStatus parse(String status) {
        if (status == null) throw new NullPointerException("AttemptStatus can't be null.");

        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            case "PENDING", "PENDIENTE" -> PENDING;
            case "SUCCEEDED", "EXITOSA" -> SUCCEEDED;
            case "FAILED", "FALLIDA" -> FAILED;
            default -> throw new InvalidDataException("Unknown AttemptStatus: " + status);
        };
    }
}
