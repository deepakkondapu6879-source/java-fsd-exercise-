const BASE_URL = "http://localhost:8081/api";

async function testAPI() {
    try {
        const usersResponse = await fetch(`${BASE_URL}/users`);
        console.log("Users status:", usersResponse.status);
        console.log("Users:", await usersResponse.json());

        const requestsResponse = await fetch(`${BASE_URL}/requests`);
        console.log("Requests status:", requestsResponse.status);
        console.log("Requests:", await requestsResponse.json());
    } catch (error) {
        console.error("API error:", error.message);
    }
}

testAPI();