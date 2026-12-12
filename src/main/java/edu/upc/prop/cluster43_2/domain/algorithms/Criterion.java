package edu.upc.prop.cluster43_2.domain.algorithms;
/**
 * @author Ángel Espinosa Corrales
 *
 * */
public enum Criterion {
    DEFAULT,
    LOOT;

    /**
     * Devuelve el criterio segun el indice del enum
     * En caso de ser un indice invalido devuelve DEFAULT
     * @param i Indice
     * @return Valor del criterio
     */
    public static Criterion getCriterion(int i) {
        if(i<0 || i>= Criterion.values().length){
            return DEFAULT;
        }
        return Criterion.values()[i];
    }
}
