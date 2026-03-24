# This is a clone of a repository belonging to TU Delft

## How to run the project:
> first start up the server (server/Main.java) and then start up a client (client/controls/MainScene.java)

## Features:

#### Note Management  
> Add, edit, delete, and retrieve notes with ease. Notes are securely stored in a database.  
-----------------------------------------------------

#### Collections  
> In the top right corner of the main scene, there is a combobox that states “All”. The user can create or edit collections by selecting “Edit collections…”, after which a popup comes up. 

> To create a collection, click on “Add new” at the bottom left. Fill in a title for the collection and click on “Save” to save the new collection. 

> Collections pop up in the list view on the left. They can be selected by clicking on them, after which their information pops up in the fields on the right.  

> The title of a collection can be changed by selecting the collection, providing a new title in the title field, and clicking on “Save”. Similarly, a collection can be made default by selecting it and clicking on the “Make Default” button. If the selected collection already is the default, the button becomes an “Un-Default” button.

> It is also possible to filter the listview to only show notes from a certain collection by choosing a collection in the combobox next to the titlebox.  
------------------------------------------------- 
#### Live language switch  
> Extension: added an extra language.  

> In the top right corner of the main scene, there is a combobox with Great Britain’s flag in it. By clicking on it the user can select three other languages: Dutch, German, and Spanish. The text in both the main scene and all popups will be translated to the chosen language.  

> The chosen language of the user gets saved, so it stays the same after restarting the application.
---------------------------------------------------
## HCI:

* Keyboard shortcuts  
  1. F1: Create a new note  
  2. F2: Focus on the collections combobox  
  3. ESC: Focus on the searchbar  
* Flow  
  1. When a search is followed by pressing enter the listview will be selected.  
  2. The arrow keys move the cursor through the listview, when the listview is selected.  
  3. When a note is selected and enter is pressed, the titlebox of that note will be selected.  
  4. When a title edit is followed by pressing enter the textbox will be selected.  
  5. While the collections combobox is selected the arrow keys move the cursor and when “Edit collections…” is selected the edit collection window will pop up.  
  6. In the edit collections window every available button/textfield/listview can be reached via tab and the arrow keys move the cursor in the listview.

## Some warnings
> Do not change the Config.json file, as some functionality of the application relies on its content.

> If a POJO error occurs, delete both the database and the Config.json file. After restarting the server everything should work.
