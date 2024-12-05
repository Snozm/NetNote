package client;

import client.utils.NoteServerUtils;
import com.vladsch.flexmark.ext.autolink.AutolinkExtension;
import com.vladsch.flexmark.ext.emoji.EmojiExtension;
import com.vladsch.flexmark.ext.footnotes.FootnoteExtension;
import com.vladsch.flexmark.ext.gfm.strikethrough.StrikethroughExtension;
import com.vladsch.flexmark.ext.gfm.tasklist.TaskListExtension;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.ext.typographic.TypographicExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.data.MutableDataSet;
import commons.Note;
import jakarta.ws.rs.WebApplicationException;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Arrays;
import java.util.Scanner;
public class SampleMarkdownScene extends Application {

    private final NoteServerUtils noteServerUtils = new NoteServerUtils();

    @FXML
    public TextArea textBox;
    @FXML
    public WebView renderBox;

    final MutableDataSet options = new MutableDataSet().set(Parser.EXTENSIONS, Arrays.asList(
            AutolinkExtension.create(),
            EmojiExtension.create(),
            FootnoteExtension.create(),
            StrikethroughExtension.create(),
            TablesExtension.create(),
            TaskListExtension.create(),
            TypographicExtension.create()));

    final Parser parser = Parser.builder(options).build();
    final HtmlRenderer renderer = HtmlRenderer.builder(options).build();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception{
        var fxml = new FXMLLoader();
        fxml.setLocation(getLocation("client/SampleMarkdownScene.fxml"));
        var scene = new Scene(fxml.load());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private static URL getLocation(String path){
        return SampleMarkdownScene.class.getClassLoader().getResource(path);
    }

    public void addNote() {
        try {
            noteServerUtils.addNote(getNote());
        } catch (WebApplicationException e) {

            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public void deleteNote() {
        try {
            noteServerUtils.deleteNote(getTitle());
        } catch (WebApplicationException e) {
            var alert = new Alert(Alert.AlertType.ERROR);
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public Note getNote() {
        var title = this.getTitle();
        var text = textBox.getText();
        return new Note(title, text);
    }

    public String getTitle() {
        Scanner scanner = new Scanner(textBox.getText());
        scanner.useDelimiter("\n");
        return scanner.next();
    }

    public void updateRender(){
        String outputHtml = renderer.render(parser.parse("# " + textBox.getText()));
        renderBox.getEngine().loadContent(outputHtml);
    }
}