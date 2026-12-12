package edu.upc.prop.cluster43_2;

import edu.upc.prop.cluster43_2.presentation.controllers.PresentationController;

import javax.swing.*;

public class Main {
  public static void main(String[] args) {
    // para cambiar la skin, si falla que usa la default de swing
    SwingUtilities.invokeLater(() -> {
      try {
        for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
          if ("Nimbus".equals(info.getName())) {
            UIManager.setLookAndFeel(info.getClassName());
            break;
          }
        }
      } catch (Exception ignored) {

      }
      new PresentationController().start();
      //new MainFrame().setVisible(true);
    });
  }
}