package edu.upc.prop.cluster43_2.domain.algorithms;
/**
 * Criterios de prioridad de las misiones para planificar y asignar automaticamente
 * @author Ángel Espinosa Corrales
 *
 * */
public enum Criterion {
    /**
     * Botin de la mision
     */
    LOOT,
    /**
     * Botin de la mision mas el de las misiones que desbloquea
     */
    IMPACT,
    /**
     * Parte del botin que se queda el Don
     */
    DON_PROFIT;

    /**
     * Devuelve el criterio segun el indice del enum
     * En caso de ser un indice invalido devuelve DEFAULT
     * @param i Indice
     * @return Valor del criterio
     */
    public static Criterion getCriterion(int i) {
        if(i<0 || i>= Criterion.values().length){
            return LOOT;
        }
        return Criterion.values()[i];
    }
}
