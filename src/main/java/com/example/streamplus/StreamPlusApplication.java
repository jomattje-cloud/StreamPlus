package com.example.streamplus;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Inicio de la aplicación: abre la ventana principal con la tabla de suscripciones. */
public class StreamPlusApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(StreamPlusApplication.class.getResource(
                "/com/example/streamplus/view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("StreamPlus — Gestión de suscripciones");
        stage.setScene(scene);
        stage.show();
    }
}
