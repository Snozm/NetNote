package client.utils;

import commons.NoteCollection;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import org.glassfish.jersey.client.ClientConfig;

import java.util.List;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

public class NoteCollectionServerUtils {

    private static final String SERVER = UtilsServerString.SERVER;

    /**
     * Sends a POST request to the server to add a new collection in the database
     * @param collection the Collection to be added to the database
     */
    public void addCollection(NoteCollection collection) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/note-collections/add") //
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
                .target(SERVER).path(path)
                .request(APPLICATION_JSON)
                .get(new GenericType<List<NoteCollection>>(){});
    }
}
