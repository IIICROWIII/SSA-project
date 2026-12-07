import { Chip, ErrorBox, Loading, PageHeader } from '../components/ui';
import { useResources } from '../utils/useResources';

const roleText = {
  SURGEON: 'Surgeon', ANESTHESIOLOGIST: 'Anesthesiologist', SCRUB_NURSE: 'Scrub nurse',
  NURSE: 'Nurse', TECHNICIAN: 'Technician', OTHER: 'Other',
} as const;

export default function ResourcesPage() {
  const { data, error, loading, reload } = useResources(true);

  return (
    <>
      <PageHeader title="Resources" subtitle="Rooms, staff and equipment the scheduler can assign" />
      {loading && !data && <Loading />}
      {error && <ErrorBox error={error} onRetry={reload} />}
      {data && (
        <div className="resource-grid">
          <section className="card">
            <h2>Operating rooms</h2>
            <table>
              <thead><tr><th>Room</th><th>Capabilities</th><th>Status</th></tr></thead>
              <tbody>
                {data.rooms.map((r) => (
                  <tr key={r.id}>
                    <td><strong>{r.name}</strong></td>
                    <td>{r.capabilities.map((c) => <Chip key={c}>{c}</Chip>)}</td>
                    <td><span className={`badge ${r.active ? 'status-scheduled' : 'status-cancelled'}`}>{r.active ? 'Active' : 'Out of service'}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </section>

          <section className="card">
            <h2>Equipment</h2>
            <table>
              <thead><tr><th>Item</th><th>Type</th><th>Status</th></tr></thead>
              <tbody>
                {data.equipment.map((e) => (
                  <tr key={e.id}>
                    <td><strong>{e.name}</strong></td>
                    <td>{e.type}</td>
                    <td><span className={`badge ${e.status === 'AVAILABLE' ? 'status-scheduled' : 'status-submitted'}`}>{e.status === 'AVAILABLE' ? 'Available' : 'Maintenance'}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </section>

          <section className="card span-2">
            <h2>Clinical staff</h2>
            <table>
              <thead><tr><th>Name</th><th>Role</th><th>Qualifications</th></tr></thead>
              <tbody>
                {data.staff.map((s) => (
                  <tr key={s.id}>
                    <td><strong>{s.name}</strong></td>
                    <td>{roleText[s.role]}</td>
                    <td>{s.qualifications.map((q) => <Chip key={q}>{q}</Chip>)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </section>
        </div>
      )}
    </>
  );
}
