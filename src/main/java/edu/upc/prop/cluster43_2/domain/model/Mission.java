package edu.upc.prop.cluster43_2.domain.model;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;

import java.math.BigDecimal;
import java.util.*;

/**
 * Clase que representa a las misiones del sistema
 *
 * @author Patricio André Rojas Condori
 */
public class Mission {
    private final String name;
    private double loot;
    private double failureProb;
    private Map<Role, Integer> requiredRoles;
    private boolean archived;
    private MissionStatus status;
    private double impact;
    private final List<Attempt> attempts;

    /**
     * Parte minima del botin que se queda el Don.
     */
    public static final double DON_MIN_SHARE = 0.20;

    /**
     * parte maxima del botin que se puede repartir entre el equipo
     */
    private static final BigDecimal MAX_HENCHMAN_SHARE = BigDecimal.ONE.subtract(BigDecimal.valueOf(DON_MIN_SHARE));

    // ===================================================
    // CONSTRUCTOR
    // ===================================================

    /**
     * Crea una mision sin attempts y no archivada.
     *
     * @param name nombre de la mision, no puede ser null ni vacio
     * @param loot botin de la mision, mayor o igual que 0.0
     * @param failureProb probabilidad de fallo, dentro del rango [0.0, 1.0]
     * @param requiredRoles cantidad de secuaces necesarios por rol; como minimo un DRIVER y el reparto
     *                      del equipo no puede dejar menos de {@link #DON_MIN_SHARE} para el Don
     * @param status estado inicial, solo puede ser AVAILABLE o BLOCKED
     *
     * @throws InvalidDataException si algun dato no es valido o requiredRoles es null
     */
    public Mission(
            String name,
            double loot,
            double failureProb,
            Map<Role, Integer> requiredRoles,
            MissionStatus status
    ) {
        validateName(name);
        validateLoot(loot);
        validateErrorProbability(failureProb);
        validateRequiredRoles(requiredRoles);
        validateInitialStatus(status);

        this.name = name;
        this.loot = loot;
        this.failureProb = failureProb;
        this.requiredRoles = Map.copyOf(requiredRoles);
        this.archived = false;
        this.status = status;
        this.attempts = new ArrayList<>();
        this.impact = loot;
    }

    // ===================================================
    // METODOS PUBLICOS
    // ===================================================

    /**
     * Archiva una mision no completada, no se puede revertir esta operacion.
     *
     * @throws InvalidStateException si la mision esta COMPLETED
     */
    public void archive() {
        ensureNotCompleted();
        this.archived = true;
    }

    /**
     * Intenta desbloquear la mision: pasa a AVAILABLE si todos sus prerrequisitos estan COMPLETED.
     * No hace nada si la mision esta archivada o no esta BLOCKED.
     *
     * @param prerequisites todos los prerrequisitos inmediatos de esta misión
     * @return true si cambia de BLOCKED a AVAILABLE, false en caso contrario
     *
     * @throws InvalidDataException si prerequisites o alguno de sus elementos es null
     */
    public boolean setAvailable(Collection<Mission> prerequisites) {
        if (prerequisites == null) throw new InvalidDataException("Prerequisites can't be null");
        if (archived || status != MissionStatus.BLOCKED) return false;

        for (Mission prerequisite : prerequisites) {
            if (prerequisite == null) throw new InvalidDataException("Prerequisite can't be null");
            if (prerequisite.getStatus() != MissionStatus.COMPLETED) return false;
        }

        status = MissionStatus.AVAILABLE;
        return true;
    }

    /**
     * Funcion para add un attempt.
     * IMPORTANTE: De momento en Mission solo guardamos los attempts ya ejecutados, los
     * pendientes NO forman parte.
     *
     * Aqui mismo se gestiona que el attempt pertenezca a la mision y al mismo tiempo
     * se mantiene un estado de mision coherente: pasa a COMPLETED si el attempt ha tenido exito
     * y a FAILED si ha fallado.
     *
     * @param attempt attempt resuelto a añadir
     *
     * @throws InvalidStateException si la mision no es lanzable
     * @throws InvalidDataException si el attempt es null, no pertenece a esta mision, no tiene el numero
     * siguiente o no esta resuelto
     */
    public void addAttempt(Attempt attempt) {
        if (attempt == null) throw new InvalidDataException("Attempt can't be null");

        if (!isLaunchable(true)) {
            throw new InvalidStateException("Mission cannot receive an attempt because it is not launchable");
        }

        if (attempt.getMission() != this) {
            throw new InvalidDataException("Attempt from another mission");
        }

        if (attempt.getAttemptNumber() != this.attempts.size() + 1) {
            throw new InvalidDataException("Incorrect attempt number");
        }

        AttemptStatus as = attempt.getStatus();
        if (as != AttemptStatus.SUCCEEDED && as != AttemptStatus.FAILED) {
            throw new InvalidDataException("Only resolved attempts can be stored");
        }
        this.attempts.add(attempt);
        this.status = as == AttemptStatus.SUCCEEDED ? MissionStatus.COMPLETED : MissionStatus.FAILED;
    }

    /**
     * Devuelve numero de attempts asociados a esta mision
     *
     * @return numero de attempts totales de la mision
     */
    public int getNumAttempts() {
        return this.attempts.size();
    }

    /**
     * Cuenta y devuelve los attempts fallidos.
     *
     * @return numero de attempt con estado FAILED
     */
    public int getFailureCount() {
        int count = 0;

        for (Attempt attempt : this.attempts) {
            if (attempt.getStatus() == AttemptStatus.FAILED) {
                count++;
            }
        }

        return count;
    }

    /**
     * Devuelve los attempts de esta Mission. Es una vista de solo lectura.
     *
     * @return attempts resueltos, en orden de numero
     */
    public List<Attempt> getAttempts() {
        return Collections.unmodifiableList(this.attempts);
    }

    /**
     * Comprueba si esta Mission esta en un estado valido para ser ejecutada.
     * (No archivada y en AVAILABLE, o tambien en FAILED si includeFailed es true)
     *
     * @param includeFailed si las misiones FAILED cuentan como lanzables
     * @return true si la mision se puede lanzar
     */
    public boolean isLaunchable(boolean includeFailed) {
        return !this.archived
                && (this.status == MissionStatus.AVAILABLE
                || (includeFailed
                && this.status == MissionStatus.FAILED));
    }

    /**
     * Comprueba si la mision se puede lanzar contando tambien las FAILED. Equivale a isLaunchable(true).
     *
     * @return true si la mision no esta archivada y esta AVAILABLE o FAILED
     */
    public boolean isLaunchable() {
        return !this.archived && (this.status == MissionStatus.AVAILABLE || this.status == MissionStatus.FAILED);
    }

    /**
     * Devuelve numero total de secuaces necesarios para la mision.
     *
     * @return num total de secuaces
     */
    public int getHenchmanCount() {
        int total = 0;

        for (Integer count : this.requiredRoles.values()) {
            total += count;
        }

        return total;
    }

    /**
     * Devuelve la parte del botin que se lleva el equipo de secuaces, sumando el share de cada rol.
     *
     * @return fraccion del botin para los secuaces, dentro del rango [0.0, 0.8]
     */
    public double getHenchmanShare() {
        return calculateHenchmanShare(this.requiredRoles).doubleValue();
    }

    /**
     * Devuelve un {@code Map<String, String>} con la informacion de la mision
     *
     * @param prerequisites nombre de las misiones que son prerequisito directo
     * @return mapa con las claves name, loot, failureProb (en %), status, archived, attempts,
     *         requiredRoles y prerequisites
     * @throws InvalidDataException si prerequisites es null
     */
    public Map<String, String> getInfo(List<String> prerequisites) {
        if (prerequisites == null) throw new InvalidDataException("Prerequisites can't be null");
        Map<String, String> info = new LinkedHashMap<>();
        info.put("name", this.getName());
        info.put("loot", Double.toString(this.getLoot()));
        // BigDecimal para evitar ruido de coma flotante (0.07 * 100 = 7.000000000000001)
        info.put("failureProb", BigDecimal.valueOf(this.getFailureProb())
                .multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString());
        info.put("status", this.getStatus().name());
        info.put("archived", Boolean.toString(this.isArchived()));
        info.put("attempts", Integer.toString(this.getNumAttempts()));
        info.put("requiredRoles", new EnumMap<>(this.getRequiredRoles()).toString());
        info.put("prerequisites", prerequisites.toString());
        return info;
    }

    // ===================================================
    // METODOS AUXILIARES / PRIVADOS
    // ===================================================

    /**
     * Lanza excepcion si la mision esta COMPLETED, una mision completada no se puede modificar.
     */
    private void ensureNotCompleted() {
        if (this.status == MissionStatus.COMPLETED) {
            throw new InvalidStateException("Completed mission cannot be modified");
        }
    }

    /**
     * Comprueba que el nombre no es null ni vacio.
     */
    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidDataException("Mission name can't be empty");
        }
    }

    /**
     * Comprueba que la probabilidad esta dentro de [0.0, 1.0].
     */
    private void validateErrorProbability(double p) {
        if (p < 0.0 || 1.0 < p) {
            throw new InvalidDataException("The probability has to be a value between [0.0, 1.0]");
        }
    }

    /**
     * Comprueba que los roles son validos, que hay un conductor y que al Don le queda como minimo DON_MIN_SHARE.
     */
    private void validateRequiredRoles(
            Map<Role, Integer> requiredRoles
    ) {
        if (requiredRoles == null) throw new InvalidDataException("requiredRoles can't be null");

        for (Map.Entry<Role, Integer> entry : requiredRoles.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue() < 0) {
                throw new InvalidDataException("Roles and counts must be valid");
            }
        }

        if (requiredRoles.getOrDefault(Role.DRIVER, 0) < 1) {
            throw new InvalidDataException("At least one DRIVER is required");
        }

        // nuevo fix para evitar errores de redondeo
        BigDecimal share = calculateHenchmanShare(requiredRoles);
        if (share.compareTo(MAX_HENCHMAN_SHARE) > 0) {
            throw new InvalidDataException("The team's share (" + share
                    + ") leaves less than " + DON_MIN_SHARE + " for the Don");
        }
    }

    /**
     * Comprueba que el botin no es negativo.
     */
    private void validateLoot(double loot) {
        if (loot < 0.0) {
            throw new InvalidDataException("Loot has to be greater than or equal to 0.0");
        }
    }

    /**
     * Comprueba que el estado inicial es AVAILABLE o BLOCKED.
     */
    private void validateInitialStatus(MissionStatus status) {
        if (status != MissionStatus.AVAILABLE && status != MissionStatus.BLOCKED) {
            throw new InvalidDataException("Initial status must be AVAILABLE or BLOCKED");
        }
    }

    /**
     * Suma exacta de los shares de los roles.
     */
    private BigDecimal calculateHenchmanShare(Map<Role, Integer> requiredRoles) {
        BigDecimal share = BigDecimal.ZERO;

        for (Map.Entry<Role, Integer> entry : requiredRoles.entrySet()) {
            share = share.add(BigDecimal.valueOf(Role.getShare(entry.getKey()))
                    .multiply(BigDecimal.valueOf(entry.getValue())));
        }

        return share;
    }

    // ===================================================
    // GETTERS / SETTERS
    // ===================================================

    /**
     * @return nombre de la mision
     */
    public String getName() {
        return this.name;
    }

    /**
     * @return botin de la mision
     */
    public double getLoot() {
        return this.loot;
    }

    /**
     * @return impacto de la mision (su botin mas el de las misiones que desbloquea)
     */
    public double getImpact() {
        return this.impact;
    }

    /**
     * Guarda el impacto ya calculado por MissionController.
     *
     * @param impact nuevo impacto
     */
    public void setImpact(double impact) {
        this.impact = impact;
    }

    /**
     * Cambia el botin de la mision.
     * Sin uso: modificar misiones no esta implementado.
     *
     * @param loot nuevo botin, mayor o igual que 0.0
     * @throws InvalidStateException si la mision esta COMPLETED
     * @throws InvalidDataException si loot es negativo
     */
    public void setLoot(double loot) {
        ensureNotCompleted();
        validateLoot(loot);
        this.loot = loot;
    }

    /**
     * @return probabilidad de fallo, dentro del rango [0.0, 1.0]
     */
    public double getFailureProb() {
        return this.failureProb;
    }

    /**
     * Cambia la probabilidad de fallo de la mision.
     * Sin uso: modificar misiones no esta implementado.
     *
     * @param p nueva probabilidad, dentro del rango [0.0, 1.0]
     * @throws InvalidStateException si la mision esta COMPLETED
     * @throws InvalidDataException si p esta fuera del rango
     */
    public void setFailureProb(double p) {
        ensureNotCompleted();
        validateErrorProbability(p);
        this.failureProb = p;
    }

    /**
     * @return true si la mision esta archivada
     */
    public boolean isArchived() {
        return this.archived;
    }

    /**
     * @return estado actual de la mision
     */
    public MissionStatus getStatus() {
        return this.status;
    }

    /**
     * @return cantidad de secuaces necesarios por rol
     */
    public Map<Role, Integer> getRequiredRoles() {
        return this.requiredRoles;
    }

    /**
     * Cambia el equipo necesario para la mision.
     * Sin uso: modificar misiones no esta implementado.
     *
     * @param requiredRoles cantidad de secuaces necesarios por rol; como minimo un DRIVER y el reparto
     *                      del equipo no puede dejar menos de {@link #DON_MIN_SHARE} para el Don
     * @throws InvalidStateException si la mision esta COMPLETED
     * @throws InvalidDataException si algun rol o cantidad no es valido, o requiredRoles es null
     */
    public void setRequiredRoles(Map<Role, Integer> requiredRoles) {
        ensureNotCompleted();
        validateRequiredRoles(requiredRoles);
        this.requiredRoles = Map.copyOf(requiredRoles);
    }

}