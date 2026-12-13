package edu.upc.prop.cluster43_2.persistence;

import com.google.gson.JsonArray;
import edu.upc.prop.cluster43_2.domain.controllers.HeistController;
import edu.upc.prop.cluster43_2.domain.controllers.HenchmanController;
import edu.upc.prop.cluster43_2.domain.controllers.MissionController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controlador guarda y carga el estado del sistema
 * en ficheros JSON, uno por tipo de entidad, dentro de la carpeta
 * {@code data/persistence} del directorio de ejecucion. Si la carpeta no existe se crea.
 * Ficheros:
 * {@code henchmen.json}: secuaces, con su saldo y si estan liquidados
 * {@code missions.json}: misiones, con sus prerrequisitos y si estan archivadas
 * {@code rounds.json}: rondas del historial, con su fecha
 * {@code attempts.json}: intentos resueltos, con su ronda y sus asignaciones

 * Si una carga falla se evita a guardar hasta que una carga funcione (evitar sobrescribir con info mala)
 *
 * @author Patricio André Rojas Condori
 */
public class PersistenceController {
    private static final Path DIRECTORY = Path.of("data", "persistence");

    private final JsonFileManager files = new JsonFileManager();
    private final HenchmanPersistence henchmen = new HenchmanPersistence();
    private final MissionPersistence missions = new MissionPersistence();
    private final RoundPersistence rounds = new RoundPersistence();

    // true si la ultima carga ha fallado: los ficheros no se han podido leer y no se deben sobrescribir
    private boolean loadFailed = false;

    /**
     * Guarda el estado del sistema (Pensado para ejecutarse al cerrar aplicacion).
     * Antes de escribir comprueba que el historial es coherente
     *
     * @param sc controlador de secuaces
     * @param mc controlador de misiones
     * @param hc controlador de golpes
     * @throws PersistenceException si la ultima carga fallo, el historial es incoherente,
     * o no se puede crear la carpeta o escribir algun fichero
     */
    public void save(HenchmanController sc, MissionController mc, HeistController hc) {
        if (loadFailed) {
            throw new PersistenceException(DIRECTORY, "not saved because the last load failed");
        }
        rounds.checkConsistency(hc, mc);
        createDirectory();

        Map<Path, JsonArray> data = new LinkedHashMap<>();
        data.put(file(HenchmanPersistence.FILE_NAME), henchmen.toJson(sc));
        data.put(file(MissionPersistence.FILE_NAME), missions.toJson(mc));
        data.put(file(RoundPersistence.ROUNDS_FILE), rounds.roundsToJson(hc));
        data.put(file(RoundPersistence.ATTEMPTS_FILE), rounds.attemptsToJson(hc));
        files.writeAll(data);
    }

    /**
     * Carga el estado del sistema. Si falta algun fichero esa parte queda vacía.
     * Los controladores han de estar vacios. (Pensado para ejecutarse al abrir aplicacion)
     * Si falla, los controladores pueden quedar a medias y {@link #save} se negara a guardar.
     *
     * @param sc controlador de secuaces donde se restauran
     * @param mc controlador de misiones donde se restauran
     * @param hc controlador de golpes donde se restaura el historial
     * @throws PersistenceException si los controladores no estan vacios, no se puede crear la
     * carpeta, algun fichero es invalido o el dominio rechaza los datos guardados. El mensaje
     * indica la ruta del fichero y el motivo.
     */
    public void load(HenchmanController sc, MissionController mc, HeistController hc) {
        if (!sc.getHenchmen().isEmpty() || !mc.getAllMissions().isEmpty() || !hc.getHistory().isEmpty()) {
            throw new PersistenceException("The saved state can only be loaded into an empty system");
        }

        try {
            createDirectory();

            // Leer todos los ficheros antes de tocar el dominio (evitar meter cosas a medias en Controllerrs)
            Path henchmenFile = file(HenchmanPersistence.FILE_NAME);
            Path missionsFile = file(MissionPersistence.FILE_NAME);
            Path roundsFile = file(RoundPersistence.ROUNDS_FILE);
            Path attemptsFile = file(RoundPersistence.ATTEMPTS_FILE);
            JsonArray henchmenData = files.read(henchmenFile);
            JsonArray missionsData = files.read(missionsFile);
            JsonArray roundsData = files.read(roundsFile);
            JsonArray attemptsData = files.read(attemptsFile);

            henchmen.restore(henchmenData, henchmenFile, sc);
            missions.restore(missionsData, missionsFile, mc);
            rounds.restore(roundsData, roundsFile, attemptsData, attemptsFile, sc, mc, hc);
            missions.restoreArchived(missionsData, missionsFile, mc);

            loadFailed = false;
        } catch (PersistenceException e) {
            loadFailed = true;
            throw e;
        } catch (RuntimeException e) {
            loadFailed = true;
            throw new PersistenceException(DIRECTORY, "unexpected error while loading (" + e.getMessage() + ")", e);
        }
    }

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
