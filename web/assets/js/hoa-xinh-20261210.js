/* Hoa nhà LevTun - JavaScript thuần cho storefront (không phụ thuộc thư viện).
   Gồm: tìm kiếm overlay, menu mobile, mega menu/dropdown, hero slider,
   carousel sản phẩm, khối sản phẩm nổi bật, thư viện ảnh + biến thể
   ở trang chi tiết, chọn địa chỉ khi thanh toán, toast, lên đầu trang. */
(function () {
    'use strict';

    function qs(selector, root) { return (root || document).querySelector(selector); }
    function qsa(selector, root) {
        return Array.prototype.slice.call((root || document).querySelectorAll(selector));
    }

    /* ---------------- Toast thông báo (flash) ---------------- */
    function initToast() {
        qsa('body > .container > .alert').forEach(function (alert) {
            alert.classList.add('fs-toast');
            var close = document.createElement('button');
            close.type = 'button';
            close.className = 'fs-toast-close';
            close.setAttribute('aria-label', 'Đóng thông báo');
            close.innerHTML = '&times;';
            close.addEventListener('click', function () { dismiss(alert); });
            alert.appendChild(close);
            window.setTimeout(function () { dismiss(alert); }, 4500);
        });
        function dismiss(alert) {
            alert.classList.add('fs-toast-hide');
            window.setTimeout(function () {
                if (alert.parentNode) { alert.parentNode.removeChild(alert); }
            }, 350);
        }
    }

    /* ---------------- Tìm kiếm overlay ---------------- */
    function initSearch() {
        var overlay = qs('#fsSearchOverlay');
        if (!overlay) { return; }
        var input = qs('#fsSearchInput', overlay);
        function open() {
            overlay.classList.add('open');
            overlay.setAttribute('aria-hidden', 'false');
            document.body.classList.add('fs-no-scroll');
            window.setTimeout(function () { if (input) { input.focus(); } }, 90);
        }
        function close() {
            overlay.classList.remove('open');
            overlay.setAttribute('aria-hidden', 'true');
            document.body.classList.remove('fs-no-scroll');
        }
        qsa('[data-search-open]').forEach(function (btn) {
            btn.addEventListener('click', open);
        });
        qsa('[data-search-close]', overlay).forEach(function (btn) {
            btn.addEventListener('click', close);
        });
        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') { close(); }
        });
    }

    /* ---------------- Menu mobile (drawer) ---------------- */
    function initDrawer() {
        var drawer = qs('#fsDrawer');
        var backdrop = qs('#fsDrawerBackdrop');
        if (!drawer) { return; }
        function open() {
            drawer.classList.add('open');
            drawer.setAttribute('aria-hidden', 'false');
            if (backdrop) { backdrop.classList.add('open'); }
            document.body.classList.add('fs-no-scroll');
        }
        function close() {
            drawer.classList.remove('open');
            drawer.setAttribute('aria-hidden', 'true');
            if (backdrop) { backdrop.classList.remove('open'); }
            document.body.classList.remove('fs-no-scroll');
        }
        qsa('[data-drawer-open]').forEach(function (btn) {
            btn.addEventListener('click', open);
        });
        qsa('[data-drawer-close]').forEach(function (btn) {
            btn.addEventListener('click', close);
        });
        if (backdrop) { backdrop.addEventListener('click', close); }
        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') { close(); }
        });
        /* Mở/đóng nhóm con trong drawer */
        qsa('[data-drawer-toggle]', drawer).forEach(function (btn) {
            btn.addEventListener('click', function () {
                var item = btn.closest('.fs-drawer-item');
                if (item) {
                    var expanded = item.classList.toggle('open');
                    btn.setAttribute('aria-expanded', expanded ? 'true' : 'false');
                }
            });
        });
    }

    /* -------- Mega menu / dropdown desktop (click cho cảm ứng) -------- */
    function initDropdowns() {
        var items = qsa('[data-dropdown]');
        if (!items.length) { return; }
        function closeAll(except) {
            items.forEach(function (item) {
                if (item !== except) {
                    item.classList.remove('open');
                    var btn = qs('[data-dropdown-btn]', item);
                    if (btn) { btn.setAttribute('aria-expanded', 'false'); }
                }
            });
        }
        items.forEach(function (item) {
            var btn = qs('[data-dropdown-btn]', item);
            if (!btn) { return; }
            btn.addEventListener('click', function (event) {
                /* Chỉ can thiệp khi không hover được (cảm ứng) hoặc khi
                   panel chưa mở; chuột thường dùng CSS :hover. */
                if (window.matchMedia('(hover: hover)').matches) { return; }
                event.preventDefault();
                var willOpen = !item.classList.contains('open');
                closeAll(item);
                item.classList.toggle('open', willOpen);
                btn.setAttribute('aria-expanded', willOpen ? 'true' : 'false');
            });
        });
        document.addEventListener('click', function (event) {
            if (!event.target.closest('[data-dropdown]')) { closeAll(null); }
        });
        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') { closeAll(null); }
        });
    }

    /* ---------------- Hero slider / banner carousel ---------------- */
    function initHero(root) {
        var track = qs('[data-hero-track]', root);
        if (!track) { return; }
        var slides = qsa('[data-hero-slide]', track);
        if (!slides.length) { return; }
        var dotsWrap = qs('[data-hero-dots]', root);
        var index = 0;
        var timer = null;
        var dots = [];

        if (dotsWrap && slides.length > 1) {
            slides.forEach(function (_, i) {
                var dot = document.createElement('button');
                dot.type = 'button';
                dot.className = 'fs-hero-dot';
                dot.setAttribute('aria-label', 'Ảnh ' + (i + 1));
                dot.addEventListener('click', function () { go(i); restart(); });
                dotsWrap.appendChild(dot);
                dots.push(dot);
            });
        }
        function go(next) {
            index = (next + slides.length) % slides.length;
            track.style.transform = 'translateX(-' + (index * 100) + '%)';
            dots.forEach(function (dot, i) {
                dot.classList.toggle('active', i === index);
            });
        }
        function restart() {
            if (timer) { window.clearInterval(timer); }
            if (slides.length > 1) {
                timer = window.setInterval(function () { go(index + 1); }, 5000);
            }
        }
        var prev = qs('[data-hero-prev]', root);
        var nextBtn = qs('[data-hero-next]', root);
        if (prev) { prev.addEventListener('click', function () { go(index - 1); restart(); }); }
        if (nextBtn) { nextBtn.addEventListener('click', function () { go(index + 1); restart(); }); }
        root.addEventListener('mouseenter', function () {
            if (timer) { window.clearInterval(timer); }
        });
        root.addEventListener('mouseleave', restart);
        /* Vuốt cảm ứng */
        var startX = null;
        root.addEventListener('touchstart', function (event) {
            startX = event.changedTouches[0].clientX;
        }, { passive: true });
        root.addEventListener('touchend', function (event) {
            if (startX === null) { return; }
            var dx = event.changedTouches[0].clientX - startX;
            if (Math.abs(dx) > 40) { go(index + (dx < 0 ? 1 : -1)); restart(); }
            startX = null;
        }, { passive: true });
        go(0);
        restart();
    }

    /* ------------- Carousel sản phẩm (scroll-snap) ------------- */
    function initCarousel(root) {
        var viewport = qs('[data-carousel-viewport]', root);
        if (!viewport) { return; }
        var items = qsa('[data-carousel-item]', viewport);
        var prev = qs('[data-carousel-prev]', root);
        var next = qs('[data-carousel-next]', root);

        function perView() {
            if (window.innerWidth <= 767) { return 2; }
            if (window.innerWidth <= 991) { return 3; }
            return 4;
        }
        function refresh() {
            var fits = items.length <= perView();
            viewport.classList.toggle('is-centered', fits);
            [prev, next].forEach(function (btn) {
                if (btn) { btn.hidden = fits; }
            });
        }
        function step(direction) {
            var item = items[0];
            if (!item) { return; }
            var gap = parseFloat(window.getComputedStyle(viewport).columnGap) || 0;
            var width = (item.getBoundingClientRect().width + gap) * perView();
            viewport.scrollBy({ left: direction * width, behavior: 'smooth' });
        }
        if (prev) { prev.addEventListener('click', function () { step(-1); }); }
        if (next) { next.addEventListener('click', function () { step(1); }); }
        window.addEventListener('resize', refresh);
        refresh();
    }

    /* -------- Khối sản phẩm nổi bật (shop-the-look, 2 slide) -------- */
    function initFeature(root) {
        var slides = qsa('[data-feature-slide]', root);
        if (!slides.length) { return; }
        var dotsWrap = qs('[data-feature-dots]', root);
        var index = 0;
        var timer = null;
        var dots = [];
        if (dotsWrap && slides.length > 1) {
            slides.forEach(function (_, i) {
                var dot = document.createElement('button');
                dot.type = 'button';
                dot.className = 'fs-hero-dot dark';
                dot.setAttribute('aria-label', 'Mẫu hoa ' + (i + 1));
                dot.addEventListener('click', function () { go(i); restart(); });
                dotsWrap.appendChild(dot);
                dots.push(dot);
            });
        }
        function go(next) {
            index = (next + slides.length) % slides.length;
            slides.forEach(function (slide, i) {
                slide.classList.toggle('active', i === index);
            });
            dots.forEach(function (dot, i) {
                dot.classList.toggle('active', i === index);
            });
        }
        function restart() {
            if (timer) { window.clearInterval(timer); }
            if (slides.length > 1) {
                timer = window.setInterval(function () { go(index + 1); }, 5000);
            }
        }
        root.addEventListener('mouseenter', function () {
            if (timer) { window.clearInterval(timer); }
        });
        root.addEventListener('mouseleave', restart);
        go(0);
        restart();
    }

    /* ---------------- Trang chi tiết sản phẩm ---------------- */
    function initDetail() {
        var root = qs('[data-detail]');
        if (!root) { return; }

        /* Thư viện ảnh: chỉ đổi ảnh theo thumbnail, không phóng to khi hover/click */
        var mainImg = qs('[data-gallery-main]', root);
        qsa('[data-gallery-thumb]', root).forEach(function (thumb) {
            thumb.addEventListener('click', function () {
                if (mainImg) { mainImg.src = thumb.getAttribute('data-src'); }
                qsa('[data-gallery-thumb]', root).forEach(function (t) {
                    t.classList.toggle('active', t === thumb);
                });
            });
        });

        /* Số lượng +/- có giới hạn tồn kho */
        var qtyInput = qs('[data-qty-input]', root);
        function clampQty() {
            if (!qtyInput) { return; }
            var max = parseInt(qtyInput.getAttribute('max'), 10);
            var value = parseInt(qtyInput.value, 10);
            if (isNaN(value) || value < 1) { value = 1; }
            if (!isNaN(max) && max > 0 && value > max) { value = max; }
            qtyInput.value = value;
        }
        qsa('[data-qty-minus]', root).forEach(function (btn) {
            btn.addEventListener('click', function () {
                qtyInput.value = (parseInt(qtyInput.value, 10) || 1) - 1;
                clampQty();
            });
        });
        qsa('[data-qty-plus]', root).forEach(function (btn) {
            btn.addEventListener('click', function () {
                qtyInput.value = (parseInt(qtyInput.value, 10) || 1) + 1;
                clampQty();
            });
        });
        if (qtyInput) { qtyInput.addEventListener('change', clampQty); }

        /* Biến thể: cập nhật giá / SKU / tồn kho / nút mua */
        var priceEl = qs('[data-detail-price]', root);
        var oldPriceEl = qs('[data-detail-old-price]', root);
        var saveEl = qs('[data-detail-save]', root);
        var skuEl = qs('[data-detail-sku]', root);
        var stockEl = qs('[data-detail-stock]', root);
        var addBtn = qs('[data-detail-add]', root);

        function applyVariant(radio) {
            if (!radio) { return; }
            var priceText = radio.getAttribute('data-price-text') || '';
            var oldPriceText = radio.getAttribute('data-old-price-text') || '';
            var saveText = radio.getAttribute('data-save-text') || '';
            var sku = radio.getAttribute('data-sku') || '';
            var stock = parseInt(radio.getAttribute('data-stock'), 10);
            if (isNaN(stock)) { stock = 0; }
            if (priceEl && priceText) { priceEl.textContent = priceText; }
            if (oldPriceEl) {
                oldPriceEl.textContent = oldPriceText;
                oldPriceEl.hidden = !oldPriceText;
            }
            if (saveEl) {
                saveEl.textContent = saveText ? ('Tiết kiệm ' + saveText) : '';
                saveEl.hidden = !saveText;
            }
            if (skuEl && sku) { skuEl.textContent = sku; }
            if (stockEl) {
                stockEl.textContent = stock > 0
                    ? ('Còn hàng (' + stock + ' sản phẩm)')
                    : 'Hết hàng';
                stockEl.classList.toggle('is-out', stock <= 0);
            }
            if (qtyInput) {
                qtyInput.setAttribute('max', stock > 0 ? stock : 1);
                clampQty();
            }
            if (addBtn) {
                addBtn.disabled = stock <= 0;
                addBtn.textContent = stock > 0 ? 'Thêm vào giỏ hàng' : 'Hết hàng';
            }
        }
        var radios = qsa('input[name="variantId"]', root);
        radios.forEach(function (radio) {
            radio.addEventListener('change', function () { applyVariant(radio); });
        });
        var checked = qs('input[name="variantId"]:checked', root);
        if (checked) { applyVariant(checked); }
    }

    /* ---------------- Thanh toán: địa chỉ đã lưu ---------------- */
    function initCheckout() {
        var picker = qs('[data-address-picker]');
        if (!picker) { return; }
        var fields = {
            receiver: qs('#checkoutReceiver'),
            phone: qs('#checkoutPhone'),
            address: qs('#checkoutAddress'),
            province: qs('#checkoutProvince')
        };
        function fill(option) {
            if (!option || !option.value) { return; }
            ['receiver', 'phone', 'address', 'province'].forEach(function (key) {
                var value = option.getAttribute('data-' + key);
                if (fields[key] && value) { fields[key].value = value; }
            });
        }
        picker.addEventListener('change', function () {
            fill(picker.options[picker.selectedIndex]);
        });
        /* Nếu form còn trống và có địa chỉ mặc định thì điền sẵn */
        var selected = picker.options[picker.selectedIndex];
        if (selected && selected.value && fields.receiver && !fields.receiver.value) {
            fill(selected);
        }
    }

    /* ---------------- Lên đầu trang ---------------- */
    function initBackTop() {
        var btn = qs('#fsBackTop');
        if (!btn) { return; }
        function onScroll() {
            btn.classList.toggle('show', window.scrollY > 500);
        }
        window.addEventListener('scroll', onScroll, { passive: true });
        onScroll();
        btn.addEventListener('click', function () {
            window.scrollTo({ top: 0, behavior: 'smooth' });
        });
    }

    /* -------- Xác nhận trước khi gửi form có data-confirm -------- */
    function initConfirm() {
        qsa('form[data-confirm]').forEach(function (form) {
            form.addEventListener('submit', function (event) {
                if (!window.confirm(form.getAttribute('data-confirm'))) {
                    event.preventDefault();
                }
            });
        });
    }


    /* ---------------- ChatBot từ khóa + chat với shop ---------------- */
    function initChat() {
        var btn = qs('#fsChatBtn');
        var panel = qs('#fsChatPanel');
        if (!btn || !panel) { return; }
        var ctx = panel.getAttribute('data-ctx') || '';
        var loggedIn = panel.getAttribute('data-logged-in') === 'true';
        var badge = qs('#fsChatBadge');
        var open = false;
        var activeTab = 'bot';

        /* ----- chuyển tab ChatBot / Chat với shop ----- */
        function setTab(name) {
            activeTab = name;
            qsa('[data-chat-tab]', panel).forEach(function (tab) {
                tab.classList.toggle('active', tab.getAttribute('data-chat-tab') === name);
            });
            qsa('[data-chat-pane]', panel).forEach(function (pane) {
                pane.hidden = pane.getAttribute('data-chat-pane') !== name;
            });
            if (name === 'shop' && loggedIn) { loadLive(); }
            var input = qs(name === 'bot' ? '#fsBotInput' : '#fsChatInput', panel);
            if (open && input) { window.setTimeout(function () { input.focus(); }, 60); }
        }
        qsa('[data-chat-tab]', panel).forEach(function (tab) {
            tab.addEventListener('click', function () { setTab(tab.getAttribute('data-chat-tab')); });
        });
        function setOpen(value) {
            open = value;
            panel.hidden = !open;
            btn.setAttribute('aria-expanded', open ? 'true' : 'false');
            if (open) {
                if (activeTab === 'shop') { showUnread(0); }
                setTab(activeTab);
            }
        }
        btn.addEventListener('click', function () { setOpen(!open); });
        qs('#fsChatClose', panel).addEventListener('click', function () { setOpen(false); });

        /* ----- ChatBot theo từ khóa ----- */
        var botBox = qs('#fsBotMessages', panel);
        var botForm = qs('#fsBotForm', panel);
        var botInput = qs('#fsBotInput', panel);
        function botRow(mine, text) {
            var row = document.createElement('div');
            row.className = 'fs-chat-row ' + (mine ? 'mine' : 'theirs');
            var bubble = document.createElement('div');
            bubble.className = 'fs-chat-bubble';
            var span = document.createElement('span');
            span.textContent = text;
            bubble.appendChild(span);
            row.appendChild(bubble);
            botBox.appendChild(row);
            botBox.scrollTop = botBox.scrollHeight;
            return row;
        }
        function botProducts(products) {
            (products || []).forEach(function (prod) {
                var card = document.createElement('a');
                card.className = 'fs-bot-product';
                card.href = prod.url || '#';
                var img = document.createElement('img');
                img.src = prod.image || '';
                img.alt = '';
                img.onerror = function () { img.onerror = null; img.src = ctx + '/assets/images/no-image.png'; };
                var info = document.createElement('span');
                info.className = 'fs-bot-product-info';
                var name = document.createElement('strong');
                name.textContent = prod.name || '';
                var price = document.createElement('span');
                price.textContent = prod.priceText || '';
                var view = document.createElement('small');
                view.textContent = 'Xem chi tiết ›';
                info.appendChild(name);
                info.appendChild(price);
                info.appendChild(view);
                card.appendChild(img);
                card.appendChild(info);
                botBox.appendChild(card);
            });
            botBox.scrollTop = botBox.scrollHeight;
        }
        function askBot(question) {
            var q = (question || '').trim();
            if (!q) { return; }
            botRow(true, q);
            var body = new URLSearchParams();
            body.set('message', q);
            fetch(ctx + '/chatbot', { method: 'POST', body: body, headers: { 'Accept': 'application/json' } })
                .then(function (r) { return r.json(); })
                .then(function (data) {
                    if (data && data.ok) {
                        botRow(false, data.reply || '');
                        botProducts(data.products);
                    } else {
                        botRow(false, 'Xin lỗi, ChatBot đang bận. Bạn thử lại sau hoặc chuyển sang tab Chat với shop nhé.');
                    }
                })
                .catch(function () {
                    botRow(false, 'Xin lỗi, ChatBot đang bận. Bạn thử lại sau hoặc chuyển sang tab Chat với shop nhé.');
                });
        }
        if (botForm) {
            botForm.addEventListener('submit', function (event) {
                event.preventDefault();
                var q = botInput.value;
                botInput.value = '';
                askBot(q);
            });
        }
        qsa('[data-bot-q]', panel).forEach(function (quick) {
            quick.addEventListener('click', function () { askBot(quick.getAttribute('data-bot-q')); });
        });

        /* ----- Chat trực tiếp với shop (khách đã đăng nhập) ----- */
        var box = qs('#fsChatMessages', panel);
        var form = qs('#fsChatForm', panel);
        var input = qs('#fsChatInput', panel);
        var lastId = 0;
        var loading = false;
        function scrollBottom() { if (box) { box.scrollTop = box.scrollHeight; } }
        function render(messages) {
            (messages || []).forEach(function (m) {
                if (m.id <= lastId) { return; }
                lastId = m.id;
                var row = document.createElement('div');
                row.className = 'fs-chat-row ' + (m.mine ? 'mine' : 'theirs');
                var bubble = document.createElement('div');
                bubble.className = 'fs-chat-bubble';
                var text = document.createElement('span');
                text.textContent = m.message;
                var time = document.createElement('span');
                time.className = 'fs-chat-time';
                time.textContent = m.time || '';
                bubble.appendChild(text);
                bubble.appendChild(time);
                row.appendChild(bubble);
                box.appendChild(row);
            });
            if (open && activeTab === 'shop') { scrollBottom(); }
        }
        function showUnread(unread) {
            if (!badge) { return; }
            var n = (open && activeTab === 'shop') ? 0 : (unread || 0);
            badge.textContent = n > 99 ? '99+' : String(n);
            badge.hidden = n <= 0;
        }
        function loadLive() {
            if (!loggedIn || !box || loading) { return; }
            loading = true;
            var mark = open && activeTab === 'shop';
            var url = ctx + '/chat?after=' + lastId + (mark ? '&markRead=1' : '');
            fetch(url, { headers: { 'Accept': 'application/json' } })
                .then(function (r) { return r.json(); })
                .then(function (data) {
                    if (data && data.ok) { render(data.messages); showUnread(data.unread); }
                })
                .catch(function () { })
                .then(function () { loading = false; });
        }
        if (form) {
            form.addEventListener('submit', function (event) {
                event.preventDefault();
                var message = input.value.trim();
                if (!message) { return; }
                input.value = '';
                var body = new URLSearchParams();
                body.set('message', message);
                body.set('after', String(lastId));
                fetch(ctx + '/chat', { method: 'POST', body: body })
                    .then(function (r) { return r.json(); })
                    .then(function (data) {
                        if (data && data.ok) { render(data.messages); showUnread(0); }
                        else { input.value = message; }
                    })
                    .catch(function () { input.value = message; });
            });
            loadLive();
            window.setInterval(loadLive, 3000);
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        initToast();
        initSearch();
        initDrawer();
        initDropdowns();
        qsa('[data-hero]').forEach(initHero);
        qsa('[data-carousel]').forEach(initCarousel);
        qsa('[data-feature]').forEach(initFeature);
        initDetail();
        initCheckout();
        initBackTop();
        initConfirm();
        initChat();
    });
})();
