package password;

import org.mindrot.jbcrypt.BCrypt;

public class HashPassword {

    private HashPassword(){};

    public static String hash(String password){
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static boolean checkPassword(String password, String passwordInHash){
        if (passwordInHash == null || passwordInHash.isEmpty())
            return false;

        try {
            return BCrypt.checkpw(password, passwordInHash);
        } catch (IllegalArgumentException e){
            return false;
        }
    }
}
