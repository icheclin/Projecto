package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import edu.upc.prop.cluster43_2.domain.controllers.HenchmanController;
import edu.upc.prop.cluster43_2.domain.model.Henchman;

import java.nio.file.Path;

import static edu.upc.prop.cluster43_2.persistence.JsonFields.*;

/**
 * Conversión entre los secuaces del sistema y su representacion en JSON.
 * Formato de cada entrada: {@code {name, specialty, age, phone, balance, liquidated}}.
 * {@code age} y {@code phone} se omiten si no tienen valor.
 * Las participaciones se reconstruyen a partir de los intentos ({@link RoundPersistence}).
 *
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
     * Da de alta en el sistema los secuaces guardados.
     * El controlador no contiene ninguno de los secuaces guardados.
     *
     * @param array secuaces leídos de {@value #FILE_NAME}
     * @param file ruta del fichero para los mensajes de error
     * @param hc henchman controller
     * @throws PersistenceException si alguna entrada tiene errores
     */
    public void restore(JsonArray array, Path file, HenchmanController hc) {
        for (int i = 0; i < array.size(); i++) {
            try {
                JsonObject obj = asObject(array.get(i));
                String name = requireString(obj, NAME);
                Integer age = isPresent(obj, AGE) ? requireInt(obj, AGE) : null;
                String phone = isPresent(obj, PHONE) ? requireString(obj, PHONE) : null;
                String specialty = requireString(obj, SPECIALTY);
                double balance = requireDouble(obj, BALANCE);
                boolean liquidated = requireBoolean(obj, LIQUIDATED);

                hc.hireHenchman(name, specialty, age, phone);
                if (balance != 0) hc.getHenchman(name).addEarnings(balance);
                if (liquidated) hc.liquidateHenchman(name);
            } catch (RuntimeException e) {
                throw new PersistenceException(file, "entry " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
    }
}
