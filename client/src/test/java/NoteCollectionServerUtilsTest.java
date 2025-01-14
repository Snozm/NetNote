import client.utils.NoteCollectionServerUtils;
import commons.NoteCollection;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonReader;
import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NoteCollectionServerUtilsTest {

    private static final MockWebServer server = new MockWebServer();
    private static final NoteCollectionServerUtils utils = new NoteCollectionServerUtils();
    private static String path;

    @BeforeAll
    public static void setUp() {
        utils.setURL(server.url("/").toString());
        path = server.url("/").toString();
    }

    @Test
    public void createCollectionTest() throws InterruptedException {
        server.enqueue(new MockResponse());
        utils.createCollection(new NoteCollection("title", false));

        RecordedRequest request = server.takeRequest();

        JsonReader jsonReader = Json.createReader(new StringReader(request.getBody().readUtf8()));
        JsonObject jsonObject = jsonReader.readObject();
        jsonReader.close();

        assertEquals(request.getMethod(), "POST");
        assertEquals("/api/note-collections/createNoteCollection", request.getPath());

        assertEquals("title", jsonObject.getString("title"));
        assertTrue(jsonObject.getBoolean("isDefault") == false);
    }

    @Test
    public void deleteCollectionTest() throws InterruptedException{
        server.enqueue(new MockResponse());
        utils.deleteCollection(0);

        RecordedRequest request = server.takeRequest();

        assertEquals(request.getMethod(), "DELETE");
        assertEquals("/api/note-collections/delete/0", request.getPath());
    }

    @Test
    public void addNoteToCollectionTest() throws InterruptedException {
        server.enqueue(new MockResponse());
        utils.addNoteToCollection(new NoteCollection("title", false));

        RecordedRequest request = server.takeRequest();

        assertEquals("PUT", request.getMethod());
        assertEquals("/api/note-collections/addNoteToCollection", request.getPath());

        JsonReader jsonReader = Json.createReader(new StringReader(request.getBody().readUtf8()));
        JsonObject jsonObject = jsonReader.readObject();
        jsonReader.close();

        assertEquals("title", jsonObject.getString("title"));
        assertEquals(false, jsonObject.getBoolean("isDefault"));
    }

    @Test
    public void getAllCollectionsTest() throws InterruptedException {
        server.enqueue(new MockResponse());

        utils.getAllCollections();

        RecordedRequest request = server.takeRequest();

        assertEquals("GET", request.getMethod());
        assertEquals("/api/note-collections/getAllCollections", request.getPath());
    }

    @Test
    public void getNoteCollectionTest() throws InterruptedException {
        server.enqueue(new MockResponse());

        utils.getNoteCollection(1);

        RecordedRequest request = server.takeRequest();

        assertEquals("GET", request.getMethod());
        assertEquals("/api/note-collections/getCollection/1", request.getPath());
    }

    @Test
    public void makeDefaultTest() throws InterruptedException {
        server.enqueue(new MockResponse());
        utils.makeDefault(1);

        RecordedRequest request = server.takeRequest();

        assertEquals("PUT", request.getMethod());
        assertEquals("/api/note-collections/makeDefault/1", request.getPath());
    }

    @Test
    public void makeNotDefaultTest() throws InterruptedException {
        server.enqueue(new MockResponse());
        utils.makeNotDefault(1);

        RecordedRequest request = server.takeRequest();

        assertEquals("PUT", request.getMethod());
        assertEquals("/api/note-collections/unDefault/1", request.getPath());
    }

    @Test
    public void changeCollectionTitleTest() throws InterruptedException {
        server.enqueue(new MockResponse());
        utils.changeCollectionTitle(1, "title");

        RecordedRequest request = server.takeRequest();

        assertEquals("PUT", request.getMethod());
        assertEquals("/api/note-collections/changeTitle/1?newTitle=title", request.getPath());

    }

    @Test
    public void findCollectionByTitleTest() throws InterruptedException {
        server.enqueue(new MockResponse());

        utils.findCollectionByTitle("title");

        RecordedRequest request = server.takeRequest();

        assertEquals("GET", request.getMethod());
        assertEquals("/api/note-collections/getCollectionByTitle/title", request.getPath());
    }

    @AfterAll
    public static void tearDown() throws IOException {
        server.shutdown();
    }
}
