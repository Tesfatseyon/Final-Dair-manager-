package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import model.DiaryEntry;
import model.DiaryRepository;
import service.FileService;
import util.DialogUtil;

import java.util.function.Consumer;

public class BrowserController {
    @FXML private ListView<DiaryEntry> listView;
    @FXML private Button deleteBtn;
    @FXML private Button renameBtn;
    @FXML private Button openBtn;

    private DiaryRepository repo;
    private FileService files;
    private Consumer<String> status;
    private Consumer<DiaryEntry> openEditor;

    public void init(DiaryRepository repo, FileService files, Consumer<String> status, Consumer<DiaryEntry> openEditor) {
        this.repo = repo;
        this.files = files;
        this.status = status;
        this.openEditor = openEditor;

        listView.setItems(repo.getEntries());
        listView.setCellFactory(lv -> new EntryCell());

        openBtn.setOnAction(e -> openSelected());
        renameBtn.setOnAction(e -> renameSelected());
        deleteBtn.setOnAction(e -> deleteSelected());

        listView.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) openSelected();
        });
    }

    private DiaryEntry selected() { return listView.getSelectionModel().getSelectedItem(); }

    private void openSelected() {
        DiaryEntry s = selected();
        if (s != null) openEditor.accept(s);
    }

    private void renameSelected() {
        DiaryEntry s = selected();
        if (s == null) return;
        TextInputDialog d = new TextInputDialog(s.getTitle());
        d.setHeaderText("Rename Entry");
        d.setContentText("New title:");
        var res = d.showAndWait();
        if (res.isEmpty()) return;
        try {
            repo.rename(s, res.get());
            listView.refresh();
            status.accept("Renamed");
        } catch (Exception ex) {
            DialogUtil.error("Rename failed", ex.getMessage());
        }
    }

    private void deleteSelected() {
        DiaryEntry s = selected();
        if (s == null) return;
        if (!DialogUtil.confirm("Delete Entry", "Are you sure you want to delete \"" + s.getTitle() + "\"?")) return;

        var task = files.deleteAsync(repo, s);
        task.setOnSucceeded(e -> Platform.runLater(() -> status.accept("Deleted")));
        task.setOnFailed(e -> DialogUtil.error("Delete failed", task.getException().getMessage()));
        files.run(task);
    }

    static class EntryCell extends ListCell<DiaryEntry> {
        private final Label title = new Label();
        private final Label updated = new Label();
        private final HBox box = new HBox(10, title, updated);

        @Override
        protected void updateItem(DiaryEntry item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
            } else {
                title.setText(item.getTitle());
                updated.setText(" • Updated: " + item.getUpdatedAt());
                setGraphic(box);
            }
        }
    }
}
