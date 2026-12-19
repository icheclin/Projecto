package edu.upc.prop.cluster43_2.presentation.controllers;
import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;
import edu.upc.prop.cluster43_2.presentation.ui.CreateMissionDialog;
import edu.upc.prop.cluster43_2.presentation.ui.MissionPanel;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Controlador de presentacion especializado en las operaciones del panel de mision.
 * @author Patricio André Rojas Condori
 */
public class MissionPresentationController {
    private final DomainController domainCtrl;
    private final MissionPanel view;

    // ===============================================================
    //                          Constructor
    // ===============================================================
    /** Crea el panel y le pasa las acciones de este controlador */
    public MissionPresentationController(DomainController domainCtrl) {
        this.domainCtrl = domainCtrl;
        this.view = new MissionPanel();
        // si importMissions lanza excepcion, el panel ya muestra el mensaje de error
        view.setOnImport(path -> { importMissions(path); listMissions(); });
        view.setOnCreate(this::openCreateDialog);
        view.setOnShowUnlocks(this::showPotentialUnlocks);
        view.setOnShowPrerequisiteChain(this::showPrerequisiteChain);
        view.setOnShowMissionAttempts(this::showMissionAttempts);
        view.setOnShowRequiredRoles(this::showRequiredRoles);
        view.setOnShowDirectPrerequisites(this::showDirectPrerequisites);
    }

    // ===============================================================
    //                         Casos de Uso
    // ===============================================================
    /** Refresca la tabla con todas las misiones */
    public void listMissions() {
        view.setMissions(domainCtrl.getAllMissions());
    }

    /** Importa las misiones del fichero, lanza NotFoundException si no se puede leer */
    public void importMissions(Path file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new NotFoundException("Mission file to import not found.");
        }
        domainCtrl.importMissions(lines);
    }

    /** Crea una mision*/
    public void createMission (
            String name,
            double loot,
            double failureProbPercent,
            Map<String, Integer> requiredRoles,
            List<String> prereqs)
    {
        domainCtrl.createMission(name, loot, failureProbPercent/100.0, requiredRoles, prereqs);
    }

    /** Sin uso: archivar misiones (opcional) no esta conectado a ningun boton */
    public void archiveMission(String name) {
        domainCtrl.archiveMission(name);
    }

    /** Sin uso */
    public Map<String, String> getMissionInfo(String name) {
        return domainCtrl.getMissionInfo(name);
    }

    /** Misiones que se desbloquearian al completar 'name' */
    public void showPotentialUnlocks(String name) {
        List<Map<String, String>> unlocks = domainCtrl.getPotentialUnlocks(name);
        view.showPotentialUnlocks(name, unlocks);
    }

    /** Todos los prerrequisitos de 'name', directos e indirectos */
    public void showPrerequisiteChain(String name) {
        List<Map<String, String>> prerequisites = domainCtrl.getPrerequisiteChain(name);
        view.showPrerequisiteChain(name, prerequisites);
    }

    /** Roles y cantidad de secuaces que necesita 'name'*/
    public void showRequiredRoles(String name) {
        Map<String, Integer> required = domainCtrl.getRequiredRoles(name);
        List<Map<String, String>> roles = new ArrayList<>();
        for (String role : domainCtrl.getRoleNames()) {
            int amount = required.getOrDefault(role, 0);
            if (amount > 0) roles.add(Map.of("role", role, "amount", Integer.toString(amount)));
        }
        view.showRequiredRoles(name, roles);
    }

    /** Prerrequisitos directos de 'name' */
    public void showDirectPrerequisites(String name) {
        List<Map<String, String>> prerequisites = domainCtrl.getDirectPrerequisites(name);
        view.showDirectPrerequisites(name, prerequisites);
    }

    /** Intentos de 'name' en orden cronologico cada uno con su equipo */
    public void showMissionAttempts(String name) {
        List<Map<String, String>> attempts = domainCtrl.getMissionAttempts(name);
        List<List<Map<String, String>>> teams = new ArrayList<>();
        for (Map<String, String> attempt : attempts) {
            teams.add(domainCtrl.getMissionAttemptTeam(name, Integer.parseInt(attempt.get("number"))));
        }
        view.showMissionAttempts(name, attempts, teams);
    }

    /** Metodo para mostrar ventana de creacion de mision manual */
    public void openCreateDialog() {
        CreateMissionDialog dialog = new CreateMissionDialog(SwingUtilities.getWindowAncestor(view.getRoot()));
        dialog.setRoles(domainCtrl.getRoleNames());
        dialog.setPrereqOptions(getPrereqCandidates());
        dialog.setOnCreate(() -> {
            createMission(
                    dialog.getMissionName(),
                    dialog.getLoot(),
                    dialog.getFailurePercent(),
                    dialog.getRequiredRoles(),
                    dialog.getPrerequisites());
            listMissions();
        });
        dialog.open();
    }

    // misiones que pueden ser prerequisitos de una nueva mision creada manualmente
    private List<Map<String, String>> getPrereqCandidates() {
        List<Map<String, String>> result = new ArrayList<>();
        // cualquiera menos las archivadas
        for (Map<String, String> mission : domainCtrl.getAllMissions()) {
            if (!Boolean.parseBoolean(mission.get("archived"))) result.add(mission);
        }
        return result;
    }

    /** Sin uso */
    public List<String> getAllMissionNames() {
        List<String> result = new ArrayList<>();
        for (Map<String, String> mission : domainCtrl.getAllMissions()) {
            result.add(mission.get("name"));
        }
        return result;
    }

    /** Sin uso */
    public List<Map<String, String>> getLaunchable(boolean includeFailed) {
        return domainCtrl.getLaunchableMissions(includeFailed);
    }

    // ===============================================================
    //                            Getters
    // ===============================================================
    /** Panel root para ponerlo en la ventana principal */
    public JComponent getPanel() {
        return view.getRoot();
    }
}
