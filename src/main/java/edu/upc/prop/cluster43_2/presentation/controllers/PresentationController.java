package edu.upc.prop.cluster43_2.presentation.controllers;

import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.presentation.ui.MainFrame;

import javax.swing.*;


/**
 * Controlador principal de la capa de presentación.
 * la navegación entre pestañas.
 *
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

    /**
     * Crea los controladores de presentación, la ventana principal y las pestañas.
     */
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

    /**
     * Carga los datos y muestra la ventana. Si la carga falla, muestra el error y cierra la aplicación.
     */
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

    /**
     * Muestra la pestaña del planificador y la actualiza.
     */
    public void manageHeist() {
        if (!show("heist")) return;
        heistPresentationCtrl.update();
    }

    /**
     * Muestra la pestaña de misiones y la actualiza.
     */
    public void manageMission() {
        if (!show("mission")) return;
        missionPresentationCtrl.listMissions();
    }

    /**
     * Muestra la pestaña de secuaces y la actualiza.
     */
    public void manageHenchman() {
        if (!show("henchman")) return;
        henchmanPresentationCtrl.listHenchmen();
    }

    /**
     * Muestra la pestaña de inicio y la actualiza.
     */
    public void manageDashboard() {
        if (!show("dashboard")) return;
        dashboardPresentationCtrl.update();
    }

    /**
     * Muestra la pestaña del historial y la actualiza.
     */
    public void manageLog() {
        if (!show("log")) return;
        logPresentationController.listRounds();
    }

    /**
     * Cambia de pestaña. Si se sale del planificador con asignaciones sin lanzar, pide confirmación y las descarta.
     *
     * @param card pestaña a mostrar
     * @return false si el usuario cancela el cambio
     */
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

    /**
     * Guarda los datos y cierra la aplicación. Si no se puede guardar, pregunta si salir sin guardar.
     */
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