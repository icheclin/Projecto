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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Lectura/escritura de ficheros JSON para persistencia del sistema
 *
 * @author Patricio André Rojas Condori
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
                throw new PersistenceException(file, "the file must contain a JSON array");
            }
            return root.getAsJsonArray();
        } catch (IOException e) {
            throw new PersistenceException(file, "could not be read (" + e.getMessage() + ")", e);
        } catch (JsonParseException e) {
            throw new PersistenceException(file, "invalid JSON (" + e.getMessage() + ")", e);
        }
    }

    /**
     * Escribe varios ficheros JSON en dos fases para reducir el riesgo de dejar cosas a medias por errores.
     * Escribe cada array en un fichero temporal {@code <fichero>.tmp}. Si alguno
     * falla, borra los temporales y no toca ningun fichero original.
     * Mueve cada temporal encima de su original (de forma atomica si se puede, si no reemplazo a pelo)
     *
     * @param data contenido a escribir, por fichero destino
     * @throws PersistenceException si no se puede escribir algun fichero
     */
    public void writeAll(Map<Path, JsonArray> data) {
        // temporales.
        List<Path> written = new ArrayList<>();
        for (Map.Entry<Path, JsonArray> e : data.entrySet()) {
            Path file = e.getKey();
            Path tmp = tmpOf(file);
            try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                written.add(tmp);
                gson.toJson(e.getValue(), writer);
            } catch (IOException | RuntimeException ex) {
                tryToDelete(written);
                throw new PersistenceException(file, "could not be written (" + ex.getMessage() + ")", ex);
            }
        }

        // reemplazar los originales.
        for (Path file : data.keySet()) {
            Path tmp = tmpOf(file);
            try {
                try {
                    Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                tryToDelete(written);
                throw new PersistenceException(file, "could not be replaced (" + e.getMessage() + ")", e);
            }
        }
    }

    /**
     * Fichero temporal donde se escribe antes de sustituir el original.
     */
    private static Path tmpOf(Path file) {
        return file.resolveSibling(file.getFileName() + ".tmp");
    }

    /**
     * Intenta borrar los ficheros temporales, si alguno no se puede borrar se ignora.
     */
    private static void tryToDelete(List<Path> files) {
        for (Path f : files) {
            try {
                Files.deleteIfExists(f);
            } catch (IOException ignored) {
                // se ignora
            }
        }
    }
}
