package edu.upc.prop.cluster43_2.presentation.controllers;
import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.presentation.ui.DashboardPanel;

import javax.swing.*;

import java.util.List;
import java.util.Map;

/**
 * @author Wanghan.Marc.Cui
 */
public class DashboardPresentationController {
    private final DomainController domainCtrl;
    private final DashboardPanel view;

    // ===============================================================
    //                          Constructor
    // ===============================================================
    public DashboardPresentationController(DomainController domainCtrl) {
        this.domainCtrl = domainCtrl;
        this.view = new DashboardPanel();
        view.setOnShowAmountChange(this::updateRankings);
    }

    // ===============================================================
    //                         Casos de Uso
    // ===============================================================

    public void update() {
        updateSummary();
        updateNextHeist();
        updateRankings(view.getShowAmount());
    }

    public void updateSummary() {
        double obtainedLootValue = 0, lootAtStakeValue = 0, successRateValue = 0;
        int available = 0, blocked = 0, failed = 0, completed = 0;
        int totalAttempts = 0;

        for (Map<String, String> m : domainCtrl.getAllMissions()){
            if (Boolean.parseBoolean(m.get("archived"))) continue;

            totalAttempts += Integer.parseInt(m.get("attempts"));

            switch (m.get("status")) {
                case "AVAILABLE" -> {
                    available++;
                    lootAtStakeValue += Double.parseDouble(m.get("loot"));
                }
                case "BLOCKED"   -> blocked++;
                case "FAILED"    -> failed++;
                case "COMPLETED" -> {
                    completed++;
                    obtainedLootValue += Double.parseDouble(m.get("loot"));
                }
            }
        }
        Double successRate = totalAttempts == 0? null : (double) completed/totalAttempts;
        int roundsLaunched = domainCtrl.getHistory().size();
        int pendingTeams   = domainCtrl.getPendingTeams().size();

        this.view.updateBalanceSummary(obtainedLootValue, lootAtStakeValue, successRate);
        this.view.updateMissionSummary(available, blocked, failed, completed);
        this.view.updateHeistSummary(roundsLaunched, totalAttempts, pendingTeams);

        int totalHenchman = 0, driver = 0, gunner = 0, hacker = 0, lockpicker = 0, negotiator = 0;
        for (Map<String, String> h:domainCtrl.getHenchmen()) {
            if (Boolean.parseBoolean(h.get("liquidated"))) continue;

            totalHenchman ++;

            switch (h.get("role")) {
                case "DRIVER" -> driver++;
                case "GUNNER" -> gunner++;
                case "HACKER" -> hacker++;
                case "LOCKPICKER" -> lockpicker++;
                case "NEGOTIATOR" -> negotiator++;
            }
        }

        this.view.updateHenchmanSummary(totalHenchman, driver, gunner, hacker, lockpicker, negotiator);

    }

    public void updateNextHeist() {
        List<String> plan = domainCtrl.planHeists();
        view.updateNextHeist(plan.isEmpty()?null: plan.getFirst());
    }

    public void updateRankings(int n){
        setHotspots(n);
        setHistoricHits(n);
        setOperatives(n);
    }

    public void setHotspots(int n) {
        view.setHotspots(domainCtrl.getTopHotspots(n));
    }

    public void setHistoricHits(int n) {
        view.setHistoricHits(domainCtrl.getTopHistoricHits(n));

    }

    public void setOperatives(int n) {
        view.setOperatives(domainCtrl.getTopOperatives(n));
    }

    // ===============================================================
    //                            Getters
    // ===============================================================
    public JComponent getPanel() {
        return view.getRoot();
    }
}
