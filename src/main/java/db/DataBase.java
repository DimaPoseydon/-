package db;

import password.HashPassword;

import java.sql.*;

public final class DataBase {

    private static DataBase dataBase;

    private final String URL = "jdbc:sqlite:" + System.getProperty("user.home") + "/events.db";

    private DataBase(){
        initialize();
    }

    public static synchronized DataBase getInstance(){
        if (dataBase == null){
            dataBase = new DataBase();
        }
        return dataBase;
    }

    public Connection getConnection() throws SQLException{
        // ИСПРАВЛЕНО: здесь было dataBase.URL, из-за чего падало при инициализации
        return DriverManager.getConnection(URL);
    }

    private void initialize(){
        try(Connection connection = getConnection(); Statement statement = connection.createStatement()){

            statement.execute("""
                            CREATE TABLE IF NOT EXISTS users(
                                id INTEGER PRIMARY KEY AUTOINCREMENT,
                                username TEXT UNIQUE NOT NULL,
                                password TEXT NOT NULL,
                                fullName TEXT NOT NULL,
                                email TEXT,
                                role TEXT NOT NULL DEFAULT 'USER'
                            )
            """);

            statement.execute("""
                            CREATE TABLE IF NOT EXISTS events(
                                id INTEGER PRIMARY KEY AUTOINCREMENT,
                                title TEXT NOT NULL,
                                description TEXT,
                                location TEXT NOT NULL,
                                starts_at TEXT NOT NULL,
                                capacity INTEGER NOT NULL,
                                whoAuthor INTEGER REFERENCES users(id)
                            )
            """);

            statement.execute("""
                            CREATE TABLE IF NOT EXISTS registrations(
                                id INTEGER PRIMARY KEY AUTOINCREMENT,
                                users_id INTEGER NOT NULL REFERENCES users(id),
                                event_id INTEGER NOT NULL REFERENCES events(id),
                                created_at TEXT NOT NULL,
                                UNIQUE(users_id, event_id)
                            )
            """);

        } catch (SQLException e){
            e.printStackTrace();
            throw new RuntimeException("Не удалось инициализировать базу данных", e);
        }

        createAdmin();
    }

    private void createAdmin(){
        try(Connection connection = getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")){

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next() && resultSet.getInt(1) == 0){
                try(PreparedStatement ins = connection.prepareStatement("""
                INSERT INTO users(username, password, fullName, email, role)
                VALUES (?,?,?,?,?)
                """)){
                    ins.setString(1, "admin");
                    ins.setString(2, HashPassword.hash("admin123"));
                    ins.setString(3, "Администратор");
                    ins.setString(4, "admin@vladivostok.ru");
                    ins.setString(5, "ADMIN");
                    ins.executeUpdate();
                }
            }
        } catch (SQLException e){
            throw new RuntimeException("Не удалось создать администратора", e);
        }
    }
}