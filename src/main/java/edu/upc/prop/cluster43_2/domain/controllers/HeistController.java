package edu.upc.prop.cluster43_2.domain.controllers;

import edu.upc.prop.cluster43_2.domain.algorithms.*;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;
import edu.upc.prop.cluster43_2.domain.model.*;

import java.time.LocalDateTime;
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
    private AssignerStrategy strategy;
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
        setCriterion(-1);
        setStrategy(-1);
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
        return hp.plan(missionController.getGraph(),getCriterionClass());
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
    public Pair<List<Attempt>,List<Mission>> proposeAutomatic(List<String> missions,List<String> henchmen){
        EnumMap<Role,LinkedList<Henchman>> henchmenByRole = new EnumMap<>(Role.class);
        List<Mission> missionList = new ArrayList<>();

        HashSet<String> seenH = new HashSet<>();
        for (String name : henchmen) {
            Henchman h = henchmanController.getHenchman(name);
            if (h.isLiquidated() || !seenH.add(name))
                throw new InvalidStateException("El secuaz " + name + " no está activo o está repetido");
            henchmenByRole.get(h.getSpecialty()).addLast(h);
        }
        int henchmenFound = henchmen.size();

        HashSet<String> seenM = new HashSet<>();
        for (String name : missions) {
            Mission m = missionController.getMission(name);
            if (!m.isLaunchable(true) || !seenM.add(name))
                throw new InvalidStateException("La misión " + name + " no es lanzable o está repetida");
            missionList.add(m);
        }

        AutoAssigner a = new AutoAssigner(missionList, henchmenFound, henchmenByRole);
        a.run(strategy, getCriterionClass());

        for (String henchman : henchmen) {
            String assignedMission = assignedHenchman.get(henchman);
            if (assignedMission != null)
                unassignManual(assignedMission, henchman);
        }
        for(String mission: missions){
            Attempt att = pendingAttempts.get(mission);
            if(att!=null){
                for (Henchman h: att.getParticipants()){
                    unassignManual(mission, h.getName());
                }
            }
        }

        for (Attempt att: a.getAutoAttempts()){
            String mission = att.getMission().getName();
            pendingAttempts.put(mission,att);
            for (Henchman h: att.getParticipants())
                assignedHenchman.put(h.getName(),mission);
        }
        return new Pair<>(a.getAutoAttempts(), a.getUnstaffed());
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
        LocalDateTime now = LocalDateTime.now();
        List<Attempt> attempts = new ArrayList<>();
        for (String mis : pendingAttempts.keySet()){
            Attempt a = pendingAttempts.get(mis);
            if(a.isValid()){
                if(a.resolve(rng, now)){
                    missionController.updateDependents(mis);
                }
                attempts.add(a);
            }else{
                System.out.println("Aviso: La asignacion de la mission "+mis+" no es valida");
            }
        }
        if (attempts.isEmpty()) {
            throw new InvalidStateException("No hay ningún equipo completo que lanzar");
        }
        Round round = null;
        try {
            round = new Round(history.size() + 1, attempts, now);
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

    public Round getRound(int number) {
        if (number < 1 || number > history.size())
            throw new NotFoundException("No existe la ronda " + number);
        return history.get(number - 1);
    }

    public void setStrategy(int s) {
        this.strategy = AssignerStrategy.getStrategy(s);
    }
    private PriorityCriterion getCriterionClass() {
        PriorityCriterion p;
         switch (criterion) {
             case LOOT:
             {
                 p = new LootCriterion();
                 break;
             }
            case DON_PROFIT:
            {
                p = new DonProfitCriterion();
                break;
            }
             case IMPACT:
             {
                 p = new ImpactCriterion();
                 break;
             }
            default:
            {
                p = null;
                break;
            }
         }
        return p;
    }
}