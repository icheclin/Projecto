package edu.upc.prop.cluster43_2.presentation.controllers;
import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.domain.model.Pair;
import edu.upc.prop.cluster43_2.presentation.ui.HeistPanel;

import javax.swing.*;
import java.util.List;
import java.util.Map;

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
    public Pair<Boolean, Double> assignManual(String mision, String secuaz, String rol) {
        return domainCtrl.assignManual(mision, secuaz, rol);
    }
    public void unassignManual(String mision, String secuaz) {
        domainCtrl.unassignManual(mision, secuaz);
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
    public List<String> getRoleNames() {
        return domainCtrl.getRoleNames();
    }
    public List<Map<String, String>> getAssignments(String mission) { return domainCtrl.getAssignments(mission); }
    public Map<String, Integer> getRemainingRoles(String mission)   { return domainCtrl.getRemainingRoles(mission); }
    public double getSuccessProbability(String mission)             { return domainCtrl.getSuccessProbability(mission); }
    public JComponent getPanel() {
        return view.getRoot();
    }
}
