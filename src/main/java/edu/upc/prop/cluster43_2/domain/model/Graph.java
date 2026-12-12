package edu.upc.prop.cluster43_2.domain.model;

import edu.upc.prop.cluster43_2.domain.exceptions.AlreadyExistsException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;

import java.util.*;

/**
 * Grafo dirigido acíclico genérico indexado por clave.
 * <p>
 * Una arista {@code from -> to} indica que {@code from} es prerrequisito de {@code to}.
 * No se permite ninguna arista que cree un ciclo.
 *
 * @param <K> tipo de la clave de cada nodo
 * @param <V> tipo del valor de cada nodo
 * @author Marc Guardi Porras
 */
public class Graph<K extends Comparable<K>, V> {
    // Nodos ordenados por clave
    private final TreeMap<K, Node<V>> nodes = new TreeMap<>();

    // pred: nodos de los que depende; succ: nodos que dependen de él
    private static class Node<V> {
        final V value;
        final Set<Node<V>> pred = new LinkedHashSet<>();
        final Set<Node<V>> succ = new LinkedHashSet<>();

        Node(V value) {
            this.value = value;
        }
    }

    /**
     * Crea un grafo vacío.
     */
    public Graph() {
    }

    /**
     * Devuelve el valor del nodo con la clave dada.
     *
     * @param key clave del nodo
     * @return valor del nodo
     * @throws InvalidDataException si la clave es nula
     * @throws NotFoundException si no existe un nodo con esa clave
     */
    public V get(K key) {
        return getNode(key).value;
    }

    /**
     * Devuelve los valores de todos los nodos, ordenados por clave.
     *
     * @return lista de valores, vacía si no hay nodos
     */
    public List<V> getAll() {
        return listValues(nodes.values());
    }

    /**
     * Devuelve las claves de todos los nodos, ordenadas.
     *
     * @return lista de claves, vacía si no hay nodos
     */
    public List<K> getKeys() {
        return new ArrayList<>(nodes.keySet());
    }

    /**
     * Indica si existe un nodo con la clave dada.
     *
     * @param key clave del nodo
     * @return {@code true} si existe
     * @throws InvalidDataException si la clave es nula
     */
    public boolean contains(K key) {
        if (key == null) {
            throw new InvalidDataException("Key can't be null");
        }
        return nodes.containsKey(key);
    }

    /**
     * Añade un nodo sin aristas.
     *
     * @param key   clave del nodo
     * @param value valor del nodo
     * @throws InvalidDataException si la clave o el valor son nulos
     * @throws AlreadyExistsException si ya existe un nodo con esa clave
     */
    public void addNode(K key, V value) {
        if (contains(key)) {
            throw new AlreadyExistsException("A node with this key already exists: " + key);
        }
        if (value == null) {
            throw new InvalidDataException("Value can't be null");
        }

        nodes.put(key, new Node<>(value));
    }

    /**
     * Añade la arista {@code fromKey -> toKey}. Añadir una arista duplicada no tiene efecto. Coste O(V + E) por la
     * comprobación de ciclos.
     *
     * @param fromKey clave del nodo origen
     * @param toKey clave del nodo destino
     * @throws InvalidDataException si alguna clave es nula o si la arista crearía un ciclo
     * @throws NotFoundException si algún nodo no existe
     */
    public void addEdge(K fromKey, K toKey) {
        Node<V> fromNode = getNode(fromKey);
        Node<V> toNode = getNode(toKey);

        if (reaches(toNode, fromNode)) {
            throw new InvalidDataException("Adding the edge from " + fromKey + " to " + toKey + " would create a cycle");
        }

        fromNode.succ.add(toNode);
        toNode.pred.add(fromNode);
    }

    /**
     * Elimina un nodo y todas sus aristas.
     *
     * @param key clave del nodo
     * @throws InvalidDataException si la clave es nula
     * @throws NotFoundException si el nodo no existe
     */
    public void removeNode(K key) {
        Node<V> node = getNode(key);

        nodes.remove(key);
        for (Node<V> predNode : node.pred) {
            predNode.succ.remove(node);
        }
        for (Node<V> succNode : node.succ) {
            succNode.pred.remove(node);
        }
    }

    /**
     * Elimina la arista {@code fromKey -> toKey}.
     *
     * @param fromKey clave del nodo origen
     * @param toKey   clave del nodo destino
     * @throws InvalidDataException si alguna clave es nula
     * @throws NotFoundException si algún nodo o la arista no existen
     */
    public void removeEdge(K fromKey, K toKey) {
        Node<V> fromNode = getNode(fromKey);
        Node<V> toNode = getNode(toKey);

        if (!fromNode.succ.contains(toNode)) {
            throw new NotFoundException("Edge from " + fromKey + " to " + toKey + " does not exist");
        }

        fromNode.succ.remove(toNode);
        toNode.pred.remove(fromNode);
    }

    /**
     * Devuelve los predecesores directos de un nodo.
     *
     * @param key clave del nodo
     * @return valores de los predecesores, en orden de inserción; vacía si no tiene
     * @throws InvalidDataException si la clave es nula
     * @throws NotFoundException si el nodo no existe
     */
    public List<V> predecessors(K key) {
        return listValues(getNode(key).pred);
    }

    /**
     * Devuelve los sucesores directos de un nodo.
     *
     * @param key clave del nodo
     * @return valores de los sucesores, en orden de inserción; vacía si no tiene
     * @throws InvalidDataException si la clave es nula
     * @throws NotFoundException si el nodo no existe
     */
    public List<V> successors(K key) {
        return listValues(getNode(key).succ);
    }

    /**
     * Devuelve todos los predecesores de un nodo, directos e indirectos, sin repetidos. Coste O(V + E).
     *
     * @param key clave del nodo
     * @return valores de los ancestros, en orden recorrido; vacía si no tiene
     * @throws InvalidDataException si la clave es nula
     * @throws NotFoundException si el nodo no existe
     */
    public List<V> ancestors(K key) {
        Set<Node<V>> visited = new LinkedHashSet<>();
        collectAncestors(getNode(key), visited);
        return listValues(visited);
    }

    /**
     * Devuelve una copia del grafo con las mismas claves, valores y aristas. Coste O(V log V + E).
     * <p>
     * La estructura es independiente: añadir o eliminar nodos o aristas en la copia no afecta al original.
     * Los valores no se copian, son los mismos objetos en los dos grafos.
     *
     * @return copia del grafo
     */
    public Graph<K, V> copy() {
        Graph<K, V> copy = new Graph<>();
        // Para cada nodo original, asignar su nodo equivalente en la copia
        Map<Node<V>, Node<V>> equivalent = new HashMap<>();

        // Copiar los nodos
        for (Map.Entry<K, Node<V>> entry : nodes.entrySet()) {
            Node<V> original = entry.getValue();
            Node<V> newNode = new Node<>(original.value);
            copy.nodes.put(entry.getKey(), newNode);
            equivalent.put(original, newNode);
        }

        // Copiar las aristas entre los nodos equivalentes
        for (Node<V> original : nodes.values()) {
            Node<V> fromNode = equivalent.get(original);
            for (Node<V> succNode : original.succ) {
                Node<V> toNode = equivalent.get(succNode);
                fromNode.succ.add(toNode);
                toNode.pred.add(fromNode);
            }
        }

        return copy;
    }

    // Devuelve el nodo de la clave o lanza una excepción si no existe o si la clave es nula
    private Node<V> getNode(K key) {
        if (key == null) {
            throw new InvalidDataException("Key can't be null");
        }

        Node<V> node = nodes.get(key);
        if (node == null) {
            throw new NotFoundException("Node does not exist: " + key);
        }

        return node;
    }

    // Convierte los nodos en la lista de sus valores, manteniendo el orden
    private static <V> List<V> listValues(Collection<Node<V>> nodeCollection) {
        List<V> result = new ArrayList<>();
        for (Node<V> node : nodeCollection) {
            result.add(node.value);
        }
        return result;
    }

    // DFS por los predecesores que añade a visited todos los ancestros de node
    private void collectAncestors(Node<V> node, Set<Node<V>> visited) {
        for (Node<V> predNode : node.pred) {
            if (visited.add(predNode)) {
                collectAncestors(predNode, visited);
            }
        }
    }

    // Indica si hay un camino de fromNode a toNode (también si son el mismo nodo)
    private boolean reaches(Node<V> fromNode, Node<V> toNode) {
        Set<Node<V>> visited = new LinkedHashSet<>();
        return reaches(fromNode, toNode, visited);
    }

    // Recursión DFS para determinar si hay un camino de fromNode a toNode, visitando solo nodos no visitados
    private boolean reaches(Node<V> fromNode, Node<V> toNode, Set<Node<V>> visited) {
        // Caso base: si fromNode es igual a toNode, se ha encontrado un camino
        if (fromNode == toNode) {
            return true;
        }

        // Caso recursivo: explorar los sucesores no visitados de fromNode
        for (Node<V> succNode : fromNode.succ) {
            if (visited.add(succNode) && reaches(succNode, toNode, visited)) {
                return true;
            }
        }

        return false;
    }
}