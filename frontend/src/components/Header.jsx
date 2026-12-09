export default function Header({ title, role, onRoleChange, companyId, onCompanyIdChange }) {
  return (
    <header className="header">
      <h1 className="header-title">{title}</h1>
      
      <div className="header-actions">
        <div className="role-selector">
          <label>Роль:</label>
          <select
            value={role}
            onChange={(e) => onRoleChange(e.target.value)}
          >
            <option value="RECRUITER">Рекрутер</option>
            <option value="COMPANY">Компания</option>
          </select>
        </div>

        {role === 'COMPANY' && (
          <div className="role-selector">
            <label>Компания:</label>
            <select
              value={companyId}
              onChange={(e) => onCompanyIdChange(Number(e.target.value))}
            >
              <option value={1}>Альфа (1)</option>
              <option value={2}>Бета (2)</option>
            </select>
          </div>
        )}
      </div>
    </header>
  );
}
