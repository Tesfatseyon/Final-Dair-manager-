package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;
import javafx.scene.web.HTMLEditor;
import model.DiaryEntry;
import model.DiaryRepository;
import service.FileService;
import util.DialogUtil;

import java.util.Optional;
import java.util.function.Consumer;

public class EditorController {
    @FXML private HTMLEditor htmlEditor;
    @FXML private Button newBtn;
    @FXML private Button saveBtn;

    private DiaryRepository repo;
    private FileService files;
    private Consumer<String> status;
    private DiaryEntry current;

    public void init(DiaryRepository repo, FileService files, Consumer<String> status) {
        this.repo = repo;
        this.files = files;
        this.status = status;

        newBtn.setOnAction(e -> newEntry());
        saveBtn.setOnAction(e -> saveCurrent());
    }

    public void openEntry(DiaryEntry entry) {
        current = entry;
        htmlEditor.setHtmlText(entry.getHtmlContent());
        status.accept("Editing: " + entry.getTitle());
    }

    private void newEntry() {
        TextInputDialog d = new TextInputDialog("Untitled");
        d.setHeaderText("New Entry Title");
        Optional<String> res = d.showAndWait();
        if (res.isEmpty()) return;

        var task = files.createAsync(repo, res.get());
        task.setOnSucceeded(e -> {
            openEntry(task.getValue());
            status.accept("Created new entry");
        });
        task.setOnFailed(e -> DialogUtil.error("Create failed", task.getException().getMessage()));
        files.run(task);
    }

    private void saveCurrent() {
        if (current == null) {
            DialogUtil.info("No entry open", "Create or open an entry first.");
            return;
        }
        current.setHtmlContent(htmlEditor.getHtmlText());
        var task = files.saveAsync(repo, current);
        task.setOnSucceeded(e -> Platform.runLater(() -> status.accept("Saved")));
        task.setOnFailed(e -> DialogUtil.error("Save failed", task.getException().getMessage()));
        files.run(task);
    }
}
