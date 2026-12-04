import { useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';
import { Empty, ErrorBox, Loading, PageHeader } from '../components/ui';
import { formatDateTime } from '../utils/time';
import { useAsync } from '../utils/useAsync';

const actionText: Record<string, string> = {
  CASE_SUBMITTED: 'Case submitted',
  ASSIGNMENT_APPROVED: 'Slot approved',
  CASE_CANCELLED: 'Case cancelled',
};

export default function AuditPage() {
  const events = useAsync(() => api.listAudit(), []);
  const [action, setAction] = useState('ALL');
  const rows = (events.data ?? []).filter((e) => action === 'ALL' || e.action === action);

  return (
    <>
      <PageHeader title="Audit history" subtitle="Who changed what, and when. Records cannot be edited." />

      <div className="toolbar">
        <label className="inline">
          Event type
          <select value={action} onChange={(e) => setAction(e.target.value)}>
            <option value="ALL">All events</option>
            {Object.entries(actionText).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
          </select>
        </label>
      </div>

      {events.loading && !events.data && <Loading />}
      {events.error && <ErrorBox error={events.error} onRetry={events.reload} />}
      {events.data && (rows.length === 0 ? <Empty title="No events" /> : (
        <div className="card table-wrap">
          <table>
            <thead><tr><th>Time</th><th>Event</th><th>Details</th><th>By</th></tr></thead>
            <tbody>
              {rows.map((e) => (
                <tr key={e.id}>
                  <td className="nowrap">{formatDateTime(e.at)}</td>
                  <td><span className={`badge event-${e.action.toLowerCase()}`}>{actionText[e.action] ?? e.action}</span></td>
                  <td><Link to={`/cases/${e.entityId}`}>{e.summary}</Link></td>
                  <td>{e.actorName}<br /><small className="muted">{e.actorRole.toLowerCase()}</small></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ))}
    </>
  );
}
