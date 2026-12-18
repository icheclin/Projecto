package edu.upc.prop.cluster43_2.presentation.controllers;
import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.presentation.ui.HeistPanel;
import edu.upc.prop.cluster43_2.presentation.ui.LogPresentation.RoundDetailDialog;

import javax.swing.*;
import java.util.List;
import java.util.Map;
/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class HeistPresentationController {
    private final DomainController domainCtrl;
    private final HeistPanel view;

    // ===============================================================
    //                          Constructor
    // ===============================================================
    public HeistPresentationController(DomainController domainCtrl) {
        this.domainCtrl = domainCtrl;
        this.view = new HeistPanel(this);
    }

    // ===============================================================
    //                         Casos de Uso
    // ===============================================================
    public void update() {
        view.loadMisions();
    }
    public boolean assignManual(String mision, String secuaz, String rol) {
        return domainCtrl.assignManual(mision, secuaz, rol).getKey();
    }
    public void unassignManual(String mision, String secuaz) {
        domainCtrl.unassignManual(mision, secuaz);
    }
    public void setCriterion(int index) {
        domainCtrl.setCriterion(index);
    }
    public List<Map<String,String>> proposeAutomatic(List<String> missions, List<String> henchmen) {
        return domainCtrl.proposeAutomatic(missions, henchmen);
    }
    public Integer launchPending() {
        return domainCtrl.launchPending();
    }
    public List<String> planHeists() {
        return domainCtrl.planHeists();
    }
    public void discardPending() {
        domainCtrl.discardPending();
    }
    public void showRoundDetails(int number) {
        RoundDetailDialog dialog = new RoundDetailDialog(SwingUtilities.getWindowAncestor(view.getRoot()));
        dialog.setRound(domainCtrl.getRoundInfo(number));
        dialog.setAttempts(domainCtrl.getRoundAttempts(number));
        dialog.setParticipation(domainCtrl.getRoundParticipants(number));
        dialog.open();
    }
    public void setStrategy(int s){
        domainCtrl.setStrategy(s);
    }

    // ===============================================================
    //                            Getters
    // ===============================================================

    public List<Map<String, String>> getLaunchableMissions(boolean includeFailed) {
        return domainCtrl.getLaunchableMissions(includeFailed);
    }
    public List<Map<String, String>> getActiveHenchmen() {
        return domainCtrl.getActiveHenchmen();
    }
    public List<Map<String, String>> getAssignments(String mission) {
        return domainCtrl.getAssignments(mission);
    }
    public Map<String, Integer> getRemainingRoles(String mission) {
        return domainCtrl.getRemainingRoles(mission);
    }
    public double getSuccessProbability(String mission) {
        return domainCtrl.getSuccessProbability(mission);
    }
    public List<String> getCriterionNames() {
        return domainCtrl.getCriterionNames();
    }
    public List<Map<String, String>> getAllMissions() {
        return domainCtrl.getAllMissions();
    }
    public boolean hasPendingAssignments() {
        return !domainCtrl.getPendingTeams().isEmpty();
    }
    public List<String> getStrategyNames(){
        return  domainCtrl.getStrategyNames();
    }
    public JComponent getPanel() {
        return view.getRoot();
    }
}
