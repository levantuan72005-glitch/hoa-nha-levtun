// Khung chat nổi cho admin: chấm đỏ + số tin chưa đọc, danh sách từng khách,
// bấm vào khách để trả lời trực tiếp. Tự cập nhật mỗi 3 giây, không tải lại trang.
// Mọi nội dung tin nhắn/tên khách đều đưa vào DOM bằng textContent (chống XSS).
(function () {
    'use strict';
    var panel = document.getElementById('fsAdminChatPanel');
    var btn = document.getElementById('fsAdminChatBtn');
    if (!panel || !btn) return;
    var ctx = panel.getAttribute('data-ctx') || '';
    var dot = document.getElementById('fsAdminChatDot');
    var badge = document.getElementById('fsAdminChatBadge');
    var menuDot = document.getElementById('adminChatMenuDot');
    var listBox = document.getElementById('fsAdminChatList');
    var threadBox = document.getElementById('fsAdminChatThread');
    var messagesBox = document.getElementById('fsAdminChatMessages');
    var title = document.getElementById('fsAdminChatTitle');
    var subtitle = document.getElementById('fsAdminChatSubtitle');
    var backBtn = document.getElementById('fsAdminChatBack');
    var form = document.getElementById('fsAdminChatForm');
    var input = document.getElementById('fsAdminChatInput');

    var open = false;
    var currentCustomerId = 0;
    var currentName = '';
    var lastId = 0;
    var loadingList = false;
    var loadingThread = false;

    function setBadge(totalUnread) {
        var has = totalUnread > 0;
        if (dot) dot.hidden = !has;
        if (badge) {
            badge.hidden = !has;
            badge.textContent = totalUnread > 99 ? '99+' : String(totalUnread);
        }
        if (menuDot) menuDot.hidden = !has;
    }

    function renderList(conversations) {
        listBox.textContent = '';
        if (!conversations.length) {
            var hint = document.createElement('p');
            hint.className = 'fs-adminchat-hint';
            hint.textContent = 'Chưa có khách nào nhắn tin. Khách nhắn ở nút ChatBot & shop sẽ hiện tại đây.';
            listBox.appendChild(hint);
            return;
        }
        conversations.forEach(function (c) {
            var item = document.createElement('button');
            item.type = 'button';
            item.className = 'fs-adminchat-conv' + (c.unread > 0 ? ' unread' : '');

            var main = document.createElement('span');
            main.className = 'fs-adminchat-conv-main';
            var nameRow = document.createElement('span');
            nameRow.className = 'fs-adminchat-conv-name';
            if (c.unread > 0) {
                var redDot = document.createElement('span');
                redDot.className = 'fs-adminchat-unread-dot';
                redDot.setAttribute('aria-label', 'Có tin chưa đọc');
                nameRow.appendChild(redDot);
            }
            var name = document.createElement('span');
            name.textContent = c.name || ('Khách #' + c.customerId);
            nameRow.appendChild(name);
            var snippet = document.createElement('span');
            snippet.className = 'fs-adminchat-conv-snippet';
            snippet.textContent = c.lastMessage || '';
            main.appendChild(nameRow);
            main.appendChild(snippet);

            var side = document.createElement('span');
            side.className = 'fs-adminchat-conv-side';
            var time = document.createElement('span');
            time.className = 'fs-adminchat-conv-time';
            time.textContent = c.lastTime || '';
            side.appendChild(time);
            if (c.unread > 0) {
                var count = document.createElement('span');
                count.className = 'fs-adminchat-conv-count';
                count.textContent = c.unread > 99 ? '99+' : String(c.unread);
                side.appendChild(count);
            }

            item.appendChild(main);
            item.appendChild(side);
            item.addEventListener('click', function () {
                openThread(c.customerId, c.name || ('Khách #' + c.customerId));
            });
            listBox.appendChild(item);
        });
    }

    function loadList() {
        if (loadingList) return;
        loadingList = true;
        fetch(ctx + '/admin/chat/conversations', { headers: { 'Accept': 'application/json' } })
            .then(function (r) { return r.json(); })
            .then(function (data) {
                if (!data || !data.ok) return;
                setBadge(data.totalUnread || 0);
                if (open && !currentCustomerId) renderList(data.conversations || []);
            })
            .catch(function () { /* lần poll sau thử lại */ })
            .then(function () { loadingList = false; });
    }

    function scrollBottom() {
        messagesBox.scrollTop = messagesBox.scrollHeight;
    }

    function renderMessages(messages) {
        (messages || []).forEach(function (m) {
            if (m.id <= lastId) return; // chống trùng khi poll và gửi tin cùng trả về một tin
            lastId = m.id;
            var row = document.createElement('div');
            row.className = 'fs-adminchat-row' + (m.mine ? ' mine' : '');
            var bubble = document.createElement('div');
            bubble.className = 'fs-adminchat-bubble';
            var text = document.createElement('span');
            text.textContent = m.message || '';
            var time = document.createElement('span');
            time.className = 'fs-adminchat-time';
            time.textContent = m.time || '';
            bubble.appendChild(text);
            bubble.appendChild(time);
            row.appendChild(bubble);
            messagesBox.appendChild(row);
        });
        scrollBottom();
    }

    function loadThread() {
        if (!currentCustomerId || loadingThread) return;
        loadingThread = true;
        fetch(ctx + '/admin/chat/messages?customerId=' + encodeURIComponent(currentCustomerId)
                + '&after=' + lastId, { headers: { 'Accept': 'application/json' } })
            .then(function (r) { return r.json(); })
            .then(function (data) { if (data && data.ok) renderMessages(data.messages); })
            .catch(function () { /* lần poll sau thử lại */ })
            .then(function () { loadingThread = false; });
    }

    function openThread(customerId, name) {
        currentCustomerId = customerId;
        currentName = name;
        lastId = 0;
        messagesBox.textContent = '';
        title.textContent = name;
        subtitle.textContent = 'Đang trả lời khách hàng';
        backBtn.hidden = false;
        listBox.hidden = true;
        threadBox.hidden = false;
        loadThread(); // mở cuộc trò chuyện sẽ đánh dấu đã đọc ở phía máy chủ
        window.setTimeout(loadList, 600); // cập nhật lại chấm đỏ sau khi đã đọc
        input.focus();
    }

    function showList() {
        currentCustomerId = 0;
        currentName = '';
        title.textContent = 'Tin nhắn khách hàng';
        subtitle.textContent = 'Khách nhắn tin sẽ hiện tại đây';
        backBtn.hidden = true;
        threadBox.hidden = true;
        listBox.hidden = false;
        loadList();
    }

    btn.addEventListener('click', function () {
        open = !open;
        panel.hidden = !open;
        btn.setAttribute('aria-expanded', String(open));
        if (open && !currentCustomerId) loadList();
        if (open && currentCustomerId) loadThread();
    });
    document.getElementById('fsAdminChatClose').addEventListener('click', function () {
        open = false;
        panel.hidden = true;
        btn.setAttribute('aria-expanded', 'false');
    });
    backBtn.addEventListener('click', showList);

    form.addEventListener('submit', function (event) {
        event.preventDefault();
        var message = input.value.trim();
        if (!message || !currentCustomerId) return;
        input.value = '';
        var body = new URLSearchParams();
        body.set('customerId', String(currentCustomerId));
        body.set('message', message);
        body.set('after', String(lastId));
        fetch(ctx + '/admin/chat/messages', { method: 'POST', body: body })
            .then(function (r) { return r.json(); })
            .then(function (data) {
                if (data && data.ok) renderMessages(data.messages);
                else input.value = message;
            })
            .catch(function () { input.value = message; });
    });

    loadList();
    window.setInterval(function () {
        loadList();
        if (open && currentCustomerId) loadThread();
    }, 3000);
})();
