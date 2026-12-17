package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.*;

/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class BestStepStrategy implements AutoAssignerStrategy{
    @Override
    public List<Mission> select(List<Mission> missions, int henchmenLeft,Map<Role, Integer> available, PriorityCriterion c) {
        if (missions.isEmpty() || henchmenLeft <= 0) return new ArrayList<>();
        int M = missions.size();

        int used_people = 0;
        boolean[] assignedMissions = new boolean[M];
        boolean allAssigned = false;

        long totalPeople = 0;
        EnumMap<Role, Integer> demand = new EnumMap<>(Role.class);
        for (Mission m : missions) {
            totalPeople += m.getHenchmanCount();
            for (Map.Entry<Role, Integer> e : m.getRequiredRoles().entrySet())
                //TODO Cambiar el merge por algo mas entendible
                demand.merge(e.getKey(),e.getValue(),Integer::sum);
        }

        List<Role> roles = new ArrayList<>(demand.keySet());
        int R = roles.size();

        //El vector lim representa la cantidad de especialistas máximos que puedo asignar, que es el minimo entre el total que piden las misiones y los que tengo
        int[] lim = new int[R];
        for (int k = 0; k < R; k++)
            lim[k] = Math.min(available.getOrDefault(roles.get(k), 0), demand.get(roles.get(k)));

        //maxN es el maximo de secuaces que como mucho podre asignar
        int maxN = (int) Math.min(henchmenLeft, totalPeople);
        List<Mission> chosen = new LinkedList<>();
        while (!allAssigned){
            //Inicializo las variables que me calculan la mejor mision posible
            double bestMissionValue = 0;
            int bestMissionIndex = -1;
            int bestMissionHCount = -1;
            //Recorro todas las misiones sin asignar
            for (int i = 0;i<M;i++){
                if(!assignedMissions[i]){
                    Mission m = missions.get(i);
                    int n = m.getHenchmanCount();
                    //Calculo el valor de la mision solo si la pudiese asignar teniendo en cuenta los sustitutos que aun no he asignado
                    if(used_people + n>maxN) continue;
                    int subs = 0;
                    for (int j = 0; j<R; j++) {
                        int need = m.getRequiredRoles().getOrDefault(roles.get(j), 0);
                        if (need > lim[j])
                            subs += need - lim[j];
                    }
                    double value = (n-subs) * valuePerSpecialist(m,c);
                    if (value <= 0) continue;
                    if(value>bestMissionValue){
                        bestMissionValue = value;
                        bestMissionIndex = i;
                        bestMissionHCount = n;
                    }else if (value == bestMissionValue){
                        if(n<bestMissionHCount){
                            bestMissionIndex =i;
                            bestMissionValue = value;
                            bestMissionHCount = n;
                        }
                    }
                }
            }
            if(bestMissionIndex<0) allAssigned=true;
            else{
                Mission best= missions.get(bestMissionIndex);
                chosen.addLast(best);
                for (int j = 0; j < R; j++) {
                    int need = best.getRequiredRoles().getOrDefault(roles.get(j), 0);
                    lim[j] -= Math.min(need, lim[j]);
                }
                assignedMissions[bestMissionIndex] = true;
                used_people+= best.getHenchmanCount();
            }
        }
        return chosen;
    }
    private static double valuePerSpecialist(Mission m, PriorityCriterion c) {
        return c.priority(m) * (1 - m.getFailureProb()) / m.getHenchmanCount();
    }

}
