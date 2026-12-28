import axios from 'axios';
// 舊版模組，現行頁面未引用。舊版在進房前檢查單一聊天服務，現行大廳直接取得房間清單。
export function useGetServiceResponse() {
    async function getServiceResponse() {
        try {
            const serviceResponse = await axios.get('http://localhost:8080/api/createChartService');
            const serviceStatusObj = serviceResponse.data;
            return serviceStatusObj;
        } catch (error) {
            console.error("Error creating chat service:", error);
            return null;
        }
    }

    return {
        getServiceResponse
    };
}