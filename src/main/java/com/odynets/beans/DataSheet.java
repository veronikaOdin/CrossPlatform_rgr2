package com.odynets.beans;

import java.util.ArrayList;
import java.util.List;

public class DataSheet {
    private List<DataPoint> points;

    public DataSheet() {
        points = new ArrayList<>();
    }

    public void addPoint(DataPoint p) { points.add(p); }
    public void removePoint(int index) { points.remove(index); }
    public DataPoint getPoint(int index) { return points.get(index); }
    public int size() { return points.size(); }
    public void clear() { points.clear(); }
    public List<DataPoint> getPoints() { return points; }
}
