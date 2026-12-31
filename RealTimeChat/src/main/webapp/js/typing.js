/**
 * Manages the shared WebSocket connection for the chat page and the
 * typing-indicator UX. chat.js registers its own message handler via
 * ChatSocket.onMessage(); this file owns connection setup/reconnect so
 * both typing and chat.js can share a single socket.
 */
const ChatSocket = (function () {
    let socket = null;
    let messageHandlers = [];
    let typingTimeout = null;

    function connect() {
        const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws';
        const url = `${protocol}://${window.location.host}${CONTEXT_PATH}/chatSocket/${CURRENT_USER_ID}`;
        socket = new WebSocket(url);

        socket.onmessage = function (event) {
            const data = JSON.parse(event.data);
            messageHandlers.forEach(handler => handler(data));
        };

        socket.onclose = function () {
            // simple auto-reconnect after a short delay
            setTimeout(connect, 2000);
        };

        socket.onerror = function () {
            socket.close();
        };
    }

    function send(payload) {
        if (socket && socket.readyState === WebSocket.OPEN) {
            socket.send(JSON.stringify(payload));
        }
    }

    function onMessage(handler) {
        messageHandlers.push(handler);
    }

    return { connect, send, onMessage };
})();

document.addEventListener('DOMContentLoaded', function () {
    if (typeof CURRENT_USER_ID === 'undefined') return;

    ChatSocket.connect();

    const messageInput = document.getElementById('messageInput');
    if (!messageInput) return;

    let typingTimer = null;
    let isCurrentlyTyping = false;

    messageInput.addEventListener('input', function () {
        if (!isCurrentlyTyping) {
            isCurrentlyTyping = true;
            ChatSocket.send({ type: 'typing', senderId: CURRENT_USER_ID, receiverId: OTHER_USER_ID, isTyping: true });
        }
        clearTimeout(typingTimer);
        typingTimer = setTimeout(function () {
            isCurrentlyTyping = false;
            ChatSocket.send({ type: 'typing', senderId: CURRENT_USER_ID, receiverId: OTHER_USER_ID, isTyping: false });
        }, 1500);
    });

    ChatSocket.onMessage(function (data) {
        if (data.type === 'typing' && data.senderId === OTHER_USER_ID) {
            const indicator = document.getElementById('typingIndicator');
            const label = document.getElementById('statusLabel');
            if (data.isTyping) {
                indicator.classList.remove('d-none');
                label.classList.add('d-none');
            } else {
                indicator.classList.add('d-none');
                label.classList.remove('d-none');
            }
        }
        if (data.type === 'presence' && data.userId === OTHER_USER_ID) {
            const label = document.getElementById('statusLabel');
            label.textContent = data.status === 'ONLINE' ? '🟢 Online' : '⚪ Offline';
            label.className = data.status === 'ONLINE' ? 'text-success' : 'text-white-50';
        }
    });
});
