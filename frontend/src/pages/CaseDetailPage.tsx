// Case detail: case info, current assignment, proposal comparison and approval, cancel, and the case's audit trail.

import { useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { ApiError, api } from '../api';
import { can, useAuth } from '../auth/AuthContext';
import { Chip, Empty, ErrorBox, Loading, PageHeader, PriorityBadge, StatusBadge } from '../components/ui';
import type { Proposal, ProposalResult } from '../types';
import { durationLabel, formatDate, formatDateTime, formatRange } from '../utils/time';
import { useAsync } from '../utils/useAsync';
import { useResources } from '../utils/useResources';

export default function CaseDetailPage() {
  const { id = '' } = useParams();
  const { user } = useAuth();
  const location = useLocation();
  const justCreated = (location.state as { created?: boolean } | null)?.created;

  const resources = useResources();
  const { lookup } = resources;
  const detail = useAsync(async () => {
    const canReadAudit = user?.role === 'ADMIN' || user?.role === 'SCHEDULER';
    const [c, assignments, audit] = await Promise.all([api.getCase(id), api.listAssignments(), canReadAudit ? api.listAudit(id) : Promise.resolve([])]);
    return { c, assignment: assignments.find((a) => a.caseId === id), audit };
  }, [id]);

  const [result, setResult] = useState<ProposalResult | null>(null);
  const [actionError, setActionError] = useState<Error | null>(null);
  const [busy, setBusy] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [cancelOpen, setCancelOpen] = useState(false);
  const [reason, setReason] = useState('');

  async function propose() {
    setBusy('propose');
    setActionError(null);
    setSuccess(null);
    try {
      setResult(await api.generateProposals(id));
    } catch (e) {
      setActionError(e as Error);
    } finally {
      setBusy(null);
    }
  }

  async function approve(p: Proposal) {
    setBusy(p.id);
    setActionError(null);
    try {
      await api.approveProposal(p);
      setResult(null);
      setSuccess(`Approved: ${lookup.room(p.roomId)}, ${formatRange(p.start, p.end)}. The OR board is updated.`);
      detail.reload();
    } catch (e) {
      setActionError(e as Error);
      // Someone else changed the schedule: old proposals are no longer trustworthy.
      if (e instanceof ApiError && (e.code === 'STALE_PROPOSAL' || e.code === 'INVALID_TRANSITION')) {
        setResult(null);
        detail.reload();
      }
    } finally {
      setBusy(null);
    }
  }

  async function cancelCase() {
    setBusy('cancel');
    setActionError(null);
    try {
      await api.cancelCase(id, reason);
      setCancelOpen(false);
      setReason('');
      setResult(null);
      setSuccess('Case cancelled. Its room time has been released.');
      detail.reload();
    } catch (e) {
      setActionError(e as Error);
    } finally {
      setBusy(null);
    }
  }

  if ((detail.loading && !detail.data) || (resources.loading && !resources.data)) return <Loading />;
  if (detail.error) return <ErrorBox error={detail.error} onRetry={detail.reload} />;
  if (!detail.data) return null;

  const { c, assignment, audit } = detail.data;
  const hasRankedScores = result?.ranking !== 'FEASIBILITY_ONLY';
  const surgeon = lookup.person(c.surgeonId);
  const canSchedule = can(user, 'schedule') && c.status === 'SUBMITTED';
  const canCancel = can(user, 'cancelCase') && (c.status === 'SUBMITTED' || c.status === 'SCHEDULED')
    && (user?.role !== 'SURGEON' || user.staffId === c.surgeonId);

  return (
    <>
      <p className="breadcrumb"><Link to="/cases">Surgery cases</Link> / {c.code}</p>
      <PageHeader
        title={`${c.code} · ${c.procedure}`}
        subtitle={<span className="row gap-s"><StatusBadge status={c.status} /> <PriorityBadge priority={c.priority} /></span>}
        actions={
          <>
            {canCancel && <button className="btn btn-danger-ghost" onClick={() => setCancelOpen((o) => !o)}>Cancel case</button>}
            {canSchedule && (
              <button className="btn btn-primary" onClick={propose} disabled={busy === 'propose'}>
                {busy === 'propose' ? 'Finding slots…' : result ? 'Generate again' : 'Find available slots'}
              </button>
            )}
          </>
        }
      />

      {justCreated && !success && !actionError && !result && c.status === 'SUBMITTED' && <div className="alert alert-success" role="status">Case submitted. The scheduler can now find a slot for it.</div>}
      {success && <div className="alert alert-success" role="status">{success}</div>}
      {actionError && <ErrorBox error={actionError} />}

      {cancelOpen && (
        <div className="card cancel-box">
          <label>
            Why is this case cancelled? <small className="muted">(saved in the audit history)</small>
            <input value={reason} onChange={(e) => setReason(e.target.value)} placeholder="e.g. Surgeon requested a later date" autoFocus />
          </label>
          <div className="form-actions">
            <button className="btn btn-ghost" onClick={() => setCancelOpen(false)}>Keep case</button>
            <button className="btn btn-danger" onClick={cancelCase} disabled={!reason.trim() || busy === 'cancel'}>Confirm cancellation</button>
          </div>
        </div>
      )}

      <div className="detail-grid">
        <section className="card">
          <h2>Case details</h2>
          <dl className="facts">
            <dt>Surgeon</dt><dd>{surgeon?.name ?? '—'}</dd>
            <dt>Duration</dt><dd>{durationLabel(c.durationMin)}</dd>
            <dt>Planning day</dt><dd>{formatDate(c.preferredDate)} · {c.preferredWindow.toLowerCase()}</dd>
            <dt>Room needs</dt><dd>{c.requiredCapabilities.map((x) => <Chip key={x}>{x}</Chip>)}</dd>
            <dt>Equipment</dt><dd>{c.requiredEquipmentTypes.length ? c.requiredEquipmentTypes.map((x) => <Chip key={x}>{x}</Chip>) : 'None'}</dd>
            <dt>Submitted</dt><dd>{formatDateTime(c.createdAt)}</dd>
            {c.notes && (<><dt>Notes</dt><dd>{c.notes}</dd></>)}
          </dl>
        </section>

        <section className="card">
          <h2>Assignment</h2>
          {assignment ? (
            <dl className="facts">
              <dt>Room</dt><dd><strong>{lookup.room(assignment.roomId)}</strong></dd>
              <dt>Time</dt><dd>{formatDate(assignment.start.slice(0, 10))}, {formatRange(assignment.start, assignment.end)}</dd>
              <dt>Turnover until</dt><dd>{assignment.turnoverEnd === assignment.end ? 'No buffer recorded' : assignment.turnoverEnd.slice(11, 16)}</dd>
              <dt>Team</dt><dd>{assignment.staffIds.map((sid) => <Chip key={sid}>{lookup.person(sid)?.name ?? sid}</Chip>)}</dd>
              <dt>Equipment</dt><dd>{assignment.equipmentIds.length ? assignment.equipmentIds.map((eid) => <Chip key={eid}>{lookup.equipment(eid)}</Chip>) : 'None'}</dd>
            </dl>
          ) : (
            <Empty title={c.status === 'CANCELLED' ? 'Cancelled — no room assigned' : 'Not scheduled yet'}>
              {c.status === 'SUBMITTED' && (canSchedule ? 'Use "Find available slots" to see ranked options.' : 'Waiting for the OR scheduler.')}
            </Empty>
          )}
        </section>
      </div>

      {result && (
        <section className="proposals" aria-label="Proposals">
          <div className="section-head">
            <h2>{hasRankedScores ? 'Ranked proposals' : 'Available room slots'}</h2>
            <p className="muted">{hasRankedScores
              ? 'Every option already passes all hard rules (room capability, staff qualification and availability, equipment, turnover buffer). The score only compares soft preferences.'
              : result.scopeNote ?? 'Room activity, required capabilities, and recorded downtime are checked. Staff, equipment, existing bookings, and turnover are not checked.'}</p>
          </div>

          {result.proposals.length === 0 ? (
            <Empty title="No feasible slot on this day">See the reasons below. Try another day or adjust the requirements.</Empty>
          ) : (
            <div className="proposal-grid">
              {result.proposals.map((p, i) => (
                <article key={p.id} className={`card proposal ${hasRankedScores && i === 0 ? 'best' : ''}`}>
                  <header>
                    <span className="rank">{hasRankedScores ? `#${i + 1}${i === 0 ? ' · Best match' : ''}` : `Option ${i + 1}`}</span>
                    {hasRankedScores && <div className="score" aria-label={`Score ${p.score} out of 100`}>
                      <strong>{p.score}</strong><small>/100</small>
                    </div>}
                  </header>
                  <h3>{lookup.room(p.roomId)} · {formatRange(p.start, p.end)}</h3>
                  {hasRankedScores && <div className="meter" aria-hidden><div style={{ width: `${p.score}%` }} /></div>}
                  <ul className="reasons">
                    {p.reasons.map((r) => <li key={r} className={r.startsWith('−') ? 'neg' : 'pos'}>{r}</li>)}
                  </ul>
                  <div className="team">
                    {p.staffIds.map((sid) => {
                      const person = lookup.person(sid);
                      return <Chip key={sid}>{person?.name ?? sid}<small> · {person?.role.replace('_', ' ').toLowerCase()}</small></Chip>;
                    })}
                    {p.equipmentIds.map((eid) => <Chip key={eid}>{lookup.equipment(eid)}</Chip>)}
                  </div>
                  <button className="btn btn-primary btn-block" onClick={() => approve(p)} disabled={!!busy}>
                    {busy === p.id ? 'Approving…' : 'Approve this slot'}
                  </button>
                </article>
              ))}
            </div>
          )}

          {result.rejections.length > 0 && (
            <details className="card rejections" open={result.proposals.length === 0}>
              <summary>Why other rooms were not proposed ({result.rejections.length})</summary>
              <ul>
                {result.rejections.map((r) => <li key={r.roomId}>{r.reason}</li>)}
              </ul>
            </details>
          )}
        </section>
      )}

      <section className="card">
        <h2>History</h2>
        {audit.length === 0 ? <Empty title="No events yet" /> : (
          <ol className="timeline">
            {audit.map((e) => (
              <li key={e.id}>
                <span className={`dot dot-${e.action.toLowerCase()}`} aria-hidden />
                <div>
                  <strong>{e.summary}</strong>
                  <small className="muted">{formatDateTime(e.at)} · {e.actorName} ({e.actorRole.toLowerCase()})</small>
                </div>
              </li>
            ))}
          </ol>
        )}
      </section>
    </>
  );
}
