package edu.erciyes.trafficsimulation;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.Random;

public class Car {
    private Color color;
    private Rectangle shape = new Rectangle(20,20);


    public Car() {
        Color[] colors = {Color.LIGHTGRAY};
        Random rand = new Random();
        this.color = colors[rand.nextInt(colors.length)];
    }

    public Rectangle getShape() {
        shape.setFill(color);
        return shape;
    }
}
