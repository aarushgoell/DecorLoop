const BASE_URL = import.meta.env.VITE_API_BASE_URL;


export async function checkBackendHealth() {

    try {
        const response = await fetch(`${BASE_URL}/health`);

        if (!response.ok){
            throw new Error("Backend is not healthy");
        }
        const data = await response.json();
        console.log("data", data);
        return data;
    } catch (error) {
        console.error("Error checking backend health:", error);
        throw error;
    }


}