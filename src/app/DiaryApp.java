package app;

import controller.DashboardController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.ThemeService;

public class DiaryApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
    	System.out.println(getClass().getResource("/fxml/dashboard.fxml"));
    	FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
    	

        Parent root = loader.load();
        Scene scene = new Scene(root, 1100, 700);

        ThemeService themeService = new ThemeService(scene);
        themeService.restore();

        DashboardController controller = loader.getController();
        controller.setThemeService(themeService);

        stage.setTitle("Diary Manager");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
