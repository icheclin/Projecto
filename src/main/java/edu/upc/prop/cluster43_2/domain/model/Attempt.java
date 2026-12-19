package edu.upc.prop.cluster43_2.domain.model;

import java.time.LocalDateTime;
import java.util.*;
import edu.upc.prop.cluster43_2.domain.exceptions.*;

/**
 * Clase que representa a los intentos de las misiones.
 *
 * @author Wanghan Marc Cui
 */
public class Attempt {
    // Attributes:
    private final int attemptNumber;
    private AttemptStatus status;
    private boolean isSuccessful;
    private double loot;
    private double donShare;
    private LocalDateTime timeStamp;

    // Auxiliary:
    private final Map<Henchman, Role> assignments;
    private final EnumMap<Role, Integer> remainingAssignments;

    // Relations:
    private final Mission mission;
    private final ArrayList<Participation> participation;

    // ===================================================
    // CONSTRUCTOR
    // ===================================================

    /**
     * Constructor basico de attempt.
     *
     * @param m misión de la cual se hace el intento
     * @throws NullPointerException si m es null
     */
    public Attempt(Mission m) {
        this.mission = Objects.requireNonNull(m, "Attempt's mission can't be null.");
        this.attemptNumber = m.getNumAttempts()+1;
        this.status = AttemptStatus.PENDING;
        this.assignments = new HashMap<>();
        this.remainingAssignments = new EnumMap<>(Role.class);
        this.remainingAssignments.putAll(m.getRequiredRoles());
        this.participation = new ArrayList<>();
    }

    /**
     * Constructor completo de attempt.
     *
     * @param mission misión de la cual se hace el intento.
     * @param attemptNumber numero del intento, empezando por 1.
     * @param status estado del intento, del tipo AttemptStatus.
     * @param assignments asignaciones realizadas del intento, debe ser completa si status no es Pending.
     * @param isSuccessful booleano que indica si el intento és exitoso.
     * @param loot botín ganado en el intento.
     * @param donShare parte del botín que se va para el Don.
     * @param timeStamp el instante de tiempo en el que se ha resuelto el intento.
     * @throws NullPointerException Si alguno de los parámetros es null.
     * @throws InvalidDataException Si se incumple alguna regla del attempt.
     */
    public Attempt(
            Mission mission,
            int attemptNumber,
            AttemptStatus status,
            Map<Henchman, Role> assignments,
            boolean isSuccessful,
            double loot,
            double donShare,
            LocalDateTime timeStamp
    ) {
        // 1. Validamos los parámetros.
        Objects.requireNonNull(mission, "Attempt's mission can't be null.");
        Objects.requireNonNull(status, "Attempt's status can't be null.");
        Objects.requireNonNull(assignments, "Attempt's assignments can't be null.");
        if (status != AttemptStatus.PENDING) Objects.requireNonNull(timeStamp, "Resolved attempt's timeStamp can't be null.");
        if (attemptNumber < 1) throw new InvalidDataException("Attempt's number must be at least 1.");
        if (!Double.isFinite(loot) || loot < 0) throw new InvalidDataException("Attempt's loot can't be negative or infinite.");
        if (!Double.isFinite(donShare) || donShare < 0) throw new InvalidDataException("Attempt's donShare can't be negative or infinite.");

        // 2. Comprobamos la coherencia de los datos.
        if (status == AttemptStatus.SUCCEEDED && !isSuccessful)
            throw new InvalidDataException("Succeeded attempts must be successful.");
        if (status != AttemptStatus.SUCCEEDED && isSuccessful)
            throw new InvalidDataException("Only succeeded attempts can be successful.");
        if (!isSuccessful && (loot != 0 || donShare != 0))
            throw new InvalidDataException("Only successful attempts can have loot.");

        // 3. Reconstruimos las asignaciones.
        EnumMap<Role, Integer> remaining = new EnumMap<>(Role.class);
        remaining.putAll(mission.getRequiredRoles());
        Map<Henchman, Role> assig = new HashMap<>();
        for (Map.Entry<Henchman, Role> a : assignments.entrySet()) {
            Henchman h = Objects.requireNonNull(a.getKey(), "Assigned Henchman can't be null.");
            Role r = Objects.requireNonNull(a.getValue(), "Assigned Role can't be null.");
            if (remaining.getOrDefault(r, 0) <= 0)
                throw new InvalidDataException("All roles " + r + " are already assigned or not required, select another role.");
            remaining.put(r, remaining.get(r)-1);
            assig.put(h,r);
        }

        // 4. Tratamos los attempts ya resueltos.
        // 4.1 Comprobamos que el equipo esté completo.
        if (status != AttemptStatus.PENDING) {
            for (Map.Entry<Role, Integer> r : remaining.entrySet()) {
                if (r.getValue() > 0)
                    throw new InvalidDataException("A resolver attempt must have a fully assigned team.");
            }
        }

        // 4.2 Creamos las asignaciones
        ArrayList<Participation> parts = new ArrayList<>();
        if (status != AttemptStatus.PENDING) {
            for (Map.Entry<Henchman, Role> a : assignments.entrySet()) {
                parts.add(new Participation(this, a.getKey(), a.getValue(), loot));
            }
        }

        // 5. Asignamos los atributos.
        this.mission = mission;
        this.attemptNumber = attemptNumber;
        this.status = status;
        this.isSuccessful = isSuccessful;
        this.loot = loot;
        this.donShare = donShare;
        this.assignments = assig;
        this.remainingAssignments = remaining;
        this.participation = parts;
        this.timeStamp = timeStamp;
    }

    // ===================================================
    // METODOS
    // ===================================================

    /**
     * Añade una asignación del henchman h a la posición del rol r del attempt.
     * Pre:
     * - El attempt está en status PENDING
     * - h y r no deben de ser null.
     * @param h El henchman a asignar en el attempt
     * @param r El rol al que se quiere asignar el henchman
     * @throws NullPointerException si h o r son null.
     * @throws InvalidStateException si el intento no está PENDING o si h está liquidado
     * @throws AlreadyExistsException si h ya está asignado en este intento
     * @throws InvalidDataException si no quedan plazas libres del rol r o la misión no lo necesita
     */
    public void assign(Henchman h, Role r) {
        // Excepciones:
        if (this.status != AttemptStatus.PENDING) throw new InvalidStateException("Can't assign as this attempt isn't pending");

        Objects.requireNonNull(r, "Assigned Role can't be null.");
        Objects.requireNonNull(h, "Assigned Henchman can't be null.");

        // Comprobar si h ya ha sido asignado a esta misión:
        if (assignments.containsKey(h)) throw new AlreadyExistsException("Henchman h is already assigned to this attempt");
        // Comprovar si h ha sido liquidado:
        if (h.isLiquidated()) throw new InvalidStateException("Henchman h is liquidated, and thus can't be assigned.");
        // Comprobar si quedan plazas disponibles de ese rol.
        if (remainingAssignments.getOrDefault(r, 0) <= 0) throw new InvalidDataException("All roles " + r + " are already assigned or not required, select another role.");

        // Si quedan, se hace el assign.
        assignments.put(h,r);
        remainingAssignments.put(r, remainingAssignments.get(r) - 1);
    }

    /**
     * Quita una asignación del henchman h del attempt.
     * Pre:
     * - El attempt está en status PENDING
     * - h no deben de ser null.
     * - h debe estar asignado en el attempt
     * @param h El henchman a desasignar en el attempt
     * @throws NullPointerException si h es null
     * @throws InvalidStateException si el intento no está PENDING
     * @throws NotFoundException si h no está asignado en este intento
     */
    public void unassign(Henchman h) {
        if (h == null) throw new NullPointerException("The Henchman to unassign can't be null.");
        if (this.status != AttemptStatus.PENDING) throw new InvalidStateException("Can't assign as this attempt isn't pending");
        // 1. Intentamos des asignar el henchman h de la asignación.
        // 2. Si no estaba asignado, lanzamos una excepción.

        Role r = assignments.remove(h);
        if (r == null) throw new NotFoundException("The henchman to unassign isn't assigned in this attempt");

        this.remainingAssignments.put(r, this.remainingAssignments.get(r)+1);
    }

    /**
     * Devuelve la cantidad de Henchman asignados a su rol original en este attempt.
     * @return la cantidad de henchman en asignados a su rol original en este attempt.
     */
    public int countInRole() {
        int count = 0;
        for(Map.Entry<Henchman, Role> entry : assignments.entrySet()) {
            if (entry.getKey().isSpecialistIn(entry.getValue())) count++;
        }
        return count;
    }

    /**
     * Devuelve la probabilidad de éxito de del intento. La fórmula de esta probabilidad es:
     * Proporción de secuaces asignados a en su rol * 1- probabilidad de fallo de la misión.
     * @return Probabilidad de tener éxito en este attempt.
     */
    public double successProbability() {
        return ((double) countInRole() / this.mission.getHenchmanCount()) * (1-this.mission.getFailureProb());
    }

    /**
     * Comprueba si la asignación actual del attempt es válida.
     * @return true si todos los roles necesarios han sido asignados, false en caso contrario.
     */
    public boolean isValid() {
        for (int v : this.remainingAssignments.values()) {
            if (v > 0) return false;
        }
        return true;
    }

    /**
     * Resuelve el intento: decide con rng si tiene éxito, calcula el botín y el reparto del Don, crea las
     * participaciones, suma las ganancias a cada secuaz y añade el intento a su misión.
     *
     * @param rng El randomizer que utilizamos para lanzar la moneda de si es exitoso o no.
     * @param timeStamp fecha y hora en que se resuelve el intento.
     * @return true si tiene éxito, false en caso contrario.
     * @throws NullPointerException si rng o timeStamp son null
     * @throws InvalidStateException si el intento no está PENDING, la asignación no está completa, la misión no es
     *                               lanzable o no es el siguiente intento a resolver de la misión
     * @throws InvalidDataException si el pago calculado para algún secuaz no es válido
     */
    public boolean resolve(Random rng, LocalDateTime timeStamp) {
        // 1. Validamos todas las variables possibles.
        Objects.requireNonNull(rng, "In resolve, Rng can't be null.");
        Objects.requireNonNull(timeStamp, "Attempt's resolution timestamp can't be null");
        if (this.status != AttemptStatus.PENDING)
            throw new InvalidStateException("Can't resolve as this attempt isn't pending");
        if (!this.isValid())
            throw new InvalidStateException("Can't resolve as the assignment isn't complete");
        if (!this.mission.isLaunchable())
            throw new InvalidStateException("Can't resolve as this attempt's mission can't be launched");
        if (this.attemptNumber != this.mission.getNumAttempts() + 1)
            throw new InvalidStateException("Attempts must be resolved in order");

        // 2. Calculamos todos los valores.
        boolean success = rng.nextDouble() < this.successProbability();
        double newLoot, newDonShare;
        if (success) {
            newLoot = this.mission.getLoot();
            newDonShare = newLoot * (1.0 - this.mission.getHenchmanShare());
        } else {
            newLoot = 0.0;
            newDonShare = 0.0;
        }

        List<Participation> newParticipation = new ArrayList<>();
        for (Map.Entry<Henchman, Role> entry : this.assignments.entrySet()) {
            Participation p = new Participation(this, entry.getKey(), entry.getValue(), newLoot);
            double payout = p.getPayout();
            if (!Double.isFinite(payout) || payout < 0)
                throw new InvalidDataException("Invalid payout for henchman " + entry.getKey().getName());
            newParticipation.add(p);
        }

        // 3. Asignamos los valores a sus variables.
        this.isSuccessful = success;
        this.loot = newLoot;
        this.donShare = newDonShare;
        this.status = success ? AttemptStatus.SUCCEEDED : AttemptStatus.FAILED;
        this.timeStamp = timeStamp;

        for (Participation p : newParticipation) {
            p.getHenchman().addParticipation(p);
            p.getHenchman().addEarnings(p.getPayout());
            this.participation.add(p);
        }

        this.mission.addAttempt(this);

        return success;
    }

    // ===================================================
    // GETTERS / SETTERS
    // ===================================================

    /**
     * @return número del intento, empezando por 1
     */
    public int getAttemptNumber() { return this.attemptNumber; }

    /**
     * @return estado del intento
     */
    public AttemptStatus getStatus() {
        return status;
    }

    /**
     * @return fecha y hora en que se resolvió
     * @throws InvalidStateException si el intento está pendiente
     */
    public LocalDateTime getTimeStamp() {
        if (this.status == AttemptStatus.PENDING)
            throw new InvalidStateException("El Attempt aun no se ha resuelto y se ha intentado obtener su timestamp.");
        return timeStamp;
    }

    /**
     * @return true si ha tenido éxito
     * @throws InvalidStateException si el intento está pendiente
     */
    public boolean getIsSuccessful() {
        if (this.status == AttemptStatus.PENDING)
            throw new InvalidStateException("El Attempt aun no se ha resuelto y se ha intentado obtener isSuccessful.");
        return this.isSuccessful;
    }

    /**
     * @return botín obtenido
     * @throws InvalidStateException si el intento está pendiente
     */
    public double getLoot() {
        if (this.status == AttemptStatus.PENDING)
            throw new InvalidStateException("El Attempt aun no se ha resuelto y se ha intentado obtener loot.");
        return this.loot;
    }

    /**
     * @return parte del botín que se queda el Don
     * @throws InvalidStateException si el intento está pendiente
     */
    public double getDonShare() {
        if (this.status == AttemptStatus.PENDING)
            throw new InvalidStateException("El Attempt aun no se ha resuelto y se ha intentado obtener donShare.");
        return this.donShare;
    }

    /**
     * @return secuaces asignados
     */
    public List<Henchman> getParticipants() {
        return assignments.keySet().stream().toList();
    }

    /**
     * @return asignaciones de cada secuaz a su rol, no modificable
     */
    public Map<Henchman, Role> getAssignments() {
        return Collections.unmodifiableMap(assignments);
    }

    /**
     * @return plazas libres de cada rol, no modificable
     */
    public Map<Role, Integer> getRemainingAssignments() {
        return Collections.unmodifiableMap(remainingAssignments);
    }

    /**
     * @return participaciones del intento, no modificable
     * @throws InvalidStateException si el intento está pendiente
     */
    public List<Participation> getParticipation() {
        if (this.status == AttemptStatus.PENDING)
            throw new InvalidStateException("El Attempt aun no se ha resuelto y se ha intentado obtener participation.");
        return Collections.unmodifiableList(participation);
    }

    /**
     * @return misión del intento
     */
    public Mission getMission() {
        return mission;
    }

    /**
     * @return descripción del intento con sus asignaciones
     */
    public String toString() {
        StringBuilder s= new StringBuilder();
        s.append("Attempt: Mission = ").append(mission.getName()).append(", Number = ").append(attemptNumber).append(", Status = ").append(status.toString()).append(", Assignments = {");
        for (Henchman h : assignments.keySet()){
            s.append("\r\n").append(h.getName()).append(" ").append(assignments.get(h).toString());
        }
        s.append("\r\n}");
        return s.toString();
    }
}