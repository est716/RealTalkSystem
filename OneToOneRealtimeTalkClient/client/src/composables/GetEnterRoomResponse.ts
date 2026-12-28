import { useRouter } from 'vue-router';
import axios from 'axios';
// 舊版模組，現行頁面未引用。舊版以使用者 ID 換取房間 ID，成功後直接替換路由。
export function useGetEnterRoomResponse() {
    const router = useRouter();
    async function getEnterRoomResponse(userId: string) {
        try {
            const enterRoomResponse = await axios.post('http://localhost:8080/api/EnterRoom', { userId: userId });
            const enterRoomStatusObj = enterRoomResponse.data;
            switch (enterRoomStatusObj.status) {
                case "Room error":
                case "User error":
                    console.error("Failed to enter chat room, ", enterRoomStatusObj.message);
                    return null;
                case "success":
                    router.replace({ name: 'ChatRoom', params: { roomId: enterRoomStatusObj.roomId } });
                    break;
            }
            return enterRoomStatusObj;
        } catch (error) {
            console.error("Error entering room:", error);
            return null;
        }
        
    }
    return {
        getEnterRoomResponse
    }

}