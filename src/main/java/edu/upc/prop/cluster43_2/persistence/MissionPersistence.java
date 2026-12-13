package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import edu.upc.prop.cluster43_2.domain.controllers.MissionController;
import edu.upc.prop.cluster43_2.domain.model.Graph;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.nio.file.Path;
import java.util.*;

import static edu.upc.prop.cluster43_2.persistence.JsonFields.*;

/**
 * Conversion entre las misiones del sistema (con sus dependencias) y su
 * representación en JSON.
 * Formato de cada entrada:
 * {@code {name, loot, failureProb, requiredRoles: {ROL: n}, prerequisites: [nombres], archived}}.
 * El estado (BLOCKED, AVAILABLE, COMPLETED, FAILED) lo recalcula el domain
 * al crear la mision y al reconstruir sus intentos.
 *
 * @author Patricio Andre Rojas Condori
 */
class MissionPersistence {
    static final String FILE_NAME = "missions.json";

    private static final String NAME = "name";
    private static final String LOOT = "loot";
    private static final String FAILURE_PROB = "failureProb";
    private static final String REQUIRED_ROLES = "requiredRoles";
    private static final String PREREQUISITES = "prerequisites";
    private static final String ARCHIVED = "archived";

    /**
     * Convierte todas las misiones a JSON, con sus prerrequisitos directos.
     *
     * @param mc MissionController
     * @return array con las misiones en formato json
     */
    public JsonArray toJson(MissionController mc) {
        Graph<String, Mission> graph = mc.getGraph();
        JsonArray array = new JsonArray();
        for (Mission m : graph.getAll()) {
            JsonObject obj = new JsonObject();
            obj.addProperty(NAME, m.getName());
            obj.addProperty(LOOT, m.getLoot());
            obj.addProperty(FAILURE_PROB, m.getFailureProb());

            JsonObject roles = new JsonObject();
            for (Map.Entry<Role, Integer> e : m.getRequiredRoles().entrySet()) {
                roles.addProperty(e.getKey().name(), e.getValue());
            }
            obj.add(REQUIRED_ROLES, roles);

            JsonArray prereqs = new JsonArray();
            for (Mission p : graph.predecessors(m.getName())) prereqs.add(p.getName());
            obj.add(PREREQUISITES, prereqs);

            obj.addProperty(ARCHIVED, m.isArchived());
            array.add(obj);
        }
        return array;
    }

    /**
     * Crea en el sistema las misiones guardadas con sus dependencias, en orden
     * toplogico. El archivado se hace con {@link #restoreArchived}
     * despues de reconstruir los intentos (sino no deja por las reglas del missioncontroller).
     *
     * @param array misiones leidas de {@value #FILE_NAME}
     * @param file ruta del fichero para los mensajes de error
     * @param mc MissionController, donde guardar las misiones
     * @throws PersistenceException si alguna entrada es incorrecta, hay nombres
     * repetidos, prerrequisitos inexistentes o dependencias ciclicas.
     */
    public void restore(JsonArray array, Path file, MissionController mc) {
        // Indexar las entradas por nombre y leer prerrequisitos.
        Map<String, JsonObject> entries = new LinkedHashMap<>();
        Map<String, List<String>> prereqsOf = new HashMap<>();
        for (int i = 0; i < array.size(); i++) {
            try {
                JsonObject obj = asObject(array.get(i));
                String name = requireString(obj, NAME);
                if (entries.putIfAbsent(name, obj) != null) {
                    throw new IllegalArgumentException("repeated mission: " + name);
                }
                List<String> prereqs = new ArrayList<>();
                for (JsonElement p : requireArray(obj, PREREQUISITES)) prereqs.add(asString(p, PREREQUISITES));
                prereqsOf.put(name, prereqs);
            } catch (RuntimeException e) {
                throw new PersistenceException(file, "entry " + (i + 1) + ": " + e.getMessage(), e);
            }
        }

        // Crear las misiones en orden topologico.
        for (String name : topologicalOrder(entries.keySet(), prereqsOf, file)) {
            JsonObject obj = entries.get(name);
            try {
                Map<String, Integer> roles = new LinkedHashMap<>();
                for (Map.Entry<String, JsonElement> e : requireObject(obj, REQUIRED_ROLES).entrySet()) {
                    roles.put(e.getKey(), asInt(e.getValue(), REQUIRED_ROLES + "." + e.getKey()));
                }
                mc.createMission(
                        name,
                        requireDouble(obj, LOOT),
                        requireDouble(obj, FAILURE_PROB),
                        roles,
                        prereqsOf.get(name)
                );
                requireBoolean(obj, ARCHIVED);
            } catch (RuntimeException e) {
                throw new PersistenceException(file, "mission '" + name + "': " + e.getMessage(), e);
            }
        }
    }

    /**
     * Archiva las misiones que estaban archivadas al guardar.
     * Las misiones ya se han de haber restaurado con {@link #restore}.
     *
     * @param array misiones leidas de {@value #FILE_NAME}
     * @param file ruta del fichero para los mensajes de error
     * @param mc missioncontroller que guarda las misiones
     * @throws PersistenceException si alguna mision no se puede archivar
     */
    public void restoreArchived(JsonArray array, Path file, MissionController mc) {
        for (JsonElement e : array) {
            JsonObject obj = e.getAsJsonObject();
            String name = requireString(obj, NAME);
            try {
                if (requireBoolean(obj, ARCHIVED)) mc.archiveMission(name);
            } catch (RuntimeException ex) {
                throw new PersistenceException(file, "mission '" + name + "': " + ex.getMessage(), ex);
            }
        }
    }

    /**
     * Ordena las misiones de forma que cada una aparezca despues de todos sus
     * prerrequisitos.
     *
     * @param names nombres de las misiones, en el orden del fichero
     * @param prereqsOf prerrequisitos directos de cada mission
     * @param file ruta del fichero para los mensajes de error
     * @return los nombres en orden topologico
     * @throws PersistenceException si un prerrequisito no existe o hay un ciclo
     */
    private List<String> topologicalOrder(Collection<String> names, Map<String, List<String>> prereqsOf, Path file) {
        Map<String, Integer> pending = new LinkedHashMap<>();
        Map<String, List<String>> dependents = new HashMap<>();
        for (String name : names) {
            pending.put(name, prereqsOf.get(name).size());
            for (String prereq : prereqsOf.get(name)) {
                if (!prereqsOf.containsKey(prereq)) {
                    throw new PersistenceException(file, "mission " + name + " requires unknown mission " + prereq);
                }
                dependents.computeIfAbsent(prereq, k -> new ArrayList<>()).add(name);
            }
        }

        Deque<String> ready = new ArrayDeque<>();
        for (Map.Entry<String, Integer> e : pending.entrySet()) {
            if (e.getValue() == 0) ready.add(e.getKey());
        }

        List<String> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            String name = ready.poll();
            order.add(name);
            for (String dep : dependents.getOrDefault(name, List.of())) {
                int remaining = pending.get(dep) - 1;
                pending.put(dep, remaining);
                if (remaining == 0) ready.add(dep);
            }
        }

        if (order.size() != names.size()) {
            throw new PersistenceException(file, "the mission dependencies contain a cycle");
        }
        return order;
    }
}
