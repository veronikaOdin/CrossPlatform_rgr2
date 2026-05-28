package com.odynets.beans;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;

public class DataSheetGraph extends JPanel implements DataSheetChangeListener {
    private DataSheet dataSheet;

    public DataSheetGraph(DataSheet dataSheet) {
        this.dataSheet = dataSheet;
        setBackground(Color.WHITE);
    }

    public void setDataSheet(DataSheet ds) {
        this.dataSheet = ds;
        repaint();
    }

    @Override
    public void dataChanged(DataSheetChangeEvent e) {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (dataSheet == null || dataSheet.size() == 0) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;

        for (DataPoint p : dataSheet.getPoints()) {
            if (p.getX() < minX) minX = p.getX();
            if (p.getX() > maxX) maxX = p.getX();
            if (p.getY() < minY) minY = p.getY();
            if (p.getY() > maxY) maxY = p.getY();
        }

        if (minX == maxX) { minX -= 1; maxX += 1; }
        if (minY == maxY) { minY -= 1; maxY += 1; }

        double kX = (width - 40) / (maxX - minX);
        double kY = (height - 40) / (maxY - minY);

        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRect(20, 20, width - 40, height - 40);

        g2.setColor(Color.BLUE);
        Point prevPoint = null;

        for (DataPoint p : dataSheet.getPoints()) {
            int screenX = (int) (20 + (p.getX() - minX) * kX);
            int screenY = (int) (height - 20 - (p.getY() - minY) * kY);

            g2.fill(new Rectangle2D.Double(screenX - 3, screenY - 3, 6, 6));

            if (prevPoint != null) {
                g2.draw(new Line2D.Double(prevPoint.x, prevPoint.y, screenX, screenY));
            }
            prevPoint = new Point(screenX, screenY);
        }
    }
}
