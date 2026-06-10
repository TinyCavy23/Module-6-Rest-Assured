package org.example.news.backend.models;

public class CommentResponse {
    public int id;
    public String text;
    public int authorId;
    public int postId;
    public Author author;
    public String createdAt;
    public String updatedAt;

    public static class Author {
        public int id;
        public String firstName;
        public String lastName;
        public String email;
        public String avatarPath;
        public String createdAt;
        public String updatedAt;
    }
}
