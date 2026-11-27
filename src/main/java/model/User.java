package model;

public record User(
    long id,
    String username,
    String password,
    String fullName,
    String email,
    Role role
){
    public boolean isAdmin(){
        return role == Role.ADMIN;
    }

}