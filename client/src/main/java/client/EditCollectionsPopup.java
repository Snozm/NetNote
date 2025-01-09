package client;

import client.utils.NoteCollectionService;
import commons.NoteCollection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class EditCollectionsPopup {

    private final NoteCollectionService noteCollectionService;
    private final ObservableList<String> collections;

    /**
     * Constructor for the edit collections popup, which needs the note collection service
     * to retrieve data from the existing collections.
     * @param noteCollectionService The note collection service on the client side.
     */
    public EditCollectionsPopup(NoteCollectionService noteCollectionService) {
        this.noteCollectionService = noteCollectionService;
        this.collections = FXCollections.observableArrayList(
                noteCollectionService.getAllCollections().toString());
    }

    /**
     * Shows the edit collections popup.
     */
    public void showPopup() {

        // WILL BE SPLIT UP IN MULTIPLE METHODS LATER!

        // Create the popup stage.
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle("Edit Collections");

        // Layout of the popup.
        GridPane layout = new GridPane();
        layout.setHgap(10);
        layout.setVgap(10);

        // List view to display all note collections.
        ListView<String> collectionListView = new ListView<>(collections);
        collectionListView.setPrefWidth(200);
        layout.add(collectionListView, 0, 0, 1, 4);

        // Text fields to edit collections.
        TextField titleField = new TextField();
        TextField serverField = new TextField();
        TextField collectionField = new TextField();
        Label statusLabel = new Label();

        layout.add(new Label("Title:"), 1, 0);
        layout.add(titleField, 2, 0);
        layout.add(new Label("Server:"), 1, 1);
        layout.add(serverField, 2, 1);
        layout.add(new Label("Collection:"), 1, 2);
        layout.add(collectionField, 2, 2);
        layout.add(new Label("Status:"), 1, 3);
        layout.add(statusLabel, 2, 3);

        // Buttons for actions.
        Button addButton = new Button("+");
        Button deleteButton = new Button("-");
        Button saveButton = new Button("Save");
        Button makeDefaultButton = new Button("Make Default");

        HBox buttons = new HBox(addButton, deleteButton, saveButton, makeDefaultButton);
        layout.add(buttons, 2, 4);

//        // Load selected collection data into the fields.
//        collectionListView.getSelectionModel().selectedItemProperty().addListener(
//                (observable, oldValue, newValue) -> {
//                    if (newValue != null) {
//                        // Get the collection data.
//                        NoteCollection collection = noteCollectionService.get
//
//                        // I need to create new methods in the back- and frontend
//                        // to retrieve a note collection from its name before I can move on.
//                    }
//                }
//        )};
    }
}
