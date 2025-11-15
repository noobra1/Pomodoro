package com.pomodoro.controller;

import com.pomodoro.model.TimerModel;
import com.pomodoro.theme.ThemeManager;
import com.pomodoro.util.ProgressRing;
import com.pomodoro.util.SoundUtil;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

public class MainController {

    @FXML private BorderPane root;
    @FXML private Label titleLabel, timerLabel, phaseLabel, cycleLabel;
    @FXML private Button startBtn, pauseBtn, resetBtn, themeBtn;
    @FXML private ProgressRing progressRing;

    private final TimerModel model = new TimerModel();
    private Timeline timeline;

    @FXML
    private void initialize() {
        titleLabel.setText("Pomodoro Ready");
        if (themeBtn != null) themeBtn.setText(ThemeManager.isDarkMode() ? "Light" : "Dark");
        loadPrefs();
        setupTimeline();
        refreshUI();
    }

    private void setupTimeline() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            model.tickOneSecond();
            if (model.getRemainingSeconds() == 0) {
                timeline.stop();
                model.pause();
                onPhaseFinished();
                model.nextState();
                if (model.isAutoStartNext()) {
                    model.start();
                    timeline.playFromStart();
                } else {
                    refreshUI();
                }
            }
            refreshUI();
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    private void onPhaseFinished() {
        SoundUtil.playAlarm();
        root.getStyleClass().add("flash");
        PauseTransition pt = new PauseTransition(Duration.millis(350));
        pt.setOnFinished(e -> root.getStyleClass().remove("flash"));
        pt.play();
    }
    @FXML private void onTestSound() { com.pomodoro.util.SoundUtil.playAlarm(); }
    @FXML private void onStart() { if (!model.isRunning()) { model.start(); timeline.play(); } refreshUI(); }
    @FXML private void onPause() { model.pause(); timeline.pause(); refreshUI(); }
    @FXML private void onReset() { model.reset(); timeline.stop(); refreshUI(); }

    @FXML private void onToggleTheme() {
        var scene = root.getScene();
        if (scene != null) {
            ThemeManager.toggle(scene);
            themeBtn.setText(ThemeManager.isDarkMode() ? "Light" : "Dark");
        }
    }

    // <<< THIS is the handler FXML is complaining about >>>
    @FXML
    private void onOpenSettings(ActionEvent ignored) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Pomodoro Settings");
        dlg.initOwner(root.getScene().getWindow()); // optional: ensure it shows in front

        TextField work  = new TextField(String.valueOf(model.getWorkMinutes()));
        TextField sbrk  = new TextField(String.valueOf(model.getShortBreakMinutes()));
        TextField lbrk  = new TextField(String.valueOf(model.getLongBreakMinutes()));
        TextField every = new TextField(String.valueOf(model.getLongBreakEvery()));
        CheckBox auto   = new CheckBox("Auto-start next session");
        auto.setSelected(model.isAutoStartNext());

        // ✅ One filter, multiple formatters (one per field)
        java.util.function.UnaryOperator<javafx.scene.control.TextFormatter.Change> digitsFilter =
                c -> c.getControlNewText().matches("\\d{0,3}") ? c : null;
        work.setTextFormatter(new TextFormatter<>(digitsFilter));
        sbrk.setTextFormatter(new TextFormatter<>(digitsFilter));
        lbrk.setTextFormatter(new TextFormatter<>(digitsFilter));
        every.setTextFormatter(new TextFormatter<>(digitsFilter));

        GridPane gp = new GridPane(); gp.setHgap(10); gp.setVgap(8);
        gp.addRow(0, new Label("Work (min)"), work);
        gp.addRow(1, new Label("Short Break (min)"), sbrk);
        gp.addRow(2, new Label("Long Break (min)"), lbrk);
        gp.addRow(3, new Label("Long Break Every"), every);
        gp.addRow(4, new Label(""), auto);

        dlg.getDialogPane().setContent(gp);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    model.setWorkMinutes(Integer.parseInt(work.getText().trim()));
                    model.setShortBreakMinutes(Integer.parseInt(sbrk.getText().trim()));
                    model.setLongBreakMinutes(Integer.parseInt(lbrk.getText().trim()));
                    model.setLongBreakEvery(Integer.parseInt(every.getText().trim()));
                    model.setAutoStartNext(auto.isSelected());

                    model.reset();
                    if (timeline != null) timeline.stop();
                    savePrefs();      // persist T10
                    refreshUI();
                } catch (NumberFormatException ignored2) { /* ignore bad input */ }
            }
        });
    }

    private void refreshUI() {
        timerLabel.setText(formatSeconds(model.getRemainingSeconds()));
        phaseLabel.setText(switch (model.getState()) {
            case WORK -> "Work";
            case SHORT_BREAK -> "Short Break";
            case LONG_BREAK -> "Long Break";
        });
        int done = model.getCompletedWorkSessions() % model.getLongBreakEvery();
        cycleLabel.setText(done + "/" + model.getLongBreakEvery());

        int total = model.getTotalSecondsThisPhase(), left = model.getRemainingSeconds();
        double p = (total == 0) ? 0.0 : (double)(total - left) / total;
        if (progressRing != null) progressRing.setProgress(p);

        startBtn.setDisable(model.isRunning());
        pauseBtn.setDisable(!model.isRunning());
    }

    private static String formatSeconds(int s) {
        int m = s / 60, sec = s % 60;
        return String.format("%02d:%02d", m, sec);
    }
    private void loadPrefs() {
        model.setWorkMinutes( com.pomodoro.util.Prefs.getInt("work", 25) );
        model.setShortBreakMinutes( com.pomodoro.util.Prefs.getInt("sbreak", 5) );
        model.setLongBreakMinutes( com.pomodoro.util.Prefs.getInt("lbreak", 20) );
        model.setLongBreakEvery( com.pomodoro.util.Prefs.getInt("every", 4) );
        model.setAutoStartNext( com.pomodoro.util.Prefs.getBool("autoStart", true) );
        model.reset(); // apply current state's new duration
    }

    private void savePrefs() {
        com.pomodoro.util.Prefs.putInt("work",   model.getWorkMinutes());
        com.pomodoro.util.Prefs.putInt("sbreak", model.getShortBreakMinutes());
        com.pomodoro.util.Prefs.putInt("lbreak", model.getLongBreakMinutes());
        com.pomodoro.util.Prefs.putInt("every",  model.getLongBreakEvery());
        com.pomodoro.util.Prefs.putBool("autoStart", model.isAutoStartNext());
    }
}