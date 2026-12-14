package edu.upc.prop.cluster43_2.persistence;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Datos leidos de los ficheros de persistencia, tal como estan guardados.
 * Dentro estan definidas los otros records con info especifica de cada objeto del dominio.
 * @param henchmen secuaces guardados
 * @param missions misiones guardadas
 * @param rounds rondas del historial, en orden, cada una con sus intentos
 *
 * @author Patricio André Rojas Condori
 */
public record FileData(List<HenchmanData> henchmen, List<MissionData> missions, List<RoundData> rounds) {

    /**
     * Infode henchman
     *
     * @param name nombre
     * @param specialty especialidad tal como esta en el fichero
     * @param age edad o null
     * @param phone telefono o null
     * @param balance dinero acumulado
     * @param liquidated si esta liquidado
     */
    public record HenchmanData(String name, String specialty, Integer age, String phone,
                               double balance, boolean liquidated) { }

    /**
     * Info de mision
     *
     * @param name nombre
     * @param loot botin
     * @param failureProb probabilidad de fallo en rango [0.0, 1.0]
     * @param requiredRoles plantilla necesaria de la mision
     * @param prerequisites prerrequisitos directos
     * @param archived si esta archivada
     * @param impact impacto de la mision materializado
     */
    public record MissionData(String name, double loot, double failureProb, Map<String, Integer> requiredRoles,
                              List<String> prerequisites, boolean archived, double impact) { }

    /**
     * Info de una ronda
     *
     * @param number numero de ronda, empezando por 1
     * @param timestamp fecha de la ronda
     * @param attempts intentos de la ronda
     */
    public record RoundData(int number, LocalDateTime timestamp, List<AttemptData> attempts) { }

    /**
     * Attempt ya resuelto
     *
     * @param mission nombre de la mision
     * @param number numero del intento de la mision
     * @param status estado del intento
     * @param loot botin
     * @param donShare parte del botin que se queda el Don
     * @param assignments rol asignado a cada secuaz
     */
    public record AttemptData(String mission, int number, String status, double loot, double donShare,
                              Map<String, String> assignments) { }
}
