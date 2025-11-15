module com.pomodoro {
    // JavaFX modules you use
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    // Java modules you use
    requires java.prefs;    // for Preferences
    requires java.desktop;  // for Toolkit.beep fallback

    // FXML/Reflection access
    opens com.pomodoro.controller to javafx.fxml; // controller is loaded reflectively
    opens com.pomodoro.util       to javafx.fxml; // custom ProgressRing in FXML

    // (Optional) Some setups prefer this for the Application class’ css/loading
    opens com.pomodoro to javafx.graphics;

    // Export your base package (so the launcher can see Main)
    exports com.pomodoro;
}