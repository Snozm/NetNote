package client.controls;

import client.MyModule;
import client.utils.NoteCollectionService;
import client.utils.NoteStatusHandler;
import client.utils.UserFeedbackUtils;
import client.utils.NoteService;
import client.utils.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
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
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.List;
import javafx.scene.image.Image;

public class MainScene extends Application implements Initializable, Runnable {

    private static final Injector INJECTOR = Guice.createInjector(new MyModule());

    @Inject
    private NoteService noteService;
    @Inject
    private NoteCollectionService noteCollectionService;
    @Inject
    private UserFeedbackUtils userFeedbackUtils;

    private ConfigBuilder configBuilder;
    private NoteStatusHandler noteStatusHandler;
    private final Thread feedbackThread = new Thread(userFeedbackUtils);
    private final List<String> noteTitles = new ArrayList<>();
    private final List<String> collections = new ArrayList<>();
    private final List<String> forbiddenTitles = new ArrayList<>();

    @FXML
    private TextArea textBox;

    @FXML
    private Button searchButton;

    @FXML
    private WebView renderBox;

    @FXML
    private ListView<String> myListView;

    @FXML
    private TextField searchTextBox;

    @FXML
    private ComboBox<String> collectionComboBox;

    @FXML
    private ComboBox<String> selectionComboBox;

    @FXML
    private Label collectionLabel;
    @FXML
    private Pane scenePane;

    @FXML
    private TextField titleBox;
    @FXML
    private ComboBox<LanguageItem> languageComboBox;

    @FXML
    private VBox confirmationPane;

    @FXML
    private Label confirmationText;

    @FXML
    private Label userFeedback;

    @FXML
    private StackPane popUp;

    @FXML
    private Rectangle popUpBackground;

    @FXML
    private Label statusLabel;

    private boolean isSearching = false;

    // this boolean keeps track whether the textbox needs to be disabled or not
    private boolean disabled = true;
    private Note currentNote;
    // this boolean keeps track whether a note is added to the database or not,
    // notes cannot be immediately added because that would add an empty note
    private boolean noteAdded = true;
    private String currentCollection;
    private String collectionToAdd;
    private LanguageItem selectedLanguage;

    // this string keeps track of the user's unique basic collection
    // this collection doesn't get displayed to the user and is purely for bookkeeping purposes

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

    /**
     * Initializes the listView and loads the appropriate note into the textbox
     * when a note is selected from the list.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userFeedbackUtils.setPane(popUp);
        feedbackThread.setDaemon(true);
        feedbackThread.start();
        noteStatusHandler = new NoteStatusHandler(statusLabel, textBox, titleBox);
        configBuilder = new ConfigBuilder(noteCollectionService);
        refreshNoteList();
        setLanguageBox();
        refreshCollections();
        loadSelectionComboBox();
        changeLanguageBox();
        filterComboBoxSelection();
        editComboBoxSelection();
        addListenerToListView();
        addListenerToCollectionBox();
        scenePane.setOnKeyPressed(event -> {
            if(event.getCode() == KeyCode.ESCAPE) focusOnSearchBar();
            if(event.getCode() == KeyCode.F1) requestAddNote();
            if(event.getCode() == KeyCode.F2) focusOnCollectionDropdown();
            if(event.getCode() == KeyCode.ENTER){
                enterPressed();
            }
        });
        myListView.setOnKeyPressed(event -> {
            if(event.getCode() == KeyCode.ENTER){
                focusOnTitle();
            }
        });
        titleBox.focusedProperty().addListener(new ChangeListener<>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> arg0,
                                Boolean oldPropertyValue, Boolean newPropertyValue) {
                String title = titleBox.getText();
                if (currentNote != null && !title.trim().isEmpty() &&
                        forbiddenTitles.contains(title) && !newPropertyValue) {
                    showUserFeedback(Color.RED, titleBox.getText() + " already exists!", 3000);
                    noteAdded = true;
                }
                if (currentNote == null || !title.equals(currentNote.getTitle())) {
                    if (!noteAdded) {
                        addNote();
                    }
                }
            }
        });
    }

    /**
     * Calls focusfunctions depending on what is selected
     * when enter is pressed
     */
    private void enterPressed(){
        if(searchTextBox.focusedProperty().get()){
            search();
            focusOnNotesView(0);
        }
        if(titleBox.focusedProperty().get()){
            focusOnNote();
        }
    }

    /**
     * Focuses on the NoteCollection dropdown so the user can reach
     * it via a keyboard shortcut
     */
    private void focusOnCollectionDropdown() {
        collectionComboBox.show();
        collectionComboBox.requestFocus();
        collectionComboBox.getSelectionModel().select(0);
    }

    private void addListenerToListView() {
        myListView.getSelectionModel().selectedItemProperty()
                .addListener((observableValue, s, t1) -> {
                    if(disabled){
                        textBox.setDisable(false);
                        titleBox.setDisable(false);
                        disabled = false;
                        setSelectionComboBox();
                    }
                    updateNote();
                    if(myListView.getSelectionModel().getSelectedItem()!=null){
                        String title = myListView.getSelectionModel().getSelectedItem();
                        String text = noteService.getNoteByTitle(title).getText();
                        textBox.setText(text);
                        titleBox.setText(title);
                        if(currentNote == null || !title.equals(currentNote.getTitle())){
                            noteAdded = true;
                        }
                        currentNote = noteService.getNoteByTitle(title);
                        updateRender();
                        setSelectionComboBox();
                    }
                    if(currentNote!=null){
                        forbiddenTitles.clear();
                        forbiddenTitles.addAll(noteTitles);
                        forbiddenTitles.remove(currentNote.getTitle());

                        if(!forbiddenTitles.contains(titleBox.getText())){
                            addNote();
                        }
                        setSelectionComboBox();
                    }
                });
    }

    private void addListenerToCollectionBox() {
        ResourceBundle resourceBundle = getBundle();
        collectionComboBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (resourceBundle.getString("editLabel").equals(newValue)) {
                        openEditCollectionsPopup();
                    } else if (resourceBundle.getString("allLabel").equals(newValue)) {
                        currentCollection = null;
                        refreshNoteList();
                    } else {
                        currentCollection = newValue;
                        refreshNoteList();
                    }
                });
    }

    /**
     * Open the edit collections popup and refresh the collections after it's closed.
     */
    private void openEditCollectionsPopup() {
        ResourceBundle resourceBundle = getBundle();
        EditCollectionsPopup popup = INJECTOR.getInstance(EditCollectionsPopup.class);
        popup.setResourceBundle(resourceBundle);

        popup.showPopup();
        refreshCollections();
    }

    /**
     * Selects the collection title of the collection that contains the current note,
     * in the combobox.
     */
    private void setSelectionComboBox() {
        if (currentNote == null){
            selectionComboBox.getSelectionModel().clearSelection();
            return;
        }
        if (currentNote.getCollections().isEmpty()) {
            selectionComboBox.getSelectionModel().clearSelection();
            return;
        }
        currentNote = noteService.getNoteByTitle(currentNote.getTitle());
        selectionComboBox.getSelectionModel().select(currentNote.getCollections()
                .getFirst().getTitle());
    }

    /**
     * Refreshes the collectionComboBox.
     */
    public void refreshCollections() {
        ResourceBundle resourceBundle = getBundle();
        collections.clear();
        configBuilder.readFile();
        collections.addAll(configBuilder.getCollections()
                .stream()
                .map(NoteCollection::getTitle)
                .toList());
        collections.add(resourceBundle.getString("editLabel"));
        collectionComboBox.getItems().removeAll();
        collectionComboBox.getItems().setAll(collections);
        collectionComboBox.getSelectionModel().select(resourceBundle.getString("allLabel"));
    }

    /**
     * Refreshes the selectionComboBox.
     */
    public void loadSelectionComboBox() {
        collections.clear();
        collections.addAll(noteCollectionService.getAllCollections()
                .stream()
                .map(NoteCollection::getTitle)
                .toList());
        selectionComboBox.getItems().removeAll();
        selectionComboBox.getItems().setAll(collections);
    }

    /**
     * Handles the selection of items in the combobox that is responsible for
     * filtering the listView.
     * When an item is clicked, the name of the current collection is changed
     * to the selected value, and the setLabel method is called with this name.
     * Furthermore, the refreshNoteList method is called so that the listView is
     * immediately refreshed.
     */
    public void filterComboBoxSelection() {
        collectionComboBox.setOnAction(event -> {
            currentCollection = (String) collectionComboBox.getSelectionModel().getSelectedItem();
//            setLabel(currentCollection);
            refreshNoteList();
        });
    }

    /**
     * Handles the selection of items in the combobox that is responsible for
     * adding Notes to NoteCollections.
     * When an item is clicked, the collectionToAdd variable is changed
     * to the selected value, and the addNoteToCollection method is called with this value.
     */
    public void editComboBoxSelection() {
        selectionComboBox.setOnAction(event -> {
            collectionToAdd = (String) selectionComboBox.getSelectionModel().getSelectedItem();
            if (collectionToAdd != null && currentNote != null) {
                if (!currentNote.getCollections().isEmpty()) {
                    if (!currentNote.getCollections().getFirst()
                            .getTitle().equals(collectionToAdd)) {
                        var currentCollectionTitle = currentNote.getCollections()
                                .getFirst().getTitle();
                        removeNoteFromCollection(currentCollectionTitle);
                        removeCollectionFromNote(currentCollectionTitle);
                    } else {
                        return;
                    }
                }
                addNoteToCollection(collectionToAdd);
                setSelectionComboBox();
            }
        });
    }

    /**
     * Loads the JavaFX scene, starts the polling thread.
     */
    @Override
    public void start(Stage primaryStage) throws Exception{
        INJECTOR.injectMembers(this);

        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(getLocation());
        fxmlLoader.setControllerFactory(INJECTOR::getInstance);
        fxmlLoader.setResources(ResourceBundle.getBundle(
                "client.appLanguage", new Locale("en")));

        Scene scene = new Scene(fxmlLoader.load());
        primaryStage.setScene(scene);
        primaryStage.show();

        MainScene controller = fxmlLoader.getController();
        Thread pollingThread = new Thread(controller);
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

     /**
     * Gets the location of the fxml scene.
     */
    private static URL getLocation(){
        return MainScene.class.getClassLoader().getResource("client/basicOverview.fxml");
    }

    /**
     * Focuses on the textarea for the note
     */
    public void focusOnNote(){
        textBox.requestFocus();
    }

    /**
     * Focuses on the title area for the note
     */
    public void focusOnTitle(){
        titleBox.requestFocus();
    }
    /**
     * Focuses on the listview containing the notes, this is used for a keyboard shortcut
     * @param i - the element that needs to be focused on
     */
    public void focusOnNotesView(int i){
        myListView.requestFocus();
        myListView.getFocusModel().focus(i);
        myListView.getSelectionModel().select(i);
    }
    /**
     * Focuses on the searchbar, this is used for a keyboard shortcut
     */
    public void focusOnSearchBar(){
        isSearching = true;
        searchTextBox.requestFocus();
    }
    /**
     * Requests to add a note into the database, and shows an alert if it fails
     */
    public void requestAddNote() {
        ResourceBundle resourceBundle = getBundle();
        try {
            noteAdded = false;
            selectionComboBox.getSelectionModel().clearSelection();
            isSearching = false;
            searchTextBox.clear();
            if(disabled){
                textBox.setDisable(false);
                titleBox.setDisable(false);
                disabled = false;
            }else{
                textBox.clear();
                titleBox.clear();
            }
            titleBox.requestFocus();
            if(!myListView.getSelectionModel().isEmpty()){
                myListView.getSelectionModel().clearSelection();
            }
            forbiddenTitles.clear();
            forbiddenTitles.addAll(noteTitles);
        } catch (WebApplicationException e) {
            NotificationPopup.showNotification(resourceBundle.getString("errorLabel")
                    + e.getMessage(),"error");
        }
    }
    /**
     * Adds the requested note to the server
     */
    public void addNote() {
        if (!titleBox.getText().trim().isEmpty()) {
            if (!noteAdded) {
                if (!forbiddenTitles.contains(titleBox.getText())) {
                    currentNote = getNote();
                    long id = noteService.addNote(currentNote);
                    showUserFeedback(Color.GREEN, currentNote.getTitle() + " was added!", 3000);
                    if (id < 0) {
                        return;
                    }
                    noteTitles.add(currentNote.getTitle());
                    refreshNoteList();
                    noteAdded = true;
                    myListView.getSelectionModel().select(currentNote.getTitle());
                    currentNote.setId(id);
                }
            }
        } else if (titleBox.getText().isEmpty() || !titleBox.isFocused()) {
            ResourceBundle resourceBundle = getBundle();
            NotificationPopup.showNotification(resourceBundle.getString("emptyNoteTitleLabel")
                    , "warning");
        }
    }
    /**
     * Shows the user a confirmation window to be sure if the note that is selected 
     * needs to be deleted or not.
     * If no note is selected it notifies the user that no note is selected
     */
    public void deletionRequested() throws InterruptedException {
        if(!myListView.getSelectionModel().isEmpty()){
            confirmationPane.setVisible(true);
            confirmationText.setText("Are you sure you want to delete: " 
                + currentNote.getTitle() + "?");
        }else{
            showUserFeedback(Color.RED, "No note selected!", 3000);
        }
    }
    /**
     * Closes the confirmation window, that asks the user if the note needs to be deleted or not
     */
    public void closeConfirmation(){
        confirmationPane.setVisible(false);
    }
    /**
     * Shows the user feedback pop up
     * @param paint - the colour of the background of the pop-up
     * @param text - the text the pop-up displays
     * @param ms - the amount of milliseconds the pop-up needs to be shown
     */
    public void showUserFeedback(Paint paint, String text, int ms){
        popUp.setVisible(true);
        popUpBackground.setFill(paint);
        userFeedback.setText(text);
        userFeedbackUtils.setMilliseconds(ms);
        userFeedbackUtils.showFeedback(ms);
    }
    /**
     * Tries to delete a note from the database, and shows an alert if it fails
     */
    public void deleteNote() {
        closeConfirmation();

        try {
            String title = getTitle();
            noteService.deleteNote(title);
            noteTitles.remove(title);
            forbiddenTitles.clear();
            forbiddenTitles.addAll(noteTitles);
            if (!currentNote.getCollections().isEmpty()) {
                removeCollectionFromNote(currentNote.getCollections().getFirst().getTitle());
                removeNoteFromCollection(currentNote.getCollections().getFirst().getTitle());
            }
            noteService.deleteNote(getTitle());
            noteTitles.remove(getTitle());
            refreshNoteList();
            textBox.clear();
            titleBox.clear();
            textBox.setDisable(true);
            titleBox.setDisable(true);
            disabled = true;
            updateRender();
            showUserFeedback(Color.GREEN, title + " was deleted!", 3000);
        } catch (WebApplicationException e) {
            String temp = switch (selectedLanguage.name()) {
                case "Deutsch" -> "ge";
                case "Nederlands" -> "du";
                case "español" -> "sp";
                default -> "en";
            };
            ResourceBundle resourceBundle = ResourceBundle.getBundle(
                    "client.appLanguage", new Locale(temp));
            NotificationPopup.showNotification(resourceBundle.getString("errorLabel")
                    + e.getMessage(),"error");
        }
    }

    /**
     * Tries to update a note in the database, and shows an alert if it fails.
     */
    public void updateNote() {
        try {

            if (!titleBox.getText().trim().isEmpty() && currentNote != null && noteAdded ) {
                if(!forbiddenTitles.contains(titleBox.getText())){
                    noteService.updateNote(this.getTitle(), textBox.getText(), currentNote.getId());
                    noteStatusHandler.setNoteSavedStatus();
                }
            }
            if(forbiddenTitles.contains(titleBox.getText())){
                showUserFeedback(Color.RED, titleBox.getText() + " already exists!", 3000);
            }
        } catch (WebApplicationException e) {
            String temp = switch (selectedLanguage.name()) {
                case "Deutsch" -> "ge";
                case "Nederlands" -> "du";
                case "español" -> "sp";
                default -> "en";
            };
            ResourceBundle resourceBundle = ResourceBundle.getBundle(
                    "client.appLanguage", new Locale(temp));
            NotificationPopup.showNotification(resourceBundle.getString("errorLabel")
                    + e.getMessage(),"error");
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
        return titleBox.getText();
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

            String markdownHtml = renderer.render(parser.parse(textBox.getText()));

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
        int selected = myListView.getSelectionModel().getSelectedIndex();
        int cursorPosition = textBox.getCaretPosition();
        if(!isSearching){
            noteTitles.clear();
            if(currentCollection==null){
//                setLabel("Notes:");
                noteTitles.addAll(noteService.getNotesFromServer());
            }else{
                noteTitles.addAll(noteService.getTitlesOfNoteList(
                        noteService.getNotesByCollection(currentCollection)));
            }
        }
        myListView.getItems().setAll(noteTitles);
        myListView.getSelectionModel().select(selected);
        textBox.positionCaret(cursorPosition);
    }

    /**
     * Tries to search for all notes with a given partial title or text
     * and display them in the note list, and shows an alert if it fails.
     * During a successful search, the scene enters into a "searching state",
     * during which the note list doesn't get refreshed automatically
     */
    public void search(){
        try{
            isSearching = true;
            String text = searchTextBox.getText() != null ? searchTextBox.getText() : "";
            noteTitles.clear();
            noteTitles.addAll(noteService.searchForNotes(text));
            refreshNoteList();
        } catch (WebApplicationException e) {
            ResourceBundle resourceBundle = getBundle();
            NotificationPopup.showNotification(resourceBundle.getString("errorLabel")
                    + e.getMessage(),"error");
        }
    }

    /**
     * Fetches the bundle active right now, so the text can be translated
     * @return - the ResourceBundle with the specified properties file
     */
    public ResourceBundle getBundle(){
        String temp = switch (selectedLanguage.name()) {
            case "Deutsch" -> "ge";
            case "Nederlands" -> "du";
            case "español" -> "sp";
            default -> "en";
        };
        ResourceBundle resourceBundle = ResourceBundle.getBundle(
                "client.appLanguage", new Locale(temp));
        return resourceBundle;
    }

    /**
     * Creates a new collection in the database. New collections are always non-default.
     * @param title The title of the collection that is to be created.
     * @throws JsonProcessingException when something goes wrong with JSON processing.
     */
    public void createCollection(String title) throws JsonProcessingException {
        //the throws declaration might be removable
        noteCollectionService.createCollection(title);
    }

    /**
     * Adds a Note to the selected NoteCollection iff the Note is not yet in this collection.
     * @param collection The title of the collection to which the Note should be added.
     */
    public void addNoteToCollection(String collection) {
        noteCollectionService.noteAddedToCollection(currentNote, collection);
    }

    /**
     * Removes Note from a NoteCollection.
     * @param collection The name of the collection.
     */
    public void removeNoteFromCollection(String collection) {
        long collectionId = noteCollectionService.findCollectionByTitle(collection).getId();
        noteCollectionService.removeNoteFromCollection(collectionId, currentNote.getId());
    }

    /**
     * Remove a collection from a note's collection list.
     * @param collection The collection.
     */
    public void removeCollectionFromNote(String collection) {
        long collectionId = noteCollectionService.findCollectionByTitle(collection).getId();
        noteService.removeCollectionFromNote(currentNote.getId(), collectionId);
    }

    /**
     * Sets the text displayed above the listview to the title of
     * the collection that is currently selected.
     * @param label The name of the collection that is currently selected.
     */
    public void setLabel(String label) {
        collectionLabel.setText(label);
    }

    /**
     * Quits the "searching state" of the scene, allowing automatic refreshes to resume
     */
    public void resetSearch(){
        noteTitles.clear();
        noteTitles.addAll(noteService.getNotesFromServer());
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
        loader.setLocation(getLocation());

        try {
            while (true) {
                Platform.runLater(() -> {
                    updateNote();
                    if(!isSearching) {
                        noteTitles.clear();
                        noteTitles.addAll(noteService.getNotesFromServer());
                        refreshNoteList();
                    }

                });
                Thread.sleep(5000);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    /**
    Initializes the languageComboBox to show the languages supported and sets english as
    the standard language
     */
    public void setLanguageBox(){
        selectedLanguage = new LanguageItem("English",
                new Image(getClass().getResource("/language_icons/GB.png").toExternalForm()));
        languageComboBox.getItems().addAll(selectedLanguage,
                new LanguageItem("Nederlands", new Image(getClass().getResource(
                        "/language_icons/NL.png").toExternalForm())),
                new LanguageItem("español", new Image(getClass().getResource(
                        "/language_icons/ES.png").toExternalForm())),
                new LanguageItem("Deutsch", new Image(getClass().getResource(
                        "/language_icons/DE.png").toExternalForm())));
        languageComboBox.getSelectionModel().select(selectedLanguage);

        setLanguage();
        setSelectedLanguageCell();
        setLanguageCells();
    }

    private void setSelectedLanguageCell() {
        languageComboBox.setButtonCell(new ListCell<>() {
            private final ImageView imageView = new ImageView();

            {
                imageView.setFitHeight(18);
                imageView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(LanguageItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    imageView.setImage(item.image());
                    setGraphic(imageView);
                }
            }
        });
    }

    private void setLanguageCells() {
        languageComboBox.setCellFactory(param -> new ListCell<>() {
            private final HBox hbox = new HBox(5);
            private final ImageView imageView = new ImageView();
            private final Label label = new Label();

            {
                hbox.getChildren().addAll(imageView, label);
            }

            @Override
            protected void updateItem(LanguageItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    imageView.setImage(item.image());
                    imageView.setFitHeight(18);
                    imageView.setPreserveRatio(true);
                    label.setText(item.name());
                    setGraphic(hbox);
                }
            }
        });
    }

    /**
    Changes the language selected in the languageComboBox
     */
    public void changeLanguageBox() {
        languageComboBox.setOnAction(event -> {
            selectedLanguage = languageComboBox.getSelectionModel().getSelectedItem();
            setLanguage();
        });

    }

    /**
    Checks which language is selected and then calls the loadTranslation method
     to change the language of the app.
     */
    public void setLanguage(){
        switch(selectedLanguage.name()){
            case "Deutsch":
                loadTranslation(new Locale("ge"));
                break;
            case "Nederlands":
                loadTranslation(new Locale("du"));
                break;
            case "español":
                loadTranslation(new Locale("sp"));
                break;
            default:
                loadTranslation(new Locale("en"));
                break;
        }
    }

    /**
    Loads the new language selected to the UI. Sets all necessary labels to their new translation.
     @param locale The new Locale for the app
     */
    public void loadTranslation(Locale locale){
        try {
            // Load the new resource bundle
            ResourceBundle bundle = ResourceBundle.getBundle("client.appLanguage", locale);

            // Set the new resource bundle dynamically for the UI
            FXMLLoader loader = new FXMLLoader();
            loader.setResources(bundle);
            collections.set(0, bundle.getString("allLabel"));
            configBuilder.getCollections().get(0).setTitle(collections.get(0));
            configBuilder.writeFile();
            // Update the text in individual UI components
            Platform.runLater(() -> {
                setLabel(bundle.getString("notesLabel")); // Update label
                searchTextBox.setPromptText(bundle.getString("searchLabel"));
                titleBox.setPromptText(bundle.getString("titleLabel"));
                textBox.setPromptText(bundle.getString("textLabel"));
                collectionComboBox.setPromptText(bundle.getString("allLabel"));
                searchButton.setText(bundle.getString("searchLabel"));

            });
            refreshCollections();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}