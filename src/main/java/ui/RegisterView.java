package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import service.AuthService;
import events.App;

public class RegisterView extends VBox {

    private final AuthService authService = new AuthService();

    public RegisterView() {
        setSpacing(15);
        setPadding(new Insets(30));
        setAlignment(Pos.CENTER);

        Label title = new Label("Регистрация");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        TextField usernameField = createField("Логин");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль (мин. 4 символа)");
        passwordField.setMaxWidth(250);

        TextField fullNameField = createField("ФИО");
        TextField emailField = createField("Email");

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        Button registerButton = new Button("Зарегистрироваться");
        registerButton.setMaxWidth(250);

        Button backLink = new Button("Назад ко входу");
        backLink.setStyle("-fx-background-color: transparent; -fx-text-fill: blue; -fx-underline: true; -fx-cursor: hand;");

        registerButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String fullName = fullNameField.getText();
            String email = emailField.getText();

            boolean success = authService.register(username, password, fullName, email);

            if (success) {
                errorLabel.setTextFill(Color.GREEN);
                errorLabel.setText("Успех! Теперь можете войти.");
            } else {
                errorLabel.setTextFill(Color.RED);
                errorLabel.setText("Ошибка. Проверьте поля или логин занят.");
            }
        });

        backLink.setOnAction(e -> App.setRoot(new LoginView()));

        getChildren().addAll(title, usernameField, passwordField, fullNameField, emailField, registerButton, errorLabel, backLink);
    }

    private TextField createField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setMaxWidth(250);
        return tf;
    }
}