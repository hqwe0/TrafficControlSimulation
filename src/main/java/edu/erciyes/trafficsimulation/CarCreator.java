package edu.erciyes.trafficsimulation;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PathTransition;
import javafx.animation.Timeline;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Shape;
import javafx.util.Duration;
import java.util.ArrayList;

public class CarCreator {

    public ArrayList<Car> list = new ArrayList<>();
    private Timeline timeline = new Timeline();
    private ArrayList<PathTransition> activeTransitions = new ArrayList<>();

    public void creator(int number){
        for (int i = 0; i < number; i++){
            list.add(new Car());
        }
    }

    public void animator(Shape line,Shape right,Shape left, Pane pane){

        if (timeline != null) {
            timeline.stop();
            timeline.getKeyFrames().clear();
        }
        timeline.setCycleCount(Timeline.INDEFINITE);

        KeyFrame keyFrame = new KeyFrame(Duration.seconds(0.5), event -> {
            if (!list.isEmpty()) {
                Car car = list.remove(0);
                int random = (int)(Math.random() * 3);
                Shape selectedPath = switch (random) {
                    case 0 -> line;
                    case 1 -> right;
                    case 2 -> left;
                    default -> line;
                };

                pane.getChildren().add(car.getShape());
                PathTransition path = new PathTransition();
                path.setNode(car.getShape());
                path.setPath(selectedPath);
                path.setDuration(Duration.seconds(2));

                path.setOnFinished(e -> {
                    pane.getChildren().remove(car.getShape());
                    activeTransitions.remove(path);
                });

                activeTransitions.add(path);

                path.play();
            }
        });

        timeline.getKeyFrames().clear();
        timeline.getKeyFrames().add(keyFrame);
        timeline.play();
    }
    public void clearCars(Pane pane) {
        for (PathTransition transition : activeTransitions) {
            if (transition != null) {
                transition.stop();
                pane.getChildren().remove(transition.getNode());
            }
        }
        activeTransitions.clear();

        for (Car car : list) {
            pane.getChildren().remove(car.getShape());
        }
        list.clear();
    }


    public void pauseAnimation() {
        if (timeline != null && timeline.getStatus() == Animation.Status.RUNNING) {
            timeline.pause();
        }

        for (PathTransition transition : activeTransitions) {
            if (transition != null && transition.getStatus() == Animation.Status.RUNNING) {
                transition.pause();
            }
        }
    }

    public void resumeAnimation() {
        if (timeline != null && timeline.getStatus() == Animation.Status.PAUSED) {
            timeline.play();
        }

        for (PathTransition transition : activeTransitions) {
            if (transition != null && transition.getStatus() == Animation.Status.PAUSED) {
                transition.play();
            }
        }
    }
}