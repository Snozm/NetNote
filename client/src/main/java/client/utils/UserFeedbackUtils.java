package client.utils;

import javafx.scene.layout.StackPane;

public class UserFeedbackUtils implements Runnable{
    private boolean feedback = false;
    private StackPane pane;
    private int milliseconds;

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
                try {
                    Thread.sleep(milliseconds);
                    pane.setVisible(false);
                    feedback = false;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
}
