package edu.upc.prop.cluster43_2.presentation.ui;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mxgraph.util.mxRectangle;
import com.mxgraph.view.mxGraph;
import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.layout.hierarchical.mxHierarchicalLayout;
/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class PlanGraphXPanel extends JPanel {
    public static final int MAX_NODES = 1000;

    public PlanGraphXPanel(List<String> fullPlan, Map<String, Map<String, String>> info) {
        setLayout(new BorderLayout());

        boolean truncated = fullPlan.size() > MAX_NODES;
        List<String> plan = truncated ? fullPlan.subList(0, MAX_NODES) : fullPlan;

        if (truncated) {
            JLabel warn = new JLabel("Mostrando solo las primeras " + MAX_NODES + " de "+ fullPlan.size() + " misiones (el grafo completo es demasiado grande).");
            warn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            warn.setOpaque(true);
            warn.setBackground(new Color(0xFFF3CD));
            add(warn, BorderLayout.NORTH);
        }
        mxGraph graph = new mxGraph();
        Object parent = graph.getDefaultParent();
        Map<String, Object> vertices = new HashMap<>();

        graph.getModel().beginUpdate();
        try {
            for (int i = 0; i < plan.size(); i++) {
                String name = plan.get(i);
                vertices.put(name, graph.insertVertex(parent, null, (i + 1) + ". " + name, 0, 0, 170, 50, styleFor(info.get(name).get("status"))));
            }
            for (String name : plan) {
                //TODO Necesito una funcion que me de los prerequisitos sin necesidad de tratar string
                String raw = info.get(name).get("prerequisites").replace("[", "").replace("]", "");
                for (String p : raw.split(",")) {
                    p = p.trim();
                    if (vertices.containsKey(p)) {
                        graph.insertEdge(parent, null, "", vertices.get(p), vertices.get(name));
                    }
                }
            }
        } finally {
            graph.getModel().endUpdate();
        }

        new mxHierarchicalLayout(graph, SwingConstants.WEST).execute(parent);

        Object[] cells = graph.getChildCells(parent);
        mxRectangle b = graph.getBoundingBoxFromGeometry(cells);
        graph.moveCells(cells, 20 - b.getX(), 20 - b.getY());
        setPreferredSize(new Dimension((int) b.getWidth() + 60, (int) b.getHeight() + 60));
        graph.setCellsMovable(false);
        graph.setCellsResizable(false);
        graph.setCellsBendable(false);
        graph.setCellsEditable(false);
        graph.setCellsSelectable(false);
        graph.setCellsDisconnectable(false);
        graph.setAllowDanglingEdges(false);

        mxGraphComponent comp = new mxGraphComponent(graph);
        comp.setConnectable(false);
        add(comp, BorderLayout.CENTER);
    }

    private String styleFor(String status) {
        return switch (status) {
            case "AVAILABLE" -> "rounded=1;fillColor=#C8E6C9;strokeColor=#555555";
            case "FAILED"    -> "rounded=1;fillColor=#FFCDD2;strokeColor=#555555";
            default          -> "rounded=1;fillColor=#E0E0E0;strokeColor=#555555";
        };
    }
}