import { useState, useEffect } from 'react';
import { api } from '../api';

export default function Vacancies() {
  const [vacancies, setVacancies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [formData, setFormData] = useState({
    title: '',
    specialization: '',
    minExperienceYears: 0,
    salaryBudgetMax: '',
  });

  useEffect(() => {
    loadVacancies();
  }, []);

  async function loadVacancies() {
    try {
      const data = await api.getVacancies();
      setVacancies(data);
    } catch (error) {
      console.error('Failed to load vacancies:', error);
    } finally {
      setLoading(false);
    }
  }

  async function handleSubmit(e) {
    e.preventDefault();
    try {
      await api.createVacancy({
        ...formData,
        minExperienceYears: Number(formData.minExperienceYears),
        salaryBudgetMax: Number(formData.salaryBudgetMax),
      });
      setShowModal(false);
      setFormData({ title: '', specialization: '', minExperienceYears: 0, salaryBudgetMax: '' });
      loadVacancies();
    } catch (error) {
      alert('Ошибка создания вакансии: ' + error.message);
    }
  }

  async function handleClose(id) {
    if (!confirm('Закрыть вакансию?')) return;
    try {
      await api.closeVacancy(id);
      loadVacancies();
    } catch (error) {
      alert('Ошибка: ' + error.message);
    }
  }

  if (loading) {
    return <div className="loading">Загрузка...</div>;
  }

  return (
    <div>
      <div className="table-container">
        <div className="table-header">
          <h2 className="table-title">Вакансии</h2>
          <button className="btn btn-primary" onClick={() => setShowModal(true)}>
            + Создать вакансию
          </button>
        </div>

        {vacancies.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">💼</div>
            <div className="empty-state-text">Нет вакансий</div>
          </div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Название</th>
                <th>Специализация</th>
                <th>Опыт (лет)</th>
                <th>Зарплата (макс)</th>
                <th>Статус</th>
                <th>Действия</th>
              </tr>
            </thead>
            <tbody>
              {vacancies.map((v) => (
                <tr key={v.id}>
                  <td>{v.id}</td>
                  <td>{v.title}</td>
                  <td>{v.specialization}</td>
                  <td>{v.minExperienceYears}</td>
                  <td>{v.salaryBudgetMax}</td>
                  <td>
                    <span className={`badge badge-${v.status}`}>
                      {v.status === 'open' ? 'Открыта' : 'Закрыта'}
                    </span>
                  </td>
                  <td>
                    {v.status === 'open' && (
                      <button
                        className="btn btn-sm btn-secondary"
                        onClick={() => handleClose(v.id)}
                      >
                        Закрыть
                      </button>
                    )}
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
              <h3 className="modal-title">Создать вакансию</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>×</button>
            </div>
            
            <form onSubmit={handleSubmit}>
              <div className="modal-body">
                <div className="form-group">
                  <label className="form-label">Название</label>
                  <input
                    className="form-input"
                    type="text"
                    value={formData.title}
                    onChange={(e) => setFormData({ ...formData, title: e.target.value })}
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
                    <label className="form-label">Мин. опыт (лет)</label>
                    <input
                      className="form-input"
                      type="number"
                      min="0"
                      value={formData.minExperienceYears}
                      onChange={(e) => setFormData({ ...formData, minExperienceYears: e.target.value })}
                      required
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Зарплатный бюджет (макс)</label>
                    <input
                      className="form-input"
                      type="number"
                      min="1"
                      value={formData.salaryBudgetMax}
                      onChange={(e) => setFormData({ ...formData, salaryBudgetMax: e.target.value })}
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
