import { Ref } from "vue";

// 舊版模組，現行頁面未引用。讀取舊版巢狀紀錄並產生本地 ID，現行介面沿用伺服器的訊息 ID。
export function useGetMessageList() {
    function addMessageList(messageList: Ref<any[], any[]>, messageBody: any, userId: string) {
        const message = messageBody.record.chartRecord;
        for (let i = 0; i < message.length; i++) {
            const isMe = message[i].userId === userId;
            messageList.value.push({ id: crypto.randomUUID(), text: message[i].context, isMe: isMe });
        }
    }
    return {
        addMessageList
    };
}
