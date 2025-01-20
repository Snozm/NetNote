package commons;

public class Language {

    private static String selectedLanguage;

    /**
    Constructor for the container class which will make reading the previously selected
    language from the config file easier
     @param selectedLanguage Language selected from the previous use of the app
     */
    public Language(String selectedLanguage){
        this.selectedLanguage = selectedLanguage;
    }

    /**
     * @return - Returns the language contained in the selectedLanguage String
     */
    public String getSelectedLanguage(){
        return selectedLanguage;
    }

}
