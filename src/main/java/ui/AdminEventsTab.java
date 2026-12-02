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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminEventsTab extends VBox {
    private final EventService eventService = new EventService();
    private final TableView<Event> table = new TableView<>();
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public AdminEventsTab() {
        setSpacing(10);
        setPadding(new Insets(10));

        TableColumn<Event, String> titleCol = new TableColumn<>("Название");
        titleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().title()));
        titleCol.setPrefWidth(250);

        TableColumn<Event, String> dateCol = new TableColumn<>("Дата");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().startsAt().format(dateFormat)));
        dateCol.setPrefWidth(150);

        table.getColumns().addAll(titleCol, dateCol);
        table.setPlaceholder(new Label("Мероприятий нет"));
        VBox.setVgrow(table, Priority.ALWAYS);

        Button deleteBtn = new Button("Удалить выбранное");
        deleteBtn.setOnAction(e -> {
            Event selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            if (eventService.deleteEvent(selected.id())) refreshData();
        });

        Button refreshBtn = new Button("Обновить");
        refreshBtn.setOnAction(e -> refreshData());

        HBox buttons = new HBox(10, deleteBtn, refreshBtn);
        VBox form = new VBox(5);
        form.setPadding(new Insets(15, 0, 0, 0));

        TextField titleField = new TextField(); titleField.setPromptText("Название");
        TextField descField = new TextField(); descField.setPromptText("Описание");
        TextField locField = new TextField(); locField.setPromptText("Место");
        TextField dateField = new TextField(); dateField.setPromptText("Дата и время (пример: 15.08.2026 19:00)");
        TextField capField = new TextField(); capField.setPromptText("Количество мест (число)");

        Button createBtn = new Button("Создать мероприятие");
        createBtn.setOnAction(e -> {
            try {
                String title = titleField.getText();
                String loc = locField.getText();
                // Парсим дату в удобном формате
                LocalDateTime date = LocalDateTime.parse(dateField.getText(), dateFormat);
                int cap = Integer.parseInt(capField.getText());

                if (title.isBlank() || loc.isBlank() || cap <= 0) {
                    new Alert(Alert.AlertType.WARNING, "Заполните поля корректно").showAndWait();
                    return;
                }

                Event newEvent = new Event(0, title, descField.getText(), loc, date, cap, SessionContext.getCurrentUser().id());
                if (eventService.createEvent(newEvent)) {
                    new Alert(Alert.AlertType.INFORMATION, "Создано!").showAndWait();
                    titleField.clear(); descField.clear(); locField.clear(); dateField.clear(); capField.clear();
                    refreshData();
                }
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Ошибка формата. Дату укажите так: 15.08.2026 19:00").showAndWait();
            }
        });

        form.getChildren().addAll(new Label("Создание нового мероприятия:"), titleField, descField, locField, dateField, capField, createBtn);
        getChildren().addAll(table, buttons, form);
        refreshData();
    }

    public void refreshData() {
        List<Event> events = eventService.getAllEvents();
        table.setItems(FXCollections.observableArrayList(events));
    }
}