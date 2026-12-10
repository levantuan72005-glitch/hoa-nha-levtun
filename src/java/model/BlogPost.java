package model;

import java.util.Arrays;
import java.util.List;

/** Bài viết tin tức của Hoa nhà LevTun. */
public class BlogPost {
    private final int id;
    private final String title;
    private final String slug;
    private final String summary;
    private final String content;
    private final String image;
    private final String tags;
    private final String author;
    private final String createdAt;

    public BlogPost(int id, String title, String slug, String summary, String content,
                    String image, String tags, String author, String createdAt) {
        this.id = id;
        this.title = title;
        this.slug = slug;
        this.summary = summary;
        this.content = content == null ? "" : content;
        this.image = image;
        this.tags = tags == null ? "" : tags;
        this.author = author;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getSlug() { return slug; }
    public String getSummary() { return summary; }
    public String getContent() { return content; }
    public String getImage() { return image; }
    public String getTags() { return tags; }
    public String getAuthor() { return author; }
    public String getCreatedAt() { return createdAt; }

    public List<String> getParagraphs() {
        return Arrays.stream(content.split("\\R\\s*\\R"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public List<String> getTagList() {
        if (tags.isBlank()) return List.of();
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
