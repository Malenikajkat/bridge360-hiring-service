import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { api } from '../api';

export default function CandidateDetail() {
  const { id } = useParams();
  const [candidate, setCandidate] = useState(null);
  const [applications, setApplications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    loadData();
  }, [id]);

  async function loadData() {
    try {
      const [candidateData, allApplications] = await Promise.all([
        api.getCandidate(id),
        api.getApplicationsForCandidate(id),
      ]);
      setCandidate(candidateData);
      setApplications(allApplications || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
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

  function getStatusBadge(status) {
    const colors = {
      proposed: { bg: '#dbeafe', color: '#1e40af' },
      accepted: { bg: '#d1fae5', color: '#065f46' },
      rejected: { bg: '#fee2e2', color: '#991b1b' },
      offer_confirmed: { bg: '#fef3c7', color: '#92400e' },
      started: { bg: '#ede9fe', color: '#5b21b6' },
    };
    const c = colors[status] || { bg: '#f3f4f6', color: '#374151' };
    return (
      <span style={{
        backgroundColor: c.bg,
        color: c.color,
        padding: '4px 12px',
        borderRadius: '12px',
        fontSize: '13px',
        fontWeight: '500'
      }}>
        {formatStatus(status)}
      </span>
    );
  }

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  if (error) {
    return (
      <div style={{
        backgroundColor: '#fef2f2',
        border: '1px solid #fecaca',
        borderRadius: '8px',
        padding: '24px',
        color: '#dc2626'
      }}>
        Ошибка: {error}
      </div>
    );
  }

  if (!candidate) {
    return <div className="empty-state"><div className="empty-state-text">Кандидат не найден</div></div>;
  }

  return (
    <div>
      <div className="table-container" style={{ marginBottom: '24px' }}>
        <div className="table-header">
          <h2 className="table-title">Информация о кандидате</h2>
          <Link to="/candidates" className="btn btn-secondary">← Назад</Link>
        </div>
        <div style={{ padding: '24px' }}>
          <div className="form-row">
            <div>
              <p style={{ color: '#6b7280', fontSize: '14px' }}>Имя</p>
              <p style={{ fontSize: '18px', fontWeight: '600' }}>{candidate.name}</p>
            </div>
            <div>
              <p style={{ color: '#6b7280', fontSize: '14px' }}>Специализация</p>
              <p style={{ fontSize: '16px' }}>{candidate.specialization}</p>
            </div>
            <div>
              <p style={{ color: '#6b7280', fontSize: '14px' }}>Опыт</p>
              <p style={{ fontSize: '16px' }}>{candidate.experienceYears} лет</p>
            </div>
            <div>
              <p style={{ color: '#6b7280', fontSize: '14px' }}>Зарплатные ожидания</p>
              <p style={{ fontSize: '16px' }}>{candidate.salaryExpectation}</p>
            </div>
          </div>
        </div>
      </div>

      <div className="table-container">
        <div className="table-header">
          <h2 className="table-title">Кандидатуры</h2>
        </div>

        {applications.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">📋</div>
            <div className="empty-state-text">Нет кандидатур</div>
          </div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Вакансия</th>
                <th>Статус</th>
                <th>Действия</th>
              </tr>
            </thead>
            <tbody>
              {applications.map((app) => (
                <tr key={app.id}>
                  <td>{app.id}</td>
                  <td>Вакансия #{app.vacancyId}</td>
                  <td>{getStatusBadge(app.status)}</td>
                  <td>
                    <Link to={`/applications/${app.id}/history`}>
                      <button className="btn btn-sm btn-secondary">История</button>
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
