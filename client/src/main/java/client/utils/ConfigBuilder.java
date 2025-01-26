package client.utils;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import commons.NoteCollection;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
public class ConfigBuilder {
    private NoteCollectionService noteCollectionService;
    @JsonProperty("collections")
    private List<NoteCollection> collections;
    @JsonProperty("language")
    private LanguageItem language;

    /**
     * Creates a new instance of the ConfigBuilder class
     */
    public ConfigBuilder() {
        collections = new ArrayList<>();
        this.language = LanguageItem.ENGLISH;
    }

    /**
     * Creates a new instance of the ConfigBuilder class with a given note collection service
     * @param noteCollectionService the note collection service that is to be injected
     */
    @Inject
    public ConfigBuilder(NoteCollectionService noteCollectionService) {
        this.noteCollectionService = noteCollectionService;
        collections = new ArrayList<>();
        this.language = LanguageItem.ENGLISH;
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
    public LanguageItem getLanguage() {
        return language;
    }

    /**
     * Sets the language of the config builder to a given one
     * @param language the language to be recorded
     */
    public void setLanguage(LanguageItem language) {
        this.language = language;
        writeFile();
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
            if(!file.exists()) {
                try {
                    noteCollectionService.createCollectionDefault("All");
                    collections.add(new NoteCollection("All", true));
                    language = LanguageItem.ENGLISH;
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
