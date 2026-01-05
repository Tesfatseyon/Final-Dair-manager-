package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import model.DiaryRepository;
import service.FileService;
import service.ThemeService;
import util.DialogUtil;

import java.io.IOException;

public class DashboardController {

    @FXML private BorderPane root;
    @FXML private StackPane content;
    @FXML private ToggleButton editorToggle;
    @FXML private ToggleButton browserToggle;
    @FXML private ToggleButton searchToggle;
    @FXML private Button themeToggle;
    @FXML private Label statusLabel;

    // ToggleGroup should be created in code, not placed directly in FXML
    private ToggleGroup navGroup;

    private ThemeService themeService;
    private DiaryRepository repository;
    private final FileService fileService = new FileService();

    private Node editorView;
    private EditorController editorController;

    private Node browserView;
    private BrowserController browserController;

    private Node searchView;
    private SearchController searchController;

    public void setThemeService(ThemeService themeService) {
        this.themeService = themeService;
    }

    @FXML
    public void initialize() {
        try {
            repository = new DiaryRepository();
        } catch (IOException e) {
            DialogUtil.error("Failed to initialize storage", e.getMessage());
        }

        // Create ToggleGroup in code and assign buttons
        navGroup = new ToggleGroup();
        editorToggle.setToggleGroup(navGroup);
        browserToggle.setToggleGroup(navGroup);
        searchToggle.setToggleGroup(navGroup);

        loadViews();
        loadEntries();

        navGroup.selectedToggleProperty().addListener((obs, o, n) -> {
            if (n == editorToggle) {
                setContent(editorView);
            } else if (n == browserToggle) {
                setContent(browserView);
            } else if (n == searchToggle) {
                setContent(searchView);
            }
        });
        editorToggle.setSelected(true);

        themeToggle.setOnAction(e -> {
            String next = themeService.current().equals("light") ? "dark" : "light";
            themeService.apply(next);
        });
    }

    private void loadViews() {
        try {
            FXMLLoader eLoader = new FXMLLoader(getClass().getResource("/fxml/editor.fxml"));
            editorView = eLoader.load();
            editorController = eLoader.getController();
            editorController.init(repository, fileService, this::setStatus);

            FXMLLoader bLoader = new FXMLLoader(getClass().getResource("/fxml/browser.fxml"));
            browserView = bLoader.load();
            browserController = bLoader.getController();
            browserController.init(repository, fileService, this::setStatus, editorController::openEntry);

            FXMLLoader sLoader = new FXMLLoader(getClass().getResource("/fxml/search.fxml"));
            searchView = sLoader.load();
            searchController = sLoader.getController();
            searchController.init(repository, fileService, this::setStatus, editorController::openEntry);
        } catch (IOException ex) {
            DialogUtil.error("Failed to load views", ex.getMessage());
        }
    }

    private void loadEntries() {
        var task = fileService.loadAllAsync(repository);
        task.setOnSucceeded(e -> setStatus("Loaded " + repository.getEntries().size() + " entries"));
        task.setOnFailed(e -> DialogUtil.error("Load failed", task.getException().getMessage()));
        fileService.run(task);
    }

    private void setContent(Node view) {
        content.getChildren().setAll(view);
    }

    public void setStatus(String text) {
        statusLabel.setText(text);
    }
}
