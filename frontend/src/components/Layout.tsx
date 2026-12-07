import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { USING_MOCKS, resetMockData } from '../api';
import { can, roleLabel, useAuth } from '../auth/AuthContext';

const icons = {
  board: 'M3 4h18v4H3zM3 10h18v4H3zM3 16h18v4H3z',
  cases: 'M6 3h9l5 5v13H6zM14 3v6h6',
  plus: 'M12 5v14M5 12h14',
  resources: 'M4 20V10l8-6 8 6v10h-5v-6H9v6z',
  audit: 'M12 7v5l3 3M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18',
  users: 'M16 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2m6-10a4 4 0 1 0 0-8 4 4 0 0 0 0 8m7 0a4 4 0 0 0 0-8m4 18v-2a4 4 0 0 0-3-3.87',
};

function Icon({ path }: { path: string }) {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden>
      <path d={path} />
    </svg>
  );
}

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleReset() {
    resetMockData();
    window.location.reload();
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark" aria-hidden>SF</span>
          <div>
            <strong>SurgiFlow</strong>
            <small>OR scheduling</small>
          </div>
        </div>

        <nav aria-label="Main">
          <NavLink to="/board"><Icon path={icons.board} /> OR board</NavLink>
          <NavLink to="/cases" end><Icon path={icons.cases} /> Surgery cases</NavLink>
          {can(user, 'createCase') && <NavLink to="/cases/new"><Icon path={icons.plus} /> New case</NavLink>}
          {can(user, 'viewResources') && <NavLink to="/resources"><Icon path={icons.resources} /> Resources</NavLink>}
          {can(user, 'viewAudit') && <NavLink to="/audit"><Icon path={icons.audit} /> Audit history</NavLink>}
          {can(user, 'manageUsers') && <NavLink to="/users"><Icon path={icons.users} /> User accounts</NavLink>}
        </nav>

        <div className="sidebar-footer">
          {USING_MOCKS && (
            <div className="demo-box">
              <span className="badge badge-demo">Demo data</span>
              <button className="link-btn" onClick={handleReset}>Reset demo data</button>
            </div>
          )}
          <div className="user-box">
            <div className="avatar" aria-hidden>{user?.name.replace('Dr. ', '').charAt(0)}</div>
            <div className="user-meta">
              <strong>{user?.name}</strong>
              <small>{user && roleLabel[user.role]}</small>
            </div>
          </div>
          <button className="btn btn-ghost btn-block" onClick={() => { logout(); navigate('/login'); }}>Sign out</button>
        </div>
      </aside>

      <main className="content">
        <Outlet />
      </main>
    </div>
  );
}
