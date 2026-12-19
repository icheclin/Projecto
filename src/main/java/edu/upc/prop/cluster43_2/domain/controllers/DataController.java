package edu.upc.prop.cluster43_2.domain.controllers;

import edu.upc.prop.cluster43_2.domain.exceptions.DomainException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.model.*;
import edu.upc.prop.cluster43_2.persistence.FileData;
import edu.upc.prop.cluster43_2.persistence.FileData.AttemptData;
import edu.upc.prop.cluster43_2.persistence.FileData.HenchmanData;
import edu.upc.prop.cluster43_2.persistence.FileData.MissionData;
import edu.upc.prop.cluster43_2.persistence.FileData.RoundData;
import edu.upc.prop.cluster43_2.persistence.PersistenceController;
import edu.upc.prop.cluster43_2.persistence.PersistenceException;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Controlador de dominio para guardar/cargar el estado del sistema.
 * Este controlador comprueba que el estado es coherente y reconstruye
 * el dominio a partir de los datos usando los controladores especificos que toquen.
 * La carga solo se hace al arrancar la aplicacion.
 *
 * @author Patricio André Rojas Condori
 */
public class DataController {
    private final HenchmanController sc;
    private final MissionController mc;
    private final HeistController hc;
    private final PersistenceController pc = new PersistenceController();

    /**
     * Crea el controlador sobre los controladores de dominio del sistema.
     *
     * @param sc HenchmanController
     * @param mc MissionController
     * @param hc HeistController
     */
    public DataController(HenchmanController sc, MissionController mc, HeistController hc) {
        this.sc = sc;
        this.mc = mc;
        this.hc = hc;
    }

    /**
     * Guarda el estado del sistema (pensado para ejecutarse al cerrar la aplicacion).
     *
     * @throws InvalidStateException si el historial es incoherente, no se guarda nada
     * @throws PersistenceException si no se puede crear la carpeta o escribir algun fichero
     */
    public void save() {
        checkHistoryConsistency();
        pc.save(sc.getHenchmen(), mc.getGraph(), hc.getHistory());
    }

    /**
     * Carga el estado guardado (pensado para ejecutarse al abrir la aplicacion).
     * Si no hay ficheros guardados el sistema queda vacio o si falta algun fichero esa parte queda vacia.
     *
     * @throws PersistenceException si algun fichero no se puede leer o tiene un formato incorrecto
     * @throws DomainException si los datos guardados no cumplen las reglas del dominio
     */
    public void load() {
        // La persistencia lee y valida el formato de los ficheros antes de tocar domain
        FileData data = pc.load();
        restoreHenchmen(data.henchmen());
        restoreMissions(data.missions());
        restoreHistory(data.rounds());
        // una mision archivada ya no acepta intentos por eso se tiene que archvar al final
        restoreArchived(data.missions());
    }

    /**
     * Da de alta los henchman.
     */
    private void restoreHenchmen(List<HenchmanData> henchmen) {
        for (HenchmanData h : henchmen) {
            try {
                sc.hireHenchman(h.name(), h.specialty(), h.age(), h.phone());
                if (h.balance() != 0) sc.getHenchman(h.name()).addEarnings(h.balance());
                if (h.liquidated()) sc.liquidateHenchman(h.name());
            } catch (RuntimeException e) {
                throw invalidData("henchman " + h.name(), e);
            }
        }
    }

    /**
     * Crea las misiones guardadas con sus dependencias, cada una despues de sus prerrequisitos.
     */
    private void restoreMissions(List<MissionData> missions) {
        for (MissionData m : topologicalOrder(missions)) {
            try {
                mc.restoreMission(m.name(), m.loot(), m.failureProb(), m.requiredRoles(), m.prerequisites(),
                        m.impact());
            } catch (RuntimeException e) {
                throw invalidData("mission" + m.name() , e);
            }
        }
    }

    /**
     * Reconstruye el historial de rondas en orden cronologico.
     */
    private void restoreHistory(List<RoundData> rounds) {
        for (RoundData r : rounds) {
            List<Attempt> attempts = new ArrayList<>();
            for (AttemptData a : r.attempts()) {
                try {
                    attempts.add(restoreAttempt(a, r.timestamp()));
                } catch (RuntimeException e) {
                    throw invalidData("round " + r.number() + ", attempt " + a.number()
                            + " of mission " + a.mission(), e);
                }
            }
            try {
                hc.getHistory().add(new Round(r.number(), attempts, r.timestamp()));
            } catch (RuntimeException e) {
                throw invalidData("round " + r.number(), e);
            }
        }

        if (hc.getHistory().size() != rounds.size()) {
            throw new InvalidStateException("The saved rounds could not be added to the history");
        }
    }

    /**
     * Reconstruye un intento resuelto y lo enlaza con su mision y sus henchman.
     *
     * @param data informacion de los attempts
     * @param date fecha y hora de ejecucion de los attempts
     * @return el intento reconstruido
     * @throws RuntimeException si los datos no son validos o el dominio falla
     */
    private Attempt restoreAttempt(AttemptData data, LocalDateTime date) {
        Mission mission = mc.getMission(data.mission());
        AttemptStatus status = AttemptStatus.parse(data.status());
        if (status == AttemptStatus.PENDING) {
            throw new InvalidDataException("Only resolved attempts can be stored but found PENDING");
        }

        Map<Henchman, Role> assignments = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : data.assignments().entrySet()) {
            assignments.put(sc.getHenchman(e.getKey()), Role.parse(e.getValue()));
        }

        boolean succeeded = status == AttemptStatus.SUCCEEDED;
        Attempt attempt = new Attempt(mission, data.number(), status, assignments, succeeded,
                data.loot(), data.donShare(), date);

        mission.addAttempt(attempt);
        if (succeeded) mc.updateDependents(mission.getName());

        for (Participation p : attempt.getParticipation()) {
            p.getHenchman().addParticipation(p);
        }
        return attempt;
    }

    /**
     * Archiva las misiones que estaban archivadas al guardar
     */
    private void restoreArchived(List<MissionData> missions) {
        for (MissionData m : missions) {
            if (!m.archived()) continue;
            try {
                mc.restoreArchived(m.name());
            } catch (RuntimeException e) {
                throw invalidData("mission " + m.name(), e);
            }
        }
    }

    /**
     * Ordena las misiones de forma que cada una aparezca despues de todos sus prerrequisitos.
     * Comprueba que no hay nombres repetidos, que los prerrequisitos existen
     * y que no hay ciclos.
     *
     * @param missions misiones en el orden del fichero
     * @return las misiones en orden topologico
     * @throws DomainException si hay un nombre repetido, un prerrequisito inexistente o un ciclo
     */
    private static List<MissionData> topologicalOrder(List<MissionData> missions) {
        Map<String, MissionData> byName = new LinkedHashMap<>();
        for (MissionData m : missions) {
            if (byName.putIfAbsent(m.name(), m) != null) {
                throw invalidData("mission " + m.name(), "the name is repeated");
            }
        }

        // por cada mision cuantos prerrequisitos quedan por crear, y de cuales es prerrequisito
        Map<String, Integer> pending = new LinkedHashMap<>();
        Map<String, List<String>> dependents = new HashMap<>();
        for (MissionData m : byName.values()) {
            pending.put(m.name(), m.prerequisites().size());
            for (String prereq : m.prerequisites()) {
                if (!byName.containsKey(prereq)) {
                    throw invalidData("mission " + m.name(), "requires unknown mission " + prereq);
                }
                dependents.computeIfAbsent(prereq, k -> new ArrayList<>()).add(m.name());
            }
        }

        Deque<String> ready = new ArrayDeque<>();
        for (Map.Entry<String, Integer> e : pending.entrySet()) {
            if (e.getValue() == 0) ready.add(e.getKey());
        }

        List<MissionData> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            String name = ready.poll();
            order.add(byName.get(name));
            for (String dep : dependents.getOrDefault(name, List.of())) {
                int remaining = pending.get(dep) - 1;
                pending.put(dep, remaining);
                if (remaining == 0) ready.add(dep);
            }
        }

        if (order.size() != byName.size()) {
            throw invalidData("missions", "the dependencies contain a cycle");
        }
        return order;
    }

    /**
     * Comprueba que el historial se puede guardar y volver a cargar. Rondas con num en [1,....,n]
     *
     * @throws InvalidStateException si el historial es incoherente
     */
    private void checkHistoryConsistency() {
        List<Round> history = hc.getHistory();
        Set<Attempt> inHistory = new HashSet<>();

        for (int i = 0; i < history.size(); i++) {
            Round r = history.get(i);
            if (r.getNumber() != i + 1) {
                throw inconsistent("round at position " + (i + 1) + " has number " + r.getNumber());
            }
            if (r.getAttempts().isEmpty()) {
                throw inconsistent("round " + r.getNumber() + " has no attempts");
            }
            for (Attempt a : r.getAttempts()) {
                if (!inHistory.add(a)) {
                    throw inconsistent("an attempt of mission '" + a.getMission().getName() + "' appears twice");
                }
            }
        }

        Set<Attempt> inMissions = new HashSet<>(mc.getAllAttempts());
        if (!inHistory.equals(inMissions)) {
            throw inconsistent("the round history and the mission are diffrent ("
                    + inHistory.size() + " -different than- " + inMissions.size() + " attempts)");
        }
    }

    /**
     * Error de datos guardados no validos, con la excepcion original como causa.
     */
    private static DomainException invalidData(String where, RuntimeException cause) {
        return new DomainException("Invalid saved data, " + where + ": " + cause.getMessage(), cause);
    }

    /**
     * Error de datos guardados no validos, con el motivo.
     */
    private static DomainException invalidData(String where, String reason) {
        return new DomainException("Invalid saved data, " + where + ": " + reason);
    }

    /**
     * Error al guardar porque el historial de golpes no es coherente.
     */
    private static InvalidStateException inconsistent(String reason) {
        return new InvalidStateException("Not saved, the heist history is inconsistent: " + reason);
    }
}
