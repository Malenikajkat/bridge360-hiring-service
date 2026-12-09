import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';

export default function Candidates() {
  const [candidates, setCandidates] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [formData, setFormData] = useState({
    name: '',
    specialization: '',
    experienceYears: 0,
    salaryExpectation: '',
  });

  useEffect(() => {
    loadCandidates();
  }, []);

  async function loadCandidates() {
    try {
      const data = await api.getCandidates();
      setCandidates(data);
    } catch (error) {
      console.error('Failed to load candidates:', error);
    } finally {
      setLoading(false);
    }
  }

  async function handleSubmit(e) {
    e.preventDefault();
    try {
      await api.createCandidate({
        ...formData,
        experienceYears: Number(formData.experienceYears),
        salaryExpectation: Number(formData.salaryExpectation),
      });
      setShowModal(false);
      setFormData({ name: '', specialization: '', experienceYears: 0, salaryExpectation: '' });
      loadCandidates();
    } catch (error) {
      alert('Ошибка создания кандидата: ' + error.message);
    }
  }

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  return (
    <div>
      <div className="table-container">
        <div className="table-header">
          <h2 className="table-title">Кандидаты</h2>
          <button className="btn btn-primary" onClick={() => setShowModal(true)}>
            + Создать кандидата
          </button>
        </div>

        {candidates.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">👥</div>
            <div className="empty-state-text">Нет кандидатов</div>
          </div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Имя</th>
                <th>Специализация</th>
                <th>Опыт (лет)</th>
                <th>Зарплатные ожидания</th>
                <th>Действия</th>
              </tr>
            </thead>
            <tbody>
              {candidates.map((c) => (
                <tr key={c.id}>
                  <td>{c.id}</td>
                  <td>
                    <Link
                      to={`/candidates/${c.id}`}
                      style={{ color: '#0066CC', textDecoration: 'none', fontWeight: '500' }}
                    >
                      {c.name}
                    </Link>
                  </td>
                  <td>{c.specialization}</td>
                  <td>{c.experienceYears}</td>
                  <td>{c.salaryExpectation}</td>
                  <td>
                    <Link to="/applications">
                      <button className="btn btn-sm btn-primary">Кандидатурам</button>
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3 className="modal-title">Создать кандидата</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>×</button>
            </div>
            
            <form onSubmit={handleSubmit}>
              <div className="modal-body">
                <div className="form-group">
                  <label className="form-label">Имя</label>
                  <input
                    className="form-input"
                    type="text"
                    value={formData.name}
                    onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Специализация</label>
                  <input
                    className="form-input"
                    type="text"
                    value={formData.specialization}
                    onChange={(e) => setFormData({ ...formData, specialization: e.target.value })}
                    required
                  />
                </div>

                <div className="form-row">
                  <div className="form-group">
                    <label className="form-label">Опыт (лет)</label>
                    <input
                      className="form-input"
                      type="number"
                      min="0"
                      value={formData.experienceYears}
                      onChange={(e) => setFormData({ ...formData, experienceYears: e.target.value })}
                      required
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Зарплатные ожидания</label>
                    <input
                      className="form-input"
                      type="number"
                      min="1"
                      value={formData.salaryExpectation}
                      onChange={(e) => setFormData({ ...formData, salaryExpectation: e.target.value })}
                      required
                    />
                  </div>
                </div>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>
                  Отмена
                </button>
                <button type="submit" className="btn btn-primary">
                  Создать
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
