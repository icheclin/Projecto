package edu.upc.prop.cluster43_2.domain.controllers;

import edu.upc.prop.cluster43_2.domain.algorithms.Criterion;
import edu.upc.prop.cluster43_2.domain.exceptions.AlreadyExistsException;
import edu.upc.prop.cluster43_2.domain.exceptions.FileFormatException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;
import edu.upc.prop.cluster43_2.domain.model.*;
import edu.upc.prop.cluster43_2.persistence.PersistenceController;

import java.util.*;

public class DomainController {
    private final HeistController hc;
    private final MissionController mc;
    private final HenchmanController sc;
    private final PersistenceController pc;

    public DomainController() {
        this.sc = new HenchmanController();
        this.mc = new MissionController();
        this.hc = new HeistController(mc,sc,new Random(1410));
        this.pc = new PersistenceController();
    }

    // MISIONES

    public void createMission(String name, double loot, double failureProb,
                              Map<String,Integer> requiredRoles, List<String> prereqs) {
        mc.createMission(name, loot, failureProb, requiredRoles, prereqs);
    }

    public List<String> getRoleNames() {
        List<String> res = new ArrayList<>();
        for (Role r : Role.values()) res.add(r.name());
        return res;
    }

    public void importMissions(List<String> lines) {
        mc.importMissions(lines);
    }

    public void archiveMission(String name) {
        mc.archiveMission(name);
    }

    public List<Map<String,String>> getAllMissions() {
        List<Map<String,String>> res = new ArrayList<>();
        for (String name : mc.getAllMissionNames()) res.add(mc.getMissionInfo(name));
        return res;
    }

    public List<Map<String,String>> getAllMissionsByStatus(String status) {
        List<Map<String,String>> res = new ArrayList<>();
        for (Mission m : mc.getAllMissionsByStatus(status)) res.add(mc.getMissionInfo(m.getName()));
        return res;
    }

    public List<Map<String,String>> getLaunchableMissions(boolean includeFailed) {
        List<Map<String,String>> res = new ArrayList<>();
        for (Mission m : mc.getLaunchable(includeFailed)) res.add(mc.getMissionInfo(m.getName()));
        return res;
    }

    public Map<String, String> getMissionInfo(String name) {
        return mc.getMissionInfo(name);
    }

    public List<Map<String,String>> getPotentialUnlocks(String name) {
        List<Map<String,String>> res = new ArrayList<>();
        for (Mission m : mc.potentialUnlocks(name)) res.add(mc.getMissionInfo(m.getName()));
        return res;
    }

    public List<Map<String,String>> getPrerequisiteChain(String name) {
        List<Map<String,String>> res = new ArrayList<>();
        for (Mission m : mc.prerequisiteChain(name)) res.add(mc.getMissionInfo(m.getName()));
        return res;
    }

    public Map<String, Integer> getRequiredRoles(String name) {
        Mission m = mc.getMission(name);
        Map<String, Integer> result = new HashMap<>();
        for (Map.Entry<Role, Integer> entry : m.getRequiredRoles().entrySet()) {
            result.put(entry.getKey().toString(), entry.getValue());
        }

        return result;
    }

    // Consultas

    public List<Map<String,String>> getTopHotspots(int num) {
        List<Map<String,String>> res = new ArrayList<>();
        for (Mission m : mc.getTopHotspots(num)) {
            Map<String,String> info = mc.getMissionInfo(m.getName());
            info.put("failures", Integer.toString(m.getFailureCount()));
            res.add(info);
        }
        return res;
    }

    public List<Map<String,String>> getTopHistoricHits(int num) {
        List<Map<String,String>> res = new ArrayList<>();
        for (Mission m : mc.getHistoricHits(num)) res.add(mc.getMissionInfo(m.getName()));
        return res;
    }

    //Planificador

    public void setCriterion(int c){
        hc.setCriterion(c);
    }

    public List<String> planHeists(){
        List<Mission> lm = hc.planHeists();
        int size = lm.size();
        List<String> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(i,lm.get(i).getName());
        }
        return  list;
    }

    public Pair<Boolean, Double> assignManual(String mission, String henchman, String role){
        return hc.assignManual(mission,henchman,role);
    }

    public void unassignManual(String mission,String henchman){
        hc.unassignManual(mission,henchman);
    }

    public List<String> proposeAutomatic(List<String> missions, List<String> henchmen){
        //HeistController xHc = new HeistController(this.hc);
        List<Attempt> la;
        try {
            la = hc.proposeAutomatic(missions,henchmen);
        } catch (Exception e){
            //this.hc.copyValues(xHc);
            throw e;
        }
        int size = la.size();
        List<String> list =new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(i,la.get(i).toString());
        }
        return list;
    }

    public void discardPending() {
        hc.discardPending();
    }

    public String launchPending(){
        return hc.launchPending().toString();
    }

    public List<String> getPendingTeams(){
        List<Attempt> la = hc.getPendingTeams();
        int size = la.size();
        List<String> list =new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(i,la.get(i).toString());
        }
        return list;
    }

    public List<Map<String, String>> getAssignments(String mission) {
        List<Map<String, String>> res = new ArrayList<>();
        Attempt a = hc.getPendingAttempt(mission);
        if (a == null) return res;
        for (Map.Entry<Henchman, Role> e : a.getAssignments().entrySet()) {
            Map<String, String> info = new LinkedHashMap<>();
            info.put("henchman", e.getKey().getName());
            info.put("role", e.getValue().name());
            info.put("specialist", String.valueOf(e.getKey().isSpecialistIn(e.getValue())));
            res.add(info);
        }
        return res;
    }

    public Map<String, Integer> getRemainingRoles(String mission) {
        Attempt a = hc.getPendingAttempt(mission);
        Map<Role, Integer> remaining;
        if (a!=null){
            remaining = a.getRemainingAssignments();
        }else{
            remaining = mc.getMission(mission).getRequiredRoles();
        }
        Map<String, Integer> res = new LinkedHashMap<>();
        for (Map.Entry<Role, Integer> e : remaining.entrySet()) {
            res.put(e.getKey().name(), e.getValue());
        }
        return res;
    }

    public double getSuccessProbability(String mission) {
        Attempt a = hc.getPendingAttempt(mission);
        return a == null ? 0.0 : a.successProbability();
    }

    public List<String> getCriterionNames() {
        List<String> res = new ArrayList<>();
        for (Criterion c : Criterion.values()) res.add(c.name());
        return res;
    }

    public List<String> getHistory(){
        List<Round> lr = hc.getHistory();
        int size = lr.size();
        List<String> list =new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(i,lr.get(i).toString());
        }
        return list;
    }

    // Attempts:
    public List<Map<String, String>> getAllAttempts() {
        List<Map<String, String>> result = new ArrayList<>();
        for (Attempt a : mc.getAllAttempts()) result.add(a.getInfo());
        return result;
    }

    public List<Map<String, String>> getAllAttemptsByStatus(String status) {
        List<Map<String, String>> result = new ArrayList<>();
        for (Attempt a : mc.getAllAttemptsByStatus(status)) result.add(a.getInfo());
        return result;
    }

    public Map<String, String> getAttemptInfo(String name, int number) {
        return mc.getAttempt(name, number).getInfo();
    }

    // SECUACES

    /**
     * Da de alta un secuaz.
     *
     * @param name nombre
     * @param role especialidad, en inglés o en castellano
     * @param age edad, o {@code null}
     * @param phone teléfono, o {@code null}
     * @throws InvalidDataException si el nombre es nulo o está vacío, la edad es menor que 16, el teléfono está vacío,
     * o el rol es nulo, vacío o no existe
     * @throws AlreadyExistsException si ya existe un secuaz con ese nombre
     */
    public void hireHenchman(String name, String role, Integer age, String phone) {
        sc.hireHenchman(name, role, age, phone);
    }

    /**
     * Liquida un secuaz.
     *
     * @param name nombre
     * @throws InvalidDataException si el nombre es nulo o está vacío
     * @throws NotFoundException si no existe ningún secuaz con ese nombre
     * @throws InvalidStateException si ya estaba liquidado
     */
    public void liquidateHenchman(String name) {
        sc.liquidateHenchman(name);
    }

    /**
     * Da de alta los secuaces de un fichero, uno por línea.
     * <p>
     * Si alguna línea es errónea, no se da de alta ningún secuaz.
     *
     * @param lines líneas del fichero
     * @throws InvalidDataException si {@code lines} es nula
     * @throws FileFormatException si alguna línea es errónea; indica el número de línea
     */
    public void importHenchmen(List<String> lines) {
        sc.importHenchmen(lines);
    }

    /**
     * Devuelve los datos de un secuaz.
     * <p>
     * Claves del mapa: {@code name}, {@code role}, {@code age}, {@code phone}, {@code balance}, {@code liquidated}
     * y {@code missions}. La edad y el teléfono son una cadena vacía si no se conocen.
     *
     * @param name nombre
     * @return los datos del secuaz
     * @throws InvalidDataException si el nombre es nulo o está vacío
     * @throws NotFoundException si no existe ningún secuaz con ese nombre
     */
    public Map<String, String> getHenchmanInfo(String name) {
        return henchmanInfo(sc.getHenchman(name));
    }

    /**
     * Devuelve los datos de todos los secuaces.
     *
     * @return lista con los datos de cada secuaz, en orden alfabético
     */
    public List<Map<String, String>> getHenchmen() {
        return henchmenInfo(sc.getHenchmen());
    }

    /**
     * Devuelve los datos de los secuaces no liquidados.
     *
     * @return lista con los datos de cada secuaz, en orden alfabético; vacía si no hay
     */
    public List<Map<String, String>> getActiveHenchmen() {
        return henchmenInfo(sc.getActiveHenchmen());
    }

    /**
     * Devuelve los datos de los secuaces no liquidados con una especialidad.
     *
     * @param role especialidad, en inglés o en castellano
     * @return lista con los datos de cada secuaz, en orden alfabético; vacía si no hay
     * @throws InvalidDataException si el rol es nulo o no existe
     */
    public List<Map<String, String>> getActiveHenchmen(String role) {
        if (role == null) {
            throw new InvalidDataException("Role can't be null");
        }
        return henchmenInfo(sc.getActiveHenchmen(Role.parse(role)));
    }

    /**
     * Devuelve el saldo de un secuaz.
     *
     * @param name nombre
     * @return el saldo
     * @throws InvalidDataException si el nombre es nulo o está vacío
     * @throws NotFoundException si no existe ningún secuaz con ese nombre
     */
    public double accountBalance(String name) {
        return sc.accountBalance(name);
    }

    /**
     * Devuelve los datos de los n secuaces con mayor saldo.
     *
     * @param n número de secuaces a devolver
     * @return lista con los datos de cada secuaz, en orden descendente por saldo; vacía si no hay
     * @throws InvalidDataException si {@code n} es negativo
     */
    public List<Map<String, String>> getTopOperatives(int n) {
        return henchmenInfo(sc.topOperatives(n));
    }

    // Convierte un secuaz en un mapa de cadenas para la capa de presentación
    private static Map<String, String> henchmanInfo(Henchman h) {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("name", h.getName());
        info.put("role", h.getSpecialty().name());
        info.put("age", h.getAge() == null ? "" : String.valueOf(h.getAge()));
        info.put("phone", h.getPhone() == null ? "" : h.getPhone());
        info.put("balance", String.valueOf(h.getBalance()));
        info.put("liquidated", String.valueOf(h.isLiquidated()));
        info.put("missions", String.valueOf(h.getParticipations().size()));
        return info;
    }

    // Convierte una lista de secuaces en una lista de mapas, manteniendo el orden
    private static List<Map<String, String>> henchmenInfo(List<Henchman> henchmen) {
        List<Map<String, String>> info = new ArrayList<>();
        for (Henchman h : henchmen) {
            info.add(henchmanInfo(h));
        }
        return info;
    }

    // Persistence
    public void saveSystem() {
        pc.save(sc, mc, hc);
    }

    public void loadSystem() {
        pc.load(sc, mc, hc);
    }
}

