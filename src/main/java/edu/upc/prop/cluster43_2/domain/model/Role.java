package edu.upc.prop.cluster43_2.domain.model;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;

import java.util.Locale;

/**
 * @author Wanghan Marc Cui
 */
public enum Role {
    DRIVER,
    GUNNER,
    HACKER,
    LOCKPICKER,
    NEGOTIATOR;

    public static double getShare(Role role) {
        if (role == null) throw new NullPointerException("Role can't be null.");
        return switch (role) {
            case DRIVER -> 0.15;
            case GUNNER -> 0.2;
            case HACKER -> 0.03;
            case LOCKPICKER -> 0.05;
            case NEGOTIATOR -> 0.1;
        };
    }

    public static Role parse(String role) {
        if (role == null) throw new NullPointerException("Role can't be null.");

        return switch (role.toUpperCase(Locale.ROOT)) {
            case "DRIVER", "CONDUCTOR" -> DRIVER;
            case "GUNNER", "ASALTO" -> GUNNER;
            case "HACKER" -> HACKER;
            case "LOCKPICKER", "CERRAJERO" -> LOCKPICKER;
            case "NEGOTIATOR", "NEGOCIADOR" -> NEGOTIATOR;
            default -> throw new InvalidDataException("Unknown Role: " + role);
        };
    }
}
