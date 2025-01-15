package client;

import client.utils.NoteCollectionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import commons.NoteCollection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class EditCollectionsPopup {

    private final NoteCollectionService noteCollectionService;
    private final ObservableList<String> collections;

    private NoteCollection selectedCollection;

    private ListView<String> collectionListView;

    /**
     * Constructor for the edit collections popup, which needs the note collection service
     * to retrieve data from the existing collections.
     * @param noteCollectionService The note collection service on the client side.
     */
    public EditCollectionsPopup(NoteCollectionService noteCollectionService) {
        this.noteCollectionService = noteCollectionService;
        this.collections = FXCollections.observableArrayList(
                noteCollectionService.getAllCollections()
                        .stream()
                        .map(c -> c.getTitle() + (c.isDefault() ? " (Default)" : ""))
                        .toList());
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
        collectionListView = new ListView<>(collections);
        collectionListView.setPrefWidth(200);
        layout.add(collectionListView, 0, 0, 1, 4);

        // Text fields to edit collections and status label.
        TextField titleField = new TextField();
        Label statusLabel = new Label();

        layout.add(new Label("Title:"), 1, 0);
        layout.add(titleField, 2, 0);
        layout.add(new Label("Status:"), 1, 2);
        layout.add(statusLabel, 2, 2);

        // Buttons for actions.
        Button addButton = new Button("Add New");
        Button deleteButton = new Button("Delete");
        Button saveButton = new Button("Save");
        Button makeDefaultButton = new Button("Make Default");
        Button closeButton = new Button("Close");

        HBox buttons = new HBox(addButton, deleteButton, saveButton,
                makeDefaultButton, closeButton);
        layout.add(buttons, 2, 4);

        // Load selected collection into the fields.
        collectionListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        String collectionTitle = newValue;
                        if (newValue.contains(" (Default)")) {
                            collectionTitle = newValue.replace(" (Default)", "");
                            System.out.println("title changed to: " + collectionTitle);
                        }
                        selectedCollection = noteCollectionService
                                .findCollectionByTitle(collectionTitle);
                        if (selectedCollection != null) {
                            titleField.setText(selectedCollection.getTitle());
                            statusLabel.setText("Selected Collection: " +
                                    selectedCollection.getTitle());
                            if (selectedCollection.isDefault()) {
                                makeDefaultButton.setText("Un-Default");
                            } else {
                                makeDefaultButton.setText("Make Default");
                            }
                        } else {
                            statusLabel.setText("Collection not found: " + collectionTitle);
                        }
                    } else {
                        selectedCollection = null;
                        makeDefaultButton.setText("Make Default");
                        titleField.clear();
                        statusLabel.setText("No collection selected.");
                    }
                }
        );

        // Close the popup.
        closeButton.setOnAction(e -> popupStage.close());

        // Add collection.
        addButton.setOnAction(e -> {
            collectionListView.getSelectionModel().clearSelection();
            titleField.clear();
            statusLabel.setText("Create new collection by giving a title.");
        });

        // Save collection.
        saveButton.setOnAction(e -> {
            String title = titleField.getText();
            if (title.isEmpty()) {
                statusLabel.setText("Failed to save collection. It needs a title!");
                return;
            }
            if (selectedCollection == null) {
                if (noteCollectionService.getAllCollections()
                        .stream()
                        .map(NoteCollection::getTitle)
                        .anyMatch(title::equals)) {
                    statusLabel.setText("Collection already exists.");
                } else {
                    try {
                        noteCollectionService.createCollection(title);
                        statusLabel.setText("Collection: " + title + " successfully created.");
                        refreshCollectionsList();
                        collectionListView.getSelectionModel().select(
                                selectedCollection.getTitle() +
                                (selectedCollection.isDefault() ? " (Default)" : ""));
                    } catch (JsonProcessingException ex) {
                        statusLabel.setText("Server not reachable. " +
                                "Failed to create collection: " + ex.getMessage());
                    }
                }

            } else {
                if (title.equals(selectedCollection.getTitle())) {
                    statusLabel.setText("You have entered the same title.");
                } else {
                    try {
                        noteCollectionService.changeTitle(selectedCollection.getId(), title);
                        statusLabel.setText("Collection: " + selectedCollection.getTitle() +
                                " successfully changed to " + title + ".");
                        refreshCollectionsList();
                        collectionListView.getSelectionModel().select(
                                selectedCollection.getTitle() +
                                (selectedCollection.isDefault() ? " (Default)" : ""));
                    } catch (Exception ex) {
                        statusLabel.setText("Server not reachable. Failed to change title: " +
                                ex.getMessage());
                    }
                }
            }
        });

        // Delete collection.
        deleteButton.setOnAction(e -> {
            if (selectedCollection != null) {
                try {
                    noteCollectionService.deleteCollection(selectedCollection.getId());
                    statusLabel.setText("Collection: " +
                            selectedCollection.getTitle() + " successfully deleted.");
                    refreshCollectionsList();
                    collectionListView.getSelectionModel().select(selectedCollection.getTitle() +
                            (selectedCollection.isDefault() ? " (Default)" : ""));
                    titleField.clear();
                } catch (Exception ex) {
                    statusLabel.setText("Server not reachable. Failed to delete collection: " +
                            ex.getMessage());
                }
            } else {
                statusLabel.setText("No existing collection selected.");
            }
        });

        // Make default or un-default
        makeDefaultButton.setOnAction(e -> {
            if (selectedCollection != null) {
                try {
                    if (selectedCollection.isDefault()) {
                        noteCollectionService.unDefault(selectedCollection.getId());
                        statusLabel.setText("Collection: " + selectedCollection.getTitle() +
                                " is no longer default.");
                        makeDefaultButton.setText("Make Default");
                    } else {
                        noteCollectionService.makeDefault(selectedCollection.getId());
                        statusLabel.setText("Collection: " + selectedCollection.getTitle() +
                                "is now default.");
                        makeDefaultButton.setText("Un-Default");
                    }
                    refreshCollectionsList();
                    collectionListView.getSelectionModel().select(selectedCollection.getTitle() +
                            (selectedCollection.isDefault() ? " (Default)" : ""));
                } catch (Exception ex) {
                    statusLabel.setText("Server not reachable. Failed to change default status: " +
                            ex.getMessage());
                }
            } else {
                statusLabel.setText("No existing collection selected.");
            }
        });

        // Create and set the scene.
        Scene popupScene = new Scene(layout);
        popupStage.setScene(popupScene);

        // Show the popup.
        popupStage.showAndWait();
    }

    /**
     * Refresh the collections list view.
     */
    private void refreshCollectionsList() {
        collections.clear();
        collections.addAll(noteCollectionService.getAllCollections()
                .stream()
                .map(c -> c.isDefault() ? c.getTitle() + " (Default)" : c.getTitle())
                .toList());
    }
}
