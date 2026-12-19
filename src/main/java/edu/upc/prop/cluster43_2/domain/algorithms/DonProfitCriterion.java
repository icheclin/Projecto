package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Mission;
/**
 * Criterio que prioriza la parte del botin que se queda el Don (botin por 1 - parte del equipo)
 * En caso de empate prefiere la menor probabilidad de fallo y despues menos secuaces
 * @author Ángel Espinosa Corrales
 *
 * */
public class DonProfitCriterion implements PriorityCriterion {
    @Override
    public double priority(Mission m) {
        return m.getLoot() * (1 - m.getHenchmanShare());
    }

    @Override
    public int compare(Mission m1, Mission m2) {
        int c = Double.compare(priority(m1), priority(m2));
        if (c != 0) return c;
        c = Double.compare(m2.getFailureProb(), m1.getFailureProb());
        if (c != 0) return c;
        return Integer.compare(m2.getHenchmanCount(), m1.getHenchmanCount());
    }
}