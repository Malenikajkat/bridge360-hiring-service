import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { api } from '../api';

export default function ApplicationHistory() {
  const { id } = useParams();
  const [application, setApplication] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    loadData();
  }, [id]);

  async function loadData() {
    try {
      const [appData, historyData] = await Promise.all([
        api.getApplication(id),
        api.getApplicationHistory(id),
      ]);
      setApplication(appData);
      setHistory(historyData.history || historyData);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function formatDateTime(timestamp) {
    if (!timestamp) return '—';
    return new Date(timestamp).toLocaleString('ru-RU');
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

  return (
    <div>
      {application && (
        <div className="table-container" style={{ marginBottom: '24px' }}>
          <div className="table-header">
            <h2 className="table-title">Карточка кандидатуры</h2>
            <Link to="/applications" className="btn btn-secondary">← Назад</Link>
          </div>
          <div style={{ padding: '24px' }}>
            <div className="form-row">
              <div>
                <p style={{ color: '#6b7280', fontSize: '14px' }}>Кандидат</p>
                <p style={{ fontSize: '16px', fontWeight: '500' }}>#{application.candidateId}</p>
              </div>
              <div>
                <p style={{ color: '#6b7280', fontSize: '14px' }}>Вакансия</p>
                <p style={{ fontSize: '16px', fontWeight: '500' }}>#{application.vacancyId}</p>
              </div>
              <div>
                <p style={{ color: '#6b7280', fontSize: '14px' }}>Текущий статус</p>
                <span className={`badge badge-${application.status}`}>
                  {formatStatus(application.status)}
                </span>
              </div>
            </div>
          </div>
        </div>
      )}

      <div className="table-container">
        <div className="table-header">
          <h2 className="table-title">История решений</h2>
        </div>

        {history.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">📋</div>
            <div className="empty-state-text">История пуста</div>
          </div>
        ) : (
          <div style={{ padding: '24px' }}>
            {history.map((h, index) => (
              <div
                key={h.id}
                style={{
                  display: 'flex',
                  gap: '16px',
                  padding: '16px 0',
                  borderBottom: index < history.length - 1 ? '1px solid #e5e7eb' : 'none'
                }}
              >
                <div style={{
                  width: '40px',
                  height: '40px',
                  borderRadius: '50%',
                  backgroundColor: '#0066CC',
                  color: 'white',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  fontWeight: '600',
                  flexShrink: 0
                }}>
                  {index + 1}
                </div>

                <div style={{ flex: 1 }}>
                  <div style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: '12px',
                    marginBottom: '8px'
                  }}>
                    <span style={{ fontWeight: '500' }}>
                      {h.fromStatus ? formatStatus(h.fromStatus) : 'Создание'}
                      {' → '}
                      {formatStatus(h.toStatus)}
                    </span>
                    <span className="badge" style={{
                      backgroundColor: h.role === 'RECRUITER' ? '#f59e0b20' : '#3b82f620',
                      color: h.role === 'RECRUITER' ? '#f59e0b' : '#3b82f6'
                    }}>
                      {h.role === 'RECRUITER' ? 'Рекрутер' : 'Компания'}
                    </span>
                  </div>

                  {h.reason && (
                    <p style={{
                      fontSize: '14px',
                      color: '#6b7280',
                      margin: '4px 0 0 0'
                    }}>
                      {h.reason}
                    </p>
                  )}

                  <p style={{
                    fontSize: '12px',
                    color: '#9ca3af',
                    marginTop: '8px'
                  }}>
                    {formatDateTime(h.createdAt)}
                  </p>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
