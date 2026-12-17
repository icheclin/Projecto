package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.*;

/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class SortedStrategy implements AutoAssignerStrategy{
    @Override
    public List<Mission> select(List<Mission> missions, int henchmenLeft,Map<Role, Integer> available, PriorityCriterion c) {
        if (missions.isEmpty() || henchmenLeft <= 0) return new ArrayList<>();
        //Ordeno la lista de misiones segun el criterio
        Comparator<Mission> cmp = Comparator.comparingDouble(a -> c.priority(a) * (1 - a.getFailureProb()));
        List<Mission> order = new ArrayList<>(missions);
        order.sort(cmp.reversed());
        //Contador de cuanta gente he dicho que necesitaré
        int used_people = 0;
        LinkedList<Mission> chosen = new LinkedList<>();
        //Recorro las misiones en orden
        for (int i = 0;i<order.size();i++){
            Mission m = order.get(i);
            if (c.priority(m) * (1 - m.getFailureProb()) <= 0) continue;
            int p = m.getHenchmanCount();
            if(used_people + p > henchmenLeft) continue;
            used_people += p;
            chosen.addLast(order.get(i));
        }
        return chosen;
    }
}
