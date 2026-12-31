/**
 * Polls the /notifications endpoint periodically to update the bell badge
 * with the current unread count, and links each notification to the
 * relevant conversation.
 */
document.addEventListener('DOMContentLoaded', function () {
    const bell = document.getElementById('notificationBell');
    const badge = document.getElementById('notificationBadge');
    if (!bell || !badge || typeof CONTEXT_PATH === 'undefined') return;

    function refreshNotifications() {
        fetch(CONTEXT_PATH + '/notifications')
            .then(res => res.json())
            .then(data => {
                if (!data.success) return;
                if (data.count > 0) {
                    badge.textContent = data.count;
                    badge.classList.remove('d-none');
                } else {
                    badge.classList.add('d-none');
                }
                renderDropdown(data.notifications);
            })
            .catch(() => {});
    }

    function renderDropdown(notifications) {
        let dropdown = document.getElementById('notificationDropdownList');
        if (!dropdown) {
            dropdown = document.createElement('div');
            dropdown.id = 'notificationDropdownList';
            dropdown.className = 'search-results-dropdown d-none';
            document.body.appendChild(dropdown);
        }

        dropdown.innerHTML = '';
        if (notifications.length === 0) {
            dropdown.innerHTML = '<div class="p-3 text-muted text-center">No new notifications.</div>';
        } else {
            notifications.forEach(n => {
                const item = document.createElement('a');
                item.href = CONTEXT_PATH + '/chat?userId=' + n.senderId;
                item.className = 'result-item text-decoration-none text-dark';
                item.innerHTML = `<i class="fa-solid fa-message text-success"></i>
                    <div><strong>${n.senderName}</strong><br><small class="text-muted">sent you a new message</small></div>`;
                dropdown.appendChild(item);
            });
        }

        bell.onclick = function (e) {
            e.preventDefault();
            const rect = bell.getBoundingClientRect();
            dropdown.style.top = (rect.bottom + window.scrollY + 8) + 'px';
            dropdown.style.right = (window.innerWidth - rect.right) + 'px';
            dropdown.classList.toggle('d-none');
        };
    }

    refreshNotifications();
    setInterval(refreshNotifications, 8000);
});
