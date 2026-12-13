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
        heistPresentationCtrl.update();
        view.show("heist");
    }

    public void manageMission() {
        // TODO: recargar la tabla al entrar en la pestaña:
        missionPresentationCtrl.listMissions();
        view.show("mission");
    }

    public void manageHenchman() {
        view.show("Henchman");
    }

    public void manageDashboard() {
        view.show("dashboard");
        dashboardPresentationCtrl.update();
    }

//    public void manageData() {
//        dataPresentationCtrl.start();
//    }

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