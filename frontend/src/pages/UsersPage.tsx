import { useState, type FormEvent } from 'react';
import { ApiError, api } from '../api';
import { ErrorBox, Loading, PageHeader } from '../components/ui';
import type { Capability, Role, StaffRole } from '../types';
import { useAsync } from '../utils/useAsync';
import { useResources } from '../utils/useResources';

const roles: Role[] = ['SCHEDULER', 'SURGEON', 'ANESTHESIA', 'NURSE', 'ADMIN'];
const capabilities: Capability[] = ['GENERAL', 'CARDIAC', 'ORTHO', 'NEURO', 'LAPAROSCOPIC'];
type RegisterableStaffRole = Exclude<StaffRole, 'SCRUB_NURSE'>;

export default function UsersPage() {
  const users = useAsync(() => api.listUsers(), []);
  const resources = useResources();
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<Role>('SCHEDULER');
  const [staffId, setStaffId] = useState('');
  const [staffCode, setStaffCode] = useState('');
  const [newStaffRole, setNewStaffRole] = useState<RegisterableStaffRole>('SURGEON');
  const [staffCapabilities, setStaffCapabilities] = useState<Capability[]>(['GENERAL']);
  const [error, setError] = useState<Error | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const linkedStaff = resources.data?.staff.filter((member) => member.active && (
    role === 'SURGEON' ? member.role === 'SURGEON'
      : role === 'ANESTHESIA' ? member.role === 'ANESTHESIOLOGIST'
        : role === 'NURSE' ? member.role === 'SCRUB_NURSE' || member.role === 'NURSE'
          : false
  )) ?? [];
  const requiresStaffLink = role === 'SURGEON';
  const supportsStaffLink = ['SURGEON', 'ANESTHESIA', 'NURSE'].includes(role);

  async function submitStaff(event: FormEvent) {
    event.preventDefault(); setBusy(true); setError(null); setSuccess(null);
    try {
      await api.createStaffMember({ staffCode: staffCode.trim(), role: newStaffRole, capabilities: staffCapabilities });
      const createdCode = staffCode.trim().toUpperCase();
      setStaffCode('');
      setSuccess(`Staff record ${createdCode} added. It is now available in the account linking list.`);
      await resources.reload();
    } catch (caught) {
      if (caught instanceof ApiError && Object.keys(caught.fieldErrors).length) setError(new Error(Object.values(caught.fieldErrors).join(' ')));
      else setError(caught as Error);
    } finally { setBusy(false); }
  }

  async function submitAccount(event: FormEvent) {
    event.preventDefault(); setBusy(true); setError(null); setSuccess(null);
    try {
      await api.createUser({ name: name.trim(), email: email.trim(), password, role, ...(staffId ? { staffId } : {}) });
      setName(''); setEmail(''); setPassword(''); setStaffId('');
      setSuccess('Account created. Share its email and initial password with the account owner securely.');
      await users.reload();
    } catch (caught) {
      if (caught instanceof ApiError && Object.keys(caught.fieldErrors).length) setError(new Error(Object.values(caught.fieldErrors).join(' ')));
      else setError(caught as Error);
    } finally { setBusy(false); }
  }

  return <>
    <PageHeader title="User accounts" subtitle="Create accounts with role-based access. Passwords are never displayed after creation." />
    {error && <ErrorBox error={error} />}
    {success && <div className="alert alert-success" role="status">{success}</div>}

    <section className="card" style={{ marginBottom: '1rem' }}>
      <h2>Add staff member</h2>
      <p className="muted">Add an active staff record first so it can be linked to a surgeon, anesthesia, or nursing account.</p>
      <form className="form" onSubmit={submitStaff}>
        <div className="grid-2">
          <label>Staff code<input value={staffCode} onChange={(e) => setStaffCode(e.target.value)} required maxLength={24} placeholder="e.g. SURG-002" /></label>
          <label>Staff role<select value={newStaffRole} onChange={(e) => setNewStaffRole(e.target.value as RegisterableStaffRole)}>
            <option value="SURGEON">Surgeon</option>
            <option value="ANESTHESIOLOGIST">Anesthesiologist</option>
            <option value="NURSE">Nurse / scrub nurse</option>
            <option value="TECHNICIAN">Technician</option>
            <option value="OTHER">Other</option>
          </select></label>
        </div>
        <fieldset>
          <legend>Qualifications</legend>
          <div className="checks">
            {capabilities.map((capability) => <label className="check" key={capability}>
              <input type="checkbox" checked={staffCapabilities.includes(capability)} onChange={(event) => {
                setStaffCapabilities((current) => event.target.checked
                  ? [...current, capability]
                  : current.filter((value) => value !== capability));
              }} />
              {capability}
            </label>)}
          </div>
        </fieldset>
        <button className="btn btn-primary" disabled={busy || !staffCode.trim() || staffCapabilities.length === 0}>
          {busy ? 'Adding staff.' : 'Add staff member'}
        </button>
      </form>
    </section>

    <div className="detail-grid">
      <section className="card">
        <h2>Create account</h2>
        <form className="form" onSubmit={submitAccount}>
          <label>Name<input value={name} onChange={(e) => setName(e.target.value)} required minLength={2} maxLength={120} /></label>
          <label>Email<input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required maxLength={254} /></label>
          <label>Initial password <small className="muted">12-72 characters, upper/lowercase, number, symbol</small>
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={12} maxLength={72} autoComplete="new-password" />
          </label>
          <label>Role<select value={role} onChange={(e) => { setRole(e.target.value as Role); setStaffId(''); }}>
            {roles.map((value) => <option key={value} value={value}>{value}</option>)}
          </select></label>
          {supportsStaffLink && <label>Linked staff member <small className="muted">
            {requiresStaffLink ? 'Required for surgeon accounts.' : 'Optional; add a matching staff record above if available.'}
          </small>
            {resources.loading ? <Loading label="Loading staff." /> : <select value={staffId} onChange={(e) => setStaffId(e.target.value)} required={requiresStaffLink}>
              <option value="">{requiresStaffLink ? 'Select an active surgeon' : 'No linked staff member'}</option>
              {linkedStaff.map((member) => <option key={member.id} value={member.id}>{member.name} ({member.role})</option>)}
            </select>}
          </label>}
          {resources.error && <ErrorBox error={resources.error} onRetry={resources.reload} />}
          <button className="btn btn-primary" disabled={busy || (requiresStaffLink && !staffId)}>{busy ? 'Creating.' : 'Create account'}</button>
        </form>
      </section>
      <section className="card">
        <h2>Active accounts</h2>
        {users.loading && <Loading label="Loading accounts." />}
        {users.error && <ErrorBox error={users.error} onRetry={users.reload} />}
        {users.data?.length ? <ul className="resource-list">
          {users.data.map((account) => <li key={account.id}>
            <div><strong>{account.name}</strong><small>{account.email} · {account.role}</small></div>
          </li>)}
        </ul> : !users.loading && <p className="muted">No accounts found.</p>}
      </section>
    </div>
  </>;
}
