package model;

/** Tóm tắt một cuộc trò chuyện của khách hàng, dùng ở danh sách Tin nhắn phía admin. */
public class ChatConversation {
    private final int customerId;
    private final String customerName;
    private final String email;
    private final String phone;
    private final String lastMessage;
    private final String lastTime;
    private final int unread; // số tin khách gửi mà admin chưa đọc

    public ChatConversation(int customerId, String customerName, String email, String phone,
                            String lastMessage, String lastTime, int unread) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.email = email;
        this.phone = phone;
        this.lastMessage = lastMessage;
        this.lastTime = lastTime;
        this.unread = unread;
    }

    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getLastMessage() { return lastMessage; }
    public String getLastTime() { return lastTime; }
    public int getUnread() { return unread; }
}
