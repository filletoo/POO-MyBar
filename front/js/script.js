const API_BASE_URL = "http://localhost:8080";

async function apiRequest(endpoint, method = "GET", body = null) {
    const options = {
        method,
        headers: {
            "Content-Type": "application/json"
        }
    };

    if (body) {
        options.body = JSON.stringify(body);
    }

    try {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, options);
        
        // Tenta ler o corpo como texto primeiro para evitar erro em respostas vazias (204 No Content)
        const text = await response.text();
        const data = text ? JSON.parse(text) : null;

        if (!response.ok) {
            // Extrai mensagem de erro personalizada do Spring Boot ou fallback genérico
            const errorMsg = (data && (data.mensagem || data.detail || data.message || data.erro || data.error)) || `Erro HTTP ${response.status}`;
            throw new Error(errorMsg);
        }

        return data;
    } catch (error) {
        mostrarAlerta(error.message, "danger");
        throw error;
    }
}

const api = {
    get: (endpoint) => apiRequest(endpoint, "GET"),
    post: (endpoint, body) => apiRequest(endpoint, "POST", body),
    put: (endpoint, body) => apiRequest(endpoint, "PUT", body),
    delete: (endpoint, body = null) => apiRequest(endpoint, "DELETE", body)
};