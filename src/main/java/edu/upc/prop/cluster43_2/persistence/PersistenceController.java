package edu.upc.prop.cluster43_2.persistence;

import edu.upc.prop.cluster43_2.domain.controllers.HenchmanController;
import edu.upc.prop.cluster43_2.domain.controllers.MissionController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Controlador guarda y carga el estado del sistema
 * en ficheros JSON, uno por tipo de entidad, dentro de la carpeta
 * {@code data/persistence} del directorio de ejecucion. Si la carpeta no existe se crea.
 *
 * @author Patricio André Rojas Condori
 */
public class PersistenceController {
    private static final Path DIRECTORY = Path.of("data", "persistence");

    private final JsonFileManager files = new JsonFileManager();
    private final HenchmanPersistence henchmen = new HenchmanPersistence();
    private final MissionPersistence missions = new MissionPersistence();

    // TODO: persistir rondas (rounds.json) e intentos (attempts.json, con sus assignments;
    //  las participaciones se derivan de assignments + loot). Falta añadir en el dominio:
    //  - Attempt: constructor restore (mission, assignments, status, loot, donShare).
    //  - Round: constructor con timeStamp (number, attempts, timeStamp).
    //  - HeistController: restoreRound(Round).
    //  Mientras no se guarden los intentos, las misiones COMPLETED/FAILED se recargan
    //  como AVAILABLE/BLOCKED.

    /**
     * Guarda el estado del sistema (Pensado para ejecutarse al cerrar aplicacion)
     *
     * @param hc controlador de secuaces
     * @param mc controlador de misiones
     * @throws PersistenceException si no se puede crear la carpeta o escribir algún fichero
     */
    public void save(HenchmanController hc, MissionController mc) {
        createDirectory();
        files.write(DIRECTORY.resolve(HenchmanPersistence.FILE_NAME), henchmen.toJson(hc));
        files.write(DIRECTORY.resolve(MissionPersistence.FILE_NAME), missions.toJson(mc));
    }

    /**
     * Carga el estado del sistema. Si falta algun fichero esa parte queda vacía.
     * Los controladores han de estar vacios. (Pensado para ejecutarse al abrir aplicacion)
     *
     * @param hc controlador de secuaces donde se restauran
     * @param mc controlador de misiones donde se restauran
     * @throws PersistenceException si no se puede crear la carpeta, algun fichero
     * es invalido o hay error de dominio
     */
    public void load(HenchmanController hc, MissionController mc) {
        createDirectory();
        henchmen.restore(files.read(DIRECTORY.resolve(HenchmanPersistence.FILE_NAME)), hc);
        missions.restore(files.read(DIRECTORY.resolve(MissionPersistence.FILE_NAME)), mc);
    }

    /**
     * Siempre intenta crear directorio, este metodo no falla si ya existe
     */
    private void createDirectory() {
        try {
            Files.createDirectories(DIRECTORY);
        } catch (IOException e) {
            throw new PersistenceException("Could not create the folder " + DIRECTORY.toAbsolutePath(), e);
        }
    }
}
