package events;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import ui.LoginView;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("Мероприятия Владивостока");

        Scene scene = new Scene(new Pane(), 800, 600);
        stage.setScene(scene);

        setRoot(new LoginView());

        stage.show();
    }

    public static void setRoot(Pane root) {
        primaryStage.getScene().setRoot(root);
    }

    public static void main(String[] args) {
        launch(args);
    }
}