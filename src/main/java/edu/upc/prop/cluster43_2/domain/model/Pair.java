package edu.upc.prop.cluster43_2.domain.model;
/**
 * Pareja de dos valores, se usa para devolver dos resultados a la vez
 * @param <K> Tipo de la clave
 * @param <V> Tipo del valor
 * @author Ángel Espinosa Corrales
 *
 * */
public class Pair<K, V> {
    private K key;
    private V value;

    /**
     * Crea una pareja vacia
     * Sin uso actualmente
     */
    public Pair() { }

    /**
     * Crea una pareja con los dos valores
     * @param key Clave
     * @param value Valor
     */
    public Pair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    /**
     * @return Devuelve la clave
     */
    public K getKey() {
        return key;
    }

    /**
     * @return Devuelve el valor
     */
    public V getValue() {
        return value;
    }

    /**
     * Cambia la clave
     * @param key Nueva clave
     */
    public void setKey(K key) {
        this.key = key;
    }

    /**
     * Cambia el valor
     * @param value Nuevo valor
     */
    public void setValue(V value) {
        this.value = value;
    }
}