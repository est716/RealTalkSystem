import axios from 'axios';
// 舊版模組，現行頁面未引用。舊版一次取得房間紀錄，現行分頁介面由聊天室頁面呼叫。
export function useGetMessageBodyResponse() {
    async function getMessageBodyResponse(roomId: string) {
        try {
            const messageBodyResponse = await axios.get(`http://localhost:8080/api/${roomId}`);
            const messageBodyJsonObj = messageBodyResponse.data;
            console.log("messageBodyJsonObj:", messageBodyJsonObj);
            return messageBodyJsonObj;
        } catch (error) {
            console.error("Error getting message body:", error);
            return null;
        }
    }

    return {
        getMessageBodyResponse
    };
}