package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Graph;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.MissionStatus;

import java.util.*;

/**
 * @author Wanghan Marc Cui
 */
public class HeistPlanner {
    /**
     * Ordena todas las misiones no completadas en orden decreciente según criterion.
     * Respetando siempre que una misión no puede aparecer antes que sus predecesores/prerrequisitos.
     * @param graph DAG donde se guardan todas las misiones del sistema.
     * @param criterion Criterio de prioridad en la que se ordenarán las misiones, del tipo PriorityCriterion.java.
     * @return Lista de misiones ordenadas de forma decreciente según criterion, donde una misión nunca aparecerá antes que ninguna de sus dependencias.
     */
    public List<Mission> plan (Graph<String, Mission> graph, PriorityCriterion criterion) {
        // Inicializamos las variables
        List<Mission> result = new ArrayList<>();
        Map<Mission, Integer> pendingPrerequisites = new HashMap<>();
        // Queremos un max-heap, por lo que se invierte la comparación del comparator.
        PriorityQueue<Mission> Q = new PriorityQueue<>(criterion.comparator().reversed());

        // Inicializamos el vector de IncompletedPredecessors y la priorityQueue Q.
        for (Mission m : graph.getAll()) {
            // Omitimos las misiones ya completadas.
            if (m.getStatus() != MissionStatus.COMPLETED) {
                int sum = 0;
                for (Mission pre : graph.predecessors(m.getName())) {
                    if (pre.getStatus() != MissionStatus.COMPLETED)
                        sum++;
                }
                pendingPrerequisites.put(m, sum);
                if (sum == 0) Q.add(m);
            }
        }

        // Recorremos el resto de misiones.
        while (!Q.isEmpty()) {
            Mission actual = Q.remove();
            // Para cada misión en la cola:
            // 1. Lo añadimos al resultado final.
            result.add(actual);
            // 2. Obtenemos sus successors.

            for (Mission successor : graph.successors(actual.getName())) {
                // Por cada successor:
                // 2.1 Restamos en 1 la cantidad de predecesores incompletos que tiene.
                pendingPrerequisites.put(successor, pendingPrerequisites.get(successor) - 1);
                // 2.2 Si no le quedan prerrequisitos, se añade a la cola.
                if (pendingPrerequisites.get(successor) == 0) {
                    Q.add(successor);
                }
            }
        }
        return result;
    }
}
