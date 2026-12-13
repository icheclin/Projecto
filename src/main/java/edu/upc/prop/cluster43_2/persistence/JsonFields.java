package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/**
 * Lectura de campos de un objeto JSON con mensajes de error incluidos
 * Es como una libreria por eso es final class y everything static
 *
 * @author Patricio André Rojas Condori
 */
final class JsonFields {
    private JsonFields() { }

    /**
     * Convierte un elemento de un array en objeto.
     *
     * @param element elemento leído
     * @return el elemento como objeto JSON
     * @throws IllegalArgumentException si no es un objeto
     */
    static JsonObject asObject(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("entry must be a JSON object");
        }
        return element.getAsJsonObject();
    }

    /**
     * Indica si un campo opcional tiene valor.
     *
     * @param obj objeto JSON
     * @param key nombre del campo
     * @return true si el campo existe y no es null
     */
    static boolean isPresent(JsonObject obj, String key) {
        JsonElement e = obj.get(key);
        return e != null && !e.isJsonNull();
    }

    static String requireString(JsonObject obj, String key) {
        JsonPrimitive p = requirePrimitive(obj, key, "a string");
        if (!p.isString()) throw wrongType(key, "a string");
        return p.getAsString();
    }

    static double requireDouble(JsonObject obj, String key) {
        JsonPrimitive p = requirePrimitive(obj, key, "a number");
        if (!p.isNumber()) throw wrongType(key, "a number");
        return p.getAsDouble();
    }

    static int requireInt(JsonObject obj, String key) {
        return asInt(require(obj, key), key);
    }

    /**
     * Lee un valor que tiene que ser un entero.
     *
     * @param e valor
     * @param key nombre del campo, para el mensaje de error
     * @return el entero
     * @throws IllegalArgumentException si no es un entero
     */
    static int asInt(JsonElement e, String key) {
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) {
            throw wrongType(key, "an integer");
        }
        return e.getAsInt();
    }

    static boolean requireBoolean(JsonObject obj, String key) {
        JsonPrimitive p = requirePrimitive(obj, key, "true or false");
        if (!p.isBoolean()) throw wrongType(key, "true or false");
        return p.getAsBoolean();
    }

    static JsonArray requireArray(JsonObject obj, String key) {
        JsonElement e = require(obj, key);
        if (!e.isJsonArray()) throw wrongType(key, "an array");
        return e.getAsJsonArray();
    }

    static JsonObject requireObject(JsonObject obj, String key) {
        JsonElement e = require(obj, key);
        if (!e.isJsonObject()) throw wrongType(key, "a json object");
        return e.getAsJsonObject();
    }

    /**
     * Lee un elemento de un array que tiene que ser un string.
     *
     * @param e elemento
     * @param what description del array, para el error msg
     * @return el string
     * @throws IllegalArgumentException si no es un string
     */
    static String asString(JsonElement e, String what) {
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("element of " + what + " must be a string");
        }
        return e.getAsString();
    }

    private static JsonElement require(JsonObject obj, String key) {
        JsonElement e = obj.get(key);
        if (e == null || e.isJsonNull()) throw new IllegalArgumentException("missing field " + key);
        return e;
    }

    private static JsonPrimitive requirePrimitive(JsonObject obj, String key, String expected) {
        JsonElement e = require(obj, key);
        if (!e.isJsonPrimitive()) throw wrongType(key, expected);
        return e.getAsJsonPrimitive();
    }

    private static IllegalArgumentException wrongType(String key, String expected) {
        return new IllegalArgumentException("field " + key + " must be " + expected);
    }
}
