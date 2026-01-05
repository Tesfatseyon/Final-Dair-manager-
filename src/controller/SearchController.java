package controller;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import model.DiaryEntry;
import model.DiaryRepository;
import service.FileService;

import java.util.function.Consumer;

public class SearchController {
    @FXML private TextField searchField;
    @FXML private ListView<DiaryEntry> results;

    private DiaryRepository repo;
    private FileService files;
    private Consumer<String> status;
    private Consumer<DiaryEntry> openEditor;

    public void init(DiaryRepository repo, FileService files, Consumer<String> status, Consumer<DiaryEntry> openEditor) {
        this.repo = repo;
        this.files = files;
        this.status = status;
        this.openEditor = openEditor;

        results.setCellFactory(lv -> new BrowserController.EntryCell());
        results.setOnMouseClicked(e -> {
            DiaryEntry s = results.getSelectionModel().getSelectedItem();
            if (s != null && e.getClickCount() == 2) openEditor.accept(s);
        });

        searchField.textProperty().addListener((obs, o, n) -> runSearch(n));
        runSearch("");
    }

    private void runSearch(String query) {
        var task = files.searchAsync(repo, query);
        task.setOnSucceeded(e -> {
            results.getItems().setAll(task.getValue());
            status.accept("Results: " + task.getValue().size());
        });
        task.setOnFailed(e -> status.accept("Search failed: " + task.getException().getMessage()));
        files.run(task);
    }
}
