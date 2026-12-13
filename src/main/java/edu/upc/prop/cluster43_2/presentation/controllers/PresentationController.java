package edu.upc.prop.cluster43_2.presentation.controllers;

import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.presentation.ui.MainFrame;

import javax.swing.*;


public class PresentationController {
    private final DomainController domainCtrl;
    private final HeistPresentationController heistPresentationCtrl;
    private final MissionPresentationController missionPresentationCtrl;
    private final HenchmanPresentationController henchmanPresentationCtrl;
    private final DashboardPresentationController dashboardPresentationCtrl;
    // private final DataPresentationController dataPresentationCtrl;
    private final MainFrame view;
    private String currentCard;

    // ===============================================================
    // Constructor
    // ===============================================================
    public PresentationController() {
        // 1. Inicializar controladores.
        this.domainCtrl = new DomainController();
        this.heistPresentationCtrl = new HeistPresentationController(this.domainCtrl);
        this.missionPresentationCtrl = new MissionPresentationController(this.domainCtrl);
        this.henchmanPresentationCtrl = new HenchmanPresentationController(this.domainCtrl);
        this.dashboardPresentationCtrl = new DashboardPresentationController(this.domainCtrl);
        //this.dataPresentationCtrl = new DataPresentationController(this.domainCtrl);

        // 2. Inicializar Main View.
        this.view = new MainFrame();
        view.setOnClose(this::close);

        // 3. Inicializamos los paneles.
        view.addCard("dashboard", dashboardPresentationCtrl.getPanel());
        view.addCard("mission",   missionPresentationCtrl.getPanel());
        view.addCard("heist",     heistPresentationCtrl.getPanel());
        view.addCard("henchman",  henchmanPresentationCtrl.getPanel());

        // 4. Inicializar los botones.
        view.addNavButton("dashboard", "Dashboard",    this::manageDashboard);
        view.addNavButton("mission"  , "Misión"  ,     this::manageMission);
        view.addNavButton("heist"    , "Planificador", this::manageHeist);
        view.addNavButton("henchman" , "Henchman" ,    this::manageHenchman);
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
    }

    public void manageDashboard() {
        if (!show("dashboard")) return;
        dashboardPresentationCtrl.update();
    }

//    public void manageData() {
//        dataPresentationCtrl.start();
//    }
    private boolean show(String card) {
        boolean leavingHeist = "heist".equals(currentCard) && !"heist".equals(card);

        if (leavingHeist && heistPresentationCtrl.hasPendingAssignments()) {
            int r = JOptionPane.showConfirmDialog(view,
                    "Cambiar de pestaña descartará las asignaciones sin lanzar.\n¿Continuar?",
                    "Asignaciones sin lanzar",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r != JOptionPane.YES_OPTION) {
                view.show(currentCard);      // deja marcado el botón de la pestaña actual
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