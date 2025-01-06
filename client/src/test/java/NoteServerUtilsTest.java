import client.utils.NoteServerUtils;
import commons.Note;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.json.BasicJsonTester;

import javax.json.Json;
import javax.json.JsonObject;
import javax.json.JsonReader;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NoteServerUtilsTest {
    private static final MockWebServer server = new MockWebServer();
    private static final NoteServerUtils utils = new NoteServerUtils();
    private static String path;
    @BeforeAll
    public static void setUp(){
        utils.setURL(server.url("/").toString());
        path = server.url("/").toString();
    }
    @Test
    public void getNotesTest() throws InterruptedException{
        server.enqueue(new MockResponse());
        utils.getNotes();

        RecordedRequest request = server.takeRequest();

        assertEquals(request.getMethod(), "GET");
        assertEquals("/api/notes", request.getPath());
    }

    @Test
    public void addNoteTest() throws InterruptedException{
        server.enqueue(new MockResponse());
        utils.addNote(new Note("title", "content"));

        RecordedRequest request = server.takeRequest();

        JsonReader jsonReader = Json.createReader(new StringReader(request.getBody().readUtf8()));
        JsonObject jsonObject = jsonReader.readObject();
        jsonReader.close();

        assertEquals(request.getMethod(), "POST");
        assertEquals("/api/notes/add", request.getPath());

        assertEquals("title", jsonObject.getString("title"));
        assertEquals("content", jsonObject.getString("text"));
    }

    @Test
    public void deleteNoteTest() throws InterruptedException{
        server.enqueue(new MockResponse());
        utils.deleteNote("title");

        RecordedRequest request = server.takeRequest();

        assertEquals(request.getMethod(), "DELETE");
        assertEquals("/api/notes/delete?title=title", request.getPath());
    }

    @Test
    public void updateNoteTest() throws InterruptedException{
        server.enqueue(new MockResponse());
        utils.updateNote("new title", "new content", 0);

        RecordedRequest request = server.takeRequest();

        assertEquals(request.getMethod(), "PUT");
        assertEquals("/api/notes/update?title=new+title&text=new+content&id=0", request.getPath());
    }

    @Test
    public void getNotesByCollectionTest() throws InterruptedException{
        server.enqueue(new MockResponse());
        utils.getNotesByCollection("collection");

        RecordedRequest request = server.takeRequest();

        assertEquals(request.getMethod(), "GET");
        assertEquals("/api/notes/getByCollection/collection", request.getPath());
    }

    @Test
    public void getNotesByTitleTest() throws InterruptedException{
        server.enqueue(new MockResponse());
        utils.getNoteByTitle("title");

        RecordedRequest request = server.takeRequest();

        assertEquals(request.getMethod(), "GET");
        assertEquals("/api/notes/getByTitle/title", request.getPath());
    }

    @Test
    public void getLatestIdTest() throws InterruptedException{
        server.enqueue(new MockResponse());
        utils.getLatestId();

        RecordedRequest request = server.takeRequest();

        assertEquals(request.getMethod(), "GET");
        assertEquals("/api/notes/latestId/", request.getPath());
    }

    @Test
    public void getNoteByTitleContainingTest() throws InterruptedException{
        server.enqueue(new MockResponse());
        utils.getNoteByTitleContaining("title");

        RecordedRequest request = server.takeRequest();

        assertEquals(request.getMethod(), "GET");
        assertEquals("/api/notes/getByTitleContaining/title", request.getPath());
    }

    @Test
    public void getNoteByTextContainingTest() throws InterruptedException{
        server.enqueue(new MockResponse());
        utils.getNoteByTextContaining("text");

        RecordedRequest request = server.takeRequest();

        assertEquals(request.getMethod(), "GET");
        assertEquals("/api/notes/getByTextContaining/text", request.getPath());
    }

    @AfterAll
    public static void tearDown() throws IOException {
        server.shutdown();
    }
}
