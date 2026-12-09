import { Routes, Route, useLocation } from 'react-router-dom';
import { useState } from 'react';
import Sidebar from './components/Sidebar';
import Header from './components/Header';
import Dashboard from './pages/Dashboard';
import Vacancies from './pages/Vacancies';
import Candidates from './pages/Candidates';
import CandidateDetail from './pages/CandidateDetail';
import Matching from './pages/Matching';
import Applications from './pages/Applications';
import ApplicationHistory from './pages/ApplicationHistory';
import Analytics from './pages/Analytics';
import { api } from './api';

const pageTitles = {
  '/': 'Дашборд',
  '/vacancies': 'Вакансии',
  '/candidates': 'Кандидаты',
  '/candidates/:id': 'Кандидат',
  '/matching': 'Подбор кандидатов',
  '/applications': 'Кандидатуры',
  '/applications/:id/history': 'История кандидатуры',
  '/analytics': 'Аналитика',
};

function PageContent() {
  const location = useLocation();
  const [role, setRole] = useState('RECRUITER');
  const [companyId, setCompanyId] = useState(1);

  function handleRoleChange(newRole) {
    setRole(newRole);
    api.setRole(newRole, newRole === 'COMPANY' ? companyId : 1);
  }

  function handleCompanyIdChange(newId) {
    setCompanyId(newId);
    api.setRole(role, newId);
  }

  return (
    <>
      <Header
        title={pageTitles[location.pathname] || 'Bridge360'}
        role={role}
        onRoleChange={handleRoleChange}
        companyId={companyId}
        onCompanyIdChange={handleCompanyIdChange}
      />

      <Routes>
        <Route path="/" element={<Dashboard />} />
        <Route path="/vacancies" element={<Vacancies />} />
        <Route path="/candidates" element={<Candidates />} />
        <Route path="/candidates/:id" element={<CandidateDetail />} />
        <Route path="/matching" element={<Matching />} />
        <Route path="/applications" element={<Applications />} />
        <Route path="/applications/:id/history" element={<ApplicationHistory />} />
        <Route path="/analytics" element={<Analytics />} />
      </Routes>
    </>
  );
}

export default function App() {
  return (
    <div className="app-layout">
      <Sidebar />
      <main className="main-content">
        <PageContent />
      </main>
    </div>
  );
}
