package client.utils;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class UserFeedbackUtils implements Runnable{
    private boolean feedback = false;
    private StackPane pane;
    private int milliseconds;
    private Timeline feedbackTimeline;

    /**
     * Sets the feedback text
     * @param feedback - feedback text
     */
    public void setFeedback(boolean feedback) {
        this.feedback = feedback;
    }

    /**
     * Sets the pane to show
     * @param pane - the pane to show
     */
    public void setPane(StackPane pane) {
        this.pane = pane;
    }

    /**
     * Sets the milliseconds to show the feedback
     * @param milliseconds - the milliseconds
     */
    public void setMilliseconds(int milliseconds) {
        this.milliseconds = milliseconds;
    }

    /**
     * Shows the userFeedback popup using Timeline
     * @param milliseconds - the amount of time the popup is shown
     */
    public void showFeedback(int milliseconds) {
        if (feedbackTimeline != null) {
            feedbackTimeline.stop(); // Stop any ongoing timeline
        }

        pane.setVisible(true); // Show the pane
        feedbackTimeline = new Timeline(
                new KeyFrame(Duration.millis(milliseconds), event -> pane.setVisible(false))
        );
        feedbackTimeline.setCycleCount(1); // Run only once
        feedbackTimeline.play();
    }

    /**
     * Disables the userfeedback after a specified number of milliseconds
     */
    @Override
    public void run() {
        while(!Thread.currentThread().isInterrupted()){
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            if(feedback){
                feedback = false;
                try {
                    Thread.sleep(milliseconds);
                    javafx.application.Platform.runLater(() -> pane.setVisible(false));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
}
