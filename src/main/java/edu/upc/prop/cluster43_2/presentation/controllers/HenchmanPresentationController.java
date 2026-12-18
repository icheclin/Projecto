package edu.upc.prop.cluster43_2.presentation.controllers;

import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.presentation.ui.HenchmanDetailDialog;
import edu.upc.prop.cluster43_2.presentation.ui.HenchmanPanel;
import edu.upc.prop.cluster43_2.presentation.ui.HireHenchmanDialog;

import javax.swing.*;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Controlador de la vista de secuaces: conecta {@link HenchmanPanel} con el {@link DomainController}.
 *
 * @author Marc Guardi Porras
 */
public class HenchmanPresentationController {
    // Fachada del dominio, compartida con el resto de controladores de presentación
    private final DomainController domainCtrl;

    // Pantalla de secuaces
    private final HenchmanPanel view;

    // ===============================================================
    //  Constructor
    // ===============================================================

    /**
     * Crea el controlador y su panel, y conecta las acciones del panel con los casos de uso.
     *
     * @param domainCtrl fachada del dominio
     */
    public HenchmanPresentationController(DomainController domainCtrl) {
        this.domainCtrl = domainCtrl;
        view = new HenchmanPanel();

        view.setRoles(domainCtrl.getRoleNames());
        view.setOnImport(path -> {
            int imported = importHenchmen(path);
            listHenchmen();
            view.showMessage(imported == 0 ? "El fichero no tenía ningún secuaz."
                    : imported == 1 ? "Se ha importado 1 secuaz." : "Se han importado " + imported + " secuaces.");
        });
        view.setOnLiquidate(name -> {
            liquidateHenchman(name);
            listHenchmen();
        });
        view.setOnHire(this::openHireDialog);
        view.setOnShowDetail(this::showHenchmanDetail);
    }

    // ===============================================================
    //  Casos de uso
    // ===============================================================

    /**
     * Refresca la tabla del panel con todos los secuaces del sistema.
     */
    public void listHenchmen() {
        view.setHenchmen(domainCtrl.getHenchmen());
    }

    /**
     * Da de alta un secuaz.
     *
     * @param name nombre
     * @param role especialidad
     * @param age edad, o {@code null}
     * @param phone teléfono, o {@code null}
     */
    public void hireHenchman(String name, String role, Integer age, String phone) {
        domainCtrl.hireHenchman(name, role, age, phone);
    }

    /**
     * Liquida un secuaz.
     *
     * @param name nombre del secuaz
     */
    public void liquidateHenchman(String name) {
        domainCtrl.liquidateHenchman(name);
    }

    /**
     * Da de alta los secuaces de un fichero, uno por línea. Si alguna línea es errónea, no se da de alta ninguno.
     *
     * @param file ruta del fichero
     * @return el número de secuaces importados
     * @throws UncheckedIOException si no se puede leer el fichero
     */
    public int importHenchmen(Path file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException("No se ha podido leer el fichero " + file.getFileName(), e);
        }
        return domainCtrl.importHenchmen(lines);
    }

    /**
     * Abre el diálogo de contratar. Si el alta va bien, cierra el diálogo y refresca la tabla.
     */
    public void openHireDialog() {
        HireHenchmanDialog dialog = new HireHenchmanDialog(SwingUtilities.getWindowAncestor(view.getRoot()));
        dialog.setRoles(domainCtrl.getRoleNames());
        dialog.setOnHire(() -> {
            hireHenchman(dialog.getHenchmanName(), dialog.getRole(), dialog.getAge(), dialog.getPhone());
            listHenchmen();
        });
        dialog.open();
    }

    /**
     * Abre la ficha de un secuaz con sus datos, su cómplice habitual, sus participaciones y sus compañeros.
     * Si se liquida desde la ficha, se refrescan la ficha y la tabla.
     *
     * @param name nombre del secuaz
     */
    public void showHenchmanDetail(String name) {
        HenchmanDetailDialog dialog = new HenchmanDetailDialog(SwingUtilities.getWindowAncestor(view.getRoot()));
        dialog.setHenchman(domainCtrl.getHenchmanInfo(name));
        dialog.setParticipations(domainCtrl.getHenchmanParticipations(name));
        dialog.setServiceRecord(domainCtrl.getServiceRecord(name));
        dialog.setAccomplices(domainCtrl.getAccomplices(name));
        dialog.setOnLiquidate(() -> {
            liquidateHenchman(name);
            listHenchmen();
            dialog.setHenchman(domainCtrl.getHenchmanInfo(name));
        });
        dialog.open();
    }

    // ===============================================================
    //  Getters
    // ===============================================================

    /**
     * Devuelve el panel de secuaces para añadirlo a la ventana principal.
     *
     * @return el panel raíz
     */
    public JComponent getPanel() {
        return view.getRoot();
    }
}
