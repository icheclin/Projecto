package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import edu.upc.prop.cluster43_2.domain.model.Henchman;
import edu.upc.prop.cluster43_2.persistence.FileData.HenchmanData;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static edu.upc.prop.cluster43_2.persistence.JsonFields.*;

/**
 * Conversión entre los henchman del sistema y su representacion en JSON.
 * Formato de cada entrada: {@code {name, specialty, age, phone, balance, liquidated}}.
 * {@code age} y {@code phone} se omiten si no tienen valor.
 * Las participaciones se reconstruyen a partir de los intentos ({@link RoundPersistence}).
 *
 * @author Patricio André Rojas Condori
 */
class HenchmanPersistence {
    static final String FILE_NAME = "henchmen.json";

    // claves de cada entrada del JSON
    private static final String NAME = "name";
    private static final String SPECIALTY = "specialty";
    private static final String AGE = "age";
    private static final String PHONE = "phone";
    private static final String BALANCE = "balance";
    private static final String LIQUIDATED = "liquidated";

    /**
     * Convierte todos los henchman a JSON.
     *
     * @param henchmen secuaces a guardar
     * @return array con una entrada por henchman
     */
    public JsonArray toJson(List<Henchman> henchmen) {
        JsonArray array = new JsonArray();
        for (Henchman h : henchmen) {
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
     * Lee los henchman guardados en archivo
     *
     * @param array secuaces leídos de {@value #FILE_NAME}
     * @param file ruta del fichero para los mensajes de error
     * @return datos de cada henchman
     * @throws PersistenceException si alguna entrada no tiene el formato correcto
     */
    public List<HenchmanData> fromJson(JsonArray array, Path file) {
        List<HenchmanData> result = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            try {
                JsonObject obj = asObject(array.get(i));
                result.add(new HenchmanData(
                        requireString(obj, NAME),
                        requireString(obj, SPECIALTY),
                        isPresent(obj, AGE) ? requireInt(obj, AGE) : null,
                        isPresent(obj, PHONE) ? requireString(obj, PHONE) : null,
                        requireDouble(obj, BALANCE),
                        requireBoolean(obj, LIQUIDATED)));
            } catch (RuntimeException e) {
                throw new PersistenceException(file, "entry " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return result;
    }
}
