package ui;

import events.App;
import events.SessionContext;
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
import model.User;
import service.AuthService;

public class LoginView extends VBox {

    private final AuthService authService = new AuthService();

    public LoginView() {
        setSpacing(15);
        setPadding(new Insets(50));
        setAlignment(Pos.CENTER);

        Label title = new Label("Вход в систему");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Логин");
        usernameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль");
        passwordField.setMaxWidth(250);

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        Button loginButton = new Button("Войти");
        loginButton.setMaxWidth(250);

        Button registerLink = new Button("Нет аккаунта? Зарегистрироваться");
        registerLink.setStyle("-fx-background-color: transparent; -fx-text-fill: blue; -fx-underline: true; -fx-cursor: hand;");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            User user = authService.login(username, password);

            if (user != null) {
                SessionContext.setCurrentUser(user);
                System.out.println("Успешный вход: " + user.fullName());

                App.setRoot(new MainView());

            } else {
                errorLabel.setTextFill(Color.RED);
                errorLabel.setText("Неверный логин или пароль");
            }
        });

        registerLink.setOnAction(e -> {
            App.setRoot(new RegisterView());
        });

        getChildren().addAll(title, usernameField, passwordField, loginButton, errorLabel, registerLink);
    }
}