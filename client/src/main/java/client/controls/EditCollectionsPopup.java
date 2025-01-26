package client.controls;

import client.utils.ConfigBuilder;
import client.utils.NoteCollectionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.inject.Inject;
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

import java.util.ResourceBundle;

public class EditCollectionsPopup {

    private final NoteCollectionService noteCollectionService;
    private final ConfigBuilder configBuilder;
    private ObservableList<String> collections;
    private ResourceBundle bundle;

    private Stage popupStage;
    private GridPane layout;
    private ListView<String> collectionListView;
    private TextField titleField;
    private Label defaultStatusLabel;
    private Label statusLabel;
    private Button addButton;
    private Button deleteButton;
    private Button saveButton;
    private Button makeDefaultButton;
    private Button closeButton;
    private HBox buttons;

    private NoteCollection selectedCollection;

    private long currentDefaultId;

    /**
     * Constructor for the edit collections popup, which needs the note collection service
     * to retrieve data from the existing collections.
     * @param noteCollectionService The note collection service on the client side.
     */
    @Inject
    public EditCollectionsPopup(NoteCollectionService noteCollectionService) {
        this.noteCollectionService = noteCollectionService;
        this.configBuilder = new ConfigBuilder(noteCollectionService);
        configBuilder.readFile();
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
        collections = FXCollections.observableArrayList(
                collections.stream()
                        .filter(x->!x.equals(bundle.getString("allLabel")))
                        .toList());
        buildPopup();

        addListenerToListView();

        // Close the popup.
        closeButton.setOnAction(e -> popupStage.close());

        // Add collection.
        addButton.setOnAction(e -> {
            titleField.setDisable(false);
            collectionListView.getSelectionModel().clearSelection();
            titleField.clear();
            defaultStatusLabel.setText(bundle.getString("notDefaultLabel"));
            statusLabel.setText(bundle.getString("statusPopupcreateLabel"));
        });

        setSaveFunctionality();

        setDeleteFunctionality();

        setDefaultFunctionality();

        // Create and set the scene.
        Scene popupScene = new Scene(layout);
        popupStage.setScene(popupScene);

        // Show the popup.
        popupStage.showAndWait();
    }

    /**
     * Sets the functionality for the default button.
     */
    private void setDefaultFunctionality() {
        makeDefaultButton.setOnAction(e -> {
            if (selectedCollection != null) {
                try {
                    if (selectedCollection.isDefault()) {
                        noteCollectionService.unDefault(selectedCollection.getId());
                        System.out.println(configBuilder.getCollections());
                        currentDefaultId = configBuilder.getCollections().getFirst().getId();
                        noteCollectionService.makeDefault(currentDefaultId);
                        configBuilder.editCollection(selectedCollection.getTitle(),
                                noteCollectionService.findCollectionByTitle(
                                        selectedCollection.getTitle()));
                        statusLabel.setText(selectedCollection.getTitle() +
                                bundle.getString("noLongerDefaultLabel"));
                    } else {
                        noteCollectionService.unDefault(currentDefaultId);
                        currentDefaultId = selectedCollection.getId();
                        noteCollectionService.makeDefault(selectedCollection.getId());
                        configBuilder.editCollection(selectedCollection.getTitle(),
                                noteCollectionService.findCollectionByTitle(
                                        selectedCollection.getTitle()));
                        statusLabel.setText(selectedCollection.getTitle() +
                                bundle.getString("nowDefaultLabel"));
                    }
<<<<<<< HEAD
                    refreshCollectionsList();
                    defaultStatusLabel.setText(selectedCollection.isDefault()
                            ? bundle.getString("isDefaultLabel")
                            : bundle.getString("notDefaultLabel"));
                    makeDefaultButton.setText(selectedCollection.isDefault() ?
                            bundle.getString("undefaultLabel") : bundle.getString("defaultLabel"));
=======
                    defaultStatusLabel.setText(selectedCollection.isDefault() ? "Yes" : "No");
                    makeDefaultButton.setText(selectedCollection.isDefault() ?
                            "Un-Default" : "Make Default");
                    refreshCollectionsList();
>>>>>>> main
                } catch (Exception ex) {
                    statusLabel.setText(bundle.getString("serverNotFoundLabel"));
                }
            } else {
                statusLabel.setText(bundle.getString("noSelectedCollectionLabel"));
            }
        });
    }

    /**
     * Sets the functionality for the delete button.
     */
    private void setDeleteFunctionality() {
        deleteButton.setOnAction(e -> {
            if (selectedCollection != null) {
                try {
                    titleField.setDisable(true);
                    noteCollectionService.deleteCollection(selectedCollection.getId());
                    configBuilder.deleteCollection(selectedCollection.getTitle());
                    statusLabel.setText(bundle.getString("successfulDeleteLabel")+
                            selectedCollection.getTitle());
                    collectionListView.getSelectionModel().select(selectedCollection.getTitle());
                    titleField.clear();
                    refreshCollectionsList();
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
                saveNewCollection(title);

            } else {
                saveTitleChange(title);
            }
        });
    }

    /**
     * Save the title change of a selected collection.
     * @param title The new title.
     */
    private void saveTitleChange(String title) {
        if (title.equals(selectedCollection.getTitle())) {
            statusLabel.setText(bundle.getString("sameTitleLabel"));
        } else {
            try {
                noteCollectionService.changeTitle(selectedCollection.getId(), title);
                configBuilder.editCollection(selectedCollection.getTitle(),
                        noteCollectionService.findCollectionByTitle(title));
                statusLabel.setText(bundle.getString("successfulTitleChangeLabel")
                        + title + ".");
                collectionListView.getSelectionModel().select(
                        selectedCollection.getTitle());
                refreshCollectionsList();
            } catch (Exception ex) {
                statusLabel.setText(bundle.getString("serverNotFoundLabel"));
            }
        }
    }

    /**
     * Save a new collection with the given title.
     * @param title The title for the new collection.
     */
    private void saveNewCollection(String title) {
        if (noteCollectionService.getAllCollections()
                .stream()
                .map(NoteCollection::getTitle)
                .anyMatch(title::equals)) {
            statusLabel.setText(bundle.getString("collectionAlreadyExists"));
        } else {
            try {
                noteCollectionService.createCollection(title);
                configBuilder.addCollection(
                        noteCollectionService.findCollectionByTitle(title));
                statusLabel.setText(bundle.getString("successfulCreateLabel") + title);
                refreshCollectionsList();
                selectedCollection = noteCollectionService.findCollectionByTitle(title);
                //this fixes it, as the selectedCollection was null.
                collectionListView.getSelectionModel().select(
                        selectedCollection.getTitle());
            } catch (JsonProcessingException ex) {
                statusLabel.setText(bundle.getString("serverNotFoundLabel")
                        + ex.getMessage());
            }
        }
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
                        if (selectedCollection != null) {
                            titleField.setDisable(false);
                            titleField.setText(selectedCollection.getTitle());
                            defaultStatusLabel.setText(selectedCollection.isDefault() ?
                                    bundle.getString("isDefaultLabel")
                                    : bundle.getString("notDefaultLabel"));
                            statusLabel.setText(bundle.getString("selectedCollectionLabel") +
                                    selectedCollection.getTitle());
                            makeDefaultButton.setText(selectedCollection.isDefault() ?
                                    bundle.getString("undefaultLabel")
                                    : bundle.getString("defaultLabel"));
                        } else {
                            statusLabel.setText(bundle.getString("noSelectedCollectionLabel"));
                        }
                    } else {
                        selectedCollection = null;
                        titleField.clear();
                        defaultStatusLabel.setText(bundle.getString("notDefaultLabel"));
                        statusLabel.setText(bundle.getString("noSelectedCollectionLabel"));
                        makeDefaultButton.setText(bundle.getString("defaultLabel"));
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
        defaultStatusLabel = new Label();
        statusLabel = new Label();

        layout.add(new Label(bundle.getString("editTitleLabel")), 1, 0);
        layout.add(titleField, 2, 0);
        layout.add(new Label(bundle.getString("popupDefaultLabel")), 1, 1);
        layout.add(defaultStatusLabel, 2, 1);
        layout.add(new Label(bundle.getString("editStatusLabel")), 1, 2);
        layout.add(statusLabel, 2, 2);

        titleField.setDisable(true);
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

    /**
     * Refresh the collections list view.
     */
    private void refreshCollectionsList() {
        collections.clear();
        collections.addAll(noteCollectionService.getAllCollections()
                .stream()
                .map(NoteCollection::getTitle)
                .filter(title -> !title.equals(bundle.getString("allLabel")))
                .toList());
    }

    /**
     * Setter for the resource bundle.
     * Needed after getting instance from the injector.
     * @param resourceBundle The resource bundle.
     */
    public void setResourceBundle(ResourceBundle resourceBundle) {
        this.bundle = resourceBundle;
    }
}
