package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.*;

/**
 * Estrategia SORTED: ordena las misiones por prioridad * (1 - probabilidad de fallo) y las escoge
 * mientras queden secuaces. No tiene en cuenta los especialistas disponibles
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
        //Inicializo para contabilizar cuantos especialistas por ol tengo
        EnumMap<Role, Integer> specs_left = new EnumMap<>(Role.class);
        specs_left.putAll(available);
        //Contador de cuanta gente he dicho que necesitaré
        int used_people = 0;
        LinkedList<Mission> chosen = new LinkedList<>();
        //Recorro las misiones en orden
        for (Mission m : order) {
            if (c.priority(m) * (1 - m.getFailureProb()) <= 0) continue;
            //Cuento cuantos especialistas tengo para asignar a la mision
            int specs = 0;
            for (Map.Entry<Role, Integer> e : m.getRequiredRoles().entrySet())
                specs += Math.min(e.getValue(), specs_left.getOrDefault(e.getKey(), 0));
            //Si no tengo especialistas la salto
            if (specs == 0) continue;
            //Disminuyo cuantos especialistas necesito
            for (Map.Entry<Role, Integer> e : m.getRequiredRoles().entrySet())
                specs_left.put(e.getKey(), specs_left.getOrDefault(e.getKey(), 0) - Math.min(e.getValue(), specs_left.getOrDefault(e.getKey(), 0)));

            int p = m.getHenchmanCount();
            if (used_people + p > henchmenLeft) continue;
            used_people += p;
            chosen.addLast(m);
        }
        return chosen;
    }
}
