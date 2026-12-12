package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Graph;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.MissionStatus;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * @author Wanghan Marc Cui
 */
public class HeistPlannerTest {

    private final HeistPlanner planner = new HeistPlanner();
    private final PriorityCriterion criterion = new LootCriterion();

    // ===================================================
    // MÉTODOS AUXILIARES
    // ===================================================

    /**
     * Mock de una misión con 4 parámetros:
     * @param graph Grafo donde se guardan las misiones
     * @param name nombre de la misión
     * @param loot botín de la misión, mayor a 0
     * @param status estado de la misión, del tipo MissionStatus.
     * @return mock de la misión con los parámetros introducidos.
     */
    private Mission addMission(
            Graph<String, Mission> graph,
            String name,
            double loot,
            MissionStatus status)
    {
        Mission mission = mock(Mission.class);
        when(mission.getName()).thenReturn(name);
        when(mission.getLoot()).thenReturn(loot);
        when(mission.getStatus()).thenReturn(status);
        graph.addNode(name, mission);
        return mission;
    }

    /**
     * Mock de una misión AVAILABLE con 3 parámetros:
     * @param graph Grafo donde se guardan las misiones
     * @param name nombre de la misión
     * @param loot botín de la misión, mayor a 0
     * @return mock de la misión con los parámetros introducidos.
     */
    private Mission addMission(
            Graph<String, Mission> graph,
            String name,
            double loot)
    {
        return addMission(graph, name, loot, MissionStatus.AVAILABLE);
    }

    // ===================================================
    // TESTS
    // ===================================================

    @Test
    public void planEmptyGraph() {
        // Inicialización:
        Graph<String, Mission> graph = new Graph<>();

        List<Mission> plan = planner.plan(graph, criterion);

        // Asserts:
        assertTrue(plan.isEmpty());
    }

    @Test
    public void planSingleMission() {
        // Inicialización:
        Graph<String, Mission> graph = new Graph<>();

        // Misiones sin completar:
        Mission a = addMission(graph, "A", 100.0);

        List<Mission> plan = planner.plan(graph, criterion);

        // Asserts:
        assertEquals(List.of(a), plan);
    }

    @Test
    public void planIndependentMissions() {
        // Inicialización:
        Graph<String, Mission> graph = new Graph<>();

        // Misiones sin completar:
        Mission a = addMission(graph, "A", 10.0);
        Mission b = addMission(graph, "B", 30.0);
        Mission c = addMission(graph, "C", 20.0);

        List<Mission> plan = planner.plan(graph, criterion);

        // Asserts:
        assertEquals(Arrays.asList(b, c, a), plan);
    }

    @Test
    public void planLinearDependency() {
        // Inicialización:
        Graph<String, Mission> graph = new Graph<>();

        // Misiones sin completar:
        Mission a = addMission(graph, "A", 10.0);
        Mission b = addMission(graph, "B", 15.0);
        Mission c = addMission(graph, "C", 30.0);

        // Dependencias:
        graph.addEdge("A", "B");
        graph.addEdge("B", "C");

        List<Mission> plan = planner.plan(graph, criterion);

        // Asserts:
        assertEquals(Arrays.asList(a, b, c), plan);
    }

    @Test
    public void planMultiplePrerequisites() {
        // Inicialización:
        Graph<String, Mission> graph = new Graph<>();

        // Misiones sin completar:
        Mission a = addMission(graph, "A", 10.0);
        Mission b = addMission(graph, "B", 15.0);
        Mission c = addMission(graph, "C", 30.0);

        // Dependencias:
        graph.addEdge("A", "C");
        graph.addEdge("B", "C");

        List<Mission> plan = planner.plan(graph, criterion);

        // Asserts:
        assertEquals(Arrays.asList(b, a, c), plan);
    }

    @Test
    public void planMixedCase() {
        // Inicialización:
        Graph<String, Mission> graph = new Graph<>();

        // Misiones sin completar:
        Mission a = addMission(graph, "A", 30.0);
        Mission b = addMission(graph, "B", 10.0);
        Mission c = addMission(graph, "C", 20.0);

        // Dependencias:
        graph.addEdge("A", "C");

        List<Mission> plan = planner.plan(graph, criterion);

        // Asserts:
        assertEquals(Arrays.asList(a, c, b), plan);
    }

    @Test
    public void planCompletedMission() {
        // Inicialización:
        Graph<String, Mission> graph = new Graph<>();

        // Misiones completadas:
        addMission(graph, "COMPLETED", 10.0, MissionStatus.COMPLETED);

        List<Mission> plan = planner.plan(graph, criterion);

        // Asserts:
        assertTrue(plan.isEmpty());
    }

    @Test
    public void planMissionWithCompletedPrerequisite() {
        // Inicialización:
        Graph<String, Mission> graph = new Graph<>();

        // Misiones completadas:
        Mission a = addMission(graph, "A", 10.0, MissionStatus.COMPLETED);

        // Misiones sin completar:
        Mission b = addMission(graph, "B", 10.0);

        // Dependencias:
        graph.addEdge("A", "B");

        List<Mission> plan = planner.plan(graph, criterion);

        // Asserts:
        assertFalse(plan.contains(a));
        assertEquals(List.of(b), plan);
    }

    @Test
    public void planMissionWithPartiallyCompletedPrerequisites() {
        // Inicialización:
        Graph<String, Mission> graph = new Graph<>();

        // Misiones completadas:
        addMission(graph, "A", 10.0, MissionStatus.COMPLETED);

        // Misiones sin completar:
        Mission b = addMission(graph, "B", 10.0);
        Mission c = addMission(graph, "C", 30.0);

        // Dependencias:
        graph.addEdge("A", "C");
        graph.addEdge("B", "C");

        List<Mission> plan = planner.plan(graph, criterion);

        // Asserts:
        assertEquals(Arrays.asList(b, c), plan);
    }

    @Test
    public void planComplexGraph() {
        // Inicialización:
        Graph<String, Mission> graph = new Graph<>();

        // Misiones completadas:
        addMission(graph, "G", 100.0, MissionStatus.COMPLETED);

        // Misiones sin completar:
        Mission a = addMission(graph, "A", 10.0);
        Mission b = addMission(graph, "B", 30.0);
        Mission c = addMission(graph, "C", 20.0);
        Mission d = addMission(graph, "D", 50.0);
        Mission e = addMission(graph, "E", 40.0);
        Mission f = addMission(graph, "F", 60.0);

        // Dependencias:
        graph.addEdge("A", "D");
        graph.addEdge("B", "D");
        graph.addEdge("B", "E");
        graph.addEdge("C", "E");
        graph.addEdge("G", "E");
        graph.addEdge("D", "F");
        graph.addEdge("E", "F");

        List<Mission> plan = planner.plan(graph, criterion);

        // Asserts:
        assertEquals(new HashSet<>(Arrays.asList(a, b, c, d, e, f)), new HashSet<>(plan));
    }
}