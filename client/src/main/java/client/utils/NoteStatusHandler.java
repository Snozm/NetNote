package client.utils;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;
import javafx.util.Duration;

import java.util.ResourceBundle;

public class NoteStatusHandler {

    private final Label statusLabel;
    private final TextArea textBox;
    private final TextField titleBox;
    private boolean isSavedState = false;
    private ResourceBundle bundle;


    /**
     * Constructs a NoteStatusHandler instance that manages the status label's text and color
     * based on note state updates, as well as providing listeners for note input fields.
     *
     * @param statusLabel The label UI component used to display the status of the note.
     * @param textBox The text area where the note's text content is edited.
     * @param titleBox The text field where the note's title is edited.
     * @param bundle The ResourceBundle that contains the translations
     */
    public NoteStatusHandler(Label statusLabel,
                             TextArea textBox, TextField titleBox,
                            ResourceBundle bundle) {
        this.statusLabel = statusLabel;
        this.textBox = textBox;
        this.titleBox = titleBox;
        this.bundle = bundle;

        setNoNoteStatus();

        addUpdateListeners();
    }

    /**
     * Sets the label status to "No Note Status" in gray.
     */
    private void setNoNoteStatus() {
        if (isSavedState) {
            return;
        }
        Platform.runLater(() -> {
            statusLabel.setText(bundle.getString("noNoteStatusLabel"));
            statusLabel.setTextFill(Color.GRAY);
        });
    }

    /**
     * Sets the label status to "Updating Note" in orange.
     */
    private void setUpdatingNoteStatus() {
        Platform.runLater(() -> {
            statusLabel.setText(bundle.getString("updatingNoteStatusLabel"));
            statusLabel.setTextFill(Color.ORANGE);
        });
    }

    /**
     * Sets the label status to "Note Saved" in green, then reverts to "No Note Status".
     */
    public void setNoteSavedStatus() {
        isSavedState = true;
        Platform.runLater(() -> {
            statusLabel.setText(bundle.getString("savedNoteStatusLabel"));
            statusLabel.setTextFill(Color.GREEN);
        });

        PauseTransition delay = new PauseTransition(Duration.seconds(2));
        delay.setOnFinished(event -> {
            isSavedState = false;
            setNoNoteStatus();
        });
        delay.play();
    }

    /**
     * Adds listeners to monitor changes in textBox and titleBox.
     */
    private void addUpdateListeners() {
        textBox.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.trim().isEmpty() && !isSavedState) {
                setUpdatingNoteStatus();
            }
        });

        titleBox.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.trim().isEmpty() && !isSavedState) {
                setUpdatingNoteStatus();
            }
        });
    }

    /**
     * Sets the ResourceBundle to the new bundle
     * @param bundle The new ResourceBundle
     */
    public void setResourceBundle(ResourceBundle bundle) {
        this.bundle = bundle;
    }


}