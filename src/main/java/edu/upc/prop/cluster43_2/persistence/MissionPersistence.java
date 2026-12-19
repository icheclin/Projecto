package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import edu.upc.prop.cluster43_2.domain.model.Graph;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;
import edu.upc.prop.cluster43_2.persistence.FileData.MissionData;

import java.nio.file.Path;
import java.util.*;

import static edu.upc.prop.cluster43_2.persistence.JsonFields.*;

/**
 * Conversion entre las misiones del sistema (con sus dependencias) y su representación en JSON.
 * Formato de cada entrada:
 * {@code {name, loot, failureProb, requiredRoles: {ROL: n}, prerequisites: [nombres], archived, impact}}.
 * El estado (BLOCKED, AVAILABLE, COMPLETED, FAILED) lo recalcula el dominio
 *
 * @author Patricio Andre Rojas Condori
 */
class MissionPersistence {
    static final String FILE_NAME = "missions.json";

    // claves de cada entrada del JSON
    private static final String NAME = "name";
    private static final String LOOT = "loot";
    private static final String FAILURE_PROB = "failureProb";
    private static final String REQUIRED_ROLES = "requiredRoles";
    private static final String PREREQUISITES = "prerequisites";
    private static final String ARCHIVED = "archived";
    private static final String IMPACT = "impact";

    /**
     * Convierte todas las misiones del grafo a JSON, con sus prerrequisitos directos.
     *
     * @param graph grafo de misiones
     * @return array con las misiones en json
     */
    public JsonArray toJson(Graph<String, Mission> graph) {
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
            obj.addProperty(IMPACT, m.getImpact());
            array.add(obj);
        }
        return array;
    }

    /**
     * Lee las misiones guardadas en el archivo
     *
     * @param array misiones leidas de {@value #FILE_NAME}
     * @param file ruta del fichero para los mensajes de error
     * @return datos de cada mision
     * @throws PersistenceException si alguna entrada no tiene el formato correcto
     */
    public List<MissionData> fromJson(JsonArray array, Path file) {
        List<MissionData> result = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            try {
                JsonObject obj = asObject(array.get(i));

                Map<String, Integer> roles = new LinkedHashMap<>();
                for (Map.Entry<String, JsonElement> e : requireObject(obj, REQUIRED_ROLES).entrySet()) {
                    roles.put(e.getKey(), asInt(e.getValue(), REQUIRED_ROLES + "." + e.getKey()));
                }

                List<String> prereqs = new ArrayList<>();
                for (JsonElement p : requireArray(obj, PREREQUISITES)) prereqs.add(asString(p, PREREQUISITES));

                result.add(new MissionData(
                        requireString(obj, NAME),
                        requireDouble(obj, LOOT),
                        requireDouble(obj, FAILURE_PROB),
                        roles,
                        prereqs,
                        requireBoolean(obj, ARCHIVED),
                        requireDouble(obj, IMPACT)));
            } catch (RuntimeException e) {
                throw new PersistenceException(file, "entry " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return result;
    }
}
