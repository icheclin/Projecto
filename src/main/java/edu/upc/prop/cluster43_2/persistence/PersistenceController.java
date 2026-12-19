package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import edu.upc.prop.cluster43_2.domain.model.Graph;
import edu.upc.prop.cluster43_2.domain.model.Henchman;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Round;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador de la capa de persistencia: guarda y lee el estado del sistema
 * en ficheros JSON, uno por tipo y dentro de la carpeta  {@code data/persistence}
 * del directorio de ejecucion de la app, si no existe se crea.
 * Ficheros:
 * {@code henchmen.json}: henchman con saldo y si estan liquidados
 * {@code missions.json}: misiones con sus prereqs y si estan archivadas
 * {@code rounds.json}: rondas del historial con fecha
 * {@code attempts.json}: intentos resueltos con su ronda y sus asignaciones
 *
 * @author Patricio André Rojas Condori
 */
public class PersistenceController {
    // carpeta donde se guardan los ficheros
    private static final Path DIRECTORY = Path.of("data", "persistence");

    // lectura y escritura de ficheros y conversion de cada parte a JSON
    private final JsonFileManager files = new JsonFileManager();
    private final HenchmanPersistence henchmen = new HenchmanPersistence();
    private final MissionPersistence missions = new MissionPersistence();
    private final RoundPersistence rounds = new RoundPersistence();

    /**
     * Guarda el estado del sistema. Escribe todos los ficheros o si falla no cambia ninguno.
     *
     * @param henchmenList henchman del sistema
     * @param missionGraph grafo de misiones con sus prerrequisitos
     * @param history rondas del historial en orden
     * @throws PersistenceException si no se puede crear la carpeta o escribir algun fichero
     */
    public void save(List<Henchman> henchmenList, Graph<String, Mission> missionGraph, List<Round> history) {
        createDirectory();

        Map<Path, JsonArray> data = new LinkedHashMap<>();
        data.put(file(HenchmanPersistence.FILE_NAME), henchmen.toJson(henchmenList));
        data.put(file(MissionPersistence.FILE_NAME), missions.toJson(missionGraph));
        data.put(file(RoundPersistence.ROUNDS_FILE), rounds.roundsToJson(history));
        data.put(file(RoundPersistence.ATTEMPTS_FILE), rounds.attemptsToJson(history));
        files.writeAll(data);
    }

    /**
     * Lee el estado guardado. Si falta algun fichero esa parte queda vacia y comprueba el
     * formato de todos los ficheros.
     *
     * @return FileData con los datos leidos de los archivos .json
     * @throws PersistenceException si no se puede crear la carpeta o algun fichero no se puede
     * leer o tiene un formato incorrecto
     */
    public FileData load() {
        createDirectory();

        Path henchmenFile = file(HenchmanPersistence.FILE_NAME);
        Path missionsFile = file(MissionPersistence.FILE_NAME);
        Path roundsFile = file(RoundPersistence.ROUNDS_FILE);
        Path attemptsFile = file(RoundPersistence.ATTEMPTS_FILE);

        return new FileData(
                henchmen.fromJson(files.read(henchmenFile), henchmenFile),
                missions.fromJson(files.read(missionsFile), missionsFile),
                rounds.fromJson(files.read(roundsFile), roundsFile, files.read(attemptsFile), attemptsFile));
    }

    /**
     * Ruta del fichero dentro de la carpeta de guardado.
     */
    private static Path file(String name) {
        return DIRECTORY.resolve(name);
    }

    /**
     * Siempre intenta crear directorio, este metodo no falla si ya existe
     */
    private void createDirectory() {
        try {
            Files.createDirectories(DIRECTORY);
        } catch (IOException e) {
            throw new PersistenceException(DIRECTORY, "the folder could not be created (" + e.getMessage() + ")", e);
        }
    }
}
