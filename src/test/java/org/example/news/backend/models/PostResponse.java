package org.example.news.backend.models;

import java.util.List;

public class PostResponse {
    public int id;
    public String title;
    public String text;
    public String coverPath;
    public int authorId;
    public Author author;
    public List<Tag> tags;
    public double rating;
    public int commentsCount;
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

    public static class Tag {
        public int id;
        public String value;
        public String createdAt;
        public String updatedAt;
    }
}
