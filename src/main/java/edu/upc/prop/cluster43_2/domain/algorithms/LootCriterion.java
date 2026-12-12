package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Mission;

/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class LootCriterion implements PriorityCriterion {

    @Override
    public int compare(Mission m1, Mission m2) {
        int bool; //Las funciones de comparar definen valor >0 si el primer valor mayor, <0 si es menor y =0 si son iguales
        bool = Double.compare(m1.getLoot(),m2.getLoot());
        if(bool!=0) return bool;
        bool = Double.compare(m1.getFailureProb(),m2.getFailureProb())*-1; //-1 para revertir la comparacion, preferimos la probabilidad de fallo más baja
        if(bool!=0) return bool;
        bool = Integer.compare(m1.getHenchmanCount(),m2.getHenchmanCount())*-1; //-1 para revertir la comparacion, preferimos la menos cantidad de secuaces posible más baja
        return bool;
    }

    @Override
    public double priority(Mission m) {
        return m.getLoot();
    }
}