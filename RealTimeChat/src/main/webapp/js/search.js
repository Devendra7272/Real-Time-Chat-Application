/**
 * Handles two independent search boxes:
 *  - #globalSearchInput  (navbar, present on every page) -> searches users
 *  - #messageSearchInput (chat page only)                -> searches messages in the open conversation
 */
document.addEventListener('DOMContentLoaded', function () {
    if (typeof CONTEXT_PATH === 'undefined') return;

    // ===================== Global user search =====================
    const globalInput = document.getElementById('globalSearchInput');
    const globalResults = document.getElementById('globalSearchResults');
    let debounceTimer = null;

    if (globalInput && globalResults) {
        globalInput.addEventListener('input', function () {
            clearTimeout(debounceTimer);
            const keyword = globalInput.value.trim();
            if (keyword.length === 0) {
                globalResults.classList.add('d-none');
                return;
            }
            debounceTimer = setTimeout(function () {
                fetch(CONTEXT_PATH + '/search?mode=users&q=' + encodeURIComponent(keyword))
                    .then(res => res.json())
                    .then(data => {
                        globalResults.innerHTML = '';
                        if (!data.success || data.results.length === 0) {
                            globalResults.innerHTML = '<div class="p-3 text-muted text-center">No users found.</div>';
                        } else {
                            data.results.forEach(u => {
                                const item = document.createElement('a');
                                item.href = CONTEXT_PATH + '/chat?userId=' + u.id;
                                item.className = 'result-item text-decoration-none text-dark';
                                const statusIcon = u.status === 'ONLINE' ? '🟢' : '⚪';
                                item.innerHTML = `<img src="${CONTEXT_PATH}${u.profileImage}" class="chat-avatar-sm">
                                    <div><strong>${u.fullName}</strong><br><small class="text-muted">${statusIcon} ${u.status}</small></div>`;
                                globalResults.appendChild(item);
                            });
                        }
                        globalResults.classList.remove('d-none');
                    });
            }, 300);
        });

        document.addEventListener('click', function (e) {
            if (!globalResults.contains(e.target) && e.target !== globalInput) {
                globalResults.classList.add('d-none');
            }
        });
    }

    // ===================== In-chat message search =====================
    const msgSearchInput = document.getElementById('messageSearchInput');
    if (msgSearchInput && typeof OTHER_USER_ID !== 'undefined') {
        let msgDebounce = null;

        msgSearchInput.addEventListener('input', function () {
            clearTimeout(msgDebounce);
            const keyword = msgSearchInput.value.trim();
            const allRows = document.querySelectorAll('#chatBody .message-row');

            if (keyword.length === 0) {
                allRows.forEach(row => row.style.display = '');
                return;
            }

            msgDebounce = setTimeout(function () {
                fetch(CONTEXT_PATH + '/search?mode=messages&userId=' + OTHER_USER_ID + '&q=' + encodeURIComponent(keyword))
                    .then(res => res.json())
                    .then(data => {
                        if (!data.success) return;
                        const matchingIds = new Set(data.results.map(m => String(m.id)));
                        allRows.forEach(row => {
                            row.style.display = matchingIds.has(row.dataset.messageId) ? '' : 'none';
                        });
                    });
            }, 300);
        });
    }
});
