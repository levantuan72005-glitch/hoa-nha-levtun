package model;

/** Bình luận dưới một bài viết. */
public class BlogComment {
    private final int id;
    private final int idPost;
    private final String name;
    private final String email;
    private final String content;
    private final String createdAt;

    public BlogComment(int id, int idPost, String name, String email, String content, String createdAt) {
        this.id = id;
        this.idPost = idPost;
        this.name = name;
        this.email = email;
        this.content = content;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getIdPost() { return idPost; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getContent() { return content; }
    public String getCreatedAt() { return createdAt; }
}
