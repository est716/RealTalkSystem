import { ref, computed, Ref } from "vue";

// 舊版模組，現行頁面未引用。舊版先顯示本地訊息再透過原生 WebSocket 送出，現行 STOMP 流程等待廣播。
export function useSendMessage(socket: Ref<any, any>, messageList: Ref<any[], any[]>) {
    const myMessage = ref('');

    const messageModel = computed({
        get: () => myMessage.value,
        set: (value) => myMessage.value = value
    });

    function sendMessage(roomId: any, userId: any) {
        if (myMessage.value.trim() === '') {
            return;
        }

        if (socket.value !== null && socket.value.readyState === WebSocket.OPEN) {
            const jsonString = JSON.stringify({
                roomId: roomId,
                userId: userId,
                context: myMessage.value
            });
            messageList.value.push({ id: crypto.randomUUID(), text: myMessage.value, isMe: true });
            try {
                socket.value.send(jsonString);
            } catch (err) {
                console.error('WebSocket 發送失敗', err);
            }
        }
        myMessage.value = '';
    }
    return {
        messageModel,
        sendMessage
    };
}