package edu.upc.prop.cluster43_2.presentation.controllers;

import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.presentation.ui.LogPresentation.LogPanel;
import edu.upc.prop.cluster43_2.presentation.ui.LogPresentation.RoundDetailDialog;

import javax.swing.*;



/**
 * @author Wanghan Marc Cui
 */
public class LogPresentationController {
    private final DomainController domainCtrl;
    private final LogPanel view;

    // ===============================================================
    // Constructor
    // ===============================================================
    public LogPresentationController(DomainController domainCtrl) {
        this.domainCtrl = domainCtrl;
        this.view = new LogPanel();
        this.view.setOnShowRoundDetails(this::showRoundDetails);
    }

    // ===============================================================
    // Métodos privados
    // ===============================================================
    private void showRoundDetails(int number) {
        RoundDetailDialog dialog = new RoundDetailDialog(SwingUtilities.getWindowAncestor(view.getRoot()));
        dialog.setRound(domainCtrl.getRoundInfo(number));
        dialog.setAttempts(domainCtrl.getRoundAttempts(number));
        dialog.setParticipation(domainCtrl.getRoundParticipants(number));
        dialog.open();
    }

    // ===============================================================
    // Métodos públicos
    // ===============================================================
    public void listRounds() {
        view.setRounds(domainCtrl.getHistory());
    }

    // ===============================================================
    //                            Getters
    // ===============================================================
    public JComponent getPanel() {
        return view.getRoot();
    }
}
