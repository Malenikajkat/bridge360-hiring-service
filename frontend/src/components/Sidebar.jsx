import { Link, useLocation } from 'react-router-dom';

const navItems = [
  { path: '/', label: 'Дашборд', icon: '📊' },
  { path: '/vacancies', label: 'Вакансии', icon: '💼' },
  { path: '/candidates', label: 'Кандидаты', icon: '👥' },
  { path: '/matching', label: 'Подбор', icon: '🔍' },
  { path: '/applications', label: 'Кандидатуры', icon: '📋' },
  { path: '/analytics', label: 'Аналитика', icon: '📈' },
];

export default function Sidebar() {
  const location = useLocation();

  return (
    <aside className="sidebar">
      <div className="sidebar-header">
        <div className="logo">
          <div className="logo-icon">B</div>
          <div className="logo-text">
            <span className="logo-bridge">Bridge</span>
            <span className="logo-360">360</span>
          </div>
        </div>
      </div>
      
      <nav className="sidebar-nav">
        {navItems.map((item) => (
          <Link
            key={item.path}
            to={item.path}
            className={`nav-item ${location.pathname === item.path ? 'active' : ''}`}
          >
            <span className="nav-icon">{item.icon}</span>
            <span>{item.label}</span>
          </Link>
        ))}
      </nav>
    </aside>
  );
}
