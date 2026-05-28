package com.odynets.beans;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;

public class DataSheetTable extends JPanel {
    private DataSheet dataSheet;
    private JTable table;
    private DataSheetTableModel tableModel;
    private java.util.List<DataSheetChangeListener> listeners = new ArrayList<>();

    public DataSheetTable(DataSheet dataSheet) {
        this.dataSheet = dataSheet;
        setLayout(new BorderLayout());
        
        tableModel = new DataSheetTableModel();
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton btnAdd = new JButton("Add Point");
        JButton btnRemove = new JButton("Remove Selected");
        
        btnAdd.addActionListener(e -> {
            dataSheet.addPoint(new DataPoint(0.0, 0.0));
            updateTable();
            fireDataSheetChange();
        });

        btnRemove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0 && row < dataSheet.size()) {
                dataSheet.removePoint(row);
                updateTable();
                fireDataSheetChange();
            }
        });

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnRemove);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void setDataSheet(DataSheet ds) {
        this.dataSheet = ds;
        updateTable();
        fireDataSheetChange();
    }

    public void updateTable() {
        tableModel.fireTableDataChanged();
    }

    public void addDataSheetChangeListener(DataSheetChangeListener l) {
        listeners.add(l);
    }

    public void removeDataSheetChangeListener(DataSheetChangeListener l) {
        listeners.remove(l);
    }

    protected void fireDataSheetChange() {
        DataSheetChangeEvent event = new DataSheetChangeEvent(this);
        for (DataSheetChangeListener l : listeners) {
            l.dataChanged(event);
        }
    }

    class DataSheetTableModel extends AbstractTableModel {
        private String[] columnNames = {"X", "Y"};

        @Override
        public int getRowCount() { return dataSheet.size(); }

        @Override
        public int getColumnCount() { return columnNames.length; }

        @Override
        public String getColumnName(int column) { return columnNames[column]; }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) { return true; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            DataPoint p = dataSheet.getPoint(rowIndex);
            return columnIndex == 0 ? p.getX() : p.getY();
        }

        @Override
        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
            try {
                double val = Double.parseDouble(aValue.toString());
                DataPoint p = dataSheet.getPoint(rowIndex);
                if (columnIndex == 0) p.setX(val);
                else p.setY(val);
                fireDataSheetChange();
            } catch (NumberFormatException ignored) {}
        }
    }
}
