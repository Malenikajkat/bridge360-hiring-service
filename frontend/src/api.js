const API_BASE = '/api';

class Bridge360API {
  constructor() {
    this.role = 'RECRUITER';
    this.companyId = 1;
  }

  setRole(role, companyId = 1) {
    this.role = role;
    this.companyId = companyId;
  }

  async request(endpoint, options = {}) {
    const headers = {
      'Content-Type': 'application/json',
      'X-Role': this.role,
      'X-Company-Id': this.companyId.toString(),
      ...options.headers,
    };

    const config = {
      headers,
      ...options,
    };

    if (options.body && typeof options.body === 'object') {
      config.body = JSON.stringify(options.body);
    }

    const response = await fetch(`${API_BASE}${endpoint}`, config);
    
    if (!response.ok) {
      const error = await response.json().catch(() => ({ message: 'Request failed' }));
      throw new Error(error.message || `HTTP ${response.status}`);
    }

    const contentType = response.headers.get('content-type');
    if (contentType && contentType.includes('application/json')) {
      return response.json();
    }
    
    return response.text();
  }

  // Companies
  async getCompanies() {
    return this.request('/companies');
  }

  async createCompany(name) {
    return this.request('/companies', {
      method: 'POST',
      body: { name },
    });
  }

  // Vacancies
  async getVacancies() {
    return this.request('/vacancies');
  }

  async getVacancy(id) {
    return this.request(`/vacancies/${id}`);
  }

  async createVacancy(data) {
    return this.request('/vacancies', {
      method: 'POST',
      body: data,
    });
  }

  async closeVacancy(id) {
    return this.request(`/vacancies/${id}/close`, {
      method: 'POST',
      body: {},
    });
  }

  // Candidates
  async getCandidates() {
    return this.request('/candidates');
  }

  async getCandidate(id) {
    return this.request(`/candidates/${id}`);
  }

  async getApplicationsForCandidate(candidateId) {
    return this.request(`/candidates/${candidateId}/applications`);
  }

  async createCandidate(data) {
    return this.request('/candidates', {
      method: 'POST',
      body: data,
    });
  }

  // Matching
  async getMatching(vacancyId) {
    return this.request(`/vacancies/${vacancyId}/matching`);
  }

  // Applications
  async createApplication(data) {
    return this.request('/applications', {
      method: 'POST',
      body: data,
    });
  }

  async getApplications(vacancyId) {
    return this.request(`/vacancies/${vacancyId}/applications`);
  }

  async getApplication(id) {
    return this.request(`/applications/${id}`);
  }

  async getApplicationHistory(id) {
    return this.request(`/applications/${id}/history`);
  }

  async acceptApplication(id) {
    return this.request(`/applications/${id}/decision`, {
      method: 'POST',
      body: { reason: '' },
    });
  }

  async rejectApplication(id, reason) {
    return this.request(`/applications/${id}/decision`, {
      method: 'POST',
      body: { reason: reason || 'Отклонено' },
    });
  }

  async confirmOffer(id) {
    return this.request(`/applications/${id}/offer-confirm`, {
      method: 'POST',
      body: {},
    });
  }

  async markStarted(id) {
    return this.request(`/applications/${id}/started`, {
      method: 'POST',
      body: {},
    });
  }

  // Relocation
  async getRelocation(applicationId) {
    return this.request(`/applications/${applicationId}/relocation`);
  }

  async completeRelocationItem(applicationId, itemName) {
    return this.request(`/applications/${applicationId}/relocation/${encodeURIComponent(itemName)}/complete`, {
      method: 'POST',
      body: {},
    });
  }

  // Analytics
  async getAnalytics() {
    return this.request('/analytics');
  }

  async getPerVacancyAnalytics() {
    return this.request('/analytics/per-vacancy');
  }

  async exportCsv(vacancyId) {
    return this.request(`/vacancies/${vacancyId}/export-csv`);
  }
}

export const api = new Bridge360API();
