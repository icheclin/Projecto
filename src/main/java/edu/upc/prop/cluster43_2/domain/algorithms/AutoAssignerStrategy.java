package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.List;
import java.util.Map;
/**
 * Estrategia que decide que misiones se dotan en la asignacion automatica
 * @author Ángel Espinosa Corrales
 *
 * */
public interface AutoAssignerStrategy {
    /**
     * Decide qué misiones asignar y en qué orden, sin tocar ningún secuaz.
     * @param missions Misiones candidatas
     * @param henchmenLeft Cantidad de secuaces que se pueden asignar
     * @param available secuaces disponibles por rol (solo cantidades)
     * @param c Criterio de prioridad de las misiones
     * @return misiones a dotar, en el orden en que se les darán los especialistas
     */
    List<Mission> select(List<Mission> missions, int henchmenLeft,Map<Role, Integer> available, PriorityCriterion c);
}
