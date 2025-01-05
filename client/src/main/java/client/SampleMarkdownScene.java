package client;

import client.utils.NoteCollectionServerUtils;
import client.utils.NoteServerUtils;
import com.vladsch.flexmark.ext.autolink.AutolinkExtension;
import com.vladsch.flexmark.ext.emoji.EmojiExtension;
import com.vladsch.flexmark.ext.emoji.EmojiImageType;
import com.vladsch.flexmark.ext.emoji.EmojiShortcutType;
import com.vladsch.flexmark.ext.footnotes.FootnoteExtension;
import com.vladsch.flexmark.ext.gfm.strikethrough.StrikethroughExtension;
import com.vladsch.flexmark.ext.gfm.tasklist.TaskListExtension;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.ext.typographic.TypographicExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.data.MutableDataSet;
import commons.Note;
import commons.NoteCollection;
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
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class SampleMarkdownScene extends Application implements Initializable, Runnable {
    private final NoteServerUtils noteServerUtils = new NoteServerUtils();
    private final NoteCollectionServerUtils noteCollectionServerUtils =
            new NoteCollectionServerUtils();
    private final List<String> noteTitles = new ArrayList<>();
    @FXML
    private TextArea textBox;
    @FXML
    private WebView renderBox;
    @FXML
    private ListView<String> myListView;

    @FXML
    private TextField searchTextBox;

    private boolean isSearching = false;

    // this boolean keeps track whether the textbox needs to be disabled or not
    private boolean initialized = false;
    private Note currentNote;
    // this boolean keeps track whether a note is added to the database or not,
    // notes cannot be immediately added because that would add an empty note
    private boolean noteAdded = false;

    // this string keeps track of the user's unique basic collection
    // this collection doesn't get displayed to the user and is purely for bookkeeping purposes
    private String userCollection;

    /**
     * Options and settings for the FlexMark parser
     */
    private final MutableDataSet options = new MutableDataSet()
            .set(Parser.EXTENSIONS, Arrays.asList(
                    AutolinkExtension.create(),
                    EmojiExtension.create(),
                    FootnoteExtension.create(),
                    StrikethroughExtension.create(),
                    TablesExtension.create(),
                    TaskListExtension.create(),
                    TypographicExtension.create()))
            .set(EmojiExtension.ROOT_IMAGE_PATH,
                    "https://github.githubassets.com/images/icons/emoji/unicode/")  // Use GitHub emoji images
            .set(EmojiExtension.USE_SHORTCUT_TYPE,
                    EmojiShortcutType.GITHUB)  // Use GitHub emoji shortcuts
            .set(EmojiExtension.USE_IMAGE_TYPE,
                    EmojiImageType.IMAGE_ONLY);  // Fallback to Unicode doesn't work as expected,
                                                // will change if needed in future

    private final Parser parser = Parser.builder(options).build();
    private final HtmlRenderer renderer = HtmlRenderer.builder(options).build();

    /**
     * Starts the program.
     * @param args arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    // TODO: split apart into business logic file
    private void writeFile(){
        // TODO: use collections list contents for string
        List<String> collections = new ArrayList<>();
        collections.add("test");

        File file = new File("Config.json");

        try {
            if(!file.exists()) {
                int totalUsers = noteCollectionServerUtils.
                        getCollectionByTitleContaining("user_collection_").size();
                userCollection = "user_collection_" + totalUsers;
                NoteCollection collection = new NoteCollection(userCollection, false);
                noteCollectionServerUtils.addCollection(collection);
            }

            String[] jsonString = {"{\"collections\": [\"" + userCollection + "\""};
            collections.forEach(col -> jsonString[0] += ", \"" + col + "\"");
            jsonString[0] += "]}";

            FileUtils.writeStringToFile(file, jsonString[0], StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Something went wrong while writing to config file.");
            e.printStackTrace();
        }

    }
    // TODO: split apart into business logic file
    private void readFile(){
        File file = new File("Config.json");
        try {
            String jsonString;
            if(!file.exists()) {
                int totalUsers = noteCollectionServerUtils.
                        getCollectionByTitleContaining("user_collection_").size();
                userCollection = "user_collection_" + totalUsers;
                NoteCollection collection = new NoteCollection(userCollection, false);
                noteCollectionServerUtils.addCollection(collection);
                jsonString = userCollection;
            }
            else{
                jsonString = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
            }
            // TODO: convert string to the contents of the collections list
            System.out.println("JSON String: " + jsonString);
        } catch (IOException e) {
            System.out.println("Something went wrong while reading from config file.");
            e.printStackTrace();
        }
    }

    /**
     * Initializes the listView and loads the appropriate note into the textbox
     * when a note is selected from the list.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        refreshNoteList();
        readFile();
        myListView.getSelectionModel().selectedItemProperty()
                .addListener(new ChangeListener<String>() {
                    @Override
                    public void changed(ObservableValue<? extends String> observableValue,
                                        String s, String t1) {
                        if(!initialized){
                            textBox.setDisable(initialized);
                            initialized = true;
                        }
                        updateNote();
                        if(myListView.getSelectionModel().getSelectedItem()!=null){
                            String title = myListView.getSelectionModel().getSelectedItem();
                            String text = noteServerUtils.getNoteByTitle(title).getText();
                            textBox.setText(text);
                            currentNote = noteServerUtils.getNoteByTitle(title);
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
            isSearching = false;
            searchTextBox.clear();

            updateNote();
            if(!initialized){
                textBox.setDisable(initialized);
                initialized = true;
            }else{
                textBox.clear();
            }
            noteAdded = false;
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
        noteTitles.clear();
        for(Note note : noteServerUtils.getNotes()){
            noteTitles.add(note.getTitle());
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
            textBox.clear();
            textBox.setDisable(true);
            initialized = false;
            updateRender();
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
            if (!textBox.getText().trim().isEmpty()) {
                if(!noteAdded){
                    currentNote = getNote();
                    currentNote.setId(noteServerUtils.getLatestId()+1);
                    for(Note note : noteServerUtils.getNotes()){
                        if(note.getTitle().equals(currentNote.getTitle())){
                            return;
                        }
                    }
                    noteServerUtils.addNote(currentNote);
                    noteAdded = true;
                }else{
                    noteServerUtils.updateNote(getTitle(), textBox.getText(), currentNote.getId());
                }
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
        try {
            URL htmlTemplateUrl = getClass().getClassLoader()
                    .getResource("client/SceneTemplate.html");
            if (htmlTemplateUrl == null) {
                throw new IOException("HTML template not found!");
            }

            String htmlTemplate = new String(Files.readAllBytes(Paths
                    .get(htmlTemplateUrl.toURI())));
            URL cssUrl = getClass().getClassLoader().getResource("client/SceneStyles.css");
            if (cssUrl != null) {
                htmlTemplate = htmlTemplate.replace("{{CSS_PATH}}", cssUrl.toExternalForm());
            }

            String markdownHtml = renderer.render(parser.parse("# " + textBox.getText()));

            String finalHtml = htmlTemplate.replace("{{CONTENT}}", markdownHtml);

            renderBox.getEngine().loadContent(finalHtml);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * refreshes the listview in the scene that displays the title of the notes that
     * are stored in the database
     */
    public void refreshNoteList(){
        if(!isSearching){
            getNotesFromServer();
        }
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