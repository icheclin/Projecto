package edu.upc.prop.cluster43_2.presentation.controllers;

import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.presentation.ui.MainFrame;

// Temporal, TODO: Eliminar luego de ver que funciona.
import edu.upc.prop.cluster43_2.presentation.ui.DashboardPanel;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;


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
        domainCtrl.loadSystem();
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
        }
        catch (Exception e) {
            JOptionPane.showMessageDialog(view,
                    "No se ha podido guardar: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        view.dispose();
        System.exit(0);
    }
}