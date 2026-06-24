const API_BASE = import.meta.env.VITE_API_BASE_URL || '';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, options);
  const payload = await response.json().catch(() => null);

  if (!response.ok) {
    throw new Error(payload?.message || `请求失败：HTTP ${response.status}`);
  }

  if (payload && payload.success === false) {
    throw new Error(payload.message || '请求失败');
  }

  return payload;
}

export async function uploadDocument(file) {
  const formData = new FormData();
  formData.append('file', file);

  return request('/api/documents/upload', {
    method: 'POST',
    body: formData
  });
}

export async function importDocumentByPath(path) {
  return request(`/api/documents/import/path?path=${encodeURIComponent(path)}`, {
    method: 'POST'
  });
}

export async function askAgent(question) {
  return request('/api/agent/ask', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ question })
  });
}

export async function getTrace(traceId) {
  return request(`/api/traces/${encodeURIComponent(traceId)}`);
}
