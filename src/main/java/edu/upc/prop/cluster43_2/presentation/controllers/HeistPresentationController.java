package edu.upc.prop.cluster43_2.presentation.controllers;
import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.presentation.ui.HeistPanel;
import edu.upc.prop.cluster43_2.presentation.ui.LogPresentation.RoundDetailDialog;

import javax.swing.*;
import java.util.List;
import java.util.Map;
/**
 * Controlador de presentacion de la pestaña de golpes, hace de puente entre HeistPanel y el dominio
 * @author Ángel Espinosa Corrales
 *
 * */
public class HeistPresentationController {
    /** Controlador de dominio */
    private final DomainController domainCtrl;
    /** Panel de golpes que controla */
    private final HeistPanel view;

    // ===============================================================
    //                          Constructor
    // ===============================================================
    /**
     * Crea el controlador y su panel
     * @param domainCtrl Controlador de dominio
     */
    public HeistPresentationController(DomainController domainCtrl) {
        this.domainCtrl = domainCtrl;
        this.view = new HeistPanel(this);
    }

    // ===============================================================
    //                         Casos de Uso
    // ===============================================================
    /**
     * Recarga la tabla de misiones lanzables del panel
     */
    public void update() {
        view.loadMisions();
    }
    /**
     * Asigna un secuaz a un rol de una mision
     * @param mision Nombre de la mision
     * @param secuaz Nombre del secuaz
     * @param rol Rol que se le asigna
     * @return Devuelve true si el secuaz no es especialista en el rol y entra como sustituto
     */
    public boolean assignManual(String mision, String secuaz, String rol) {
        return domainCtrl.assignManual(mision, secuaz, rol).getKey();
    }
    /**
     * Quita un secuaz asignado a una mision
     * @param mision Nombre de la mision
     * @param secuaz Nombre del secuaz
     */
    public void unassignManual(String mision, String secuaz) {
        domainCtrl.unassignManual(mision, secuaz);
    }
    /**
     * Cambia el criterio de prioridad
     * @param index Indice del criterio en Criterion
     */
    public void setCriterion(int index) {
        domainCtrl.setCriterion(index);
    }
    /**
     * Asigna automaticamente los secuaces elegidos a las misiones elegidas
     * @param missions Nombres de las misiones
     * @param henchmen Nombres de los secuaces
     * @return Devuelve la informacion de las misiones que se han quedado sin equipo
     */
    public List<Map<String,String>> proposeAutomatic(List<String> missions, List<String> henchmen) {
        return domainCtrl.proposeAutomatic(missions, henchmen);
    }
    /**
     * Lanza las misiones con el equipo completo como una nueva ronda
     * @return Devuelve el numero de la ronda lanzada
     */
    public Integer launchPending() {
        return domainCtrl.launchPending();
    }
    /**
     * Calcula el plan recomendado segun el criterio actual
     * @return Devuelve los nombres de las misiones en el orden del plan
     */
    public List<String> planHeists() {
        return domainCtrl.planHeists();
    }
    /**
     * Descarta todas las asignaciones pendientes
     */
    public void discardPending() {
        domainCtrl.discardPending();
    }
    /**
     * Abre la ventana con el detalle de una ronda
     * @param number Numero de la ronda
     */
    public void showRoundDetails(int number) {
        RoundDetailDialog dialog = new RoundDetailDialog(SwingUtilities.getWindowAncestor(view.getRoot()));
        dialog.setRound(domainCtrl.getRoundInfo(number));
        dialog.setAttempts(domainCtrl.getRoundAttempts(number));
        dialog.setParticipation(domainCtrl.getRoundParticipants(number));
        dialog.open();
    }
    /**
     * Cambia el algoritmo de asignacion automatica
     * @param s Indice del algoritmo en AssignerStrategy
     */
    public void setStrategy(int s){
        domainCtrl.setStrategy(s);
    }

    // ===============================================================
    //                            Getters
    // ===============================================================

    /**
     * @param includeFailed Si se incluyen las misiones fallidas
     * @return Devuelve la informacion de las misiones lanzables
     */
    public List<Map<String, String>> getLaunchableMissions(boolean includeFailed) {
        return domainCtrl.getLaunchableMissions(includeFailed);
    }
    /**
     * @return Devuelve la informacion de los secuaces no liquidados
     */
    public List<Map<String, String>> getActiveHenchmen() {
        return domainCtrl.getActiveHenchmen();
    }
    /**
     * @param mission Nombre de la mision
     * @return Devuelve los secuaces asignados a la mision con su rol
     */
    public List<Map<String, String>> getAssignments(String mission) {
        return domainCtrl.getAssignments(mission);
    }
    /**
     * @param mission Nombre de la mision
     * @return Devuelve la cantidad de secuaces que faltan por rol
     */
    public Map<String, Integer> getRemainingRoles(String mission) {
        return domainCtrl.getRemainingRoles(mission);
    }
    /**
     * @param mission Nombre de la mision
     * @return Devuelve la probabilidad de exito con el equipo asignado, 0 si no tiene
     */
    public double getSuccessProbability(String mission) {
        return domainCtrl.getSuccessProbability(mission);
    }
    /**
     * @return Devuelve los nombres de los criterios de prioridad
     */
    public List<String> getCriterionNames() {
        return domainCtrl.getCriterionNames();
    }
    /**
     * @return Devuelve la informacion de todas las misiones
     */
    public List<Map<String, String>> getAllMissions() {
        return domainCtrl.getAllMissions();
    }
    /**
     * @return Devuelve true si hay alguna asignacion pendiente de lanzar
     */
    public boolean hasPendingAssignments() {
        return !domainCtrl.getPendingTeams().isEmpty();
    }
    /**
     * @return Devuelve los nombres de los algoritmos de asignacion automatica
     */
    public List<String> getStrategyNames(){
        return  domainCtrl.getStrategyNames();
    }
    /**
     * @param mission Nombre de la mision
     * @return Devuelve la informacion de las misiones que son prerequisitos directos
     */
    public List<Map<String, String>> getDirectPrerequisites(String mission){
        return  domainCtrl.getDirectPrerequisites(mission);
    }
    /**
     * @return Devuelve el panel raiz de la pestaña
     */
    public JComponent getPanel() {
        return view.getRoot();
    }
}
