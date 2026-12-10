package data.dao;

import java.util.List;
import model.BlogComment;
import model.BlogPost;

/** Dữ liệu nội dung: bài viết, bình luận, liên hệ và đăng ký nhận tin. */
public interface ContentDao {
    List<BlogPost> findPosts(int limit);

    BlogPost findPost(int id);

    List<BlogComment> findComments(int idPost);

    boolean insertComment(int idPost, String name, String email, String content);

    boolean insertContact(String name, String email, String phone, String content);

    /** @return 1 = đăng ký mới, 0 = email đã đăng ký, -1 = lỗi */
    int subscribeNewsletter(String email);
}
