package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Lectura y escritura de ficheros JSON para persistencia del sistema
 *
 * @author Patricio Andre Rojas Condori
 */
class JsonFileManager {
    // pretty para que se leible
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Lee un fichero JSON que contiene un array.
     *
     * @param file fichero a leer
     * @return el array del fichero o un array vacio si el fichero no existe
     * @throws PersistenceException si no se puede leer o es invalido
     */
    public JsonArray read(Path file) {
        if (!Files.exists(file)) return new JsonArray();

        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonArray()) {
                throw new PersistenceException(file.getFileName() + " the element must be a JSON array");
            }
            return root.getAsJsonArray();
        } catch (IOException e) {
            throw new PersistenceException(file.getFileName() + " could not be read", e);
        } catch (JsonParseException e) {
            throw new PersistenceException(file.getFileName() + " is invalid json", e);
        }
    }

    /**
     * Escribe un array en un fichero JSON. Primero en un fichero
     * temporal y después lo mueve encima del original, asi evitamos dejar el fichero corrupto.
     * Si esta opcion no esta disponible hacemos un reemplazo directo.
     *
     * @param file fichero destino
     * @param data contenido a escribir
     * @throws PersistenceException si no se puede escribir
     */
    public void write(Path file, JsonArray data) {
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            // hacemos esto dentro de try para hacer autoclose
            try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                gson.toJson(data, writer);
            }

            try {
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            // error, intentamos borrar el archivo temporal
            try {
                Files.deleteIfExists(tmp);
            } catch (IOException ignored) { }

            throw new PersistenceException(file.getFileName() + " could not be written", e);
        }
    }
}
