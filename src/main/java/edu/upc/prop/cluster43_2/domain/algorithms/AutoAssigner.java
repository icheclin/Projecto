package edu.upc.prop.cluster43_2.domain.algorithms;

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

    /**
     * Inicializa los valores y ejecuta el algoritmo por defecto
     * Para recuperar los resultados usar las funciones getAutoAttempts, getUnstaffed y getAssignedHenchman
     * @param missions Lista de misiones que asignar automaticamente
     * @param henchmenLeft Cantidad de henchman a asignar
     * @param unassigned Mapa por rol de los henchman
     */
    public AutoAssigner(List<Mission> missions, int henchmenLeft, Map<Role, LinkedList<Henchman>> unassigned) {
        initValues(missions, henchmenLeft,unassigned);

        proposeBestStep(new LootCriterion());
    }

    /**
     * Inicializa los valores y ejecuta el algoritmo según el criterio definido
     * Para recuperar los resultados usar las funciones getAutoAttempts, getUnstaffed y getAssignedHenchman
     * @param missions Lista de misiones que asignar automaticamente
     * @param henchmenLeft Cantidad de henchman a asignar
     * @param unassigned Mapa por rol de los henchman
     * @param c Criterio que utilizará el algoritmo
     */
    public AutoAssigner(List<Mission> missions, int henchmenLeft, Map<Role, LinkedList<Henchman>> unassigned, PriorityCriterion c) {
        initValues(missions, henchmenLeft,unassigned);

        propose(c);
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
    }

    private AutoAssignerStrategy buildStrategy(AssignerStrategy algorithm) {
        return switch (algorithm) {
            case BEST_STEP -> new BestStepStrategy();
            case SORTED    -> new SortedStrategy();
            case DYNAMIC   -> new DynamicStrategy();
        };
    }

    public void run(AssignerStrategy algorithm, PriorityCriterion c) {
        // ... calcular 'available' como antes ...
        List<Mission> chosen = buildStrategy(algorithm).select(missions, henchmenLeft, available, c);
        for (Mission m : chosen) assignExpertTeam(indexOf(m), m);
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
     * Algoritmo que genera intentos siguiendo el criterio indicado.
     * Ordena las misiones por el compare del criterio y las asigna en orden hasta quedarse sin secuaces asignar o sin misiones
     * @param c Criterio
     */
    private void propose (PriorityCriterion c){
        //Ordeno la lista de misiones segun el criterio
        missions.sort(c.comparator().reversed());
        //Recorro las misiones en orden
        for (int i = 0;(i<assignedMissions.length);i++){
            Mission m = missions.get(i);
            //Asigno solo los secuaces expertos de la mision siempre y cuando si quitando los subtitutos pudiese lanzar la mision
            if(henchmenLeft - substitutesCount >= m.getHenchmanCount()){
                assignExpertTeam(i, m);
            }
        }
        //Recorro todos los intentos assignados a medias y los relleno con los secuaces que me queden.
        finishHalfAssigned();
    }

    /**
     * Algoritmo por defecto que genera intentos obteniendo el mejor Botín * Prob Éxito
     * Calcula la mision que obtenga el mejor Botín * Prob Éxito y decide asignarla
     * En la siguiente iteracion repite el calculo con los secuaces y misiones restantes
     * Repite el proceso hasta quedarse sin secuaces o misiones
     */
    private void proposeBestStep(PriorityCriterion c) {
        boolean allAssigned = false; //Booleano que indica que ya no puedo asignar mas misiones
        while (!allAssigned){
            //Inicializo las variables que me calculan la mejor mision posible
            double bestMissionValue = -1;
            int bestMissionIndex = -1;
            //Recorro todas las misiones sin asignar
            for (int i = 0;i<assignedMissions.length;i++){
                if(!assignedMissions[i]){
                    Mission m = missions.get(i);
                    //Calculo el valor de la mision solo si la pudiese asignar teniendo en cuenta los sustitutos que aun no he asignado
                    if(henchmenLeft - substitutesCount >=m.getHenchmanCount()){
                        final HashMap<Role,Integer> roles =  new HashMap<>(m.getRequiredRoles());
                        int subs = 0;
                        //Calculo cuantos sustitutos necesitaria
                        for (Role r: roles.keySet()){
                            int size = unassigned.get(r) == null ? 0 : unassigned.get(r).size();
                            int qty = roles.get(r) == null ? 0 : roles.get(r);
                            int diff = size - qty;
                            if(diff<0)
                                subs += Math.abs(diff);
                        }
                        //Calculo el valor de la mision Loot * Probabilidad de exito
                        double missionValue = c.priority(m) * (1-m.getFailureProb()) * (m.getHenchmanCount()-subs)/m.getHenchmanCount();
                        //Si tiene mejor valor la guardo como la mejor mision posible a asignar
                        if (missionValue>bestMissionValue){
                            bestMissionIndex = i;
                            bestMissionValue = missionValue;
                        }
                    }
                }
            }
            //Asigno solo los secuaces expertos de la mision
            if(bestMissionIndex>-1) {
                Mission m = missions.get(bestMissionIndex);
                assignExpertTeam(bestMissionIndex, m);
            }else{
                //Si no he encontrado ninguna mision asignar marco el bool a true
                allAssigned = true;
            }
        }
        //Asigno los sustitutos de los intentos a medias
        finishHalfAssigned();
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