package com.adrianegl;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author adria
 */

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.List;
import javafx.scene.image.Image;

public class SplashController {

    @FXML private VBox rootBox;
    @FXML private VBox roadBox;
    @FXML private ImageView car1View;
    @FXML private ImageView car2View;
    @FXML private ImageView car3View;
    @FXML private ImageView car4View;
    @FXML private ProgressBar progressBar;
    @FXML private Label percentLabel;

    private List<ImageView> carViews;

    @FXML
    public void initialize() {
        // Recorta lo que se sale de la carretera (los carros entran desde fuera)
        Rectangle clip = new Rectangle(800, 360);
        clip.setArcWidth(18);
        clip.setArcHeight(18);
        roadBox.setClip(clip);

        // Se cargan las 4 imágenes y se dejan fuera de la carretera
        carViews = List.of(car1View, car2View, car3View, car4View);
        for (int i = 0; i < carViews.size(); i++) {
            ImageView view = carViews.get(i);
            view.setImage(loadSideImage(i, 400)); // 400 = el doble del tamaño mostrado (200)
            view.setSmooth(true);
            view.setTranslateX(-900);
        }

        progressBar.progressProperty().addListener((obs, oldV, newV) -> {
            int percent = (int) Math.round(newV.doubleValue() * 100);
            percentLabel.setText(percent >= 100 ? "Ready!" : "Loading... " + percent + "%");
        });
    }

    /**
     * Carga la imagen lateral del carro número index (0 a 3):
     * 0 = azul, 1 = rojo, 2 = verde, 3 = naranja (images/side1.png ... side4.png).
     */
    private static Image loadSideImage(int index, double width) {
        int n = Math.floorMod(index, Car.IMAGE_COUNT) + 1;
        String path = SplashController.class.getResource("images/side" + n + ".png").toExternalForm();
        return new Image(path, width, 0, true, true);
    }

    /** Ejecuta la animación y al terminar llama a onFinished (abre la ventana principal). */
    public void play(Runnable onFinished) {
        // 1) Los carros entran uno tras otro
        ParallelTransition entry = new ParallelTransition();
        for (int i = 0; i < carViews.size(); i++) {
            TranslateTransition t = new TranslateTransition(Duration.millis(900), carViews.get(i));
            t.setFromX(-900);
            t.setToX(0);
            t.setDelay(Duration.millis(i * 250L));
            t.setInterpolator(Interpolator.EASE_OUT);
            entry.getChildren().add(t);
        }

        // 2) La barra se llena mientras tanto
        Timeline loading = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(progressBar.progressProperty(), 0)),
            new KeyFrame(Duration.seconds(3.2), new KeyValue(progressBar.progressProperty(), 1.0))
        );
        ParallelTransition intro = new ParallelTransition(entry, loading);

        // 3) Los carros salen disparados hacia la derecha
        ParallelTransition exit = new ParallelTransition();
        for (int i = 0; i < carViews.size(); i++) {
            TranslateTransition t = new TranslateTransition(Duration.millis(600), carViews.get(i));
            t.setToX(1000);
            t.setDelay(Duration.millis(i * 100L));
            t.setInterpolator(Interpolator.EASE_IN);
            exit.getChildren().add(t);
        }

        // 4) Se desvanece la pantalla de carga
        FadeTransition fade = new FadeTransition(Duration.millis(300), rootBox);
        fade.setFromValue(1);
        fade.setToValue(0);

        SequentialTransition all = new SequentialTransition(
            intro, new PauseTransition(Duration.millis(250)), exit, fade
        );
        all.setOnFinished(e -> onFinished.run());
        all.play();
    }
}
