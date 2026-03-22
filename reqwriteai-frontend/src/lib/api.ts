export const BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api/v1';

/**
 * Merkezi API İstek Yöneticisi
 * - Otomatik token (JWT) ekler.
 * - Ortak hata yönetimini (try/catch) merkezileştirir.
 */
export async function apiRequest<T>(endpoint: string, options: RequestInit = {}): Promise<T> {
  const token = typeof window !== 'undefined' ? localStorage.getItem('access_token') : null;
  
  const headers = new Headers(options.headers);
  if (!headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  try {
    const response = await fetch(`${BASE_URL}${endpoint}`, {
      ...options,
      headers,
    });

    if (!response.ok) {
      // 401 hatası (Token süresi dolmuş veya geçersiz)
      if (response.status === 401 && typeof window !== 'undefined') {
        localStorage.removeItem('access_token');
        window.location.href = '/login';
      }
      
      const errorData = await response.json().catch(() => ({}));
      throw new Error(errorData.message || `API Hatası: ${response.status}`);
    }

    return await response.json() as T;
  } catch (error) {
    console.error('API İsteği başarısız oldu:', error);
    throw error;
  }
}

// ─────────────────────────────────────────────────────────────
// Auth Endpoints
// ─────────────────────────────────────────────────────────────

export const AuthService = {
  login: async (data: any) => {
    return apiRequest<{ token: string, user: any }>('/auth/login', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },
  
  register: async (data: any) => {
    return apiRequest<{ token: string, user: any }>('/auth/register', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },
  
  logout: () => {
    if (typeof window !== 'undefined') {
      localStorage.removeItem('access_token');
      window.location.href = '/login';
    }
  }
};
