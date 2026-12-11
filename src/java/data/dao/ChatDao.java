package data.dao;

import java.util.List;
import model.ChatConversation;
import model.ChatMessage;

/** Chat hỗ trợ trực tiếp giữa khách hàng đã đăng ký và admin (bảng chat_messages). */
public interface ChatDao {

    /** Tin nhắn của một khách có id lớn hơn afterId (afterId = 0 để lấy toàn bộ lịch sử). */
    List<ChatMessage> findByCustomer(int customerId, int afterId);

    /** Lưu một tin nhắn. customerId = chủ cuộc trò chuyện, senderId = người gửi (khách hoặc admin). */
    boolean insert(int customerId, int senderId, String message);

    /** Số tin admin gửi mà khách chưa đọc. */
    int countUnreadForCustomer(int customerId);

    /** Đánh dấu đã đọc các tin admin gửi cho khách này. */
    void markReadForCustomer(int customerId);

    /** Đánh dấu đã đọc các tin khách này gửi cho admin. */
    void markReadForAdmin(int customerId);

    /** Danh sách khách đã từng nhắn tin, mới nhất lên đầu, kèm tin cuối và số tin chưa đọc. */
    List<ChatConversation> findConversations();
}
