// бланк, который точно повторяет структуру JSON - МОДЕЛЬ

package org.example.news.backend.models;

public class LoginResponse {
    public User user;
    public String accessToken;

    public static class User { // nested вложенный класс + он static, чтобы jackson (для десериализации) создал объект класса user быстрее
        public int id;
        public String email;
        public String firstName;
        public String lastName;
        public String avatarPath;
        public String createdAt;
        public String updatedAt;
    }
}