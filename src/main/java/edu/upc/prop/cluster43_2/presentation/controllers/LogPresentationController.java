package edu.upc.prop.cluster43_2.presentation.controllers;

import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.presentation.ui.LogPresentation.LogPanel;
import edu.upc.prop.cluster43_2.presentation.ui.LogPresentation.RoundDetailDialog;

import javax.swing.*;



/**
 * Controlador de presentación del historial.
 *
 * @author Wanghan Marc Cui
 */
public class LogPresentationController {
    private final DomainController domainCtrl;
    private final LogPanel view;

    // ===============================================================
    // Constructor
    // ===============================================================
    /**
     * @param domainCtrl controlador de dominio
     */
    public LogPresentationController(DomainController domainCtrl) {
        this.domainCtrl = domainCtrl;
        this.view = new LogPanel();
        this.view.setOnShowRoundDetails(this::showRoundDetails);
    }

    // ===============================================================
    // Métodos privados
    // ===============================================================
    /**
     * Abre el detalle de una ronda.
     *
     * @param number número de la ronda
     */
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
    /**
     * Recarga la tabla con todas las rondas.
     */
    public void listRounds() {
        view.setRounds(domainCtrl.getHistory());
    }

    // ===============================================================
    //                            Getters
    // ===============================================================
    /**
     * @return panel del historial
     */
    public JComponent getPanel() {
        return view.getRoot();
    }
}