package edu.upc.prop.cluster43_2.domain.model;


import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Clase que representa las participaciones del sistema
 *
 * @author Wanghan Marc Cui
 */

public class Participation {
    // Attributes:
    private final Role playedRole;
    private final boolean inRole;
    private final double payout;

    // Relations:
    private final Attempt attempt;
    private final Henchman henchman;

    // ===================================================
    // CONSTRUCTOR
    // ===================================================

    /***
     * Creadora de la clase Participation.
     * @param a Instancia de Attempt en la que participa.
     * @param h Instancia de Henchman que hace la participación.
     * @param r Rol que jugará el Henchman en este Attempt.
     */
    public Participation(Attempt a, Henchman h, Role r, double attemptLoot) {
        this.attempt    = Objects.requireNonNull(a, "Attempt can't be null");
        this.henchman   = Objects.requireNonNull(h, "Henchman can't be null");
        this.playedRole = Objects.requireNonNull(r, "PlayedRole can't be null");
        this.inRole = h.isSpecialistIn(r);
        this.payout = Role.getShare(r)*attemptLoot;
    }

    public Participation(Attempt a, Participation p) {
        this.attempt    = Objects.requireNonNull(a, "Attempt can't be null");
        this.henchman   = p.henchman;
        this.playedRole = p.playedRole;
        this.inRole = p.inRole;
        this.payout = p.payout;
    }

    // ===================================================
    // GETTERS / SETTERS
    // ===================================================
    public boolean isInRole() { return inRole; }

    public Role getPlayedRole() { return this.playedRole; }

    public double getPayout() { return this.payout; }

    public Attempt getAttempt() {
        return attempt;
    }

    public Henchman getHenchman() {
        return henchman;
    }
}

