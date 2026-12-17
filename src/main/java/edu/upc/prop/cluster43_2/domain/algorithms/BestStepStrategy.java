package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Henchman;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class BestStepStrategy implements AutoAssignerStrategy{
    @Override
    public List<Mission> select(List<Mission> missions, int henchmenLeft,Map<Role, Integer> available, PriorityCriterion c) {
        return new ArrayList<>();
    }
}
