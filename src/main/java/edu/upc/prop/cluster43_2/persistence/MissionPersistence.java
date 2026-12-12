package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import edu.upc.prop.cluster43_2.domain.controllers.MissionController;
import edu.upc.prop.cluster43_2.domain.model.Graph;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.*;

/**
 * Conversion entre las misiones del sistema (con sus dependencias) y su
 * representación en JSON.
 *
 * @author Patricio Andre Rojas Condori
 */
class MissionPersistence {
    static final String FILE_NAME = "missions.json";

    private final String NAME = "name";
    private final String LOOT = "loot";
    private final String FAILURE_PROB = "failureProb";
    private final String REQUIRED_ROLES = "requiredRoles";
    private final String PREREQUISITES = "prerequisites";
    private final String ARCHIVED = "archived";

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
     * Crea en el sistema las misiones guardadas con sus dependencias. Las crea en
     * orden topológico y archiva al final las que estaban archivadas.
     * El controlador no no ha de contener ninguna de las misiones guardadas.
     *
     * @param array misiones leídas de {@value #FILE_NAME}
     * @param mc MissionController, donde guardar las misiones
     * @throws PersistenceException si alguna entrada es incorrecta, hay nombres
     * repetidos, prerrequisitos inexistentes o dependencias ciclicas.
     */
    public void restore(JsonArray array, MissionController mc) {
        //Indexar las entradas por nombre y leer prerrequisitos.
        Map<String, JsonObject> entries = new LinkedHashMap<>();
        Map<String, List<String>> prereqsOf = new HashMap<>();
        for (int i = 0; i < array.size(); i++) {
            try {
                JsonObject obj = array.get(i).getAsJsonObject();
                String name = obj.get(NAME).getAsString();
                if (entries.putIfAbsent(name, obj) != null) {
                    throw new IllegalArgumentException("repeated mission " + name);
                }
                List<String> prereqs = new ArrayList<>();
                for (JsonElement p : obj.get(PREREQUISITES).getAsJsonArray()) prereqs.add(p.getAsString());
                prereqsOf.put(name, prereqs);
            } catch (RuntimeException e) {
                throw new PersistenceException(
                        FILE_NAME + ": invalid entry " + (i + 1) + " (" + e.getMessage() + ")", e);
            }
        }

        // Crear las misiones en orden topologico.
        for (String name : topologicalOrder(entries.keySet(), prereqsOf)) {
            JsonObject obj = entries.get(name);
            try {
                Map<String, Integer> roles = new LinkedHashMap<>();
                for (Map.Entry<String, JsonElement> e : obj.get(REQUIRED_ROLES).getAsJsonObject().entrySet()) {
                    roles.put(e.getKey(), e.getValue().getAsInt());
                }
                mc.createMission(
                        name,
                        obj.get(LOOT).getAsDouble(),
                        obj.get(FAILURE_PROB).getAsDouble(),
                        roles,
                        prereqsOf.get(name)
                );
            } catch (RuntimeException e) {
                throw new PersistenceException(
                        FILE_NAME + ": invalid mission " + name + " (" + e.getMessage() + ")", e);
            }
        }

        // Al final archivamos las misiones que sean Archivadas true, para no interferir con la creacion.
        for (JsonObject obj : entries.values()) {
            String name = obj.get(NAME).getAsString();
            try {
                if (obj.get(ARCHIVED).getAsBoolean()) mc.archiveMission(name);
            } catch (RuntimeException e) {
                throw new PersistenceException(
                        FILE_NAME + ": invalid mission " + name + " (" + e.getMessage() + ")", e);
            }
        }
    }

    /**
     * Ordena las misiones de forma que cada una aparezca después de todos sus
     * prerrequisitos.
     *
     * @param names nombres de las misiones, en el orden del fichero
     * @param prereqsOf prerrequisitos directos de cada mission
     * @return los nombres en orden topologico
     * @throws PersistenceException si un prerrequisito no existe o hay un ciclo
     */
    private List<String> topologicalOrder(Collection<String> names, Map<String, List<String>> prereqsOf) {
        Map<String, Integer> pending = new LinkedHashMap<>();
        Map<String, List<String>> dependents = new HashMap<>();
        for (String name : names) {
            pending.put(name, prereqsOf.get(name).size());
            for (String prereq : prereqsOf.get(name)) {
                if (!prereqsOf.containsKey(prereq)) {
                    throw new PersistenceException(
                            FILE_NAME + ": mission " + name + " requires unknown mission " + prereq);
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
            throw new PersistenceException(FILE_NAME + ": the mission dependencies contain a cycle");
        }
        return order;
    }
}
