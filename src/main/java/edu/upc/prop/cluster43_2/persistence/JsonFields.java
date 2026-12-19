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
    static public JsonObject asObject(JsonElement element) {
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
    static public boolean isPresent(JsonObject obj, String key) {
        JsonElement e = obj.get(key);
        return e != null && !e.isJsonNull();
    }

    /**
     * Lee un campo obligatorio que tiene que ser un string.
     *
     * @param obj objeto JSON
     * @param key nombre del campo
     * @return el valor del campo
     * @throws IllegalArgumentException si falta el campo o no es un string
     */
    static public String requireString(JsonObject obj, String key) {
        JsonPrimitive p = requirePrimitive(obj, key, "a string");
        if (!p.isString()) throw wrongType(key, "a string");
        return p.getAsString();
    }

    /**
     * Lee un campo obligatorio que tiene que ser un numero.
     *
     * @param obj objeto JSON
     * @param key nombre del campo
     * @return el valor del campo
     * @throws IllegalArgumentException si falta el campo o no es un numero
     */
    static public double requireDouble(JsonObject obj, String key) {
        JsonPrimitive p = requirePrimitive(obj, key, "a number");
        if (!p.isNumber()) throw wrongType(key, "a number");
        return p.getAsDouble();
    }

    /**
     * Lee un campo obligatorio que tiene que ser un entero.
     *
     * @param obj objeto JSON
     * @param key nombre del campo
     * @return el valor del campo
     * @throws IllegalArgumentException si falta el campo o no es un entero
     */
    static public int requireInt(JsonObject obj, String key) {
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
    static public int asInt(JsonElement e, String key) {
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) {
            throw wrongType(key, "an integer");
        }
        return e.getAsInt();
    }

    /**
     * Lee un campo obligatorio que tiene que ser true o false.
     *
     * @param obj objeto JSON
     * @param key nombre del campo
     * @return el valor del campo
     * @throws IllegalArgumentException si falta el campo o no es true o false
     */
    static public boolean requireBoolean(JsonObject obj, String key) {
        JsonPrimitive p = requirePrimitive(obj, key, "true or false");
        if (!p.isBoolean()) throw wrongType(key, "true or false");
        return p.getAsBoolean();
    }

    /**
     * Lee un campo obligatorio que tiene que ser un array.
     *
     * @param obj objeto JSON
     * @param key nombre del campo
     * @return el valor del campo
     * @throws IllegalArgumentException si falta el campo o no es un array
     */
    static public JsonArray requireArray(JsonObject obj, String key) {
        JsonElement e = require(obj, key);
        if (!e.isJsonArray()) throw wrongType(key, "an array");
        return e.getAsJsonArray();
    }

    /**
     * Lee un campo obligatorio que tiene que ser un objeto JSON.
     *
     * @param obj objeto JSON
     * @param key nombre del campo
     * @return el valor del campo
     * @throws IllegalArgumentException si falta el campo o no es un objeto JSON
     */
    static public JsonObject requireObject(JsonObject obj, String key) {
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
    static public String asString(JsonElement e, String what) {
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("element of " + what + " must be a string");
        }
        return e.getAsString();
    }

    /**
     * Devuelve el campo, lanza excepcion si falta o es null.
     */
    private static JsonElement require(JsonObject obj, String key) {
        JsonElement e = obj.get(key);
        if (e == null || e.isJsonNull()) throw new IllegalArgumentException("missing field " + key);
        return e;
    }

    /**
     * Devuelve el campo, lanza excepcion si falta o no es un valor simple.
     */
    private static JsonPrimitive requirePrimitive(JsonObject obj, String key, String expected) {
        JsonElement e = require(obj, key);
        if (!e.isJsonPrimitive()) throw wrongType(key, expected);
        return e.getAsJsonPrimitive();
    }

    /**
     * Error de campo con un tipo diferente al esperado.
     */
    private static IllegalArgumentException wrongType(String key, String expected) {
        return new IllegalArgumentException("field " + key + " must be " + expected);
    }
}
