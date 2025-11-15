package com.pomodoro;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.pomodoro.theme.ThemeManager;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/com/pomodoro/main.fxml"));
        Scene scene = new Scene(root, 420, 320);

        // Apply initial theme
        ThemeManager.apply(scene);

        stage.setTitle("Pomodoro App");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}