import { useState, useEffect } from 'react';
import { api } from '../api';

export default function Analytics() {
  const [analytics, setAnalytics] = useState(null);
  const [perVacancyAnalytics, setPerVacancyAnalytics] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadAnalytics();
    loadPerVacancyAnalytics();
  }, []);

  async function loadAnalytics() {
    try {
      const data = await api.getAnalytics();
      setAnalytics(data);
    } catch (error) {
      console.error('Failed to load analytics:', error);
    }
  }

  async function loadPerVacancyAnalytics() {
    try {
      const data = await api.getPerVacancyAnalytics();
      setPerVacancyAnalytics(data.analytics || []);
    } catch (error) {
      console.error('Failed to load per-vacancy analytics:', error);
    } finally {
      setLoading(false);
    }
  }

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  return (
    <div>
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-label">Открытые вакансии</div>
          <div className="stat-value">{analytics?.vacancies?.open || 0}</div>
        </div>
        
        <div className="stat-card orange">
          <div className="stat-label">Закрытые вакансии</div>
          <div className="stat-value">{analytics?.vacancies?.closed || 0}</div>
        </div>
      </div>

      <div className="table-container" style={{ marginTop: '24px' }}>
        <div className="table-header">
          <h2 className="table-title">Распределение кандидатур по статусам</h2>
        </div>

        <table>
          <thead>
            <tr>
              <th>Статус</th>
              <th>Количество</th>
              <th>Визуализация</th>
            </tr>
          </thead>
          <tbody>
            {analytics?.applicationsByStatus && Object.entries(analytics.applicationsByStatus).map(([status, count]) => {
              const total = Object.values(analytics.applicationsByStatus).reduce((a, b) => a + b, 0);
              const percentage = total > 0 ? (count / total * 100) : 0;
              
              return (
                <tr key={status}>
                  <td>
                    <span className={`badge badge-${status}`}>
                      {formatStatus(status)}
                    </span>
                  </td>
                  <td>{count}</td>
                  <td>
                    <div style={{
                      width: '100%',
                      backgroundColor: '#e5e7eb',
                      borderRadius: '4px',
                      height: '8px',
                      overflow: 'hidden'
                    }}>
                      <div style={{
                        width: `${percentage}%`,
                        backgroundColor: getStatusColor(status),
                        height: '100%',
                        borderRadius: '4px',
                        transition: 'width 0.3s'
                      }} />
                    </div>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      {perVacancyAnalytics.length > 0 && (
        <div className="table-container" style={{ marginTop: '24px' }}>
          <div className="table-header">
            <h2 className="table-title">Аналитика по вакансиям</h2>
          </div>

          <table>
            <thead>
              <tr>
                <th>Вакансия</th>
                <th>Всего кандидатур</th>
                <th>Предложены</th>
                <th>Приняты</th>
                <th>Отклонены</th>
                <th>Офер подтверждён</th>
                <th>Вышли на работу</th>
              </tr>
            </thead>
            <tbody>
              {perVacancyAnalytics.map((vacancy) => {
                const breakdown = vacancy.statusBreakdown || {};
                return (
                  <tr key={vacancy.vacancyId}>
                    <td><strong>{vacancy.vacancyTitle}</strong></td>
                    <td>{vacancy.totalProposals}</td>
                    <td><span className="badge badge-proposed">{breakdown.proposed || 0}</span></td>
                    <td><span className="badge badge-accepted">{breakdown.accepted || 0}</span></td>
                    <td><span className="badge badge-rejected">{breakdown.rejected || 0}</span></td>
                    <td><span className="badge badge-offer_confirmed">{breakdown.offer_confirmed || 0}</span></td>
                    <td><span className="badge badge-started">{breakdown.started || 0}</span></td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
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

function getStatusColor(status) {
  const colors = {
    proposed: '#3b82f6',
    accepted: '#10b981',
    rejected: '#ef4444',
    offer_confirmed: '#f59e0b',
    started: '#8b5cf6',
  };
  return colors[status] || '#6b7280';
}
