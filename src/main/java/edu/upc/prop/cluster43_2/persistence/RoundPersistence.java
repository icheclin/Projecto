package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import edu.upc.prop.cluster43_2.domain.controllers.HeistController;
import edu.upc.prop.cluster43_2.domain.controllers.HenchmanController;
import edu.upc.prop.cluster43_2.domain.controllers.MissionController;
import edu.upc.prop.cluster43_2.domain.model.*;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

import static edu.upc.prop.cluster43_2.persistence.JsonFields.*;

/**
 * Conversion entre el historial de rondas con sus intentos y su representacion en JSON.
 * Las participaciones se derivan de {@code assignments} y {@code loot}
 *
 * @author Patricio Andre Rojas Condori
 */
class RoundPersistence {
    static final String ROUNDS_FILE = "rounds.json";
    static final String ATTEMPTS_FILE = "attempts.json";

    private static final String NUMBER = "number";
    private static final String TIMESTAMP = "timestamp";

    private static final String ROUND = "round";
    private static final String MISSION = "mission";
    private static final String STATUS = "status";
    private static final String LOOT = "loot";
    private static final String DON_SHARE = "donShare";
    private static final String ASSIGNMENTS = "assignments";
    private static final String HENCHMAN = "henchman";
    private static final String ROLE = "role";

    /**
     * Comprueba que el historial se puede guardar y volver a cargar
     *
     * @param hc heistcontroller
     * @param mc missioncontroller
     * @throws PersistenceException si el historial es incoherente; en ese caso no se debe guardar nada
     */
    public void checkConsistency(HeistController hc, MissionController mc) {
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
        inMissions.addAll(mc.getAllAttempts());
        if (!inHistory.equals(inMissions)) {
            throw inconsistent("the round history and the mission attempts do not match ("
                    + inHistory.size() + " -different than- " + inMissions.size() + " attempts)");
        }
    }

    /**
     * Convierte las rondas del historial a JSON
     *
     * @param hc heistcontroller
     * @return array con una entrada por ronda
     */
    public JsonArray roundsToJson(HeistController hc) {
        JsonArray array = new JsonArray();
        for (Round r : hc.getHistory()) {
            JsonObject obj = new JsonObject();
            obj.addProperty(NUMBER, r.getNumber());
            obj.addProperty(TIMESTAMP, r.getTimeStamp().toString());
            array.add(obj);
        }
        return array;
    }

    /**
     * Convierte los intentos del historial a JSON, en el orden en que se resolvieron.
     *
     * @param hc controlador de golpes
     * @return array con una entrada por intento
     */
    public JsonArray attemptsToJson(HeistController hc) {
        JsonArray array = new JsonArray();
        for (Round r : hc.getHistory()) {
            for (Attempt a : r.getAttempts()) {
                JsonObject obj = new JsonObject();
                obj.addProperty(ROUND, r.getNumber());
                obj.addProperty(MISSION, a.getMission().getName());
                obj.addProperty(NUMBER, a.getAttemptNumber());
                obj.addProperty(STATUS, a.getStatus().name());
                obj.addProperty(LOOT, a.getLoot());
                obj.addProperty(DON_SHARE, a.getDonShare());

                // Ordenadas por nombre, asi el fichero no cambia si el estado no cambia.
                List<Map.Entry<Henchman, Role>> sorted = new ArrayList<>(a.getAssignments().entrySet());
                sorted.sort(Comparator.comparing(e -> e.getKey().getName()));

                JsonArray assignments = new JsonArray();
                for (Map.Entry<Henchman, Role> e : sorted) {
                    JsonObject as = new JsonObject();
                    as.addProperty(HENCHMAN, e.getKey().getName());
                    as.addProperty(ROLE, e.getValue().name());
                    assignments.add(as);
                }
                obj.add(ASSIGNMENTS, assignments);
                array.add(obj);
            }
        }
        return array;
    }

    /**
     * Reconstruye el historial de rondas con sus intentos, en orden cronologico:
     * crea cada intento, lo añade a su mision (que actualiza su estado), desbloquea las
     * misiones dependientes si ha tenido exito y registra las participaciones en los secuaces.

     * PREE : Los secuaces y las misiones han de estar YA restaurados, ninguna mision esta archivada
     * todavia y el historial esta vacio.
     *
     * @param rounds rondas leidas de {@value #ROUNDS_FILE}
     * @param roundsFile ruta de {@value #ROUNDS_FILE}, para los mensajes de error
     * @param attempts intentos leidos de {@value #ATTEMPTS_FILE}
     * @param attemptsFile ruta de {@value #ATTEMPTS_FILE}, para los mensajes de error
     * @param sc henchmancontroller
     * @param mc missioncontroller
     * @param hc heistcontroller
     * @throws PersistenceException si algun fichero tiene entradas erroneas o el dominio
     * rechaza algun intento
     */
    public void restore(JsonArray rounds, Path roundsFile, JsonArray attempts, Path attemptsFile,
                        HenchmanController sc, MissionController mc, HeistController hc) {
        List<LocalDateTime> timestamps = readRounds(rounds, roundsFile);
        List<List<JsonObject>> attemptsByRound = groupAttempts(attempts, attemptsFile, timestamps.size());

        int index = 0;
        for (int r = 0; r < timestamps.size(); r++) {
            int roundNumber = r + 1;
            List<Attempt> roundAttempts = new ArrayList<>();
            for (JsonObject obj : attemptsByRound.get(r)) {
                index++;
                try {
                    roundAttempts.add(restoreAttempt(obj, sc, mc));
                } catch (RuntimeException e) {
                    throw new PersistenceException(attemptsFile, "entry " + index
                            + " (round " + roundNumber + "): " + e.getMessage(), e);
                }
            }
            try {
                hc.getHistory().add(newRound(roundNumber, roundAttempts, timestamps.get(r)));
            } catch (RuntimeException e) {
                throw new PersistenceException(roundsFile, "round " + roundNumber + ": " + e.getMessage(), e);
            }
        }

        if (hc.getHistory().size() != timestamps.size()) {
            throw new PersistenceException(roundsFile, "the rounds could not be added to the history");
        }
    }

    /**
     * Crea una ronda con su fecha original.
     */
    private static Round newRound(int number, List<Attempt> attempts, LocalDateTime timeStamp) {
        return new Round(number, attempts, timeStamp);
    }

    /**
     * Lee las rondas y comprueba que estan numeradas 1..n en orden.
     *
     * @return la fecha de cada ronda, la posicion i es la ronda i+1
     */
    private List<LocalDateTime> readRounds(JsonArray rounds, Path file) {
        List<LocalDateTime> timestamps = new ArrayList<>();
        for (int i = 0; i < rounds.size(); i++) {
            try {
                JsonObject obj = asObject(rounds.get(i));
                int number = requireInt(obj, NUMBER);
                if (number != i + 1) {
                    throw new IllegalArgumentException("expected round number " + (i + 1) + " but found " + number);
                }
                timestamps.add(LocalDateTime.parse(requireString(obj, TIMESTAMP)));
            } catch (DateTimeParseException e) {
                throw new PersistenceException(file, "entry " + (i + 1) + ": field '" + TIMESTAMP
                        + "' must be an ISO-8601 date-time", e);
            } catch (RuntimeException e) {
                throw new PersistenceException(file, "entry " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return timestamps;
    }

    /**
     * Agrupa los intentos por ronda, manteniendo el orden del fichero dentro de cada ronda,
     * y comprueba que cada intento es de una ronda existente y que ninguna ronda queda vacia.
     *
     * @return la lista de intentos de cada ronda, el numero de ronda empieza en el 1
     */
    private List<List<JsonObject>> groupAttempts(JsonArray attempts, Path file, int numRounds) {
        List<List<JsonObject>> byRound = new ArrayList<>();
        for (int r = 0; r < numRounds; r++) byRound.add(new ArrayList<>());

        for (int i = 0; i < attempts.size(); i++) {
            try {
                JsonObject obj = asObject(attempts.get(i));
                int round = requireInt(obj, ROUND);
                if (round < 1 || round > numRounds) {
                    throw new IllegalArgumentException("round " + round + " does not exist in " + ROUNDS_FILE);
                }
                byRound.get(round - 1).add(obj);
            } catch (RuntimeException e) {
                throw new PersistenceException(file, "entry " + (i + 1) + ": " + e.getMessage(), e);
            }
        }

        for (int r = 0; r < numRounds; r++) {
            if (byRound.get(r).isEmpty()) {
                throw new PersistenceException(file, "round " + (r + 1) + " has no attempts");
            }
        }
        return byRound;
    }

    /**
     * Reconstruye un intento resuelto y lo enlaza con su mision y sus secuaces.
     *
     * @return el intento reconstruido
     * @throws RuntimeException si la entrada es erronea o el domain falla
     */
    private Attempt restoreAttempt(JsonObject obj, HenchmanController sc, MissionController mc) {
        Mission mission = mc.getMission(requireString(obj, MISSION));
        int number = requireInt(obj, NUMBER);
        AttemptStatus status = AttemptStatus.parse(requireString(obj, STATUS));
        if (status == AttemptStatus.PENDING) {
            throw new IllegalArgumentException("only resolved attempts can be stored, found PENDING");
        }
        double loot = requireDouble(obj, LOOT);
        double donShare = requireDouble(obj, DON_SHARE);

        Map<Henchman, Role> assignments = new LinkedHashMap<>();
        JsonArray array = requireArray(obj, ASSIGNMENTS);
        for (int j = 0; j < array.size(); j++) {
            JsonObject as = asObject(array.get(j));
            Henchman h = sc.getHenchman(requireString(as, HENCHMAN));
            Role role = Role.parse(requireString(as, ROLE));
            if (assignments.put(h, role) != null) {
                throw new IllegalArgumentException("henchman '" + h.getName() + "' is assigned twice");
            }
        }

        boolean succeeded = status == AttemptStatus.SUCCEEDED;
        Attempt attempt = new Attempt(mission, number, status, assignments, succeeded, loot, donShare);

        // Primero se añade a la mision: comprueba que es lanzable y que el numero es el siguiente.
        mission.addAttempt(attempt);
        if (succeeded) mc.updateDependents(mission.getName());

        // El constructor crea las participaciones pero no las registra en los secuaces.
        // No se llama a addEarnings: el saldo guardado ya las incluye.
        for (Participation p : attempt.getParticipation()) {
            p.getHenchman().addParticipation(p);
        }
        return attempt;
    }

    private static PersistenceException inconsistent(String reason) {
        return new PersistenceException("Not saved, the heist history is inconsistent: " + reason);
    }
}
