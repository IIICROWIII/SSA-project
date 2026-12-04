import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { ApiError, api } from '../api';
import { useAuth } from '../auth/AuthContext';
import { ErrorBox, Loading, PageHeader } from '../components/ui';
import { DEMO_DATE } from '../mocks/fixtures';
import type { Capability, NewCaseInput, Priority } from '../types';
import { useResources } from '../utils/useResources';

const CAPABILITIES: Capability[] = ['GENERAL', 'LAPAROSCOPIC', 'CARDIAC', 'ORTHO', 'NEURO'];
const PRIORITIES: { value: Priority; hint: string }[] = [
  { value: 'ELECTIVE', hint: 'Planned, can wait' },
  { value: 'URGENT', hint: 'Within 24–48 hours' },
  { value: 'EMERGENCY', hint: 'As soon as possible' },
];

export default function NewCasePage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const resources = useResources();
  const isSurgeon = user?.role === 'SURGEON';

  const [form, setForm] = useState<NewCaseInput>({
    procedure: '',
    surgeonId: isSurgeon ? user?.staffId ?? '' : '',
    priority: 'ELECTIVE',
    durationMin: 60,
    requiredCapabilities: ['GENERAL'],
    requiredEquipmentTypes: [],
    preferredDate: DEMO_DATE,
    preferredWindow: 'ANY',
    notes: '',
  });
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [error, setError] = useState<Error | null>(null);
  const [saving, setSaving] = useState(false);

  const set = <K extends keyof NewCaseInput>(key: K, value: NewCaseInput[K]) => {
    setForm((f) => ({ ...f, [key]: value }));
    setFieldErrors((e) => ({ ...e, [key]: '' }));
  };

  const toggle = <T,>(list: T[], item: T) => (list.includes(item) ? list.filter((x) => x !== item) : [...list, item]);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setError(null);
    setFieldErrors({});
    try {
      const created = await api.createCase(form);
      navigate(`/cases/${created.id}`, { state: { created: true } });
    } catch (err) {
      if (err instanceof ApiError && Object.keys(err.fieldErrors).length) setFieldErrors(err.fieldErrors);
      setError(err as Error);
    } finally {
      setSaving(false);
    }
  }

  if (resources.loading && !resources.data) return <Loading />;
  if (resources.error) return <ErrorBox error={resources.error} onRetry={resources.reload} />;

  const surgeons = resources.data?.staff.filter((s) => s.role === 'SURGEON' && s.active) ?? [];
  const equipmentTypes = Array.from(new Set(resources.data?.equipment.map((x) => x.type) ?? []));
  const err = (k: string) => fieldErrors[k] ? <span className="field-error" id={`${k}-error`}>{fieldErrors[k]}</span> : null;

  return (
    <>
      <PageHeader title="New surgery case" subtitle="Describe the procedure and what it needs. The scheduler will find a room and time." />

      {error && <ErrorBox error={error} />}

      <form className="card form" onSubmit={onSubmit} noValidate>
        <fieldset>
          <legend>Procedure</legend>
          <div className="grid-2">
            <label className={fieldErrors.procedure ? 'invalid' : ''}>
              Procedure name
              <input value={form.procedure} onChange={(e) => set('procedure', e.target.value)} placeholder="e.g. Laparoscopic appendectomy" aria-invalid={!!fieldErrors.procedure} aria-describedby="procedure-error" />
              {err('procedure')}
            </label>
            <label className={fieldErrors.surgeonId ? 'invalid' : ''}>
              Responsible surgeon
              <select value={form.surgeonId} onChange={(e) => set('surgeonId', e.target.value)} disabled={isSurgeon} aria-invalid={!!fieldErrors.surgeonId}>
                <option value="">Choose a surgeon…</option>
                {surgeons.map((s) => <option key={s.id} value={s.id}>{s.name} ({s.qualifications.join(', ')})</option>)}
              </select>
              {err('surgeonId')}
            </label>
          </div>

          <div className="grid-2">
            <label className={fieldErrors.durationMin ? 'invalid' : ''}>
              Expected duration (minutes)
              <input type="number" min={15} step={15} value={form.durationMin} onChange={(e) => set('durationMin', Number(e.target.value))} aria-invalid={!!fieldErrors.durationMin} />
              {err('durationMin')}
            </label>
            <div className="field">
              <span>Priority <small className="muted">(set by the requesting clinician)</small></span>
              <div className="segmented" role="radiogroup" aria-label="Priority">
                {PRIORITIES.map((p) => (
                  <button type="button" key={p.value} role="radio" aria-checked={form.priority === p.value}
                    className={`${form.priority === p.value ? 'active' : ''} seg-${p.value.toLowerCase()}`}
                    onClick={() => set('priority', p.value)} title={p.hint}>
                    {p.value.charAt(0) + p.value.slice(1).toLowerCase()}
                  </button>
                ))}
              </div>
            </div>
          </div>
        </fieldset>

        <fieldset>
          <legend>Requirements</legend>
          <div className={`field ${fieldErrors.requiredCapabilities ? 'invalid' : ''}`}>
            <span>Required room capabilities</span>
            <div className="checks">
              {CAPABILITIES.map((c) => (
                <label key={c} className="check">
                  <input type="checkbox" checked={form.requiredCapabilities.includes(c)} onChange={() => set('requiredCapabilities', toggle(form.requiredCapabilities, c))} />
                  {c.charAt(0) + c.slice(1).toLowerCase()}
                </label>
              ))}
            </div>
            {err('requiredCapabilities')}
          </div>
          <div className="field">
            <span>Required equipment</span>
            <div className="checks">
              {equipmentTypes.map((t) => (
                <label key={t} className="check">
                  <input type="checkbox" checked={form.requiredEquipmentTypes.includes(t)} onChange={() => set('requiredEquipmentTypes', toggle(form.requiredEquipmentTypes, t))} />
                  {t}
                </label>
              ))}
            </div>
          </div>
        </fieldset>

        <fieldset>
          <legend>Timing preference</legend>
          <div className="grid-2">
            <label className={fieldErrors.preferredDate ? 'invalid' : ''}>
              Planning day
              <input type="date" value={form.preferredDate} onChange={(e) => set('preferredDate', e.target.value)} />
              {err('preferredDate')}
            </label>
            <div className="field">
              <span>Preferred time of day</span>
              <div className="segmented" role="radiogroup" aria-label="Preferred time of day">
                {(['MORNING', 'AFTERNOON', 'ANY'] as const).map((w) => (
                  <button type="button" key={w} role="radio" aria-checked={form.preferredWindow === w} className={form.preferredWindow === w ? 'active' : ''} onClick={() => set('preferredWindow', w)}>
                    {w.charAt(0) + w.slice(1).toLowerCase()}
                  </button>
                ))}
              </div>
            </div>
          </div>
          <label>
            Notes for the scheduler <small className="muted">(no patient-identifying information)</small>
            <textarea rows={3} value={form.notes} onChange={(e) => set('notes', e.target.value)} />
          </label>
        </fieldset>

        <div className="form-actions">
          <button type="button" className="btn btn-ghost" onClick={() => navigate(-1)}>Cancel</button>
          <button className="btn btn-primary" disabled={saving}>{saving ? 'Submitting…' : 'Submit case'}</button>
        </div>
      </form>
    </>
  );
}
