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

import commons.Note;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import org.glassfish.jersey.client.ClientConfig;

import java.net.ConnectException;
import java.util.List;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

public class NoteServerUtils {

    private static final String SERVER = "http://localhost:8080/";

    /**
     * Sends a GET request to the server to get all the notes in the database
     * @return List<Note> of all the fetched notes from the database
     */
    public List<Note> getNotes() {
        return ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/notes") //
                .request(APPLICATION_JSON) //
                .get(new GenericType<List<Note>>() {});
    }

    /**
     * Sends a POST request to the server to add a new note in the database
     * @param note the Note to be added to the database
     */
    public void addNote(Note note) {
        ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/notes/add") //
                .request(APPLICATION_JSON) //
                .post(Entity.entity(note, APPLICATION_JSON), Note.class);
    }

    /**
     * Sends a DELETE request to the server to delete a note from the database
     * @param title the title of the Note that should be deleted from the database
     */
    public void deleteNote(String title) {
        ClientBuilder.newClient(new ClientConfig())
                .target(SERVER).path("api/notes/delete")
                .queryParam("title", title)
                .request(APPLICATION_JSON)
                .delete();
    }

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