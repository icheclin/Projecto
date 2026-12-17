package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.model.Henchman;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.*;

public class DynamicStrategy implements AutoAssignerStrategy{
    //Máximo de casillas de la tabla, si se supera no se ejecuta.
    public static final long MAX_CELLS = 4_000_000L;
    @Override
    public void assign(List<Mission> missions, Map<Role, LinkedList<Henchman>> unassigned, PriorityCriterion c) {

    }

    /**
     * Estima cuántas casillas tendría la tabla para estas misiones y estos secuaces.
     * @param missions misiones a asignar
     * @param henchmenLeft gente disponible en total
     * @param available secuaces disponibles por rol
     * @return número de casillas (satura en Long.MAX_VALUE si desborda)
     */
    private static long estimateCells(List<Mission> missions, int henchmenLeft, Map<Role, Integer> available) {
        EnumMap<Role, Integer> demand = new EnumMap<>(Role.class);
        long totalPeople = 0;
        for (Mission m : missions) {
            totalPeople += m.getHenchmanCount();
            for (Map.Entry<Role, Integer> e : m.getRequiredRoles().entrySet())
                demand.merge(e.getKey(), e.getValue(), Integer::sum);
        }

        long cells = (missions.size() + 1L) * (Math.min(henchmenLeft, totalPeople) + 1);
        for (Map.Entry<Role, Integer> e : demand.entrySet()) {
            int lim = Math.min(available.getOrDefault(e.getKey(), 0), e.getValue());
            if (cells > Long.MAX_VALUE / (lim + 1L)) return Long.MAX_VALUE;   // evita overflow
            cells *= (lim + 1L);
        }
        return cells;
    }

    private static void checkSize(List<Mission> missions, int henchmenLeft,Map<Role, Integer> available) {
        long cells = estimateCells(missions, henchmenLeft, available);
        if (cells > MAX_CELLS)
            throw new InvalidDataException("Demasiadas misiones o secuaces para el algoritmo exacto ("+ cells + " casillas, máximo " + MAX_CELLS + "). Selecciona menos.");
    }

    private static double expectedValue(Mission m, PriorityCriterion c) {
        return c.priority(m) * (1 - m.getFailureProb()) / m.getHenchmanCount();
    }

    private List<Mission> sortByExpectedValue(List<Mission> missions, int henchmenLeft, Map<Role, Integer> available, PriorityCriterion c){
        int m_size = missions.size();
        double[] w = new double[m_size];
        for (int i = 0; i < m_size; i++) {
            Mission m = missions.get(i);
            w[i] = c.priority(m) * (1 - m.getFailureProb()) / m.getHenchmanCount();
        }
        List<Mission> order = new ArrayList<>(missions);
        //TODO Separar esto para que sea mas entendible
        order.sort((a, b) -> {
            int cmp = Double.compare(expectedValue(b,c), expectedValue(a,c));
            return cmp != 0 ? cmp : c.compare(b, a);
        });
        return order;
    }

}
