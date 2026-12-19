package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import edu.upc.prop.cluster43_2.domain.model.*;
import edu.upc.prop.cluster43_2.persistence.FileData.AttemptData;
import edu.upc.prop.cluster43_2.persistence.FileData.RoundData;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

import static edu.upc.prop.cluster43_2.persistence.JsonFields.*;

/**
 * Conversion entre el historial de rondas con sus intentos y su representacion en JSON.
 * Ficheros:
 * {@value #ROUNDS_FILE}: {@code {number, timestamp}} por ronda.
 * {@value #ATTEMPTS_FILE}: {@code {round, mission, number, status, loot, donShare, assignments: [{henchman, role}]}}
 * por intento, enalce con ronda por numero de ronda..
 * Las participaciones se derivann de {@code assignments} y {@code loot}.
 *
 * @author Patricio André Rojas Condori
 */
class RoundPersistence {
    static final String ROUNDS_FILE = "rounds.json";
    static final String ATTEMPTS_FILE = "attempts.json";

    // claves de cada ronda
    private static final String NUMBER = "number";
    private static final String TIMESTAMP = "timestamp";

    // claves de cada intento y sus asignaciones
    private static final String ROUND = "round";
    private static final String MISSION = "mission";
    private static final String STATUS = "status";
    private static final String LOOT = "loot";
    private static final String DON_SHARE = "donShare";
    private static final String ASSIGNMENTS = "assignments";
    private static final String HENCHMAN = "henchman";
    private static final String ROLE = "role";

    /**
     * Convierte las rondas del historial a JSON
     *
     * @param history rondas del historial en orden
     * @return array con una entrada por ronda
     */
    public JsonArray roundsToJson(List<Round> history) {
        JsonArray array = new JsonArray();
        for (Round r : history) {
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
     * @param history rondas del historial en orden
     * @return array con una entrada por intento
     */
    public JsonArray attemptsToJson(List<Round> history) {
        JsonArray array = new JsonArray();
        for (Round r : history) {
            for (Attempt a : r.getAttempts()) {
                JsonObject obj = new JsonObject();
                obj.addProperty(ROUND, r.getNumber());
                obj.addProperty(MISSION, a.getMission().getName());
                obj.addProperty(NUMBER, a.getAttemptNumber());
                obj.addProperty(STATUS, a.getStatus().name());
                obj.addProperty(LOOT, a.getLoot());
                obj.addProperty(DON_SHARE, a.getDonShare());

                JsonArray assignments = new JsonArray();
                for (Map.Entry<Henchman, Role> e : a.getAssignments().entrySet()) {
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
     * Lee el historial guardado y junta cada ronda con sus intentos
     *
     * @param rounds rondas leidas de {@value #ROUNDS_FILE}
     * @param roundsFile ruta de {@value #ROUNDS_FILE}, para los mensajes de error
     * @param attempts intentos leidos de {@value #ATTEMPTS_FILE}
     * @param attemptsFile ruta de {@value #ATTEMPTS_FILE}, para los mensajes de error
     * @return las rondas en orden
     * @throws PersistenceException si algun fichero tiene entradas con formato incorrecto
     */
    public List<RoundData> fromJson(JsonArray rounds, Path roundsFile, JsonArray attempts, Path attemptsFile) {
        List<LocalDateTime> timestamps = readRounds(rounds, roundsFile);
        List<List<AttemptData>> attemptsByRound = groupAttempts(attempts, attemptsFile, timestamps.size());

        List<RoundData> result = new ArrayList<>();
        for (int r = 0; r < timestamps.size(); r++) {
            result.add(new RoundData(r + 1, timestamps.get(r), attemptsByRound.get(r)));
        }
        return result;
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
     * Lee los intentos y los agrupa por ronda.
     * Comprueba que cada intento es de una ronda existente y que ninguna ronda queda.
     *
     * @return la lista de intentos de cada ronda, la posicion r es la ronda r+1
     */
    private List<List<AttemptData>> groupAttempts(JsonArray attempts, Path file, int numRounds) {
        List<List<AttemptData>> byRound = new ArrayList<>();
        for (int r = 0; r < numRounds; r++) byRound.add(new ArrayList<>());

        for (int i = 0; i < attempts.size(); i++) {
            try {
                JsonObject obj = asObject(attempts.get(i));
                int round = requireInt(obj, ROUND);
                if (round < 1 || round > numRounds) {
                    throw new IllegalArgumentException("round " + round + " does not exist in " + ROUNDS_FILE);
                }
                byRound.get(round - 1).add(readAttempt(obj));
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
     * Lee un intento.
     *
     * @return los datos del intento
     * @throws IllegalArgumentException si falta algun campo, tiene un tipo incorrecto
     * o un henchman aparece dos veces en las asignaciones
     */
    private AttemptData readAttempt(JsonObject obj) {
        Map<String, String> assignments = new LinkedHashMap<>();
        JsonArray array = requireArray(obj, ASSIGNMENTS);
        for (int j = 0; j < array.size(); j++) {
            JsonObject as = asObject(array.get(j));
            String henchman = requireString(as, HENCHMAN);
            if (assignments.put(henchman, requireString(as, ROLE)) != null) {
                throw new IllegalArgumentException("henchman " + henchman + " is assigned twice");
            }
        }

        return new AttemptData(
                requireString(obj, MISSION),
                requireInt(obj, NUMBER),
                requireString(obj, STATUS),
                requireDouble(obj, LOOT),
                requireDouble(obj, DON_SHARE),
                assignments);
    }
}
