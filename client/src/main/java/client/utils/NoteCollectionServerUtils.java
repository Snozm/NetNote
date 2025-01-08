package client.utils;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;

import commons.NoteCollection;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.client.ClientConfig;

public class NoteCollectionServerUtils {

    private static final String SERVER = "http://localhost:8080/";

    /**
     * Sends a POST request to the server to create a new collection in the database.
     * @param collection The note collection that is to be created.
     */
    public void createCollection(NoteCollection collection) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/note-collections/createNoteCollection") //
                .request(APPLICATION_JSON) //
                .post(Entity.entity(collection, APPLICATION_JSON), NoteCollection.class);
    }

    /**
     * Sends a DELETE request to the server to delete a NoteCollection from the database
     * @param id the id of the NoteCollection that should be deleted from the database
     */
    public void deleteCollection(long id) {
        ClientBuilder.newClient(new ClientConfig())
                .target(SERVER).path("api/note-collections/delete/" + id)
                .request(APPLICATION_JSON)
                .delete();
    }

    /**
     * sends a PUT request to the server to add the collection to the Note's collection list
     * @param data The data set of the id of the notecollection which should be added to the note,
     *             together with the title of the Note to which the collection should be added.
     */
    public void addNoteToCollection(ArrayList<String> data) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/note-collections/addNoteToCollection") //
                .request(APPLICATION_JSON) //
                .put(Entity.entity(data, APPLICATION_JSON));
    }

    /**
     * sends a PUT request to the server to add the collection to the Note's collection list
     * @param data The data set of the id of the notecollection to which the note should be added,
     *             together with the title of the Note that should be added to the collection.
     */
    public void addCollectionToNote(ArrayList<String> data) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/note-collections/addNoteToCollection") //
                .request(APPLICATION_JSON) //
                .put(Entity.entity(data, APPLICATION_JSON));
    }

    /**
     * Gets all the collections that are saved in the database.
     * @return A list of all collections that are saved in the database.
     */
    public List<NoteCollection> getAllCollections() {
        return ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/note-collections/getAllCollections") //
                .request(APPLICATION_JSON) //
                .get(new GenericType<>() {
                });
    }

    /**
     * Gets the collection with the specified id from the database.
     * @param id The id of the collection that is to be retrieved.
     * @return The collection that was fetched from the database.
     */
    public NoteCollection getNoteCollection(long id) {
        String path = SERVER + "api/note-collections/getCollection/" + id;
        return ClientBuilder.newClient(new ClientConfig())
                .target(SERVER).path(path)
                .request(APPLICATION_JSON)
                .get(new GenericType<NoteCollection>() {});
    }

    /**
     * Marks the collection with the specified id as the default collection.
     * @param id The id of the collection that is to be marked as default.
     */
    public void makeDefault(long id) {
        ClientBuilder.newClient(new ClientConfig())
                .target(SERVER).path("api/note-collections/makeDefault/" + id)
                .request(APPLICATION_JSON)
                .put(Entity.entity(id, APPLICATION_JSON));
    }

    /**
     * Removes the default status from the note with the specified id iff
     * this collection is currently the default collection.
     * @param id The id of the collection that is to be unmarked as default.
     */
    public void makeNotDefault(long id) {
        ClientBuilder.newClient(new ClientConfig())
                .target(SERVER).path("api/note-collections/unDefault/" + id)
                .request(APPLICATION_JSON)
                .put(Entity.entity(id, APPLICATION_JSON));
    }

    /**
     * Changes the title of the collection with the specified id.
     * @param id The id of the collection which will have its title changed.
     * @param newTitle The new title of the collection.
     */
    public void changeCollectionTitle(long id, String newTitle) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/note-collections/changeTitle/" + id) //
                .request(APPLICATION_JSON) //
                .put(Entity.entity(newTitle, APPLICATION_JSON));
    }
    /**
     * Checks if the server is available and raises an exception otherwise.
     * @return True if the server is available, false otherwise.
     */
    public boolean isServerAvailable() {
        try {
            ClientBuilder.newClient(new ClientConfig()) //
                    .target(SERVER) //
                    .request(APPLICATION_JSON) //
                    .get();
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException) {
                return false;
            }
        }
        return true;
    }
}
