package ui;

import events.App;
import events.SessionContext;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public class MainView extends BorderPane {

    public MainView() {
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #ccc; -fx-border-width: 0 0 1 0;");

        Label welcomeLabel = new Label("Добро пожаловать, " + SessionContext.getCurrentUser().fullName() + "!");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Выйти");
        logoutBtn.setOnAction(e -> {
            SessionContext.clear();
            App.setRoot(new LoginView());
        });

        topBar.getChildren().addAll(welcomeLabel, spacer, logoutBtn);

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getTabs().add(new Tab("Все мероприятия", new EventsTab()));
        tabPane.getTabs().add(new Tab("Мои регистрации", new MyRegistrationsTab()));
        if (SessionContext.isAdmin()) {
            tabPane.getTabs().add(new Tab("Управление (Админ)", new AdminEventsTab()));
        }

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null) {
                if (newTab.getContent() instanceof EventsTab) ((EventsTab) newTab.getContent()).refreshData();
                else if (newTab.getContent() instanceof MyRegistrationsTab) ((MyRegistrationsTab) newTab.getContent()).refreshData();
                else if (newTab.getContent() instanceof AdminEventsTab) ((AdminEventsTab) newTab.getContent()).refreshData();
            }
        });

        setTop(topBar);
        setCenter(tabPane);
    }
}