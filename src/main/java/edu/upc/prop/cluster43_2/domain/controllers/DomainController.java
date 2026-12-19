package edu.upc.prop.cluster43_2.domain.controllers;

import edu.upc.prop.cluster43_2.domain.algorithms.AssignerStrategy;
import edu.upc.prop.cluster43_2.domain.algorithms.Criterion;
import edu.upc.prop.cluster43_2.domain.exceptions.AlreadyExistsException;
import edu.upc.prop.cluster43_2.domain.exceptions.FileFormatException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;
import edu.upc.prop.cluster43_2.domain.model.*;

import java.util.*;

/**
 * Controlador principal de dominio, sirve como fachada traductora entre
 * clases de dominio --> Objetos java simples
 *
 * @author Patricio André Rojas Condori
 * @author Wanghan Marc Cui
 * @author Ángel Espinosa Corrales
 * @author Marc Guardi Porras
 */
public class DomainController {
    private final HeistController hc;
    private final MissionController mc;
    private final HenchmanController sc;
    private final DataController dc;

    public DomainController() {
        this.sc = new HenchmanController();
        this.mc = new MissionController();
        this.hc = new HeistController(mc,sc,new Random(1410));
        this.dc = new DataController(sc, mc, hc);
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
    //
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

    public List<Map<String,String>> getDirectPrerequisites(String name) {
        List<Map<String,String>> res = new ArrayList<>();
        for (Mission m : mc.directPrerequisites(name)) res.add(mc.getMissionInfo(m.getName()));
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
    public void setStrategy(int s){
        hc.setStrategy(s);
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

    public List<Map<String,String>> proposeAutomatic(List<String> missions, List<String> henchmen){
        Pair<List<Attempt>, List<Mission>> res = hc.proposeAutomatic(missions, henchmen);
        List<Map<String,String>> unstaffed = new ArrayList<>();
        for (Mission m : res.getValue())
            unstaffed.add(mc.getMissionInfo(m.getName()));
        return unstaffed;
    }

    public void discardPending() {
        hc.discardPending();
    }

    public Integer launchPending(){
        return hc.launchPending().getNumber();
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
    public List<String> getStrategyNames() {
        List<String> res = new ArrayList<>();
        for (AssignerStrategy as : AssignerStrategy.values()) res.add(as.name());
        return res;
    }

    // ===============================================================
    //  Rondas e intentos
    // ===============================================================

    /**
     * Devuelve los datos de todas las rondas lanzadas, en orden cronológico.
     * Claves: number, timestamp, attempts, succeeded, loot, donshare, missions y henchmans.
     *
     * @return lista con los datos de cada ronda
     */
    public List<Map<String, String>> getHistory(){
        List<Map<String, String>> result = new ArrayList<>();
        for (Round r : hc.getHistory()) result.add(getRoundInfo(r));
        return result;
    }


    /**
     * Devuelve los datos de una ronda, con las mismas claves que getHistory.
     *
     * @param number número de la ronda, empezando por 1
     * @return datos de la ronda
     * @throws NotFoundException si no existe la ronda
     */
    public Map<String, String> getRoundInfo(int number) {
        return getRoundInfo(hc.getRound(number));
    }

    private static Map<String, String> getRoundInfo(Round r) {
        int succeeded = 0;
        double loot = 0, donShare = 0;
        Set<String> missions = new LinkedHashSet<>();
        Set<String> henchman = new LinkedHashSet<>();
        for (Attempt a: r.getAttempts()) {
            if (a.getStatus() == AttemptStatus.SUCCEEDED) succeeded++;
            loot += a.getLoot();
            donShare += a.getDonShare();
            missions.add(a.getMission().getName());
            for (Participation p : a.getParticipation())
                henchman.add(p.getHenchman().getName());
        }

        Map<String, String> info = new LinkedHashMap<>();
        info.put("number", Integer.toString(r.getNumber()));
        info.put("timestamp", r.getTimeStamp().toString());
        info.put("attempts", Integer.toString(r.getAttempts().size()));
        info.put("succeeded", Integer.toString(succeeded));
        info.put("loot", Double.toString(loot));
        info.put("donshare", Double.toString(donShare));
        info.put("missions", String.join(", ", missions));
        info.put("henchmans", String.join(", ", henchman));
        return info;
    }

    /**
     * Devuelve los intentos de una ronda.
     * Claves: missionname, number, status, loot, donshare, successrate y timestamp.
     *
     * @param number número de la ronda, empezando por 1
     * @return lista con los datos de cada intento
     * @throws NotFoundException si no existe la ronda
     */
    public List<Map<String, String>> getRoundAttempts(int number) {
        return getRoundAttempts(hc.getRound(number));
    }

    private static List<Map<String, String>> getRoundAttempts(Round r) {
        List<Map<String, String>> info = new ArrayList<>();
        for (Attempt a : r.getAttempts()) info.add(getAttemptInfo(a));
        return info;
    }

    /**
     * Devuelve las participaciones de los intentos de una ronda, con las mismas claves que
     * getHenchmanParticipations.
     *
     * @param number número de la ronda, empezando por 1
     * @return lista con los datos de cada participación
     * @throws NotFoundException si no existe la ronda
     */
    public List<Map<String, String>> getRoundParticipants(int number) {
        return getRoundParticipants(hc.getRound(number));
    }
    private static List<Map<String, String>> getRoundParticipants(Round r) {
        List<Map<String, String>> info = new ArrayList<>();
        for (Attempt a : r.getAttempts())
            for (Participation p: a.getParticipation())
                info.add(getParticipationInfo(p));
        return info;
    }

    private static Map<String, String> getParticipationInfo(Participation p) {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("number", Integer.toString(p.getAttempt().getAttemptNumber()));
        info.put("status", p.getAttempt().getStatus().name());
        info.put("timestamp", p.getAttempt().getTimeStamp().toString());
        info.put("missionname", p.getAttempt().getMission().getName());
        info.put("henchman", p.getHenchman().getName());
        info.put("role", p.getPlayedRole().toString());
        info.put("specialist", Boolean.toString(p.isInRole()));
        info.put("payout", Double.toString(p.getPayout()));
        return info;
    }

    /**
     * Devuelve los datos de un attempt:
     * @return Un mapa con valores relevantes de attempt, Datos disponibles: missionname, number, status, loot, donshare, successrate, timestamp.
     */
    private static Map<String, String> getAttemptInfo(Attempt a) {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("missionname", a.getMission().getName());
        info.put("number", Integer.toString(a.getAttemptNumber()));
        info.put("status", a.getStatus().name());
        info.put("loot", Double.toString(a.getLoot()));
        info.put("donshare", Double.toString(a.getDonShare()));
        info.put("successrate", Double.toString(a.successProbability() * 100));
        info.put("timestamp", a.getTimeStamp().toString());
        return info;
    }

    /**
     * Devuelve los intentos resueltos de una misión, en orden cronológico.
     * Claves: las de getRoundAttempts y round (número de la ronda).
     *
     * @param name nombre de la misión
     * @return lista con los datos de cada intento
     * @throws InvalidDataException si name es null
     * @throws NotFoundException si no existe la misión
     */
    public List<Map<String, String>> getMissionAttempts(String name) {
        Mission m = mc.getMission(name);
        List<Map<String, String>> res = new ArrayList<>();
        for (Round r : hc.getHistory()) {
            for (Attempt a : r.getAttempts()) {
                if (a.getMission() != m) continue;
                Map<String, String> info = getAttemptInfo(a);
                info.put("round", Integer.toString(r.getNumber()));
                res.add(info);
            }
        }
        return res;
    }

    /**
     * Devuelve el equipo de un intento de una misión.
     * Claves: henchman, role y specialist.
     *
     * @param name nombre de la misión
     * @param number número del intento, empezando por 1
     * @return lista con los datos de cada secuaz
     * @throws InvalidDataException si name es null o no existe el intento
     * @throws NotFoundException si no existe la misión
     */
    public List<Map<String, String>> getMissionAttemptTeam(String name, int number) {
        List<Map<String, String>> res = new ArrayList<>();
        for (Map.Entry<Henchman, Role> e : mc.getAttempt(name, number).getAssignments().entrySet()) {
            Map<String, String> info = new LinkedHashMap<>();
            info.put("henchman", e.getKey().getName());
            info.put("role", e.getValue().name());
            info.put("specialist", String.valueOf(e.getKey().isSpecialistIn(e.getValue())));
            res.add(info);
        }
        return res;
    }


    // ===============================================================
    //  Secuaces (Marc Guardi Porras)
    // ===============================================================

    /**
     * Da de alta un secuaz.
     *
     * @param name nombre
     * @param role especialidad, en inglés o en castellano
     * @param age edad, o {@code null}
     * @param phone teléfono, o {@code null}
     * @throws InvalidDataException si el nombre es nulo o está vacío, la edad es menor que 16, el teléfono está
     * vacío, o el rol es nulo, vacío o no existe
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
     * @return el número de secuaces dados de alta
     * @throws InvalidDataException si {@code lines} es nula
     * @throws FileFormatException si alguna línea es errónea; indica el número de línea
     */
    public int importHenchmen(List<String> lines) {
        return sc.importHenchmen(lines);
    }

    /**
     * Devuelve los datos de un secuaz.
     * <p>
     * Claves del mapa: {@code name}, {@code role}, {@code age}, {@code phone}, {@code balance}, {@code liquidated},
     * {@code participations} (intentos en los que ha participado) y {@code missions} (misiones distintas). La edad
     * y el teléfono son una cadena vacía si no se conocen.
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
     * Devuelve las participaciones de un secuaz en los golpes ya resueltos.
     * <p>
     * Claves de cada mapa: {@code missionname}, {@code number} (número del intento), {@code timestamp} (fecha y hora
     * del intento), {@code henchman}, {@code role} (rol que ejerció), {@code specialist} ({@code true} si era su
     * especialidad), {@code payout} y {@code status} ({@code SUCCEEDED} o {@code FAILED}).
     *
     * @param name nombre del secuaz
     * @return una lista con los datos de cada participación, en el orden en que se hicieron; vacía si no tiene
     * @throws InvalidDataException si el nombre es nulo o está vacío
     * @throws NotFoundException si no existe ningún secuaz con ese nombre
     */
    public List<Map<String, String>> getHenchmanParticipations(String name) {
        List<Map<String, String>> info = new ArrayList<>();
        for (Participation p : sc.getHenchman(name).getParticipations()) {
            info.add(getParticipationInfo(p));
        }
        return info;
    }

    /**
     * Devuelve los compañeros de un secuaz: los secuaces con los que ha coincidido en algún golpe.
     * El primero de la lista es el cómplice habitual.
     *
     * @param name nombre del secuaz
     * @return por cada compañero, un mapa con las claves {@code name} y {@code shared} (misiones compartidas), de más
     * a menos misiones y, en caso de empate, por orden alfabético; vacía si no ha coincidido con nadie
     * @throws InvalidDataException si el nombre es nulo o está vacío
     * @throws NotFoundException si no existe ningún secuaz con ese nombre
     */
    public List<Map<String, String>> getAccomplices(String name) {
        List<Map<String, String>> info = new ArrayList<>();
        for (Map.Entry<String, Integer> accomplice : sc.accomplices(name)) {
            info.add(accompliceInfo(accomplice));
        }
        return info;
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
     * Devuelve la hoja de servicios de un secuaz: el número de misiones distintas en las que ha participado.
     *
     * @param name nombre del secuaz
     * @return el número de misiones distintas
     * @throws InvalidDataException si el nombre es nulo o está vacío
     * @throws NotFoundException si no existe ningún secuaz con ese nombre
     */
    public int getServiceRecord(String name) {
        return sc.serviceRecord(name);
    }

    /**
     * Devuelve los datos de los n secuaces que han participado en más misiones distintas.
     *
     * @param n número de secuaces a devolver
     * @return lista con los datos de cada secuaz, de más a menos misiones y, si empatan, por orden alfabético;
     * vacía si no hay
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
        info.put("participations", String.valueOf(h.getParticipationCount()));
        info.put("missions", String.valueOf(h.getMissionCount()));
        return info;
    }

    // Convierte un compañero (nombre y misiones compartidas) en un mapa de cadenas para la capa de presentación
    private static Map<String, String> accompliceInfo(Map.Entry<String, Integer> accomplice) {
        Map<String, String> info = new LinkedHashMap<>();
        info.put("name", accomplice.getKey());
        info.put("shared", String.valueOf(accomplice.getValue()));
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
        dc.save();
    }

    public void loadSystem() {
        dc.load();
    }
}