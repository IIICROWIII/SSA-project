// OR board: one row per operating room, one column per hour (08:00–18:00).
// Each approved case is a block; the hatched part after it is the turnover (cleaning/setup) buffer.

import { Link, useSearchParams } from 'react-router-dom';
import { api } from '../api';
import { can, useAuth } from '../auth/AuthContext';
import { Empty, ErrorBox, Loading, PageHeader, PriorityBadge } from '../components/ui';
import { DEMO_DATE } from '../mocks/fixtures';
import { DAY_END_MIN, DAY_START_MIN, durationLabel, formatDate, formatRange, shiftDate, toMinutes } from '../utils/time';
import { useAsync } from '../utils/useAsync';
import { useResources } from '../utils/useResources';

const DAY_LENGTH = DAY_END_MIN - DAY_START_MIN;
const hours = Array.from({ length: DAY_LENGTH / 60 + 1 }, (_, i) => DAY_START_MIN / 60 + i);

function pct(minutes: number) {
  return `${((minutes - DAY_START_MIN) / DAY_LENGTH) * 100}%`;
}

export default function BoardPage() {
  const { user } = useAuth();
  const [params, setParams] = useSearchParams();
  const date = params.get('date') ?? DEMO_DATE;
  const setDate = (d: string) => setParams({ date: d });

  const resources = useResources();
  const board = useAsync(async () => {
    const [assignments, cases] = await Promise.all([api.listAssignments(date), api.listCases()]);
    return { assignments, cases };
  }, [date]);

  const loading = resources.loading || board.loading;
  const error = resources.error ?? board.error;

  const rooms = resources.data?.rooms ?? [];
  const assignments = board.data?.assignments ?? [];
  const cases = board.data?.cases ?? [];
  const waiting = cases.filter((c) => c.status === 'SUBMITTED' && c.preferredDate === date);
  const activeRooms = rooms.filter((r) => r.active);
  const bookedMin = assignments.reduce((s, a) => s + toMinutes(a.end) - toMinutes(a.start), 0);
  const utilization = activeRooms.length ? Math.round((bookedMin / (activeRooms.length * DAY_LENGTH)) * 100) : 0;

  return (
    <>
      <PageHeader
        title="Operating room board"
        subtitle={formatDate(date)}
        actions={
          <div className="date-nav" role="group" aria-label="Change day">
            <button className="btn btn-ghost" onClick={() => setDate(shiftDate(date, -1))} aria-label="Previous day">←</button>
            <input type="date" value={date} onChange={(e) => e.target.value && setDate(e.target.value)} aria-label="Planning date" />
            <button className="btn btn-ghost" onClick={() => setDate(shiftDate(date, 1))} aria-label="Next day">→</button>
          </div>
        }
      />

      {error && <ErrorBox error={error} onRetry={() => { resources.reload(); board.reload(); }} />}
      {loading && !board.data && <Loading />}

      {board.data && resources.data && (
        <>
          <div className="kpis">
            <div className="kpi"><span>Scheduled cases</span><strong>{assignments.length}</strong></div>
            <div className="kpi"><span>Waiting for a slot</span><strong>{waiting.length}</strong></div>
            <div className="kpi"><span>Active rooms</span><strong>{activeRooms.length} / {rooms.length}</strong></div>
            <div className="kpi">
              <span>Room utilization</span>
              <strong>{utilization}%</strong>
              <div className="meter" aria-hidden><div style={{ width: `${utilization}%` }} /></div>
            </div>
          </div>

          <div className="board-layout">
            <section className="card board" aria-label="Room timeline">
              <div className="board-row board-head">
                <div className="board-room" />
                <div className="board-track">
                  {hours.map((h) => (
                    <span key={h} className="tick" style={{ left: pct(h * 60) }}>{String(h).padStart(2, '0')}:00</span>
                  ))}
                </div>
              </div>

              {rooms.map((room) => {
                const items = assignments.filter((a) => a.roomId === room.id);
                return (
                  <div key={room.id} className={`board-row ${room.active ? '' : 'inactive'}`}>
                    <div className="board-room">
                      <strong>{room.name}</strong>
                      <small>{room.active ? room.capabilities.filter((c) => c !== 'GENERAL').map((c) => c.charAt(0) + c.slice(1).toLowerCase()).join(', ') || 'General' : 'Out of service'}</small>
                    </div>
                    <div className="board-track">
                      {hours.map((h) => <span key={h} className="gridline" style={{ left: pct(h * 60) }} />)}
                      {items.map((a) => {
                        const c = cases.find((x) => x.id === a.caseId);
                        const s = toMinutes(a.start);
                        const e = toMinutes(a.end);
                        const t = toMinutes(a.turnoverEnd);
                        return (
                          <div key={a.id}>
                            <Link
                              to={`/cases/${a.caseId}`}
                              className={`block priority-${c?.priority.toLowerCase()}`}
                              style={{ left: pct(s), width: `${((e - s) / DAY_LENGTH) * 100}%` }}
                              title={`${c?.code} ${c?.procedure} · ${formatRange(a.start, a.end)}`}
                            >
                              <strong>{c?.code}</strong>
                              <span>{c?.procedure}</span>
                              <small>{formatRange(a.start, a.end)}</small>
                            </Link>
                            <div className="turnover" style={{ left: pct(e), width: `${((t - e) / DAY_LENGTH) * 100}%` }} title="Turnover buffer" />
                          </div>
                        );
                      })}
                    </div>
                  </div>
                );
              })}

              <div className="legend">
                <span><i className="sw sw-elective" /> Elective</span>
                <span><i className="sw sw-urgent" /> Urgent</span>
                <span><i className="sw sw-emergency" /> Emergency</span>
                <span><i className="sw sw-turnover" /> Turnover buffer (30 min)</span>
              </div>
            </section>

            <aside className="card waiting">
              <h2>Waiting for this day</h2>
              {waiting.length === 0 ? (
                <Empty title="Nothing waiting">All submitted cases for this day are scheduled.</Empty>
              ) : (
                <ul className="waiting-list">
                  {waiting
                    .sort((a, b) => ['EMERGENCY', 'URGENT', 'ELECTIVE'].indexOf(a.priority) - ['EMERGENCY', 'URGENT', 'ELECTIVE'].indexOf(b.priority))
                    .map((c) => (
                      <li key={c.id}>
                        <Link to={`/cases/${c.id}`}>
                          <div className="row-between">
                            <strong>{c.code}</strong>
                            <PriorityBadge priority={c.priority} />
                          </div>
                          <span>{c.procedure}</span>
                          <small className="muted">{durationLabel(c.durationMin)} · {resources.lookup.person(c.surgeonId)?.name}</small>
                          {can(user, 'schedule') && <span className="link-hint">Find a slot →</span>}
                        </Link>
                      </li>
                    ))}
                </ul>
              )}
            </aside>
          </div>
        </>
      )}
    </>
  );
}
