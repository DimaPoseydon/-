package ui;

import events.SessionContext;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Event;
import service.EventService;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class MyRegistrationsTab extends VBox {
    private final EventService eventService = new EventService();
    private final TableView<Event> table = new TableView<>();
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public MyRegistrationsTab() {
        setSpacing(10);
        setPadding(new Insets(10));

        TableColumn<Event, String> titleCol = new TableColumn<>("Название");
        titleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().title()));
        titleCol.setPrefWidth(200);

        TableColumn<Event, String> locCol = new TableColumn<>("Место");
        locCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().location()));
        locCol.setPrefWidth(150);

        TableColumn<Event, String> dateCol = new TableColumn<>("Дата и время");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().startsAt().format(dateFormat)));
        dateCol.setPrefWidth(150);

        table.getColumns().addAll(titleCol, locCol, dateCol);
        table.setPlaceholder(new Label("Вы пока никуда не записались"));
        VBox.setVgrow(table, Priority.ALWAYS);

        Button cancelBtn = new Button("Отменить регистрацию");
        cancelBtn.setOnAction(e -> {
            Event selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Выберите мероприятие!").showAndWait();
                return;
            }
            if (eventService.cancelRegistration(SessionContext.getCurrentUser().id(), selected.id())) {
                refreshData();
                new Alert(Alert.AlertType.INFORMATION, "Регистрация отменена").showAndWait();
            }
        });

        getChildren().addAll(table, cancelBtn);
        refreshData();
    }

    public void refreshData() {
        List<Event> events = eventService.getMyEvents(SessionContext.getCurrentUser().id());
        table.setItems(FXCollections.observableArrayList(events));
    }
}