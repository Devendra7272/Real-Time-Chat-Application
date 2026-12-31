/**
 * Core chat page logic: sending/receiving messages over the shared
 * WebSocket (see typing.js -> ChatSocket), auto-scroll, edit/delete,
 * emoji picker, and file attachments.
 */
document.addEventListener('DOMContentLoaded', function () {
    if (typeof CURRENT_USER_ID === 'undefined') return;

    const chatBody = document.getElementById('chatBody');
    const messageInput = document.getElementById('messageInput');
    const sendBtn = document.getElementById('sendBtn');
    const attachBtn = document.getElementById('attachBtn');
    const fileInput = document.getElementById('fileInput');
    const emojiBtn = document.getElementById('emojiBtn');
    const emojiPicker = document.getElementById('emojiPicker');

    let pendingFilePath = null;
    let pendingFileLabel = null;

    scrollToBottom();

    // ===================== Sending =====================

    function sendMessage() {
        const text = messageInput.value.trim();
        if (!text && !pendingFilePath) return;

        ChatSocket.send({
            type: 'message',
            senderId: CURRENT_USER_ID,
            receiverId: OTHER_USER_ID,
            text: text || null,
            filePath: pendingFilePath
        });

        messageInput.value = '';
        pendingFilePath = null;
        pendingFileLabel = null;
    }

    sendBtn.addEventListener('click', sendMessage);
    messageInput.addEventListener('keydown', function (e) {
        if (e.key === 'Enter') {
            e.preventDefault();
            sendMessage();
        }
    });

    // ===================== Receiving =====================

    ChatSocket.onMessage(function (data) {
        if (data.type === 'edit') {
            const row = chatBody.querySelector(`.message-row[data-message-id="${data.messageId}"]`);
            if (!row) return;
            row.querySelector('.message-text').textContent = data.text;
            const meta = row.querySelector('.message-meta');
            if (meta && !meta.querySelector('.edited-tag')) {
                const tag = document.createElement('span');
                tag.className = 'edited-tag';
                tag.textContent = 'edited';
                meta.insertBefore(tag, meta.firstChild);
            }
            return;
        }

        if (data.type === 'delete') {
            const row = chatBody.querySelector(`.message-row[data-message-id="${data.messageId}"]`);
            if (row) row.remove();
            return;
        }

        if (data.type !== 'message') return;
        // only render messages belonging to this open conversation
        const belongsHere =
            (data.senderId === CURRENT_USER_ID && data.receiverId === OTHER_USER_ID) ||
            (data.senderId === OTHER_USER_ID && data.receiverId === CURRENT_USER_ID);
        if (!belongsHere) return;

        appendMessage(data);
        scrollToBottom();

        if (data.senderId === OTHER_USER_ID) {
            playNotificationSound();
            ChatSocket.send({ type: 'read', senderId: CURRENT_USER_ID, receiverId: OTHER_USER_ID });
        }
    });

    function appendMessage(data) {
        const row = document.createElement('div');
        row.className = 'message-row ' + (data.senderId === CURRENT_USER_ID ? 'sent' : 'received');
        row.dataset.messageId = data.id;

        const time = new Date(data.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

        let attachmentHtml = '';
        if (data.filePath) {
            attachmentHtml = `<a href="${CONTEXT_PATH}${data.filePath}" target="_blank" class="d-block mb-1 file-attachment">
                <i class="fa-solid fa-paperclip me-1"></i>Attachment</a>`;
        }

        let actionsHtml = '';
        if (data.senderId === CURRENT_USER_ID) {
            actionsHtml = `<span class="msg-actions ms-2">
                <i class="fa-solid fa-pen edit-msg-btn" title="Edit"></i>
                <i class="fa-solid fa-trash delete-msg-btn" title="Delete"></i>
            </span>`;
        }

        row.innerHTML = `
            <div class="message-bubble">
                ${attachmentHtml}
                <span class="message-text"></span>
                <div class="message-meta">
                    <span class="message-time">${time}</span>
                    ${actionsHtml}
                </div>
            </div>`;

        row.querySelector('.message-text').textContent = data.text || '';
        chatBody.appendChild(row);
    }

    function scrollToBottom() {
        chatBody.scrollTop = chatBody.scrollHeight;
    }

    function playNotificationSound() {
        try {
            const audio = new Audio(CONTEXT_PATH + '/sounds/notify.mp3');
            audio.volume = 0.5;
            audio.play().catch(() => {});
        } catch (e) {
            // sound is optional; ignore playback errors
        }
    }

    // ===================== Edit / Delete (event delegation) =====================

    chatBody.addEventListener('click', function (e) {
        const row = e.target.closest('.message-row');
        if (!row) return;
        const messageId = row.dataset.messageId;

        if (e.target.classList.contains('edit-msg-btn')) {
            const textEl = row.querySelector('.message-text');
            const newText = prompt('Edit your message:', textEl.textContent);
            if (newText === null || newText.trim() === '') return;

            fetch(CONTEXT_PATH + '/message', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: `action=edit&messageId=${encodeURIComponent(messageId)}&text=${encodeURIComponent(newText.trim())}`
            })
                .then(res => res.json())
                .then(result => {
                    if (result.success) {
                        textEl.textContent = newText.trim();
                        const meta = row.querySelector('.message-meta');
                        if (!meta.querySelector('.edited-tag')) {
                            const tag = document.createElement('span');
                            tag.className = 'edited-tag';
                            tag.textContent = 'edited';
                            meta.insertBefore(tag, meta.firstChild);
                        }
                    } else {
                        alert(result.error || 'Could not edit message.');
                    }
                });
        }

        if (e.target.classList.contains('delete-msg-btn')) {
            if (!confirm('Delete this message?')) return;

            fetch(CONTEXT_PATH + '/message', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: `action=delete&messageId=${encodeURIComponent(messageId)}`
            })
                .then(res => res.json())
                .then(result => {
                    if (result.success) {
                        row.remove();
                    } else {
                        alert(result.error || 'Could not delete message.');
                    }
                });
        }
    });

    // ===================== File Attachment =====================

    attachBtn.addEventListener('click', () => fileInput.click());

    fileInput.addEventListener('change', function () {
        const file = fileInput.files[0];
        if (!file) return;

        const formData = new FormData();
        formData.append('file', file);
        formData.append('type', 'chat');

        fetch(CONTEXT_PATH + '/upload', { method: 'POST', body: formData })
            .then(res => res.json())
            .then(result => {
                if (result.success) {
                    pendingFilePath = result.path;
                    pendingFileLabel = result.fileName;
                    messageInput.placeholder = 'Attached: ' + result.fileName + ' — add a caption and send';
                } else {
                    alert(result.error || 'Upload failed.');
                }
            });

        fileInput.value = '';
    });

    // ===================== Emoji Picker =====================

    const EMOJIS = ['😀', '😂', '😍', '👍', '🙏', '🎉', '😢', '😮', '❤️', '🔥',
                     '😎', '🤔', '😅', '👏', '🙌', '💯', '😴', '🥳', '😡', '🤝'];

    EMOJIS.forEach(emoji => {
        const span = document.createElement('span');
        span.textContent = emoji;
        span.addEventListener('click', function () {
            messageInput.value += emoji;
            messageInput.focus();
        });
        emojiPicker.appendChild(span);
    });

	emojiBtn.addEventListener('click', function (e) {
	    e.stopPropagation();
	    emojiPicker.classList.toggle('d-none');
	});

    document.addEventListener('click', function (e) {
        if (!emojiPicker.contains(e.target) && e.target !== emojiBtn) {
            emojiPicker.classList.add('d-none');
        }
    });
});