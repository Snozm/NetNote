package client;

import client.utils.NoteCollectionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import commons.NoteCollection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.ResourceBundle;

public class EditCollectionsPopup {

    private final NoteCollectionService noteCollectionService;
    private final ObservableList<String> collections;
    private ResourceBundle bundle;

    private Stage popupStage;
    private GridPane layout;
    private ListView<String> collectionListView;
    private TextField titleField;
    private Label statusLabel;
    private Button addButton;
    private Button deleteButton;
    private Button saveButton;
    private Button makeDefaultButton;
    private Button closeButton;
    private HBox buttons;

    private NoteCollection selectedCollection;

    /**
     * Constructor for the edit collections popup, which needs the note collection service
     * to retrieve data from the existing collections.
     * @param noteCollectionService The note collection service on the client side.
     * @param bundle The ResourceBundle containing the necessary properties for the
     *               selected language
     */
    public EditCollectionsPopup(NoteCollectionService noteCollectionService
            , ResourceBundle bundle) {
        this.noteCollectionService = noteCollectionService;
        this.bundle = bundle;
        this.collections = FXCollections.observableArrayList(
                noteCollectionService.getAllCollections()
                        .stream()
                        .map(NoteCollection::getTitle)
                        .toList());
    }

    /**
     * Shows the edit collections popup.
     */
    public void showPopup() {
        buildPopup();

        addListenerToListView();

        // Close the popup.
        closeButton.setOnAction(e -> popupStage.close());

        // Add collection.
        addButton.setOnAction(e -> {
            titleField.clear();
            statusLabel.setText(bundle.getString("statusPopupcreateLabel"));
        });

        setSaveFunctionality();

        setDeleteFunctionality();

        // Create and set the scene.
        Scene popupScene = new Scene(layout);
        popupStage.setScene(popupScene);

        // Show the popup.
        popupStage.showAndWait();
    }

    /**
     * Sets the functionality for the delete button.
     */
    private void setDeleteFunctionality() {
        deleteButton.setOnAction(e -> {
            if (selectedCollection != null) {
                try {
                    noteCollectionService.deleteCollection(selectedCollection.getId());
                    collections.remove(selectedCollection.getTitle());
                    collectionListView.getItems().setAll(collections);
                    statusLabel.setText(bundle.getString("successfulDeleteLabel")+
                            selectedCollection.getTitle());
                    selectedCollection = null;
                    titleField.clear();
                } catch (Exception ex) {
                    statusLabel.setText(bundle.getString("serverNotFoundLabel"));
                }
            } else {
                statusLabel.setText(bundle.getString("noSelectedCollectionLabel"));
            }
        });
    }

    /**
     * Sets the functionality for the save button.
     */
    private void setSaveFunctionality() {
        saveButton.setOnAction(e -> {
            String title = titleField.getText();
            if (title.isEmpty()) {
                statusLabel.setText(bundle.getString("noTitleLabel"));
                return;
            }
            if (selectedCollection == null) {
                if (noteCollectionService.getAllCollections()
                        .stream()
                        .map(NoteCollection::getTitle)
                        .anyMatch(title::equals)) {
                    statusLabel.setText(bundle.getString("collectionAlreadyExists"));
                } else {
                    try {
                        noteCollectionService.createCollection(title);
                        collections.add(title);
                        List<NoteCollection> fileCollections = noteCollectionService.readFile();
                        // TODO: fix the 0 index issue
                        fileCollections.add(noteCollectionService.findCollectionByTitle(title));
                        noteCollectionService.writeFile(fileCollections);
                        collectionListView.getItems().setAll(collections);
                        statusLabel.setText(bundle.getString("successfulCreateLabel") + title);
                    } catch (JsonProcessingException ex) {
                        statusLabel.setText(bundle.getString("serverNotFoundLabel"));
                        throw new RuntimeException(ex);
                    }
                }

            } else {
                if (title.equals(selectedCollection.getTitle())) {
                    statusLabel.setText(bundle.getString("sameTitleLabel"));
                } else {
                    try {
                        noteCollectionService.changeTitle(selectedCollection.getId(), title);
                        collections.set(collections.indexOf(selectedCollection.getTitle()), title);
                        collectionListView.getItems().setAll(collections);
                        collectionListView.getSelectionModel().select(title);
                        statusLabel.setText(bundle.getString("successfulTitleChangeLabel")
                                + title + ".");
                        selectedCollection = noteCollectionService.findCollectionByTitle(title);
                    } catch (Exception ex) {
                        statusLabel.setText(bundle.getString("serverNotFoundLabel"));
                    }
                }
            }
        });
    }

    /**
     * Add a listener to the selection model of the collection list view and
     * loads the corresponding data into the text fields.
     */
    private void addListenerToListView() {
        collectionListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedCollection = noteCollectionService.findCollectionByTitle(newValue);
                        titleField.setText(selectedCollection.getTitle());
                        statusLabel.setText(bundle.getString("selectedCollectionLabel") +
                                selectedCollection.getTitle());
                    } else {
                        selectedCollection = null;
                    }
                }
        );
    }

    /**
     * Create and place all parts of the popup.
     */
    private void buildPopup() {
        // Create the popup stage.
        popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle(bundle.getString("editLabel"));

        // Layout of the popup.
        layout = new GridPane();
        layout.setHgap(10);
        layout.setVgap(10);

        // List view to display all note collections.
        collectionListView = new ListView<>(collections);
        collectionListView.setPrefWidth(200);
        layout.add(collectionListView, 0, 0, 1, 4);

        // Text fields to edit collections and status label.
        titleField = new TextField();
        statusLabel = new Label();

        layout.add(new Label(bundle.getString("editTitleLabel")), 1, 0);
        layout.add(titleField, 2, 0);
        layout.add(new Label(bundle.getString("editStatusLabel")), 1, 2);
        layout.add(statusLabel, 2, 2);

        // Buttons for actions.
        addButton = new Button(bundle.getString("addNewLabel"));
        deleteButton = new Button(bundle.getString("deleteLabel"));
        saveButton = new Button(bundle.getString("saveLabel"));
        makeDefaultButton = new Button(bundle.getString("defaultLabel"));
        closeButton = new Button(bundle.getString("closeLabel"));

        buttons = new HBox(addButton, deleteButton, saveButton,
                makeDefaultButton, closeButton);
        layout.add(buttons, 2, 4);
    }
}
