/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.utils;

import com.google.inject.Singleton;
import commons.Note;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import org.glassfish.jersey.client.ClientConfig;

import java.net.ConnectException;
import java.util.List;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Singleton
public class NoteServerUtils {

    private String server = UtilsServerString.server;

    /**
     * Setter for server URL.
     * @param url The new URL.
     */
    public void setURL(String url){
        server = url;
    }

    /**
     * Sends a GET request to the server to get all the notes in the database
     * @return List<Note> of all the fetched notes from the database
     */
    public List<Note> getNotes() {
        return ClientBuilder.newClient(new ClientConfig()) //
                .target(server).path("api/notes") //
                .request(APPLICATION_JSON) //
                .get(new GenericType<>() {
                });
    }

    /**
     * Sends a POST request to the server to add a new note in the database
     * @param note the Note to be added to the database
     */
    public void addNote(Note note) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(server).path("api/notes/add") //
                .request(APPLICATION_JSON) //
                .post(Entity.entity(note, APPLICATION_JSON), Note.class);
    }

    /**
     * Sends a DELETE request to the server to delete a note from the database
     * @param title the title of the Note that should be deleted from the database
     */
    public void deleteNote(String title) {
        ClientBuilder.newClient(new ClientConfig())
                .target(server).path("api/notes/delete")
                .queryParam("title", title)
                .request(APPLICATION_JSON)
                .delete();
    }

    /**
     * Sends a PUT request to the server to update a note in the database.
     * @param title The new note title.
     * @param text The new note text content.
     * @param id The note id.
     */
    public void updateNote(String title, String text, long id) {
        ClientBuilder.newClient(new ClientConfig())
                .target(server).path("api/notes/update")
                .queryParam("title", title)
                .queryParam("text", text)
                .queryParam("id", id)
                .request(APPLICATION_JSON)
                .put(Entity.entity(text, APPLICATION_JSON));
    }

    /**
     * Sends a put request to save changes to the collection list of Notes.
     * @param note The note with the updated collection list.
     */
    public void updateNoteCollections(Note note) {
        ClientBuilder.newClient(new ClientConfig())
                .target(server).path("api/notes/updateCollections")
                .request(APPLICATION_JSON)
                .put(Entity.entity(note, APPLICATION_JSON));
    }

    /**
     * Removes the collection from the Note's collection list.
     * @param noteId The id of the Note.
     * @param collectionId The id of the collection.
     */
    public void removeCollectionFromNote(long noteId, long collectionId) {
        ClientBuilder.newClient(new ClientConfig())
                .target(server).path("api/notes/removeCollectionFromNote/" +
                        noteId + "/" + collectionId)
                .queryParam("id", noteId)
                .request(APPLICATION_JSON)
                .put(Entity.text(""));
    }

    /**
     * sends a GET request to the server to get notes that are saved in a certain collection
     * @param collection - name of the collection of interest.
     * @return - return a list of notes that is saved on the database in that collection
     */
    public List<Note> getNotesByCollection(String collection) {
        String path = "api/notes/getByCollection/" + collection;
        return ClientBuilder.newClient(new ClientConfig())
                .target(server).path(path)
                .request(APPLICATION_JSON)
                .get(new GenericType<List<Note>>() {});
    }

    /**
     * Sends a GET request to the server to get a certain note by its title from the database.
     * @param title The note title.
     * @return The note with that title.
     */
    public Note getNoteByTitle(String title) {
        String path = "api/notes/getByTitle/" + title;
        return ClientBuilder.newClient(new ClientConfig())
                .target(server).path(path)
                .request(APPLICATION_JSON)
                .get(new GenericType<Note>() {});
    }

    /**
     * Gets the latest (or biggest) id that is saved in the database
     * @return - returns the id
     */
    public long getLatestId(){
        try{
            return ClientBuilder.newClient(new ClientConfig())
                    .target(server).path("api/notes/latestId/")
                    .request(APPLICATION_JSON)
                    .get(new GenericType<>() {});
        }catch(NullPointerException e){
            return -1;
        }
    }

    /**
     * Sends a GET request to the server to get all notes with a certain
     * string of text in its title.
     * @param title The title text string.
     * @return List of notes with this in its title.
     */
    public List<Note> getNoteByTitleContaining(String title) {
        String path = "api/notes/getByTitleContaining/" + title;
        return ClientBuilder.newClient(new ClientConfig())
                .target(server).path(path)
                .request(APPLICATION_JSON)
                .get(new GenericType<List<Note>>() {});
    }

    /**
     * Sends a GET request to the server to get all notes with a certain
     * string of text in the note content.
     * @param text The content text string.
     * @return List of notes with this text string in the content.
     */
    public List<Note> getNoteByTextContaining(String text) {
        String path = "api/notes/getByTextContaining/" + text;
        return ClientBuilder.newClient(new ClientConfig())
                .target(server).path(path)
                .request(APPLICATION_JSON)
                .get(new GenericType<List<Note>>() {});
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