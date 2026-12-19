package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Mission;

/**
 * Criterio que prioriza el impacto de la mision (su botin mas el de las que desbloquea)
 * En caso de empate prefiere la menor probabilidad de fallo y despues menos secuaces
 * @author Ángel Espinosa Corrales
 *
 * */
public class ImpactCriterion implements PriorityCriterion {
    @Override
    public double priority(Mission m) {
        return m.getImpact();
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
