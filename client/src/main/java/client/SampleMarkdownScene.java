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
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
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

    @FXML
    private TextField searchTextBox;

    private boolean isSearching = false;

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

    /**
     * Starts the program.
     * @param args arguments
     */
    public static void main(String[] args) {
        launch(args);
    }


    /**
     * Initializes the listView and loads the appropriate note into the textbox when a note is selected from the list.
     */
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

    /**
     * Loads the JavaFX scene, starts the polling thread.
     */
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

     /**
     * Gets the location of the fxml scene.
     */
    private static URL getLocation(String path){
        return SampleMarkdownScene.class.getClassLoader().getResource(path);
    }

    /**
     * Tries to add a note into the database, and shows an alert if it fails
     */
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

    /**
     * Gets a list of all notes from the database.
     */
    public void getNotesFromServer() {
        for(Note note : noteServerUtils.getNotes()){
            if(!myListView.getItems().contains(note.getTitle())){
                noteTitles.add(note.getTitle());
            }
        }
    }

    /**
     * Tries to delete a note from the database, and shows an alert if it fails
     */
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

    /**
     * Tries to update a note in the database, and shows an alert if it fails.
     */
    public void updateNote() {
        try {
            if (textBox != null) {
                noteServerUtils.updateNote(getTitle(), textBox.getText());
            }
        } catch (WebApplicationException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }


    /**
     * Makes a new note that has the same title and text as the main text field
     * @return the Note constructed from the title and text within the text box
     */
    public Note getNote() {
        var title = this.getTitle();
        var text = textBox.getText();
        return new Note(title, text);
    }

    /**
     * Takes the first line of the text field and returns it
     * @return the String representation of the title of the note
     */
    public String getTitle() {
        Scanner scanner = new Scanner(textBox.getText());
        scanner.useDelimiter("\n");
        if (scanner.hasNext()) {
            return scanner.next();
        } else {
            return null;
        }
    }

    /**
     * Refreshes the markdown renderer and makes the first line, representing the title, a header
     */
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

    /**
     * Tries to search for all notes with a given partial title or text
     * and display them in the note list, and shows an alert if it fails.
     * During a successful search, the scene enters into a "searching state",
     * during which the note list doesn't get refreshed automatically
     */
    public void search(){
        try{
            Set<Note> notes = new HashSet<>();
            String text = searchTextBox.getText() != null ? searchTextBox.getText() : "";
            notes.addAll(noteServerUtils.getNoteByTitleContaining(text));
            notes.addAll(noteServerUtils.getNoteByTextContaining(text));

            isSearching = true;

            noteTitles.clear();
            for (Note note : notes) {
                noteTitles.add(note.getTitle());
            }
            refreshNoteList();
        } catch (WebApplicationException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * Quits the "searching state" of the scene, allowing automatic refreshes to resume
     */
    public void resetSearch(){
        getNotesFromServer();
        refreshNoteList();
        isSearching = false;
    }

    /**
     * Sends the state of the note to the database and refreshes the note listView every 5 seconds,
     * the latter of which happens if the scene isn't in a searching state
     */
    @Override
    public void run() {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getLocation("client/basicOverview.fxml"));

        try {
            while (true) {
                Platform.runLater(() -> {
                        updateNote();
                        if(!isSearching) {
                            getNotesFromServer();
                            refreshNoteList();
                        }
                });
                Thread.sleep(5000);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

}