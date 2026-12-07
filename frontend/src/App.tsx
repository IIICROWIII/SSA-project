import type { ReactNode } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, can, useAuth, type Permission } from './auth/AuthContext';
import Layout from './components/Layout';
import { Empty } from './components/ui';
import AuditPage from './pages/AuditPage';
import BoardPage from './pages/BoardPage';
import CaseDetailPage from './pages/CaseDetailPage';
import CasesPage from './pages/CasesPage';
import LoginPage from './pages/LoginPage';
import NewCasePage from './pages/NewCasePage';
import ResourcesPage from './pages/ResourcesPage';
import UsersPage from './pages/UsersPage';

function RequireAuth({ children }: { children: ReactNode }) {
  const { user } = useAuth();
  return user ? <>{children}</> : <Navigate to="/login" replace />;
}

function RequirePermission({ permission, children }: { permission: Permission; children: ReactNode }) {
  const { user } = useAuth();
  if (can(user, permission)) return <>{children}</>;
  return <Empty title="You don't have access to this page">Your role cannot open this screen. Ask a department admin if you need access.</Empty>;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route element={<RequireAuth><Layout /></RequireAuth>}>
            <Route path="/" element={<Navigate to="/board" replace />} />
            <Route path="/board" element={<BoardPage />} />
            <Route path="/cases" element={<CasesPage />} />
            <Route path="/cases/new" element={<RequirePermission permission="createCase"><NewCasePage /></RequirePermission>} />
            <Route path="/cases/:id" element={<CaseDetailPage />} />
            <Route path="/resources" element={<RequirePermission permission="viewResources"><ResourcesPage /></RequirePermission>} />
            <Route path="/audit" element={<RequirePermission permission="viewAudit"><AuditPage /></RequirePermission>} />
            <Route path="/users" element={<RequirePermission permission="manageUsers"><UsersPage /></RequirePermission>} />
            <Route path="*" element={<Empty title="Page not found" />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
