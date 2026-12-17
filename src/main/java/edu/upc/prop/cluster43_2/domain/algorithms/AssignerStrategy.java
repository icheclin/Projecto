package edu.upc.prop.cluster43_2.domain.algorithms;
/**
 * @author Ángel Espinosa Corrales
 *
 * */
public enum AssignerStrategy {
    BEST_STEP,
    SORTED,
    DYNAMIC;

    /**
     * Devuelve la estrategia segun el indice del enum
     * En caso de ser un indice invalido devuelve el valor por defecto
     * @param i Indice
     * @return Valor de la estrategia
     */
    public static AssignerStrategy getStrategy(int i) {
        if(i<0 || i>= AssignerStrategy.values().length){
            return BEST_STEP;
        }
        return AssignerStrategy.values()[i];
    }
}
