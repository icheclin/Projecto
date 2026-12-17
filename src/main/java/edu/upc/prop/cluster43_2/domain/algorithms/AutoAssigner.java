package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.model.Attempt;
import edu.upc.prop.cluster43_2.domain.model.Henchman;
import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.Role;

import java.util.*;

/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class AutoAssigner {
    private boolean[] assignedMissions;
    private EnumMap<Role, LinkedList<Henchman>> unassigned;
    private int henchmenLeft;
    private int substitutesCount;
    private LinkedList<Attempt> halfAssigned;
    private ArrayList<Mission> missions;
    private LinkedList<Attempt> autoAttempts;
    private LinkedList<Henchman> assignedHenchman;
    private HashMap<Mission, Integer> indexOf;
    private boolean executed;

    public AutoAssigner(List<Mission> missions, int henchmenLeft, Map<Role, LinkedList<Henchman>> unassigned) {
        initValues(missions, henchmenLeft, unassigned);
    }

    /**
     * Inicializa los valores de la clase
     * @param missions Lista de misiones que asignar automaticamente
     * @param henchmanLeft Cantidad de henchman a asignar
     * @param unassigned Mapa por rol de los henchman
     */
    private void initValues(List<Mission> missions, int henchmanLeft, Map<Role, LinkedList<Henchman>> unassigned){
        this.missions = new ArrayList<>(missions);
        this.henchmenLeft = henchmanLeft;
        this.unassigned = new EnumMap<>(Role.class);
        for (Map.Entry<Role, LinkedList<Henchman>> e : unassigned.entrySet()) {
            this.unassigned.put(e.getKey(), new LinkedList<>(e.getValue()));
        }
        this.substitutesCount = 0;
        this.halfAssigned = new LinkedList<>();
        this.assignedMissions = new boolean[this.missions.size()];
        this.autoAttempts = new LinkedList<>();
        this.assignedHenchman = new LinkedList<>();
        this.indexOf = new HashMap<>();
        for (int i = 0; i < this.missions.size(); i++) indexOf.put(this.missions.get(i), i);
        this.executed = false;
    }

    private AutoAssignerStrategy buildStrategy(AssignerStrategy algorithm) {
        return switch (algorithm) {
            case BEST_STEP -> new BestStepStrategy();
            case SORTED    -> new SortedStrategy();
            case DYNAMIC   -> new DynamicStrategy();
        };
    }

    public void run(AssignerStrategy algorithm, PriorityCriterion c) {
        if (executed) throw new InvalidStateException("El asignador ya se ha ejecutado");

        Map<Role, Integer> available = new EnumMap<>(Role.class);
        for (Map.Entry<Role, LinkedList<Henchman>> e : unassigned.entrySet())
            available.put(e.getKey(), e.getValue().size());

        List<Mission> chosen = buildStrategy(algorithm).select(new ArrayList<>(missions), henchmenLeft, available, c);
        executed = true;

        for (Mission m : chosen)
            assignExpertTeam(indexOf.get(m), m);
        finishHalfAssigned();
    }
    /**
     * Devuelve las misiones que no han sido asignadas por el algoritmo
     * @return Lista de misiones sin asignar
     */
    public List<Mission> getUnstaffed() {
        List<Mission> unusedMissions = new ArrayList<>();
        for (int i = 0;i<assignedMissions.length;i++){
            if(!assignedMissions[i]){
                Mission m = missions.get(i);
                unusedMissions.add(m);
            }
        }
        return unusedMissions;
    }

    /**
     * Duevuelve los intentos generados por el algoritmo
     * @return Lista de intentos generados
     */
    public List<Attempt> getAutoAttempts(){
        return autoAttempts;
    }

    /**
     * Duevuelve los secuaces asignados por el algoritmo
     * @return Lista de secuaces asignados
     */
    public List<Henchman> getAssignedHenchman() {
        return assignedHenchman;
    }

    /**
     * Genera un intento con la mision indicada
     * Con el indice marca que la mision ya ha sido asignada
     * @param index Indice de la mision a asignar
     * @param m Mision a asignar
     */
    private void assignExpertTeam(int index, Mission m) {
        Attempt a = new Attempt(m);
        //Genero un nuevo intento y asigno a sus experto y me guardo la cantidad de sustitutos
        int subs = bestTeam(m, a);
        //Marco el indice de la mision como asignada (Eliminar es más costoso)
        assignedMissions[index] = true;
        //Si tiene sustitutos me guardo el intento para completar luego y apunto cuantos sustitutos necesito globalmente
        if (subs > 0) {
            halfAssigned.addLast(a);
            substitutesCount += subs;
        } else {
            autoAttempts.addLast(a);
        }
    }

    /**
     * Asigna con sustitutos todas las misiones que no tienen la plantilla asignada completamente
     */
    private void finishHalfAssigned() {
        //Recorro los intentos a medio asignar y les asigno los sustitutos
        while (!halfAssigned.isEmpty()){
            Attempt a = halfAssigned.poll();
            assignSubs(a);
            autoAttempts.addLast(a);
        }
    }

    /**
     * Asigna todos los roles expertos con los secuaces restantes
     * @param m Mision que representa el intento
     * @param a Intento a asignar
     * @return Cantidad de sustitutos que necesita el intento para acabar de asignarse
     */
    private int bestTeam(Mission m, Attempt a){
        //Obtengo los roles a asignar
        final HashMap<Role,Integer> roles =  new HashMap<>(m.getRequiredRoles());
        //Inicializo un contador de sustituciones
        int totalsubstitutions = 0;
        //Por cada rol a asignar obtengo la cantidad a asignar y asigno expertos mientras hayan, si quedan los marco como sustitutos
        for (Role r: roles.keySet()){
            int qty = roles.get(r) == null ? 0 : roles.get(r);
            LinkedList<Henchman> henchmenList = unassigned.get(r);
            if(henchmenList!=null)
                qty = assignRoleBulk(a, r, qty, henchmenList);
            totalsubstitutions+=qty;
        }
        return totalsubstitutions;
    }

    /**
     * Asigna los roles restantes con los secuaces restantes
     * @param a Intento a asignar
     */
    private void assignSubs(Attempt a){
        //Obtengo los roles pendientes a asignar
        final HashMap<Role,Integer> roles =  new HashMap<>(a.getRemainingAssignments());
        //Recorro los roles a asignar
        for (Role r: roles.keySet()){
            int qty = roles.get(r) == null ? 0 : roles.get(r);
            //Busco el proximo secuaz sin asignar almacenado, si lo encuentro lo asigno al rol que falta por asignar.
            Iterator<LinkedList<Henchman>> it = unassigned.values().iterator();
            while (qty > 0 && it.hasNext()) {
                LinkedList<Henchman> l = it.next();
                qty = assignRoleBulk(a, r, qty, l);
            }
        }
    }

    /**
     * Asigna todos los secuaces que pueda (mientras haya) segun rol
     * @param a Intento a asignar
     * @param r Rol a asignar con expertos
     * @param qty Cantidad de secuaces expertos requeridos
     * @param l Lista de secuaces expertos en el rol
     * @return Cantidad de secuaces expertos que no se han podido asignar
     */
    private int assignRoleBulk(Attempt a, Role r, int qty, LinkedList<Henchman> l) {
        //Mientras haya secuaces en la lista y la cantidad necesaria no se ha cumplido, asigna secuaces de la lista a la mision
        while (qty>0 && !l.isEmpty()){
            Henchman h = l.getFirst();
            l.removeFirst();
            a.assign(h,r);
            assignedHenchman.addLast(h);
            henchmenLeft--;
            qty--;
        }
        //Devuelve la cantidad que han quedado sin asignar
        return qty;
    }
}