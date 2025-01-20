package client.utils;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import commons.NoteCollection;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
public class ConfigBuilder {
    private NoteCollectionService noteCollectionService = new NoteCollectionService();
    @JsonProperty("collections")
    private List<NoteCollection> collections;
    @JsonProperty("language")
    private String language;

    /**
     * Creates a new instance of the ConfigBuilder class
     */
    public ConfigBuilder() {
        collections = new ArrayList<>();
        this.language = "en";
    }

    /**
     * Creates a new instance of the ConfigBuilder class
     * @param collections the list of collections of the user
     * @param language the preferred language of the user
     */
    public ConfigBuilder(List<NoteCollection> collections, String language) {
        this.collections = collections;
        this.language = language;
    }

    /**
     * Gets the collections of the ConfigBuilder
     * @return the list of collections
     */
    public List<NoteCollection> getCollections() {
        return collections;
    }

    /**
     * Gets the language of the ConfigBuilder
     * @return the preferred language
     */
    public String getLanguage() {
        return language;
    }

    /**
     * Converts the class instance into a Config file
     */
    public void writeFile(){
        File file = new File("Config.json");
        ObjectMapper mapper = new ObjectMapper();

        try {
            String jsonString = mapper.writeValueAsString(this);
            System.out.println("Serialized JSON: " + jsonString);
            FileUtils.writeStringToFile(file, jsonString);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Reads the Config file and saves the appropriate information
     * in the fields of the object.
     */
    public void readFile(){
        File file = new File("Config.json");
        ObjectMapper mapper = new ObjectMapper();
        try {
            String jsonString;
            String userCollection;
            if(!file.exists()) {
                int totalUsers = noteCollectionService.
                        getNoteCollectionByTitleContaining("user_collection_").size();
                userCollection = "user_collection_" + totalUsers;
                try {
                    noteCollectionService.createCollectionDefault(userCollection);
                    collections.add(new NoteCollection(userCollection, true));
                    language = "en";
                    writeFile();
                    return;
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
            }
            else{
                jsonString = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
            }

            ConfigBuilder readConfig = mapper.readValue(jsonString, ConfigBuilder.class);
            this.collections = readConfig.collections;
            this.language = readConfig.language;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Adds a collection to the list of collections
     * @param collection The collection to be added
     */
    public void addCollection(NoteCollection collection) {
        readFile();
        collections.add(collection);
        writeFile();
    }

    /**
     * Deletes a collection from the list of collections
     * @param title The title of the collection to be deleted
     */
    public void deleteCollection(String title) {
        readFile();
        collections.removeIf(collection -> collection.getTitle().equals(title));
        writeFile();
    }

    /**
     * Alters a collection in the list of collections
     * @param oldTitle The title of the collection to be altered
     * @param newCollection What the collection should be turned into
     */
    public void editCollection(String oldTitle, NoteCollection newCollection) {
        readFile();
        for (int i = 0; i < collections.size(); i++) {
            if (collections.get(i).getTitle().equals(oldTitle)) {
                collections.set(i, newCollection);
            }
        }
        writeFile();
    }
}
