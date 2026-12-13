package edu.upc.prop.cluster43_2.presentation.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlanGraphPanel extends JPanel {
    private static final int W = 170, H = 50, GAP_X = 70, GAP_Y = 25, MARGIN = 20;

    private final List<String> plan;
    private final Map<String, Map<String, String>> info;
    private final Map<String, List<String>> prereqs = new HashMap<>();
    private final Map<String, Point> pos = new HashMap<>();   // esquina sup. izq. de cada nodo

    public PlanGraphPanel(List<String> plan, Map<String, Map<String, String>> info) {
        this.plan = plan;
        this.info = info;
        computeLayout();
    }

    private void computeLayout() {
        Map<String, Integer> level = new HashMap<>();
        Map<Integer, Integer> rowsInLevel = new HashMap<>();
        int maxLevel = 0, maxRows = 0;

        for (String name : plan) {
            // "[A, B]" -> lista, quedándonos solo con las que están en el plan
            String raw = info.get(name).get("prerequisites").replace("[", "").replace("]", "");
            List<String> ps = new ArrayList<>();
            for (String p : raw.split(",")) {
                p = p.trim();
                if (!p.isEmpty() && plan.contains(p)) ps.add(p);
            }
            prereqs.put(name, ps);

            int lvl = 0;
            for (String p : ps) lvl = Math.max(lvl, level.get(p) + 1);
            level.put(name, lvl);

            int row = rowsInLevel.merge(lvl, 1, Integer::sum) - 1;
            pos.put(name, new Point(MARGIN + lvl * (W + GAP_X), MARGIN + row * (H + GAP_Y)));

            maxLevel = Math.max(maxLevel, lvl);
            maxRows = Math.max(maxRows, row + 1);
        }

        setPreferredSize(new Dimension(
                2 * MARGIN + (maxLevel + 1) * W + maxLevel * GAP_X,
                2 * MARGIN + maxRows * H + Math.max(0, maxRows - 1) * GAP_Y));
    }
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1) flechas primero, para que los nodos queden encima
        g.setColor(Color.GRAY);
        for (String name : plan) {
            Point to = pos.get(name);
            for (String p : prereqs.get(name)) {
                Point from = pos.get(p);
                drawArrow(g, from.x + W, from.y + H / 2, to.x, to.y + H / 2);
            }
        }

        // 2) nodos
        for (int i = 0; i < plan.size(); i++) {
            String name = plan.get(i);
            Point p = pos.get(name);
            g.setColor(colorFor(info.get(name).get("status")));
            g.fillRoundRect(p.x, p.y, W, H, 14, 14);
            g.setColor(Color.DARK_GRAY);
            g.drawRoundRect(p.x, p.y, W, H, 14, 14);

            FontMetrics fm = g.getFontMetrics();
            String label = name.length() > 22 ? name.substring(0, 21) + "…" : name;
            g.drawString(label, p.x + 28, p.y + (H + fm.getAscent()) / 2 - 2);

            // insignia con el número del plan
            g.setColor(Color.DARK_GRAY);
            g.fillOval(p.x + 5, p.y + H / 2 - 9, 18, 18);
            g.setColor(Color.WHITE);
            String n = String.valueOf(i + 1);
            g.drawString(n, p.x + 14 - fm.stringWidth(n) / 2, p.y + H / 2 + 4);
        }
        g.dispose();
    }

    private Color colorFor(String status) {
        return switch (status) {
            case "AVAILABLE" -> new Color(200, 230, 201);   // verde suave
            case "FAILED"    -> new Color(255, 205, 210);   // rojo suave
            default          -> new Color(224, 224, 224);   // bloqueada: gris
        };
    }

    private void drawArrow(Graphics2D g, int x1, int y1, int x2, int y2) {
        g.drawLine(x1, y1, x2, y2);
        double a = Math.atan2(y2 - y1, x2 - x1);
        int s = 9;   // tamaño de la punta
        g.fillPolygon(
                new int[] {x2, (int) (x2 - s * Math.cos(a - 0.4)), (int) (x2 - s * Math.cos(a + 0.4))},
                new int[] {y2, (int) (y2 - s * Math.sin(a - 0.4)), (int) (y2 - s * Math.sin(a + 0.4))},
                3);
    }
}