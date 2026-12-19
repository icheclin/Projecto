package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Mission;

import java.util.Comparator;

/**
 * Criterio de prioridad entre misiones, lo usan el planificador y la asignacion automatica
 * @author Ángel Espinosa Corrales
 *
 * */
public interface PriorityCriterion {
     /**
      * Devuelve el valor de la prioridad
      * @param m Mision de la que devolver el criterio
      * @return Devuelve un valor que representa el peso del criterio
      */
     double priority(Mission m);

     /**
      * Compara dos misiones
      * @param m1 Mision 1
      * @param m2 Mision 2
      * @return Devuelve como se compara Mision 1 respecto Mision 2
      * > 0 Si el la primera mision es mayor
      * < 0 Si la segunda mision es mayor
      * 0 si ambas misiones son iguales
      */
     int compare(Mission m1, Mission m2);

     /**
      * Objeto tipo comparado para ordenar según criterio
      * @return Devuelve un objetivo tipo comparador
      */
     default Comparator<Mission> comparator() {
          return this::compare;
     }
}