package edu.upc.prop.cluster43_2.domain.algorithms;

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
public class SortedStrategy implements AutoAssignerStrategy{
    @Override
    public List<Mission> select(List<Mission> missions, int henchmenLeft,Map<Role, Integer> available, PriorityCriterion c) {
        if (missions.isEmpty() || henchmenLeft <= 0) return new ArrayList<>();
        //Ordeno la lista de misiones segun el criterio
        missions.sort(c.comparator().reversed());
        //Contador de cuanta gente he dicho que necesitaré
        int used_people = 0;
        LinkedList<Mission> chosen = new LinkedList<>();
        //Recorro las misiones en orden
        for (int i = 0;i<missions.size();i++){
            Mission m = missions.get(i);
            int p = m.getHenchmanCount();
            if(used_people + p > henchmenLeft) continue;
            used_people += p;
            chosen.addLast(missions.get(i));
        }
        return chosen;
    }
}
