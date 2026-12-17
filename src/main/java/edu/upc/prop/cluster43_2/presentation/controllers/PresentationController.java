package edu.upc.prop.cluster43_2.presentation.controllers;

import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.presentation.ui.MainFrame;

import javax.swing.*;


/**
 * @author Wanghan Marc Cui
 */
public class PresentationController {
    private final DomainController domainCtrl;
    private final HeistPresentationController heistPresentationCtrl;
    private final MissionPresentationController missionPresentationCtrl;
    private final HenchmanPresentationController henchmanPresentationCtrl;
    private final DashboardPresentationController dashboardPresentationCtrl;
    private final LogPresentationController logPresentationController;
    private final MainFrame view;
    private String currentCard;

    // ===============================================================
    // Constructor
    // ===============================================================
    public PresentationController() {
        // 1. Inicializar controladores.
        this.domainCtrl = new DomainController();
        this.heistPresentationCtrl = new HeistPresentationController(this.domainCtrl);
        this.logPresentationController = new LogPresentationController(this.domainCtrl);
        this.missionPresentationCtrl = new MissionPresentationController(this.domainCtrl);
        this.henchmanPresentationCtrl = new HenchmanPresentationController(this.domainCtrl);
        this.dashboardPresentationCtrl = new DashboardPresentationController(this.domainCtrl);


        // 2. Inicializar Main View.
        this.view = new MainFrame();
        view.setOnClose(this::close);

        // 3. Inicializamos los paneles.
        view.addCard("heist",     heistPresentationCtrl.getPanel());
        view.addCard("mission",   missionPresentationCtrl.getPanel());
        view.addCard("henchman",  henchmanPresentationCtrl.getPanel());
        view.addCard("dashboard", dashboardPresentationCtrl.getPanel());
        view.addCard("log",       logPresentationController.getPanel());

        // 4. Inicializar los botones.
        view.addNavButton("dashboard", "Inicio"      ,   this::manageDashboard);
        view.addNavButton("heist"    , "Planificador", this::manageHeist);
        view.addNavButton("mission"  , "Misiones"  ,   this::manageMission);
        view.addNavButton("henchman" , "Secuaces" ,    this::manageHenchman);
        view.addNavButton("log"      , "Historial"   , this::manageLog);
    }

    // ===============================================================
    // Métodos públicos
    // ===============================================================
    public void start() {
        try {
            domainCtrl.loadSystem();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "No se han podido cargar los datos guardados:\n" + e.getMessage(),
                    "Error al cargar", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        this.manageDashboard();
        view.setVisible(true);
    }

    public void manageHeist() {
        if (!show("heist")) return;
        heistPresentationCtrl.update();
    }

    public void manageMission() {
        // TODO: recargar la tabla al entrar en la pestaña:
        if (!show("mission")) return;
        missionPresentationCtrl.listMissions();
    }

    public void manageHenchman() {
        if (!show("Henchman")) return;
        henchmanPresentationCtrl.listHenchmen();
    }

    public void manageDashboard() {
        if (!show("dashboard")) return;
        dashboardPresentationCtrl.update();
    }

    public void manageLog() {
        if (!show("log")) return;
        logPresentationController.listRounds();
    }

    private boolean show(String card) {
        boolean leavingHeist = "heist".equals(currentCard) && !"heist".equals(card);

        if (leavingHeist && heistPresentationCtrl.hasPendingAssignments()) {
            int r = JOptionPane.showConfirmDialog(view,"Cambiar de pestaña descartará las asignaciones sin lanzar.\n¿Continuar?","Asignaciones sin lanzar",JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r != JOptionPane.YES_OPTION) {
                view.show(currentCard);
                return false;
            }
        }
        if (leavingHeist) heistPresentationCtrl.discardPending();

        currentCard = card;
        view.show(card);
        return true;
    }

    public void close() {
        try {
            domainCtrl.saveSystem();
        } catch (Exception e) {
            int r = JOptionPane.showConfirmDialog(view,
                    "No se ha podido guardar:\n" + e.getMessage() + "\n\n¿Salir sin guardar?",
                    "Error al guardar", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
            if (r != JOptionPane.YES_OPTION) return;
        }
        view.dispose();
        System.exit(0);
    }

}