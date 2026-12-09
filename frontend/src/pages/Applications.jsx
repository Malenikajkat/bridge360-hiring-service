import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';

export default function Applications() {
  const [vacancies, setVacancies] = useState([]);
  const [selectedVacancy, setSelectedVacancy] = useState(null);
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showModal, setShowModal] = useState(false);
  const [formData, setFormData] = useState({ vacancyId: '', candidateId: '' });
  const [candidates, setCandidates] = useState([]);
  const [selectedApplication, setSelectedApplication] = useState(null);
  const [relocationItems, setRelocationItems] = useState([]);

  useEffect(() => {
    loadVacancies();
    loadCandidates();
  }, []);

  async function loadVacancies() {
    try {
      const data = await api.getVacancies();
      setVacancies(data);
    } catch (error) {
      console.error('Failed to load vacancies:', error);
    }
  }

  async function loadCandidates() {
    try {
      const data = await api.getCandidates();
      setCandidates(data);
    } catch (error) {
      console.error('Failed to load candidates:', error);
    }
  }

  async function loadApplications(vacancyId) {
    setLoading(true);
    try {
      const data = await api.getApplications(vacancyId);
      setApplications(data);
      setSelectedVacancy(vacancyId);
    } catch (error) {
      console.error('Failed to load applications:', error);
    } finally {
      setLoading(false);
    }
  }

  async function handleSubmit(e) {
    e.preventDefault();
    try {
      await api.createApplication(formData);
      setShowModal(false);
      setFormData({ vacancyId: '', candidateId: '' });
      loadApplications(selectedVacancy);
    } catch (error) {
      alert('Ошибка: ' + error.message);
    }
  }

  async function handleAccept(id) {
    try {
      await api.acceptApplication(id);
      loadApplications(selectedVacancy);
    } catch (error) {
      alert('Ошибка: ' + error.message);
    }
  }

  async function handleReject(id) {
    const reason = prompt('Причина отклонения:');
    if (!reason) return;
    try {
      await api.rejectApplication(id, reason);
      loadApplications(selectedVacancy);
    } catch (error) {
      alert('Ошибка: ' + error.message);
    }
  }

  async function handleConfirmOffer(id) {
    try {
      await api.confirmOffer(id);
      loadApplications(selectedVacancy);
    } catch (error) {
      alert('Ошибка: ' + error.message);
    }
  }

  async function handleMarkStarted(id) {
    try {
      await api.markStarted(id);
      loadApplications(selectedVacancy);
    } catch (error) {
      alert('Ошибка: ' + error.message);
    }
  }

  async function loadRelocation(applicationId) {
    try {
      const data = await api.getRelocation(applicationId);
      setRelocationItems(data.items || data);
    } catch (error) {
      console.error('Failed to load relocation:', error);
    }
  }

  async function handleExportCsv(vacancyId) {
    try {
      const csvData = await api.exportCsv(vacancyId);
      const blob = new Blob([csvData], { type: 'text/csv;charset=utf-8;' });
      const link = document.createElement('a');
      const url = URL.createObjectURL(blob);
      link.setAttribute('href', url);
      link.setAttribute('download', `applications_vacancy_${vacancyId}.csv`);
      link.style.visibility = 'hidden';
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    } catch (error) {
      alert('Ошибка экспорта: ' + error.message);
    }
  }

  async function handleCompleteRelocation(applicationId, itemName) {
    try {
      await api.completeRelocationItem(applicationId, itemName);
      loadRelocation(applicationId);
      loadApplications(selectedVacancy);
    } catch (error) {
      alert('Ошибка: ' + error.message);
    }
  }

  function getStatusBadge(status) {
    return <span className={`badge badge-${status}`}>{formatStatus(status)}</span>;
  }

  function formatStatus(status) {
    const map = {
      proposed: 'Предложена',
      accepted: 'Принята',
      rejected: 'Отклонена',
      offer_confirmed: 'Офер подтверждён',
      started: 'Вышла на работу',
    };
    return map[status] || status;
  }

  return (
    <div>
      <div className="table-container" style={{ marginBottom: '24px' }}>
        <div className="table-header">
          <h2 className="table-title">Выберите вакансию</h2>
        </div>
        <div style={{ padding: '16px' }}>
          <div style={{ display: 'flex', gap: '12px', flexWrap: 'wrap' }}>
            {vacancies.filter(v => v.status === 'open').map(v => (
              <button
                key={v.id}
                className={`btn ${selectedVacancy === v.id ? 'btn-primary' : 'btn-secondary'}`}
                onClick={() => loadApplications(v.id)}
              >
                {v.title}
              </button>
            ))}
          </div>
        </div>
      </div>

      {selectedVacancy && (
        <div className="table-container">
          <div className="table-header">
            <h2 className="table-title">Кандидатуры</h2>
            <div style={{ display: 'flex', gap: '8px' }}>
              <button className="btn btn-secondary" onClick={() => handleExportCsv(selectedVacancy)}>
                📥 Экспорт CSV
              </button>
              <button className="btn btn-primary" onClick={() => setShowModal(true)}>
                + Предложить кандидата
              </button>
            </div>
          </div>

          {loading ? (
            <div className="loading">Загрузка...</div>
          ) : applications.length === 0 ? (
            <div className="empty-state">
              <div className="empty-state-icon">📋</div>
              <div className="empty-state-text">Нет кандидатур</div>
            </div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Кандидат</th>
                  <th>Статус</th>
                  <th>Действия</th>
                </tr>
              </thead>
              <tbody>
                {applications.map((app) => (
                  <tr key={app.id}>
                    <td>
                      <Link to={`/applications/${app.id}/history`} style={{ color: '#0066CC', textDecoration: 'none' }}>
                        #{app.id}
                      </Link>
                    </td>
                    <td>Кандидат #{app.candidateId}</td>
                    <td>{getStatusBadge(app.status)}</td>
                    <td>
                      {app.status === 'proposed' && (
                        <>
                          <button className="btn btn-sm btn-primary" onClick={() => handleAccept(app.id)}>
                            Принять
                          </button>
                          <button className="btn btn-sm btn-secondary" onClick={() => handleReject(app.id)}>
                            Отклонить
                          </button>
                        </>
                      )}
                      {app.status === 'accepted' && (
                        <button className="btn btn-sm btn-orange" onClick={() => handleConfirmOffer(app.id)}>
                          Подтвердить офер
                        </button>
                      )}
                      {app.status === 'offer_confirmed' && (
                        <>
                          <button className="btn btn-sm btn-primary" onClick={() => handleMarkStarted(app.id)}>
                            Выход на работу
                          </button>
                          <button className="btn btn-sm btn-orange" onClick={() => { setSelectedApplication(app.id); loadRelocation(app.id); }}>
                            Релокация
                          </button>
                        </>
                      )}
                      <Link
                        to={`/applications/${app.id}/history`}
                        className="btn btn-sm btn-secondary"
                        style={{ marginLeft: '4px' }}
                      >
                        История
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}

      {selectedApplication && relocationItems.length > 0 && (
        <div className="table-container" style={{ marginTop: '24px' }}>
          <div className="table-header">
            <h2 className="table-title">Чек-лист релокации</h2>
          </div>
          <table>
            <thead>
              <tr>
                <th>Пункт</th>
                <th>Статус</th>
                <th>Действие</th>
              </tr>
            </thead>
            <tbody>
              {relocationItems.map((item) => (
                <tr key={item.id}>
                  <td>{item.itemName}</td>
                  <td>
                    <span className={`badge ${item.completed ? 'badge-accepted' : 'badge-proposed'}`}>
                      {item.completed ? 'Выполнено' : 'Не выполнено'}
                    </span>
                  </td>
                  <td>
                    {!item.completed && (
                      <button
                        className="btn btn-sm btn-primary"
                        onClick={() => handleCompleteRelocation(selectedApplication, item.itemName)}
                      >
                        Отметить выполненный
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3 className="modal-title">Предложить кандидата</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>×</button>
            </div>
            
            <form onSubmit={handleSubmit}>
              <div className="modal-body">
                <div className="form-group">
                  <label className="form-label">Вакансия</label>
                  <select
                    className="form-input"
                    value={formData.vacancyId}
                    onChange={(e) => setFormData({ ...formData, vacancyId: e.target.value })}
                    required
                  >
                    <option value="">Выберите вакансию</option>
                    {vacancies.map(v => (
                      <option key={v.id} value={v.id}>{v.title}</option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Кандидат</label>
                  <select
                    className="form-input"
                    value={formData.candidateId}
                    onChange={(e) => setFormData({ ...formData, candidateId: e.target.value })}
                    required
                  >
                    <option value="">Выберите кандидата</option>
                    {candidates.map(c => (
                      <option key={c.id} value={c.id}>{c.name} ({c.specialization})</option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>
                  Отмена
                </button>
                <button type="submit" className="btn btn-primary">
                  Предложить
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
