package ui;

import events.SessionContext;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Event;
import service.EventService;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class EventsTab extends VBox {
    private final EventService eventService = new EventService();
    private final TableView<Event> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final TextField locationField = new TextField();
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public EventsTab() {
        setSpacing(10);
        setPadding(new Insets(10));

        HBox filterBox = new HBox(10);
        searchField.setPromptText("Название...");
        locationField.setPromptText("Место...");
        Button searchBtn = new Button("Найти");
        searchBtn.setOnAction(e -> refreshData());
        filterBox.getChildren().addAll(searchField, locationField, searchBtn);

        TableColumn<Event, String> titleCol = new TableColumn<>("Название");
        titleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().title()));
        titleCol.setPrefWidth(200);

        TableColumn<Event, String> locCol = new TableColumn<>("Место");
        locCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().location()));
        locCol.setPrefWidth(150);

        TableColumn<Event, String> dateCol = new TableColumn<>("Дата и время");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().startsAt().format(dateFormat)));
        dateCol.setPrefWidth(150);

        TableColumn<Event, String> capCol = new TableColumn<>("Мест");
        capCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().capacity())));
        capCol.setPrefWidth(60);

        table.getColumns().addAll(titleCol, locCol, dateCol, capCol);
        table.setPlaceholder(new Label("Ничего не найдено"));
        VBox.setVgrow(table, Priority.ALWAYS);

        Button registerBtn = new Button("Зарегистрироваться на выбранное");
        registerBtn.setOnAction(e -> {
            Event selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Выберите мероприятие!").showAndWait();
                return;
            }
            String result = eventService.registerToEvent(SessionContext.getCurrentUser().id(), selected.id());
            new Alert(result.equals("Успешно!") ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR, result).showAndWait();
            refreshData();
        });

        getChildren().addAll(filterBox, table, registerBtn);
        refreshData();
    }

    public void refreshData() {
        List<Event> events = eventService.getFilteredEvents(searchField.getText(), locationField.getText());
        table.setItems(FXCollections.observableArrayList(events));
    }
}