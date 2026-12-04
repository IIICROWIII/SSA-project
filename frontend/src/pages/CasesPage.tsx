import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api';
import { can, useAuth } from '../auth/AuthContext';
import { Empty, ErrorBox, Loading, PageHeader, PriorityBadge, StatusBadge } from '../components/ui';
import type { CaseStatus } from '../types';
import { durationLabel, formatDate } from '../utils/time';
import { useAsync } from '../utils/useAsync';
import { useResources } from '../utils/useResources';

const filters: { key: 'ALL' | CaseStatus; label: string }[] = [
  { key: 'ALL', label: 'All' },
  { key: 'SUBMITTED', label: 'Waiting' },
  { key: 'SCHEDULED', label: 'Scheduled' },
  { key: 'CANCELLED', label: 'Cancelled' },
];

export default function CasesPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const cases = useAsync(() => api.listCases(), []);
  const { lookup } = useResources();
  const [filter, setFilter] = useState<'ALL' | CaseStatus>('ALL');
  const [query, setQuery] = useState('');

  const q = query.trim().toLowerCase();
  const rows = (cases.data ?? [])
    .filter((c) => filter === 'ALL' || c.status === filter)
    .filter((c) => !q || `${c.code} ${c.procedure} ${lookup.person(c.surgeonId)?.name ?? ''}`.toLowerCase().includes(q));

  const count = (key: 'ALL' | CaseStatus) => (cases.data ?? []).filter((c) => key === 'ALL' || c.status === key).length;

  return (
    <>
      <PageHeader
        title="Surgery cases"
        subtitle="Requests submitted by surgeons and schedulers"
        actions={can(user, 'createCase') && <Link to="/cases/new" className="btn btn-primary">+ New case</Link>}
      />

      <div className="toolbar">
        <div className="tabs" role="tablist" aria-label="Filter by status">
          {filters.map((f) => (
            <button key={f.key} role="tab" aria-selected={filter === f.key} className={filter === f.key ? 'active' : ''} onClick={() => setFilter(f.key)}>
              {f.label} <span className="count">{count(f.key)}</span>
            </button>
          ))}
        </div>
        <input className="search" type="search" placeholder="Search code, procedure or surgeon" value={query} onChange={(e) => setQuery(e.target.value)} aria-label="Search cases" />
      </div>

      {cases.loading && !cases.data && <Loading />}
      {cases.error && <ErrorBox error={cases.error} onRetry={cases.reload} />}

      {cases.data && (rows.length === 0 ? (
        <Empty title="No cases match">Try another filter or search term.</Empty>
      ) : (
        <div className="card table-wrap">
          <table>
            <thead>
              <tr>
                <th>Case</th><th>Procedure</th><th>Surgeon</th><th>Priority</th><th>Duration</th><th>Planned day</th><th>Status</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((c) => (
                <tr key={c.id} className="clickable" onClick={() => navigate(`/cases/${c.id}`)}>
                  <td><Link to={`/cases/${c.id}`} onClick={(e) => e.stopPropagation()}><strong>{c.code}</strong></Link></td>
                  <td>{c.procedure}</td>
                  <td>{lookup.person(c.surgeonId)?.name ?? '—'}</td>
                  <td><PriorityBadge priority={c.priority} /></td>
                  <td>{durationLabel(c.durationMin)}</td>
                  <td>{formatDate(c.preferredDate)}</td>
                  <td><StatusBadge status={c.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ))}
    </>
  );
}
