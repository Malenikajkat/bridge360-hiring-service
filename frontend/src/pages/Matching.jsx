import { useState, useEffect } from 'react';
import { api } from '../api';

export default function Matching() {
  const [vacancies, setVacancies] = useState([]);
  const [selectedVacancy, setSelectedVacancy] = useState(null);
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    loadVacancies();
  }, []);

  async function loadVacancies() {
    try {
      const data = await api.getVacancies();
      setVacancies(data);
    } catch (err) {
      console.error('Failed to load vacancies:', err);
    }
  }

  async function handleMatch(vacancyId) {
    setLoading(true);
    setError(null);
    setSelectedVacancy(vacancyId);
    try {
      const data = await api.getMatching(vacancyId);
      setResults(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function getScoreColor(score) {
    if (score >= 3) return '#10b981';
    if (score >= 2) return '#f59e0b';
    return '#ef4444';
  }

  function getScoreLabel(score) {
    if (score >= 3) return 'Отлично';
    if (score >= 2) return 'Хорошо';
    if (score >= 1) return 'Средне';
    return 'Не подходит';
  }

  return (
    <div>
      <div className="table-container" style={{ marginBottom: '24px' }}>
        <div className="table-header">
          <h2 className="table-title">Выберите вакансию для подбора</h2>
        </div>
        <div style={{ padding: '16px' }}>
          <div style={{ display: 'flex', gap: '12px', flexWrap: 'wrap' }}>
            {vacancies.filter(v => v.status === 'open').map(v => (
              <button
                key={v.id}
                className={`btn ${selectedVacancy === v.id ? 'btn-primary' : 'btn-secondary'}`}
                onClick={() => handleMatch(v.id)}
              >
                {v.title}
              </button>
            ))}
          </div>
        </div>
      </div>

      {error && (
        <div style={{
          backgroundColor: '#fef2f2',
          border: '1px solid #fecaca',
          borderRadius: '8px',
          padding: '16px',
          marginBottom: '24px',
          color: '#dc2626'
        }}>
          Ошибка: {error}
        </div>
      )}

      {loading ? (
        <div className="loading">Анализ кандидатов...</div>
      ) : results.length > 0 ? (
        <div className="table-container">
          <div className="table-header">
            <h2 className="table-title">Результаты подбора</h2>
          </div>

          <table>
            <thead>
              <tr>
                <th>Кандидат</th>
                <th>Специализация</th>
                <th>Опыт</th>
                <th>Зарплатные ожидания</th>
                <th>Специализация</th>
                <th>Опыт</th>
                <th>Зарплата</th>
                <th>Балл</th>
                <th>Оценка</th>
              </tr>
            </thead>
            <tbody>
              {results.map((r) => (
                <tr key={r.candidateId}>
                  <td>
                    <strong>{r.candidateName}</strong>
                  </td>
                  <td>{r.specialization}</td>
                  <td>{r.experienceYears} лет</td>
                  <td>{r.salaryExpectation}</td>
                  <td>
                    <span style={{
                      color: r.specializationMatch.matched ? '#10b981' : '#ef4444',
                      fontSize: '12px'
                    }}>
                      {r.specializationMatch.matched ? '✓' : '✗'} {r.specializationMatch.explanation}
                    </span>
                  </td>
                  <td>
                    <span style={{
                      color: r.experienceMatch.matched ? '#10b981' : '#ef4444',
                      fontSize: '12px'
                    }}>
                      {r.experienceMatch.matched ? '✓' : '✗'} {r.experienceMatch.explanation}
                    </span>
                  </td>
                  <td>
                    <span style={{
                      color: r.salaryMatch.matched ? '#10b981' : '#ef4444',
                      fontSize: '12px'
                    }}>
                      {r.salaryMatch.matched ? '✓' : '✗'} {r.salaryMatch.explanation}
                    </span>
                  </td>
                  <td>
                    <span style={{
                      fontWeight: '700',
                      fontSize: '18px',
                      color: getScoreColor(r.totalScore)
                    }}>
                      {r.totalScore}/3
                    </span>
                  </td>
                  <td>
                    <span className="badge" style={{
                      backgroundColor: getScoreColor(r.totalScore) + '20',
                      color: getScoreColor(r.totalScore)
                    }}>
                      {getScoreLabel(r.totalScore)}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          <div style={{
            padding: '16px 24px',
            backgroundColor: '#f8fafc',
            borderTop: '1px solid #e5e7eb'
          }}>
            <p style={{ fontSize: '14px', color: '#6b7280' }}>
              <strong>Как считается оценка:</strong><br/>
              • Специализация совпадает — 1 балл<br/>
              • Опыт не меньше требуемого — 1 балл<br/>
              • Зарплатные ожидания в пределах бюджета — 1 балл<br/>
              Максимум: 3 балла. Кандидаты отсортированы по убыванию оценки.
            </p>
          </div>
        </div>
      ) : selectedVacancy ? (
        <div className="empty-state">
          <div className="empty-state-icon">🔍</div>
          <div className="empty-state-text">Нет кандидатов для подбора</div>
        </div>
      ) : null}
    </div>
  );
}
