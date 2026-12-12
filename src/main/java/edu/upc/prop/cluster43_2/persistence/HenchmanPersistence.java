package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import edu.upc.prop.cluster43_2.domain.controllers.HenchmanController;
import edu.upc.prop.cluster43_2.domain.model.Henchman;

/**
 * Conversión entre los secuaces del sistema y su representacion en JSON.

 * @author Patricio André Rojas Condori
 */
class HenchmanPersistence {
    static final String FILE_NAME = "henchmen.json";

    private static final String NAME = "name";
    private static final String SPECIALTY = "specialty";
    private static final String AGE = "age";
    private static final String PHONE = "phone";
    private static final String BALANCE = "balance";
    private static final String LIQUIDATED = "liquidated";

    /**
     * Convierte todos los secuaces a JSON.
     *
     * @param hc controlador de secuaces
     * @return array con una entrada por secuaz
     */
    public JsonArray toJson(HenchmanController hc) {
        JsonArray array = new JsonArray();
        for (Henchman h : hc.getHenchmen()) {
            JsonObject obj = new JsonObject();
            obj.addProperty(NAME, h.getName());
            obj.addProperty(SPECIALTY, h.getSpecialty().name());
            if (h.getAge() != null) obj.addProperty(AGE, h.getAge());
            if (h.getPhone() != null) obj.addProperty(PHONE, h.getPhone());
            obj.addProperty(BALANCE, h.getBalance());
            obj.addProperty(LIQUIDATED, h.isLiquidated());
            array.add(obj);
        }
        return array;
    }

    /**
     * Da de alta en el sistema los secuaces guardados, con su saldo y su estado.
     * El controlador no contiene ninguno de los secuaces guardados.
     *
     * @param array secuaces leídos de {@value #FILE_NAME}
     * @param hc controlador de secuaces donde se restauran
     * @throws PersistenceException si alguna entrada es errónea
     */
    void restore(JsonArray array, HenchmanController hc) {
        for (int i = 0; i < array.size(); i++) {
            try {
                JsonObject obj = array.get(i).getAsJsonObject();
                String name = obj.get(NAME).getAsString();
                Integer age = isPresent(obj, AGE) ? obj.get(AGE).getAsInt() : null;
                String phone = isPresent(obj, PHONE) ? obj.get(PHONE).getAsString() : null;

                hc.hireHenchman(name, obj.get(SPECIALTY).getAsString(), age, phone);

                double balance = obj.get(BALANCE).getAsDouble();
                if (balance != 0) hc.getHenchman(name).addEarnings(balance);
                if (obj.get(LIQUIDATED).getAsBoolean()) hc.liquidateHenchman(name);
            } catch (RuntimeException e) {
                throw new PersistenceException(
                        FILE_NAME + ": invalid entry " + (i + 1) + " (" + e.getMessage() + ")", e);
            }
        }
    }

    private boolean isPresent(JsonObject obj, String key) {
        JsonElement e = obj.get(key);
        return e != null && !e.isJsonNull();
    }
}
