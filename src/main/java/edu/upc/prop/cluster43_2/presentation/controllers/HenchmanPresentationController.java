package edu.upc.prop.cluster43_2.presentation.controllers;
import edu.upc.prop.cluster43_2.domain.controllers.DomainController;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;
import edu.upc.prop.cluster43_2.presentation.ui.HenchmanPanel;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class HenchmanPresentationController {
    private final DomainController domainCtrl;
    private final HenchmanPanel view;


    // ===============================================================
    //                          Constructor
    // ===============================================================
    public HenchmanPresentationController(DomainController domainCtrl) {
        this.domainCtrl = domainCtrl;
        this.view = new HenchmanPanel();
    }

    // ===============================================================
    //                         Casos de Uso
    // ===============================================================
    public void hireHenchman(String name,String role, Integer age, String phone) {

    }

    public void liquidateHenchman(String name) {

    }

    public boolean importHenchman(Path file){
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new NotFoundException("Henchman file to import not found.");
        }
        //domainCtrl.importHenchmans(lines);
        return true;
    }
    // ===============================================================
    //                            Getters
    // ===============================================================

    /**
     * Devuelve el balance ganado por el henchman con identificador name.
     * @param name Nombre del Henchman.
     * @return Balance total ganado por el Henchman.
     */
//    public Integer accountBalance(String name) {
//
//    }

    public JComponent getPanel() {
        return view.getRoot();
    }
}
