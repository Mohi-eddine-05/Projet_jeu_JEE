package com.parkinggame.model;

public class Vehicle {

    private String id;
    private String label;
    private String imageName;
    private int row;
    private int col;
    private int length;
    private Orientation orientation;
    private boolean target;

    public Vehicle() {
    }

    public Vehicle(String id, String label, String imageName, int row, int col, int length, Orientation orientation, boolean target) {
        this.id = id;
        this.label = label;
        this.imageName = imageName;
        this.row = row;
        this.col = col;
        this.length = length;
        this.orientation = orientation;
        this.target = target;
    }

    public Vehicle copy() {
        return new Vehicle(id, label, imageName, row, col, length, orientation, target);
    }

    public boolean isHorizontal() {
        return orientation == Orientation.HORIZONTAL;
    }

    public boolean isVertical() {
        return orientation == Orientation.VERTICAL;
    }

    public String getColorHex() {
        if (target) {
            return "#e4513e";
        }
        if (imageName == null) {
            return "#7d8a97";
        }
        if (imageName.contains("blue")) {
            return "#3f7fd8";
        }
        if (imageName.contains("cyan")) {
            return "#36b8c9";
        }
        if (imageName.contains("green")) {
            return "#4da45c";
        }
        if (imageName.contains("orange")) {
            return "#f08a3c";
        }
        if (imageName.contains("purple")) {
            return "#8e68cc";
        }
        if (imageName.contains("yellow")) {
            return "#f2c94c";
        }
        return "#7d8a97";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public void setOrientation(Orientation orientation) {
        this.orientation = orientation;
    }

    public boolean isTarget() {
        return target;
    }

    public void setTarget(boolean target) {
        this.target = target;
    }
}
