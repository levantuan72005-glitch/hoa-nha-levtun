package data.impl;

import data.dao.ChatDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.ChatConversation;
import model.ChatMessage;

public class ChatImpl implements ChatDao {

    private static void log(SQLException ex) {
        System.getLogger(ChatImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }

    @Override
    public List<ChatMessage> findByCustomer(int customerId, int afterId) {
        List<ChatMessage> list = new ArrayList<>();
        String sql = "select id, customer_id, sender_id, message, is_read,"
                + " date_format(created_at, '%d/%m/%Y %H:%i') as created_text"
                + " from chat_messages where customer_id=? and id>? order by id asc limit 500";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, customerId);
            st.setInt(2, Math.max(0, afterId));
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    list.add(new ChatMessage(rs.getInt("id"), rs.getInt("customer_id"),
                            rs.getInt("sender_id"), rs.getString("message"),
                            rs.getInt("is_read") != 0, rs.getString("created_text")));
                }
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }

    @Override
    public boolean insert(int customerId, int senderId, String message) {
        String sql = "insert into chat_messages(customer_id, sender_id, message) values(?,?,?)";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, customerId);
            st.setInt(2, senderId);
            st.setString(3, message);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
            return false;
        }
    }

    @Override
    public int countUnreadForCustomer(int customerId) {
        String sql = "select count(*) from chat_messages"
                + " where customer_id=? and sender_id<>customer_id and is_read=0";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, customerId);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return 0;
    }

    @Override
    public void markReadForCustomer(int customerId) {
        update("update chat_messages set is_read=1"
                + " where customer_id=? and sender_id<>customer_id and is_read=0", customerId);
    }

    @Override
    public void markReadForAdmin(int customerId) {
        update("update chat_messages set is_read=1"
                + " where customer_id=? and sender_id=customer_id and is_read=0", customerId);
    }

    private void update(String sql, int customerId) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, customerId);
            st.executeUpdate();
        } catch (SQLException ex) {
            log(ex);
        }
    }

    @Override
    public List<ChatConversation> findConversations() {
        List<ChatConversation> list = new ArrayList<>();
        String sql = "select u.id, u.name, u.email, u.phone,"
                + " (select message from chat_messages where customer_id=u.id order by id desc limit 1) as last_message,"
                + " (select date_format(created_at, '%d/%m/%Y %H:%i') from chat_messages"
                + "   where customer_id=u.id order by id desc limit 1) as last_time,"
                + " (select count(*) from chat_messages"
                + "   where customer_id=u.id and sender_id=u.id and is_read=0) as unread"
                + " from users u"
                + " where exists (select 1 from chat_messages where customer_id=u.id)"
                + " order by (select max(id) from chat_messages where customer_id=u.id) desc";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                list.add(new ChatConversation(rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("phone"),
                        rs.getString("last_message"), rs.getString("last_time"),
                        rs.getInt("unread")));
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }
}
