package com.pomodoro.util;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;

public class ProgressRing extends StackPane {
    private final Circle track = new Circle();
    private final Arc arc = new Arc();
    private final DoubleProperty progress = new SimpleDoubleProperty(0.0); // 0..1

    public ProgressRing() {
        setMinSize(120,120);
        setPrefSize(220,220);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setAlignment(Pos.CENTER);

        track.setStyle("-fx-fill: transparent; -fx-stroke: -fx-text-base-color; -fx-opacity: 0.15;");
        track.setStrokeWidth(10);

        arc.setType(ArcType.OPEN);
        arc.setStartAngle(90); // draw clockwise from top
        arc.setStyle("-fx-fill: transparent; -fx-stroke: -fx-accent;"); // uses theme accent
        arc.setStrokeWidth(10);

        getChildren().addAll(track, arc);

        widthProperty().addListener((obs, o, w) -> layoutRing());
        heightProperty().addListener((obs, o, h) -> layoutRing());
        progress.addListener((obs, o, v) -> layoutRing());
    }

    private void layoutRing() {
        double size = Math.min(getWidth(), getHeight());
        double r = Math.max(0, (size / 2) - arc.getStrokeWidth()/2 - 4);
        track.setRadius(r);
        track.setCenterX(getWidth()/2);
        track.setCenterY(getHeight()/2);

        arc.setCenterX(getWidth()/2);
        arc.setCenterY(getHeight()/2);
        arc.setRadiusX(r);
        arc.setRadiusY(r);
        arc.setLength(-360 * clamp(progress.get(), 0, 1)); // clockwise
    }

    public void setProgress(double p) { progress.set(clamp(p, 0, 1)); }
    public double getProgress() { return progress.get(); }
    public DoubleProperty progressProperty() { return progress; }

    private static double clamp(double v, double lo, double hi){ return Math.max(lo, Math.min(hi, v)); }
}