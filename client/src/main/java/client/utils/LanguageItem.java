package client.utils;

import javafx.scene.image.Image;

public enum LanguageItem {

    ENGLISH("English", new Image(LanguageItem.class.getResource(
            "/language_icons/GB.png").toExternalForm())),
    DUTCH("Nederlands", new Image(LanguageItem.class.getResource(
            "/language_icons/NL.png").toExternalForm())),
    SPANISH("español", new Image(LanguageItem.class.getResource(
            "/language_icons/ES.png").toExternalForm())),
    GERMAN("Deutsch", new Image(LanguageItem.class.getResource(
            "/language_icons/DE.png").toExternalForm()));

    private final String name;
    private final Image image;

    /**
     * Creates a new instance of the LanguageItem class
     * @param name the name that will be displayed for the language
     * @param image the icon that will be displayed for the language
     */
    LanguageItem(String name, Image image) {
        this.name = name;
        this.image = image;
    }

    /**
     * Gets the name of the language item object
     * @return the name of the language
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the icon of the language item object
     * @return the icon of the language
     */
    public Image getImage() {
        return image;
    }
}
