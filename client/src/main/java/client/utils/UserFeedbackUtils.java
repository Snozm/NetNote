package client.utils;

import javafx.scene.layout.Pane;

public class UserFeedbackUtils implements Runnable{
    public boolean feedback = false;
    public Pane pane;
    public int milliseconds;
    @Override
    public void run() {
        while(true){
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if(feedback){
                try {
                    Thread.sleep(milliseconds);
                    pane.setVisible(false);
                    feedback = false;
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
