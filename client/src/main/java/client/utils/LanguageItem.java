package client.utils;

import javafx.scene.image.Image;

public record LanguageItem(String name, Image image) {

    /**
     * Creates a new instance of the LanguageItem class
     * @param name  the name that will be displayed for the language
     * @param image the icon that will be displayed for the language
     */
    public LanguageItem {}

    /**
     * Gets the name of the language item object
     * @return the name of the language
     */
    @Override
    public String name() {
        return name;
    }

    /**
     * Gets the icon of the language item object
     * @return the icon of the language
     */
    @Override
    public Image image() {
        return image;
    }
}
