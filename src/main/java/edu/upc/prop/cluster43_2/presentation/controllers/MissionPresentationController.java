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
import java.util.Comparator;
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
    public MissionPresentationController(DomainController domainCtrl) {
        this.domainCtrl = domainCtrl;
        this.view = new MissionPanel();
        // TODO: conectar el botón Import del panel con este controlador:
        //   (si importMissions lanza excepción, el panel ya muestra el mensaje de error)
        view.setOnImport(path -> { importMissions(path); listMissions(); });
        view.setOnCreate(this::openCreateDialog);
        view.setOnShowUnlocks(this::showPotentialUnlocks);
        view.setOnShowPrerequisites(this::showPrerequisites);
        view.setOnShowMissionAttempts(this::showMissionAttempts);
    }

    // ===============================================================
    //                         Casos de Uso
    // ===============================================================
    public void listMissions() {
        //TODO: Completarlo al aclarar con patricio como hacerlo.
        //TODO: pasar la lista al panel para que refresque la tabla:
        view.setMissions(domainCtrl.getAllMissions());
    }

    public void importMissions(Path file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new NotFoundException("Mission file to import not found.");
        }
        domainCtrl.importMissions(lines);
    }

    public void createMission (
            String name,
            double loot,
            double failureProbPercent,
            Map<String, Integer> requiredRoles,
            List<String> prereqs)
    {
        domainCtrl.createMission(name, loot, failureProbPercent/100.0, requiredRoles, prereqs);
    }

    public void archiveMission(String name) {
        domainCtrl.archiveMission(name);
    }

    public void getMissionInfo(String name) {
        domainCtrl.getMissionInfo(name);
    }

    // misiones que se desbloquearian al completar 'name'
    public void showPotentialUnlocks(String name) {
        List<Map<String, String>> unlocks = domainCtrl.getPotentialUnlocks(name);
        view.showPotentialUnlocks(name, unlocks);
    }

    // todos los prerrequisitos de 'name', directos e indirectos
    public void showPrerequisites(String name) {
        List<Map<String, String>> prerequisites = domainCtrl.getPrerequisiteChain(name);
        view.showPrerequisites(name, prerequisites);
    }

    // intentos de 'name' en orden cronologico, cada uno con su equipo
    public void showMissionAttempts(String name) {
        List<Map<String, String>> attempts = domainCtrl.getMissionAttempts(name);
        List<List<Map<String, String>>> teams = new ArrayList<>();
        for (Map<String, String> attempt : attempts) {
            teams.add(domainCtrl.getMissionAttemptTeam(name, Integer.parseInt(attempt.get("number"))));
        }
        view.showMissionAttempts(name, attempts, teams);
    }

    // metodo para mostrar ventana de creacion de misione manual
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

    public List<String> getAllMissionNames() {
        List<String> result = new ArrayList<>();
        for (Map<String, String> mission : domainCtrl.getAllMissions()) {
            result.add(mission.get("name"));
        }
        return result;
    }

    public List<Map<String, String>> getLaunchable(boolean includeFailed) {
        return domainCtrl.getLaunchableMissions(includeFailed);
    }

    // ===============================================================
    //                            Getters
    // ===============================================================
    public JComponent getPanel() {
        return view.getRoot();
    }
}
