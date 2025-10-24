package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GraphVisualizer extends JPanel {
    private final Map<String, Point> positions;
    private final List<Edge> edges;
    private final Set<String> nodes;
    private final String title;
    private final boolean isMST;

    private static final int NODE_RADIUS = 20;
    private static final int MARGIN = 50;

    public GraphVisualizer(Set<String> nodes, List<Edge> edges, Map<String, Point> positions, String title, boolean isMST) {
        this.nodes = nodes;
        this.edges = edges;
        this.positions = positions;
        this.title = title;
        this.isMST = isMST;
        setPreferredSize(new Dimension(800, 600));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());

        for (Edge e : edges) {
            Point p1 = positions.get(e.getFrom());
            Point p2 = positions.get(e.getTo());
            if (p1 == null || p2 == null) continue;

            g2.setStroke(new BasicStroke(isMST ? 3 : 1));
            g2.setColor(isMST ? Color.RED : Color.GRAY);
            g2.draw(new Line2D.Double(p1.x, p1.y, p2.x, p2.y));

            int mx = (p1.x + p2.x) / 2;
            int my = (p1.y + p2.y) / 2;
            g2.setColor(Color.BLACK);
            g2.drawString(String.valueOf(e.getWeight()), mx, my - 5);
        }

        for (String node : nodes) {
            Point p = positions.get(node);
            if (p == null) continue;
            Ellipse2D circle = new Ellipse2D.Double(p.x - NODE_RADIUS, p.y - NODE_RADIUS, 2 * NODE_RADIUS, 2 * NODE_RADIUS);
            g2.setColor(Color.LIGHT_GRAY);
            g2.fill(circle);
            g2.setColor(Color.BLACK);
            g2.draw(circle);
            g2.drawString(node, p.x - (g2.getFontMetrics().stringWidth(node) / 2), p.y + 5);
        }

        g2.setColor(Color.BLUE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString(title, MARGIN, 30);
    }

    public static Map<String, Point> layoutCircle(Set<String> nodes, int width, int height) {
        Map<String, Point> pos = new HashMap<>();
        int n = nodes.size();
        if (n == 0) return pos;
        double radius = Math.min(width, height) / 3.0;
        int cx = width / 2;
        int cy = height / 2;

        String[] arr = nodes.toArray(new String[0]);
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n;
            int x = (int) (cx + radius * Math.cos(angle));
            int y = (int) (cy + radius * Math.sin(angle));
            pos.put(arr[i], new Point(x, y));
        }
        return pos;
    }

    public static void show(String title, Set<String> nodes, List<Edge> edges, boolean isMST) {
        Map<String, Point> pos = layoutCircle(nodes, 800, 600);
        GraphVisualizer panel = new GraphVisualizer(nodes, edges, pos, title, isMST);

        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}