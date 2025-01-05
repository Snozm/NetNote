package client.utils;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

import java.net.ConnectException;
import java.util.Collection;
import commons.NoteCollection;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import org.glassfish.jersey.client.ClientConfig;

public class NoteCollectionServerUtils {

    private static final String SERVER = "http://localhost:8080/";

    /**
     * Sends a POST request to the server to create a new collection in the database.
     * @param collection The note collection that is to be created.
     */
    public void createCollection(NoteCollection collection) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/notes/add") //
                .request(APPLICATION_JSON) //
                .post(Entity.entity(collection, APPLICATION_JSON), Collection.class);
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
     * sends a GET request to the server to get notes that are saved in a certain collection
     * @param id - The id of the collection to which the note should be added.
     * @param title - The title of the note that has to be added to a collection.
     */
    public void addNoteToCollection(long id , String title) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/note-collections/addNoteToCollection") //
                .queryParam("id", id)
                .queryParam("title", title)
                .request(APPLICATION_JSON) //
                .put(Entity.entity(title, APPLICATION_JSON));
    }

    /**
     * sends a PUT request to the server to add the collection to the Note's collection list
     * @param id - The id of the collection which should be added to the note.
     * @param title - The title of the note to which the collection should be added.
     */
    public void addCollectionToNote(long id , String title) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/note-collections/addNoteToCollection") //
                .queryParam("id", id)
                .queryParam("title", title)
                .request(APPLICATION_JSON) //
                .put(Entity.entity(title, APPLICATION_JSON));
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
