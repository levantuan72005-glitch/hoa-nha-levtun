package data.impl;

import data.dao.ContentDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import model.BlogComment;
import model.BlogPost;

public class ContentImpl implements ContentDao {

    private static BlogPost mapPost(ResultSet rs) throws SQLException {
        return new BlogPost(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("slug"),
                rs.getString("summary"),
                rs.getString("content"),
                rs.getString("image"),
                rs.getString("tags"),
                rs.getString("author"),
                rs.getString("created_text"));
    }

    @Override
    public List<BlogPost> findPosts(int limit) {
        String sql = "select id, title, slug, summary, content, image, tags, author, "
                + "date_format(created_at, '%d/%m/%Y') as created_text "
                + "from blog_posts order by created_at desc, id desc limit ?";
        List<BlogPost> list = new ArrayList<>();
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, Math.max(1, limit));
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(mapPost(rs));
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }

    @Override
    public BlogPost findPost(int id) {
        String sql = "select id, title, slug, summary, content, image, tags, author, "
                + "date_format(created_at, '%d/%m/%Y') as created_text "
                + "from blog_posts where id=?";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return mapPost(rs);
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return null;
    }

    @Override
    public List<BlogComment> findComments(int idPost) {
        String sql = "select id, id_post, name, email, content, "
                + "date_format(created_at, '%d/%m/%Y %H:%i') as created_text "
                + "from blog_comments where id_post=? order by created_at asc, id asc";
        List<BlogComment> list = new ArrayList<>();
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, idPost);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    list.add(new BlogComment(
                            rs.getInt("id"), rs.getInt("id_post"), rs.getString("name"),
                            rs.getString("email"), rs.getString("content"), rs.getString("created_text")));
                }
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }

    @Override
    public boolean insertComment(int idPost, String name, String email, String content) {
        return insert("insert into blog_comments(id_post, name, email, content) values(?,?,?,?)",
                idPost, name, email, content);
    }

    @Override
    public boolean insertContact(String name, String email, String phone, String content) {
        return insert("insert into contact_messages(name, email, phone, content) values(?,?,?,?)",
                name, email, phone == null || phone.isBlank() ? null : phone.trim(), content);
    }

    @Override
    public int subscribeNewsletter(String email) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "insert into newsletter_subscribers(email) values(?)")) {
            st.setString(1, email.trim().toLowerCase());
            return st.executeUpdate() > 0 ? 1 : -1;
        } catch (SQLIntegrityConstraintViolationException ex) {
            return 0;
        } catch (SQLException ex) {
            log(ex);
            return -1;
        }
    }

    private boolean insert(String sql, Object... params) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                st.setObject(i + 1, params[i]);
            }
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
            return false;
        }
    }

    private static void log(SQLException ex) {
        System.getLogger(ContentImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
