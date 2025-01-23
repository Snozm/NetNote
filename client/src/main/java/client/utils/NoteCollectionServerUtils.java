package client.utils;

import com.google.inject.Singleton;
import commons.NoteCollection;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import org.glassfish.jersey.client.ClientConfig;

import java.net.ConnectException;
import java.util.List;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Singleton
public class NoteCollectionServerUtils {

    private static String server = UtilsServerString.server;

    /**
     * Setter for the server URL.
     * @param url The new URL.
     */
    public void setURL(String url){
        server = url;
    }

    /**
     * Sends a POST request to the server to create a new collection in the database.
     * @param collection The note collection that is to be created.
     */
    public void createCollection(NoteCollection collection) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(server).path("api/note-collections/createNoteCollection") //
                .request(APPLICATION_JSON) //
                .post(Entity.entity(collection, APPLICATION_JSON), NoteCollection.class);
    }

    /**
     * Sends a GET request to the server to get all collections with a certain
     * string of text in its title.
     * @param title The title text string.
     * @return List of collections with this in its title.
     */
    public List<NoteCollection> getCollectionByTitleContaining(String title) {
        String path = "api/note-collections/getByTitleContaining/" + title;
        return ClientBuilder.newClient(new ClientConfig())
                .target(server).path(path)
                .request(APPLICATION_JSON)
                .get(new GenericType<List<NoteCollection>>(){});
    }

    /**
     * Sends a DELETE request to the server to delete a NoteCollection from the database
     * @param id the id of the NoteCollection that should be deleted from the database
     */
    public void deleteCollection(long id) {
        ClientBuilder.newClient(new ClientConfig())
                .target(server).path("api/note-collections/delete/" + id)
                .request(APPLICATION_JSON)
                .delete();
    }

    /**
     * sends a PUT request to the server to add the updated noteCollection
     * @param noteCollection The updated NoteCollection.
     */
    public void addNoteToCollection(NoteCollection noteCollection) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(server).path("api/note-collections/addNoteToCollection") //
                .request(APPLICATION_JSON) //
                .put(Entity.entity(noteCollection, APPLICATION_JSON));
    }

    /**
     * Sends a PUT request to the server to remove a note from a collection.
     * @param collectionId The id of the collection from which the note will be removed.
     * @param noteId The id of the note that will be removed from the collection.
     */
    public void removeNoteFromCollection(long collectionId, long noteId) {
        ClientBuilder.newClient(new ClientConfig())
                .target(server).path("api/note-collections/removeNoteFromCollection/" +
                        collectionId + "/" + noteId)
                .queryParam("id", noteId)
                .request(APPLICATION_JSON)
                .put(Entity.text(""));
    }
    /**
     * Gets all the collections that are saved in the database.
     * @return A list of all collections that are saved in the database.
     */
    public List<NoteCollection> getAllCollections() {
        return ClientBuilder.newClient(new ClientConfig()) //
                .target(server).path("api/note-collections/getAllCollections") //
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
        return ClientBuilder.newClient(new ClientConfig())
                .target(server).path("api/note-collections/getCollection/" + id)
                .request(APPLICATION_JSON)
                .get(new GenericType<NoteCollection>() {});
    }

    /**
     * Marks the collection with the specified id as the default collection.
     * @param id The id of the collection that is to be marked as default.
     */
    public void makeDefault(long id) {
        ClientBuilder.newClient(new ClientConfig())
                .target(server).path("api/note-collections/makeDefault/" + id)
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
                .target(server).path("api/note-collections/unDefault/" + id)
                .request(APPLICATION_JSON)
                .put(Entity.entity(id, APPLICATION_JSON));
    }

    /**
     * Changes the title of the collection with the specified id.
     * @param id The id of the collection which will have its title changed.
     * @param newTitle The new title of the collection.
     */
    public void changeCollectionTitle(long id, String newTitle) {
        ClientBuilder.newClient(new ClientConfig())
                .target(server).path("api/note-collections/changeTitle/" + id)
                .queryParam("newTitle", newTitle)
                .request(APPLICATION_JSON)
                .put(Entity.text(""));
    }

    /**
     * Gets collection with specified title from the database if it exists.
     * @param title The title which will be looked for.
     * @return The collection that was fetched from the server.
     */
    public NoteCollection findCollectionByTitle(String title) {
        return ClientBuilder.newClient(new ClientConfig())
                .target(server).path("api/note-collections/getCollectionByTitle/" + title)
                .request(APPLICATION_JSON)
                .get(new GenericType<NoteCollection>() {});
    }

    /**
     * Checks if the server is available and raises an exception otherwise.
     * @return True if the server is available, false otherwise.
     */
    public boolean isServerAvailable() {
        try {
            ClientBuilder.newClient(new ClientConfig()) //
                    .target(server) //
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
