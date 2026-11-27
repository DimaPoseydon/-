package db;

public final class DataBase {

    private static DataBase instance;

    private final String URL = "jdbc:sqlite:" + System.getProperty("user.home") + "/events.db";

    private DataBase(){
        initialize();
    }
}
