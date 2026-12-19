package edu.upc.prop.cluster43_2.domain.algorithms;
/**
 * Algoritmos disponibles para la asignacion automatica de secuaces
 * @author Ángel Espinosa Corrales
 *
 * */
public enum AssignerStrategy {
    /**
     * Voraz, en cada paso escoge la mision con mas valor esperado por especialista
     */
    BEST_STEP,
    /**
     * Ordena las misiones por valor esperado y las escoge mientras queden secuaces, sin mirar especialistas
     */
    SORTED,
    /**
     * Programacion dinamica exacta sobre misiones, secuaces y especialistas por rol
     */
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
