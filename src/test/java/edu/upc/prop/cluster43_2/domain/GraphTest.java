package edu.upc.prop.cluster43_2.domain;

import edu.upc.prop.cluster43_2.domain.exceptions.AlreadyExistsException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;
import edu.upc.prop.cluster43_2.domain.model.Graph;
import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Test para la clase Graph.
 * <p>
 * Fixture: antes de cada test se crea un grafo vacío de tipo Graph<String, String>.
 * Para simplificar, el valor de cada nodo es su clave en minúsculas (nodo "A" con valor "a").
 *
 * @author Marc Guardi Porras
 */
public class GraphTest {
    private Graph<String, String> g;

    @Before
    public void setUp() {
        g = new Graph<>();
    }

    // Añade al grafo un nodo por cada clave, con la clave en minúsculas como valor
    private void addNodes(String... keys) {
        for (String key : keys) {
            g.addNode(key, key.toLowerCase());
        }
    }

    /**
     * Objetivo: crear un grafo vacío.
     * Entrada: new Graph<String, String>()
     * Salida esperada: getKeys() y getAll() devuelven listas vacías
     * Clase: grafo sin nodos, caja negra
     */
    @Test
    public void constructorCreatesEmptyGraph() {
        assertTrue(g.getKeys().isEmpty());
        assertTrue(g.getAll().isEmpty());
    }

    /**
     * Objetivo: añadir un nodo al grafo.
     * Entrada: grafo vacío, g.addNode("A", "a")
     * Salida esperada: contains("A") devuelve true y get("A") devuelve "a"
     * Clase: clave nueva y valor no nulo (válida), caja negra
     */
    @Test
    public void addNodeValidNodeAddsNode() {
        g.addNode("A", "a");

        assertTrue(g.contains("A"));
        assertEquals("a", g.get("A"));
    }

    /**
     * Objetivo: lanzar una excepción al añadir un nodo con una clave que ya existe y mantener el valor original.
     * Entrada: grafo con el nodo "A" de valor "a", g.addNode("A", "otro")
     * Salida esperada: una excepción de tipo AlreadyExistsException y get("A") sigue devolviendo "a"
     * Clase: clave repetida (inválida), caja negra
     */
    @Test
    public void addNodeRepeatedKeyThrowsException() {
        addNodes("A");

        try {
            g.addNode("A", "otro");
            fail("Expected AlreadyExistsException to be thrown");
        }
        catch (AlreadyExistsException e) {
            assertEquals("a", g.get("A"));
        }
    }

    /**
     * Objetivo: lanzar una excepción al añadir un nodo con clave nula.
     * Entrada: grafo vacío, g.addNode(null, "a")
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: clave nula (inválida), caja negra
     */
    @Test(expected = InvalidDataException.class)
    public void addNodeNullKeyThrowsException() {
        g.addNode(null, "a");
    }

    /**
     * Objetivo: lanzar una excepción al añadir un nodo con valor nulo.
     * Entrada: grafo vacío, g.addNode("A", null)
     * Salida esperada: una excepción de tipo InvalidDataException y el grafo sigue vacío
     * Clase: valor nulo (inválida), caja negra
     */
    @Test
    public void addNodeNullValueThrowsException() {
        try {
            g.addNode("A", null);
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertFalse(g.contains("A"));
        }
    }

    /**
     * Objetivo: lanzar una excepción al pedir el valor de un nodo que no existe.
     * Entrada: grafo con el nodo "A", g.get("B")
     * Salida esperada: una excepción de tipo NotFoundException
     * Clase: clave inexistente (inválida), caja negra
     */
    @Test(expected = NotFoundException.class)
    public void getNonexistentKeyThrowsException() {
        addNodes("A");
        g.get("B");
    }

    /**
     * Objetivo: indicar que no existe un nodo con una clave que no se ha añadido.
     * Entrada: grafo con el nodo "A", g.contains("B")
     * Salida esperada: false
     * Clase: clave inexistente, caja negra
     */
    @Test
    public void containsNonexistentKeyReturnsFalse() {
        addNodes("A");
        assertFalse(g.contains("B"));
    }

    /**
     * Objetivo: lanzar una excepción al comprobar si existe un nodo con clave nula.
     * Entrada: grafo vacío, g.contains(null)
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: clave nula (inválida), caja negra
     */
    @Test(expected = InvalidDataException.class)
    public void containsNullKeyThrowsException() {
        g.contains(null);
    }

    /**
     * Objetivo: devolver las claves y los valores ordenados por clave.
     * Entrada: grafo vacío, se añaden los nodos "C", "A" y "B" en ese orden
     * Salida esperada: getKeys() devuelve [A, B, C] y getAll() devuelve [a, b, c]
     * Clase: nodos añadidos desordenados, caja negra
     */
    @Test
    public void getKeysAndGetAllReturnSortedByKey() {
        addNodes("C", "A", "B");

        assertEquals(List.of("A", "B", "C"), g.getKeys());
        assertEquals(List.of("a", "b", "c"), g.getAll());
    }

    /**
     * Objetivo: añadir una arista entre dos nodos.
     * Entrada: grafo con los nodos "A" y "B", g.addEdge("A", "B")
     * Salida esperada: successors("A") devuelve [b] y predecessors("B") devuelve [a]
     * Clase: arista entre nodos existentes sin crear ciclo (válida), caja negra
     */
    @Test
    public void addEdgeValidEdgeAddsEdge() {
        addNodes("A", "B");

        g.addEdge("A", "B");

        assertEquals(List.of("b"), g.successors("A"));
        assertEquals(List.of("a"), g.predecessors("B"));
    }

    /**
     * Objetivo: añadir una arista que ya existe sin duplicarla.
     * Entrada: grafo con la arista A -> B, g.addEdge("A", "B")
     * Salida esperada: successors("A") sigue devolviendo [b]
     * Clase: arista repetida (válida, sin efecto), caja negra
     */
    @Test
    public void addEdgeRepeatedEdgeDoesNotDuplicate() {
        addNodes("A", "B");
        g.addEdge("A", "B");

        g.addEdge("A", "B");

        assertEquals(List.of("b"), g.successors("A"));
        assertEquals(List.of("a"), g.predecessors("B"));
    }

    /**
     * Objetivo: lanzar una excepción al añadir una arista hacia un nodo que no existe.
     * Entrada: grafo con el nodo "A", g.addEdge("A", "B")
     * Salida esperada: una excepción de tipo NotFoundException y "A" sigue sin sucesores
     * Clase: nodo destino inexistente (inválida), caja negra
     */
    @Test
    public void addEdgeNonexistentNodeThrowsException() {
        addNodes("A");

        try {
            g.addEdge("A", "B");
            fail("Expected NotFoundException to be thrown");
        }
        catch (NotFoundException e) {
            assertTrue(g.successors("A").isEmpty());
        }
    }

    /**
     * Objetivo: lanzar una excepción al añadir una arista de un nodo a sí mismo.
     * Entrada: grafo con el nodo "A", g.addEdge("A", "A")
     * Salida esperada: una excepción de tipo InvalidDataException y "A" sigue sin sucesores
     * Clase: arista que crea un ciclo de un nodo (inválida), caja negra
     */
    @Test
    public void addEdgeSelfLoopThrowsException() {
        addNodes("A");

        try {
            g.addEdge("A", "A");
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertTrue(g.successors("A").isEmpty());
        }
    }

    /**
     * Objetivo: lanzar una excepción al añadir la arista inversa de una que ya existe.
     * Entrada: grafo con la arista A -> B, g.addEdge("B", "A")
     * Salida esperada: una excepción de tipo InvalidDataException y "B" sigue sin sucesores
     * Clase: arista que crea un ciclo directo (inválida), caja negra
     */
    @Test
    public void addEdgeDirectCycleThrowsException() {
        addNodes("A", "B");
        g.addEdge("A", "B");

        try {
            g.addEdge("B", "A");
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertTrue(g.successors("B").isEmpty());
        }
    }

    /**
     * Objetivo: lanzar una excepción al añadir una arista que cierra un ciclo pasando por otro nodo.
     * Entrada: grafo con las aristas A -> B y B -> C, g.addEdge("C", "A")
     * Salida esperada: una excepción de tipo InvalidDataException y "C" sigue sin sucesores
     * Clase: arista que crea un ciclo indirecto (inválida), caja blanca (recorrido de reaches)
     */
    @Test
    public void addEdgeIndirectCycleThrowsException() {
        addNodes("A", "B", "C");
        g.addEdge("A", "B");
        g.addEdge("B", "C");

        try {
            g.addEdge("C", "A");
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertTrue(g.successors("C").isEmpty());
        }
    }

    /**
     * Objetivo: permitir dos caminos distintos hacia el mismo nodo, porque no forman un ciclo.
     * Entrada: grafo con los nodos A, B, C y D, aristas A -> B, A -> C, B -> D y C -> D
     * Salida esperada: no se lanza excepción y predecessors("D") devuelve [b, c]
     * Clase: dos caminos al mismo nodo sin ciclo (válida), caja blanca (reaches no confunde esto con un ciclo)
     */
    @Test
    public void addEdgeTwoPathsToSameNodeIsNotCycle() {
        addNodes("A", "B", "C", "D");

        g.addEdge("A", "B");
        g.addEdge("A", "C");
        g.addEdge("B", "D");
        g.addEdge("C", "D");

        assertEquals(List.of("b", "c"), g.predecessors("D"));
    }

    /**
     * Objetivo: eliminar un nodo junto con sus aristas.
     * Entrada: grafo con las aristas A -> B y B -> C, g.removeNode("B")
     * Salida esperada: "B" no existe, "A" no tiene sucesores y "C" no tiene predecesores
     * Clase: nodo existente con aristas de entrada y salida (válida), caja negra
     */
    @Test
    public void removeNodeRemovesNodeAndItsEdges() {
        addNodes("A", "B", "C");
        g.addEdge("A", "B");
        g.addEdge("B", "C");

        g.removeNode("B");

        assertFalse(g.contains("B"));
        assertTrue(g.successors("A").isEmpty());
        assertTrue(g.predecessors("C").isEmpty());
    }

    /**
     * Objetivo: volver a añadir un nodo eliminado sin que recupere sus aristas antiguas.
     * Entrada: grafo con la arista A -> B, g.removeNode("B") y después g.addNode("B", "b")
     * Salida esperada: "B" existe y no tiene predecesores
     * Clase: nodo eliminado y añadido de nuevo, caja negra
     */
    @Test
    public void removeNodeAndAddAgainHasNoOldEdges() {
        addNodes("A", "B");
        g.addEdge("A", "B");

        g.removeNode("B");
        g.addNode("B", "b");

        assertTrue(g.contains("B"));
        assertTrue(g.predecessors("B").isEmpty());
        assertTrue(g.successors("A").isEmpty());
    }

    /**
     * Objetivo: lanzar una excepción al eliminar un nodo que no existe.
     * Entrada: grafo con el nodo "A", g.removeNode("B")
     * Salida esperada: una excepción de tipo NotFoundException y "A" sigue existiendo
     * Clase: clave inexistente (inválida), caja negra
     */
    @Test
    public void removeNodeNonexistentKeyThrowsException() {
        addNodes("A");

        try {
            g.removeNode("B");
            fail("Expected NotFoundException to be thrown");
        }
        catch (NotFoundException e) {
            assertEquals(List.of("A"), g.getKeys());
        }
    }

    /**
     * Objetivo: eliminar una arista.
     * Entrada: grafo con la arista A -> B, g.removeEdge("A", "B")
     * Salida esperada: "A" no tiene sucesores y "B" no tiene predecesores, pero los dos nodos siguen existiendo
     * Clase: arista existente (válida), caja negra
     */
    @Test
    public void removeEdgeValidEdgeRemovesEdge() {
        addNodes("A", "B");
        g.addEdge("A", "B");

        g.removeEdge("A", "B");

        assertTrue(g.successors("A").isEmpty());
        assertTrue(g.predecessors("B").isEmpty());
        assertTrue(g.contains("A"));
        assertTrue(g.contains("B"));
    }

    /**
     * Objetivo: permitir la arista inversa después de eliminar la arista original.
     * Entrada: grafo con la arista A -> B, g.removeEdge("A", "B") y después g.addEdge("B", "A")
     * Salida esperada: no se lanza excepción y successors("B") devuelve [a]
     * Clase: arista que antes creaba un ciclo y ahora no (válida), caja negra
     */
    @Test
    public void removeEdgeAllowsReverseEdge() {
        addNodes("A", "B");
        g.addEdge("A", "B");

        g.removeEdge("A", "B");
        g.addEdge("B", "A");

        assertEquals(List.of("a"), g.successors("B"));
    }

    /**
     * Objetivo: lanzar una excepción al eliminar una arista que no existe.
     * Entrada: grafo con los nodos "A" y "B" sin aristas, g.removeEdge("A", "B")
     * Salida esperada: una excepción de tipo NotFoundException
     * Clase: arista inexistente entre nodos existentes (inválida), caja negra
     */
    @Test(expected = NotFoundException.class)
    public void removeEdgeNonexistentEdgeThrowsException() {
        addNodes("A", "B");
        g.removeEdge("A", "B");
    }

    /**
     * Objetivo: devolver los sucesores y predecesores directos en orden de inserción.
     * Entrada: grafo con los nodos A, B, C y D, aristas A -> C, A -> B, D -> B
     * Salida esperada: successors("A") devuelve [c, b] y predecessors("B") devuelve [a, d]
     * Clase: nodo con varios sucesores y nodo con varios predecesores, caja negra
     */
    @Test
    public void successorsAndPredecessorsKeepInsertionOrder() {
        addNodes("A", "B", "C", "D");
        g.addEdge("A", "C");
        g.addEdge("A", "B");
        g.addEdge("D", "B");

        assertEquals(List.of("c", "b"), g.successors("A"));
        assertEquals(List.of("a", "d"), g.predecessors("B"));
    }

    /**
     * Objetivo: devolver listas vacías para un nodo sin aristas.
     * Entrada: grafo con el nodo "A" sin aristas, g.successors("A") y g.predecessors("A")
     * Salida esperada: listas vacías
     * Clase: nodo aislado, caja negra
     */
    @Test
    public void successorsAndPredecessorsOfIsolatedNodeAreEmpty() {
        addNodes("A");

        assertTrue(g.successors("A").isEmpty());
        assertTrue(g.predecessors("A").isEmpty());
    }

    /**
     * Objetivo: lanzar una excepción al pedir los sucesores de un nodo que no existe.
     * Entrada: grafo vacío, g.successors("A")
     * Salida esperada: una excepción de tipo NotFoundException
     * Clase: clave inexistente (inválida), caja negra
     */
    @Test(expected = NotFoundException.class)
    public void successorsNonexistentKeyThrowsException() {
        g.successors("A");
    }

    /**
     * Objetivo: devolver los ancestros directos e indirectos de un nodo.
     * Entrada: grafo con las aristas A -> B y B -> C, g.ancestors("C")
     * Salida esperada: los valores a y b
     * Clase: nodo con ancestros indirectos, caja negra
     */
    @Test
    public void ancestorsReturnsDirectAndIndirectPredecessors() {
        addNodes("A", "B", "C");
        g.addEdge("A", "B");
        g.addEdge("B", "C");

        Set<String> expected = new HashSet<>(List.of("a", "b"));
        assertEquals(expected, new HashSet<>(g.ancestors("C")));
    }

    /**
     * Objetivo: devolver cada ancestro una sola vez aunque se llegue a él por dos caminos.
     * Entrada: grafo con las aristas A -> B, A -> C, B -> D y C -> D, g.ancestors("D")
     * Salida esperada: los valores a, b y c, sin repetidos
     * Clase: ancestro alcanzable por dos caminos, caja blanca (conjunto visited)
     */
    @Test
    public void ancestorsWithTwoPathsHasNoRepeated() {
        addNodes("A", "B", "C", "D");
        g.addEdge("A", "B");
        g.addEdge("A", "C");
        g.addEdge("B", "D");
        g.addEdge("C", "D");

        List<String> ancestors = g.ancestors("D");

        assertEquals(3, ancestors.size());
        assertEquals(new HashSet<>(List.of("a", "b", "c")), new HashSet<>(ancestors));
    }

    /**
     * Objetivo: devolver una lista vacía de ancestros para un nodo sin predecesores.
     * Entrada: grafo con la arista A -> B, g.ancestors("A")
     * Salida esperada: lista vacía
     * Clase: nodo sin predecesores, caja negra
     */
    @Test
    public void ancestorsOfNodeWithoutPredecessorsIsEmpty() {
        addNodes("A", "B");
        g.addEdge("A", "B");

        assertTrue(g.ancestors("A").isEmpty());
    }

    /**
     * Objetivo: copiar un grafo con sus nodos, valores y aristas.
     * Entrada: grafo con las aristas A -> B y B -> C, g.copy()
     * Salida esperada: la copia tiene las mismas claves, valores y aristas
     * Clase: grafo con nodos y aristas, caja negra
     */
    @Test
    public void copyHasSameNodesAndEdges() {
        addNodes("A", "B", "C");
        g.addEdge("A", "B");
        g.addEdge("B", "C");

        Graph<String, String> copy = g.copy();

        assertEquals(g.getKeys(), copy.getKeys());
        assertEquals(g.getAll(), copy.getAll());
        assertEquals(List.of("b"), copy.successors("A"));
        assertEquals(List.of("b"), copy.predecessors("C"));
    }

    /**
     * Objetivo: comprobar que modificar la copia no afecta al grafo original.
     * Entrada: grafo con la arista A -> B, copy = g.copy(), se añade el nodo "C" y la arista B -> C a la copia
     *          y se elimina la arista A -> B de la copia
     * Salida esperada: el original sigue con los nodos A y B y la arista A -> B, y sin el nodo C
     * Clase: modificación de la copia, caja blanca (estructura independiente)
     */
    @Test
    public void copyIsIndependentFromOriginal() {
        addNodes("A", "B");
        g.addEdge("A", "B");

        Graph<String, String> copy = g.copy();
        copy.addNode("C", "c");
        copy.addEdge("B", "C");
        copy.removeEdge("A", "B");

        assertEquals(List.of("A", "B"), g.getKeys());
        assertEquals(List.of("b"), g.successors("A"));
        assertTrue(g.successors("B").isEmpty());
    }

    /**
     * Objetivo: copiar un grafo vacío.
     * Entrada: grafo vacío, g.copy()
     * Salida esperada: una copia sin nodos
     * Clase: grafo sin nodos, caja negra
     */
    @Test
    public void copyOfEmptyGraphIsEmpty() {
        assertTrue(g.copy().getKeys().isEmpty());
    }
}
