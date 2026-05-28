package com.odynets.beans;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class MainFrame extends JFrame {
    private DataSheet dataSheet;
    private DataSheetTable tableComponent;
    private DataSheetGraph graphComponent;

    public MainFrame() {
        setTitle("RGR 2 - JavaBeans (Одинець Вероніка КБ-22)");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        dataSheet = new DataSheet();
        dataSheet.addPoint(new DataPoint(1.0, 2.5));
        dataSheet.addPoint(new DataPoint(2.0, 4.0));
        dataSheet.addPoint(new DataPoint(3.0, 1.2));
        dataSheet.addPoint(new DataPoint(4.0, 5.8));

        tableComponent = new DataSheetTable(dataSheet);
        graphComponent = new DataSheetGraph(dataSheet);

        tableComponent.addDataSheetChangeListener(graphComponent);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableComponent, graphComponent);
        splitPane.setDividerLocation(350);
        add(splitPane, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem openItem = new JMenuItem("Open XML");
        JMenuItem saveItem = new JMenuItem("Save XML");

        openItem.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    File file = chooser.getSelectedFile();
                    dataSheet = XMLHandler.importFromXML(file);
                    tableComponent.setDataSheet(dataSheet);
                    graphComponent.setDataSheet(dataSheet);
                    JOptionPane.showMessageDialog(this, "File loaded successfully.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error loading XML: " + ex.getMessage());
                }
            }
        });

        saveItem.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    File file = chooser.getSelectedFile();
                    XMLHandler.exportToXML(dataSheet, file);
                    JOptionPane.showMessageDialog(this, "File saved successfully.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error saving XML: " + ex.getMessage());
                }
            }
        });

        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
