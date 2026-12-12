package edu.upc.prop.cluster43_2.domain.controllers;

import edu.upc.prop.cluster43_2.domain.algorithms.*;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.model.*;

import java.util.*;

/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class HeistController {
    private final Random rng;
    private final MissionController missionController;
    private final HenchmanController henchmanController;
    private Criterion criterion;
    //private static HeistController instance; //Singleton

    //TODO Revisar estructuras de datos por si se pueden optimizar
    private final Map<String, Attempt> pendingAttempts;
    private final Map<String,String> assignedHenchman;
    private final List<Round> history;
    //TODO Cachear los resultados de los algoritmos por si se piden de vuelta
    //TODO Avisar de alguna manera
    /**
     * Crea un Controlador de golpes
     * @param mc Controlador de misiones
     * @param hc Controlador de secuaces
     * @param rng Seed del RNG
     */
    public HeistController(MissionController mc, HenchmanController hc, Random rng){
        this.rng = rng;
        this.missionController = mc;
        this.henchmanController = hc;
        this.pendingAttempts = new LinkedHashMap<>();
        this.assignedHenchman = new LinkedHashMap<>();
        this.history = new ArrayList<>();
        this.criterion = Criterion.DEFAULT;
    }

    public HeistController(HeistController hc){
        this.rng = hc.rng;
        this.missionController = hc.missionController;
        this.henchmanController = hc.henchmanController;
        this.pendingAttempts = new LinkedHashMap<>();
        this.assignedHenchman = new LinkedHashMap<>();
        int size = hc.history.size();
        this.history = new ArrayList<>(size);
        copyValues(hc);
    }

    public void copyValues(HeistController hc){
        for (Map.Entry<String,Attempt> e : hc.pendingAttempts.entrySet()) {
            //pendingAttempts.put(e.getKey(), new Attempt(e.getValue()));
        }
        this.assignedHenchman.putAll(hc.assignedHenchman);
        int size = hc.history.size();
        for (int i = 0; i < size; i++) {
            this.history.add(i,new Round(hc.history.get(i)));
        }
        this.criterion = hc.criterion;

    }

    //TODO Mantener el singleton?
    /*
    //Patrón Singleton
    public static  HeistController getInstance(MissionController mc, HenchmanController hc, Random rng){
        if (instance == null){
            instance = new HeistController(mc,hc,rng);
        }
        return instance;
    }
    */

    /**
     * Define el criterio que usarán los algoritmos planHeists y proposeAutomatic
     * @param c Indice del criterio a establecer
     */
    public void setCriterion(int c){
        this.criterion = Criterion.getCriterion(c);
    }

    /**
     * Ejecuta el algoritmo de planificar golpes
     * @return Devuelve una lista ordenada de misiones en las que recomienda hacerlas
     */
    public List<Mission> planHeists(){
        HeistPlanner hp = new HeistPlanner();
        List<Mission> missions;
        switch (criterion){
            case LOOT:{
                missions= hp.plan(missionController.getGraph(),new LootCriterion());
                break;
            }
            //TODO Añadir mas criterios
            default:{
                missions= hp.plan(missionController.getGraph(),new LootCriterion());
            }
        }
        return missions;
    }

    /**
     * Asigna un secuaz a un intento, en caso de no existir el intento lo creo antes de asignar
     * @param mission Nombre de la mision a la que asignar un secuaz
     * @param henchman Nombre del secuaz a asignar
     * @param role Nombre del rol que se esta asignando
     * @return Par: Booleano indica que se realiza una sustitucion y el double la probabilidad de exito
     * @throws IllegalArgumentException Cuando la mision no es lanzable, el secuaz ya ha sido asignado a otro intento
     */
    public Pair<Boolean, Double> assignManual(String mission, String henchman, String role){
        Pair<Boolean,Double> res = new Pair<>(false,0.0);
        //TODO Que pasa si la mision no existe
        Mission m = missionController.getMission(mission);
        if (!m.isLaunchable(true)){
            throw new InvalidStateException("La mission "+m.getName()+" no es lanzable, por lo que no se le pueden asignar secuaces");
        }
        Henchman h = henchmanController.getHenchman(henchman);
        if(assignedHenchman.containsKey(h.getName())){
            throw new InvalidStateException("El secuaz " + h.getName() + " ya ha sido asignado a la misión " + assignedHenchman.get(h.getName()));
        }
        Role r = Role.parse(role);
        if(!h.isSpecialistIn(r)){
            res.setKey(true);
            //System.out.println("Aviso: El secuaz "+h.getName()+" esta siendo asignado al rol "+role+" que no es su especialidad");
        }
        Attempt a = pendingAttempts.get(m.getName());
        if (a == null){
            a = new Attempt(m);
            a.assign(h, r);
            pendingAttempts.put(m.getName(),a);
        }else{
            a.assign(h, r);
        }
        assignedHenchman.put(h.getName(),m.getName());
        res.setValue(a.successProbability());
        return res;
    }

    /**
     * Desasigna un secuaz a un intento, en caso de no quedar secuaces asignados, lo elimina
     * @param mission Nombre de la mision a desasignar
     * @param henchman Nombre del secuaz a desasignar
     * @throws IllegalArgumentException Cuando la mision no es lanzable, el secuaz no ha sido asignado anteriormente, la mision no tiene nada asignada
     */
    public void unassignManual(String mission,String henchman){
        Mission m = missionController.getMission(mission);
        if (!m.isLaunchable(true)){
            throw new InvalidStateException("La mission "+m.getName()+" no es lanzable, por lo que no se le pueden desasignar secuaces");
        }
        Henchman h = henchmanController.getHenchman(henchman);
        if(!assignedHenchman.containsKey(h.getName())){
            throw new InvalidStateException("El secuaz "+h.getName()+" ya no ha sido asignado anteriormente, no se puede desasignar");
        }

        Attempt a = pendingAttempts.get(m.getName());
        if (a == null){
            throw new InvalidStateException("La misión "+m.getName()+" no tiene nada asignado, por lo que no se le pueden desasignar secuaces");
        }
        a.unassign(h);
        assignedHenchman.remove(h.getName());

        if (a.getParticipants().isEmpty())
            pendingAttempts.remove(m.getName());
    }

    /**
     * Propone de manera automatica los intentos que deberias realizar dado una lista de misiones y una lista de secuaces
     * @param missions Lista de misiones a asignar
     * @param henchmen Lista de secuaces a asignar
     * @return Lista de intentos generados para lanzar
     */
    public List<Attempt> proposeAutomatic(List<String> missions,List<String> henchmen){
        EnumMap<Role,LinkedList<Henchman>> henchmenByRole = new EnumMap<>(Role.class);
        List<Mission> missionList = new ArrayList<>();
        int henchmenFound = 0;
        int missionsFound = 0;
        for (String henchman : henchmen) {
            String assignedMission = assignedHenchman.get(henchman);
            if (assignedMission != null)
                unassignManual(assignedMission, henchman);
        }
        for(String mission: missions){
            Attempt a = pendingAttempts.get(mission);
            if(a!=null){
                for (Henchman h: a.getParticipants()){
                    unassignManual(mission, h.getName());
                }
            }
        }
        //TODO Mejorar este calculo
        for (Role r: Role.values()){
            henchmenByRole.put(r,new LinkedList<>());
            for(Henchman h :henchmanController.getActiveHenchmen(r)){
                if(henchmen.contains(h.getName())) {
                    henchmenByRole.get(r).addLast(h);
                    henchmenFound++;
                }
            }
        }
        if (henchmenFound!=henchmen.size())
            throw new InvalidStateException("La cantidad de secuaces a asignar y la cantidad de secuaces activos no coincide");

        for (Mission m: missionController.getLaunchable(true)){
            if(missions.contains(m.getName())){
                missionList.add(m);
                missionsFound++;
            }
        }
        if (missionsFound!=missions.size())
            throw new InvalidStateException("La cantidad de misiones a asignar y la cantidad de misiones lanzables no coincide");

        AutoAssigner a;
        switch (criterion){
            case LOOT:{
                a = new AutoAssigner(missionList,henchmenFound,henchmenByRole,new LootCriterion());
                break;
            }
            default:{
                a = new AutoAssigner(missionList,henchmenFound,henchmenByRole);
                break;
            }
        }

        for (Attempt att: a.getAutoAttempts()){
            String mission = att.getMission().getName();
            pendingAttempts.put(mission,att);
            for (Henchman h: att.getParticipants())
                assignedHenchman.put(h.getName(),mission);
        }
        if(!a.getUnstaffed().isEmpty()){
            System.out.println("Aviso: No todas las misiones indicadas han sido asignadas");

        }
        return a.getAutoAttempts();
    }

    /**
     * Descarta todos los intentos pendientes y todos los secuaces asignados
     */
    public void discardPending(){
        pendingAttempts.clear();
        assignedHenchman.clear();
    }

    /**
     * Lanza los intentos pendientes, es decir, dejan de ser temporales, se resuelven y se agrupan en una ronda
     * @return Devuelve la ronda generada
     */
    public Round launchPending(){
        List<Attempt> attempts = new ArrayList<>();
        for (String mis : pendingAttempts.keySet()){
            Attempt a = pendingAttempts.get(mis);
            if(a.isValid()){
                if(a.resolve(rng)){
                    missionController.updateDependents(mis);
                }
                attempts.add(a);
            }else{
                System.out.println("Aviso: La asignacion de la mission "+mis+" no es valida");
            }
        }
        Round round = null;
        try {
            round = new Round(history.size() + 1, attempts);
            history.add(round);
        } catch (Exception ignored) {
            System.out.println("Aviso: No se ha generado la ronda, la lista de intentos no era correcta");
        }
        discardPending();
        return round;
    }

    /**
     * @return Devuelve una lista de strings donde cada posicion de la lista es un equipo
     */
    public List<Attempt> getPendingTeams(){
        return pendingAttempts.values().stream().toList();
    }

    /**
     * Devuelve el intento pendiente de una mision.
     * @param mission Nombre de la mision
     * @return El intento pendiente, o null si todavia no tiene secuaces asignados
     * @throws edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException si la mision no existe
     */
    public Attempt getPendingAttempt(String mission) {
        Mission m = missionController.getMission(mission);
        return pendingAttempts.get(m.getName());
    }

    /**
     * @return Devuelve una lista de todas las rondas lanzadas
     */
    public List<Round> getHistory() {
        return history;
    }

    private void saveCurrentState(){

    }
}