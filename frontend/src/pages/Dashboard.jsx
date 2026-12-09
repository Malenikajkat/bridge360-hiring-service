import { useState, useEffect } from 'react';
import { api } from '../api';

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadStats();
  }, []);

  async function loadStats() {
    try {
      const data = await api.getAnalytics();
      setStats(data);
    } catch (error) {
      console.error('Failed to load analytics:', error);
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
          <div className="stat-value">{stats?.vacancies?.open || 0}</div>
        </div>
        
        <div className="stat-card orange">
          <div className="stat-label">Закрытые вакансии</div>
          <div className="stat-value">{stats?.vacancies?.closed || 0}</div>
        </div>
        
        <div className="stat-card green">
          <div className="stat-label">Предложенные кандидатуры</div>
          <div className="stat-value">{stats?.applicationsByStatus?.proposed || 0}</div>
        </div>
        
        <div className="stat-card purple">
          <div className="stat-label">Вышедшие на работу</div>
          <div className="stat-value">{stats?.applicationsByStatus?.started || 0}</div>
        </div>
      </div>

      <div className="table-container">
        <div className="table-header">
          <h2 className="table-title">Статусы кандидатур</h2>
        </div>
        
        <table>
          <thead>
            <tr>
              <th>Статус</th>
              <th>Количество</th>
            </tr>
          </thead>
          <tbody>
            {stats?.applicationsByStatus && Object.entries(stats.applicationsByStatus).map(([status, count]) => (
              <tr key={status}>
                <td>
                  <span className={`badge badge-${status}`}>
                    {formatStatus(status)}
                  </span>
                </td>
                <td>{count}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

function formatStatus(status) {
  const statusMap = {
    proposed: 'Предложена',
    accepted: 'Принята',
    rejected: 'Отклонена',
    offer_confirmed: 'Офер подтверждён',
    started: 'Вышла на работу',
  };
  return statusMap[status] || status;
}
