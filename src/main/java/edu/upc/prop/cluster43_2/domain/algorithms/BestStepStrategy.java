package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Henchman;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class BestStepStrategy implements AutoAssignerStrategy{
    @Override
    public void assign(List<Mission> missions, Map<Role, LinkedList<Henchman>> unassigned, PriorityCriterion p) {

    }
}
