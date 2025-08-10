package edu.erciyes.trafficsimulation;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PathTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.util.Duration;

import java.util.Random;

public class TrafficController {
    @FXML private TextField inputNorth, inputEast, inputSouth, inputWest;
    @FXML private Label northVehicleCountLabel, eastVehicleCountLabel, southVehicleCountLabel, westVehicleCountLabel;
    @FXML private Label northTimer, eastTimer,southTimer,westTimer;
    @FXML private Circle northRed, northYellow, northGreen, eastRed, eastYellow, eastGreen, southRed, southYellow, southGreen, westRed, westYellow, westGreen;
    @FXML private Button btnPause;
    @FXML private Line northLine,eastLine,westLine,southLine;
    @FXML private Pane intersectionPane;
    @FXML private CubicCurve northRightCurve,northLeftCurve,southRightCurve,southLeftCurve,westRightCurve,westLeftCurve,eastRightCurve,eastLeftCurve;

    private CarCreator northCarCreator = new CarCreator();
    private CarCreator eastCarCreator = new CarCreator();
    private CarCreator southCarCreator = new CarCreator();
    private CarCreator westCarCreator = new CarCreator();

    private Timeline timeline;
    private boolean timelineInitial = false;
    private int northCurrentIndex = 0;
    private int northRemainingTime;
    private int[] northTimes = new int[3];

    private int eastCurrentIndex = 0;
    private int eastRemainingTime;
    private int[] eastTimes = new int[3];
    private int eastFirstRedTime;
    private boolean eastBool = true;

    private int southCurrentIndex = 0;
    private int southRemainingTime;
    private int[] southTimes = new int[3];
    private int southFirstRedTime;
    private boolean southBool = true;

    private int westCurrentIndex = 0;
    private int westRemainingTime;
    private int[] westTimes = new int[3];
    private int westFirstRedTime;
    private boolean westBool = true;
    private static int northCarNumber, eastCarNumber, southCarNumber, westCarNumber;

    public void getCarNumbers() {
        System.out.println("Get Car Numbers çalıştı");

        try {
            int north = Integer.parseInt(inputNorth.getText());
            int east = Integer.parseInt(inputEast.getText());
            int south = Integer.parseInt(inputSouth.getText());
            int west = Integer.parseInt(inputWest.getText());

            if (north < 0 || east < 0 || south < 0 || west < 0) {
                System.out.println("Negatif araç sayısı girilemez!");
                showError("Araç sayıları negatif olamaz!");
                return;
            }
            if (north > 50 || east > 50 || south > 50 || west > 50) {
                showError("Araç sayısı 50'den fazla olamaz!");
                return;
            }

            northCarNumber = north;
            eastCarNumber = east;
            southCarNumber = south;
            westCarNumber = west;

            northVehicleCountLabel.setText("North: " + north);
            eastVehicleCountLabel.setText("East: " + east);
            southVehicleCountLabel.setText("South: " + south);
            westVehicleCountLabel.setText("West: " + west);

        } catch (NumberFormatException e) {
            System.out.println("Geçersiz sayı formatı!");
            showError("Lütfen geçerli tam sayılar giriniz!");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Hata");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    public void randomCarNumbers(){
        System.out.println("Random Car Number çalıştı");
        Random random = new Random();
        northCarNumber = random.nextInt(0,50);
        eastCarNumber = random.nextInt(0,50);
        southCarNumber = random.nextInt(0,50);
        westCarNumber = random.nextInt(0,50);
        northVehicleCountLabel.setText("North : " + northCarNumber);
        eastVehicleCountLabel.setText("East: " + eastCarNumber);
        southVehicleCountLabel.setText("South: " + southCarNumber);
        westVehicleCountLabel.setText("West: " + westCarNumber);
    }


    public void startTimer (){
        timelineInitial = true;
        TrafficLight northLight = new TrafficLight(28,"NORTH");
        TrafficLight eastLight = new TrafficLight(28,"EAST");
        TrafficLight southLight = new TrafficLight(28,"SOUTH");
        TrafficLight westLight = new TrafficLight(28,"WEST");
        TrafficCalculator calculator = new TrafficCalculator();
        calculator.calculateTraffic(northLight,northCarNumber,eastLight,eastCarNumber,southLight,southCarNumber,westLight,westCarNumber);

        northTimes[0] = northLight.getGreenTime();
        northTimes[1] = northLight.getRedTime();
        northTimes[2] = northLight.getYellowTime();
        eastTimes[0] = eastLight.getRedTime();
        eastTimes[1] = eastLight.getYellowTime();
        eastTimes[2] = eastLight.getGreenTime();
        southTimes[0] = southLight.getRedTime();
        southTimes[1] = southLight.getYellowTime();
        southTimes[2] = southLight.getGreenTime();
        westTimes[0] = westLight.getRedTime();
        westTimes[1] = westLight.getYellowTime();
        westTimes[2] = westLight.getGreenTime();

        eastFirstRedTime = northLight.getGreenTime();
        southFirstRedTime = eastFirstRedTime + eastLight.getYellowTime() + eastLight.getGreenTime();
        westFirstRedTime = southFirstRedTime + southLight.getYellowTime() + southLight.getGreenTime();

        northCurrentIndex = 0;
        northRemainingTime = northTimes[northCurrentIndex];
        eastCurrentIndex = 0;
        eastRemainingTime = eastTimes[eastCurrentIndex];
        southCurrentIndex = 0;
        southRemainingTime = southTimes[southCurrentIndex];
        westCurrentIndex = 0;
        westRemainingTime = westTimes[westCurrentIndex];

        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
        northCarCreator.clearCars(intersectionPane);
        eastCarCreator.clearCars(intersectionPane);
        southCarCreator.clearCars(intersectionPane);
        westCarCreator.clearCars(intersectionPane);

        timeline = new Timeline();
        timeline.setCycleCount(Animation.INDEFINITE);


        KeyFrame oneSecondTick = new KeyFrame(Duration.seconds(1), event -> {
            northControl(northTimes);
            eastControl(eastTimes, eastFirstRedTime);
            southControl(southTimes, southFirstRedTime);
            westControl(westTimes,westFirstRedTime);
        });
        timeline.getKeyFrames().addAll(oneSecondTick);
        timeline.play();

        northCarCreator.creator(northCarNumber);
        northCarCreator.animator(northLine, northRightCurve, northLeftCurve, intersectionPane);

        northVehicleCountLabel.setText("North : " + northCarNumber + "--> (Yeşil: " + northLight.getGreenTime() + " s)");
        eastVehicleCountLabel.setText("East : " + eastCarNumber + " --> (Yeşil: " + eastLight.getGreenTime() + " s)");
        southVehicleCountLabel.setText("South: " + southCarNumber + "--> (Yeşil: " + southLight.getGreenTime() + " s)");
        westVehicleCountLabel.setText("West: " + westCarNumber + " --> (Yeşil: " + westLight.getGreenTime() + " s)");

    }

    private void northControl(int[] times) {
        if (this.northCurrentIndex == 0) {
            northTimer.setTextFill(Color.GREEN);
            TrafficLight.opacity(northGreen,northYellow,northRed);
        } else if (this.northCurrentIndex == 1) {
            northTimer.setTextFill(Color.RED);
            TrafficLight.opacity(northRed,northGreen,northYellow);
        } else {
            northTimer.setTextFill(Color.YELLOW);
            TrafficLight.opacity(northYellow,northGreen,northRed);
        }

        northTimer.setText(String.valueOf((this.northRemainingTime)));
        this.northRemainingTime--;

        if (this.northRemainingTime <= 0) {
            this.northCurrentIndex = (this.northCurrentIndex + 1) % times.length;
            this.northRemainingTime = times[this.northCurrentIndex];
            if (this.northCurrentIndex == 0){
                northCarCreator.creator(northCarNumber);
                northCarCreator.animator(northLine, northRightCurve, northLeftCurve, intersectionPane);
            }
        }
    }

    private void eastControl(int[] times, int firstTime) {
        if (this.eastCurrentIndex == 0) {
            eastTimer.setTextFill(Color.RED);
            TrafficLight.opacity(eastRed,eastGreen,eastYellow);
        } else if (this.eastCurrentIndex == 1) {
            eastTimer.setTextFill(Color.YELLOW);
            TrafficLight.opacity(eastYellow,eastGreen,eastRed);
        } else {
            eastTimer.setTextFill(Color.GREEN);
            TrafficLight.opacity(eastGreen,eastYellow,eastRed);
        }

        if (eastBool){
            this.eastRemainingTime = firstTime;
            eastBool = false;
        }

        eastTimer.setText(String.valueOf(this.eastRemainingTime));
        this.eastRemainingTime--;

        if (this.eastRemainingTime <= 0) {
            this.eastCurrentIndex = (this.eastCurrentIndex + 1) % times.length;
            this.eastRemainingTime = times[this.eastCurrentIndex];

            if (this.eastCurrentIndex == 2) {
                eastCarCreator.creator(eastCarNumber);
                eastCarCreator.animator(eastLine,eastRightCurve,eastLeftCurve,intersectionPane);
            }
        }
    }

    private void southControl(int[] times,int firstTime) {
        if (this.southCurrentIndex == 0) {
            southTimer.setTextFill(Color.RED);
            TrafficLight.opacity(southRed,southGreen,southYellow);
        } else if (this.southCurrentIndex == 1) {
            southTimer.setTextFill(Color.YELLOW);
            TrafficLight.opacity(southYellow,southGreen,southRed);
        } else {
            southTimer.setTextFill(Color.GREEN);
            TrafficLight.opacity(southGreen,southYellow,southRed);
        }

        if (southBool){
            this.southRemainingTime = firstTime;
            southBool= false;
        }

        southTimer.setText(String.valueOf(this.southRemainingTime));
        this.southRemainingTime--;

        if (this.southRemainingTime <= 0) {
            this.southCurrentIndex = (this.southCurrentIndex + 1) % times.length;
            this.southRemainingTime = times[this.southCurrentIndex];
            if (this.southCurrentIndex == 2) {
                southCarCreator.creator(southCarNumber);
                southCarCreator.animator(southLine,southRightCurve,southLeftCurve, intersectionPane);
            }

        }
    }

    private void westControl(int[] times,int firstTime) {
        if (this.westCurrentIndex == 0) {
            westTimer.setTextFill(Color.RED);
            TrafficLight.opacity(westRed,westYellow,westGreen);
        } else if (this.westCurrentIndex == 1) {
            westTimer.setTextFill(Color.YELLOW);
            TrafficLight.opacity(westYellow,westGreen,westRed);
        } else {
            westTimer.setTextFill(Color.GREEN);
            TrafficLight.opacity(westGreen,westRed,westYellow);
        }

        if (westBool){
            this.westRemainingTime = firstTime;
            westBool = false;
        }

        westTimer.setText(String.valueOf(this.westRemainingTime));
        this.westRemainingTime--;

        if (this.westRemainingTime <= 0) {
            this.westCurrentIndex = (this.westCurrentIndex + 1) % times.length;
            this.westRemainingTime = times[this.westCurrentIndex];

            if (this.westCurrentIndex == 2) {
                westCarCreator.creator(westCarNumber);
                westCarCreator.animator(westLine,westRightCurve,westLeftCurve, intersectionPane);
            }
        }
    }
    public void stopTimer(){
        if (timelineInitial){
            timelineInitial = false;
            timeline.stop();
            northCarCreator.pauseAnimation();
            eastCarCreator.pauseAnimation();
            southCarCreator.pauseAnimation();
            westCarCreator.pauseAnimation();
            btnPause.setText("Devam");
        }
        else{
            timelineInitial = true;
            timeline.play();
            northCarCreator.resumeAnimation();
            eastCarCreator.resumeAnimation();
            southCarCreator.resumeAnimation();
            westCarCreator.resumeAnimation();
            btnPause.setText("Durdur");
        }
    }

    public void resetTimer() {

        northCarCreator.pauseAnimation();
        eastCarCreator.pauseAnimation();
        southCarCreator.pauseAnimation();
        westCarCreator.pauseAnimation();

        northCarCreator.clearCars(intersectionPane);
        eastCarCreator.clearCars(intersectionPane);
        southCarCreator.clearCars(intersectionPane);
        westCarCreator.clearCars(intersectionPane);

        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }

        northCurrentIndex = 0;
        eastCurrentIndex = 0;
        southCurrentIndex = 0;
        westCurrentIndex = 0;

        eastBool = true;
        southBool = true;
        westBool = true;

        northTimer.setText("");
        eastTimer.setText("");
        southTimer.setText("");
        westTimer.setText("");

        northVehicleCountLabel.setText("North : ");
        eastVehicleCountLabel.setText("East : ");
        southVehicleCountLabel.setText("South: ");
        westVehicleCountLabel.setText("West: ");

        TrafficLight.opacity(northRed, northYellow, northGreen);
        TrafficLight.opacity(eastRed, eastYellow, eastGreen);
        TrafficLight.opacity(southRed, southYellow, southGreen);
        TrafficLight.opacity(westRed, westYellow, westGreen);

        northCarNumber = 0;
        eastCarNumber = 0;
        southCarNumber = 0;
        westCarNumber = 0;

        northRemainingTime = 0;
        eastRemainingTime = 0;
        southRemainingTime = 0;
        westRemainingTime = 0;

        btnPause.setText("Durdur");

        timelineInitial = false;
    }


}