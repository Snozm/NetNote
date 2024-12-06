
package client;
import client.utils.NoteServerUtils;
import com.vladsch.flexmark.ext.autolink.AutolinkExtension;
import com.vladsch.flexmark.ext.emoji.EmojiExtension;
import com.vladsch.flexmark.ext.footnotes.FootnoteExtension;
import com.vladsch.flexmark.ext.gfm.strikethrough.StrikethroughExtension;
import com.vladsch.flexmark.ext.gfm.tasklist.TaskListExtension;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.ext.typographic.TypographicExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.data.MutableDataSet;
import commons.Note;
import jakarta.ws.rs.WebApplicationException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.*;

public class SampleMarkdownScene extends Application implements Initializable, Runnable {
    private final NoteServerUtils noteServerUtils = new NoteServerUtils();
    private final List<String> noteTitles = new ArrayList<>();
    @FXML
    private TextArea textBox;
    @FXML
    public WebView renderBox;
    @FXML
    public ListView<String> myListView;

    final MutableDataSet options = new MutableDataSet().set(Parser.EXTENSIONS, Arrays.asList(
            AutolinkExtension.create(),
            EmojiExtension.create(),
            FootnoteExtension.create(),
            StrikethroughExtension.create(),
            TablesExtension.create(),
            TaskListExtension.create(),
            TypographicExtension.create()));

    final Parser parser = Parser.builder(options).build();
    final HtmlRenderer renderer = HtmlRenderer.builder(options).build();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        for(Note note : noteServerUtils.getNotes()){
            if(!myListView.getItems().contains(note.getTitle())){
                noteTitles.add(note.getTitle());
            }
        }
        refreshNoteList();
        myListView.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observableValue, String s, String t1) {
                if(myListView.getSelectionModel().getSelectedItem()!=null){
                    String text = noteServerUtils.getNoteByTitle(myListView.getSelectionModel().getSelectedItem()).getText();
                    textBox
                            .setText(text);
                    updateRender();
                }
            }
        });
    }

    @Override
    public void start(Stage primaryStage) throws Exception{
        var fxml = new FXMLLoader();
        fxml.setLocation(getLocation("client/basicOverview.fxml"));
        var scene = new Scene(fxml.load());
        primaryStage.setScene(scene);
        primaryStage.show();

        SampleMarkdownScene controller = fxml.getController();
        Thread pollingThread = new Thread(controller);
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

    private static URL getLocation(String path){
        return SampleMarkdownScene.class.getClassLoader().getResource(path);
    }

    public void addNote() {
        try {
            noteServerUtils.addNote(getNote());
            getNotesFromServer();
            refreshNoteList();
        } catch (WebApplicationException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public void getNotesFromServer() {
        for(Note note : noteServerUtils.getNotes()){
            if(!myListView.getItems().contains(note.getTitle())){
                noteTitles.add(note.getTitle());
            }
        }
    }

    public void deleteNote() {
        try {
            noteServerUtils.deleteNote(getTitle());
            noteTitles.remove(getTitle());
            refreshNoteList();
        } catch (WebApplicationException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public void updateNote() {
        try {
            System.out.println("reached updateNote method");
            if (textBox != null) {
                System.out.println("The textbox is not null");
                noteServerUtils.updateNote(getTitle(), textBox.getText());
            } else {
                System.out.println("null");
            }
        } catch (WebApplicationException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public Note getNote() {
        var title = this.getTitle();
        var text = textBox.getText();
        return new Note(title, text);
    }

    public String getTitle() {
        Scanner scanner = new Scanner(textBox.getText());
        scanner.useDelimiter("\n");
        if (scanner.hasNext()) {
            return scanner.next();
        } else {
            return null;
        }
    }
    public void updateRender(){
        String outputHtml = renderer.render(parser.parse("# " + textBox.getText()));
        renderBox.getEngine().loadContent(outputHtml);
    }

    /**
     * refreshes the listview in the scene that displays the title of the notes that
     * are stored in the database
     */
    public void refreshNoteList(){
        myListView.getItems().setAll(noteTitles);
    }

    @Override
    public void run() {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getLocation("client/basicOverview.fxml"));

        try {
            while (true) {
                Platform.runLater(() -> {
                        updateNote();
                        getNotesFromServer();
                        refreshNoteList();
                });
                Thread.sleep(5000);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}