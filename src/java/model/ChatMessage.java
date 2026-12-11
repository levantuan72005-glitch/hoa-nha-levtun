package model;

/** Một tin nhắn chat giữa khách hàng (customerId) và shop. senderId = người gửi thực tế. */
public class ChatMessage {
    private final int id;
    private final int customerId;
    private final int senderId;
    private final String message;
    private final boolean read;
    private final String createdAt; // đã định dạng dd/MM/yyyy HH:mm ở tầng DAO

    public ChatMessage(int id, int customerId, int senderId, String message, boolean read, String createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.senderId = senderId;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public int getSenderId() { return senderId; }
    public String getMessage() { return message; }
    public boolean isRead() { return read; }
    public String getCreatedAt() { return createdAt; }
    /** Tin do chính khách gửi (không phải admin trả lời). */
    public boolean isFromCustomer() { return senderId == customerId; }
}
