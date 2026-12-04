// Small shared UI pieces: status badges and the loading / error / empty states every screen uses.

import type { ReactNode } from 'react';
import { ApiError } from '../api';
import type { CaseStatus, Priority } from '../types';

const statusText: Record<CaseStatus, string> = {
  SUBMITTED: 'Waiting', SCHEDULED: 'Scheduled', CANCELLED: 'Cancelled', COMPLETED: 'Completed',
};

export function StatusBadge({ status }: { status: CaseStatus }) {
  return <span className={`badge status-${status.toLowerCase()}`}>{statusText[status]}</span>;
}

export function PriorityBadge({ priority }: { priority: Priority }) {
  return <span className={`badge priority-${priority.toLowerCase()}`}>{priority.charAt(0) + priority.slice(1).toLowerCase()}</span>;
}

export function Loading({ label = 'Loading…' }: { label?: string }) {
  return (
    <div className="state" role="status" aria-live="polite">
      <span className="spinner" aria-hidden /> {label}
    </div>
  );
}

const titles: Record<string, string> = {
  FORBIDDEN: 'Not allowed',
  VALIDATION_FAILED: 'Please check the form',
  STALE_PROPOSAL: 'Slot is no longer free',
  INVALID_TRANSITION: 'Action not possible',
  NETWORK_ERROR: 'Server not reachable',
};

export function ErrorBox({ error, onRetry }: { error: Error; onRetry?: () => void }) {
  const code = error instanceof ApiError ? error.code : 'ERROR';
  return (
    <div className="alert alert-error" role="alert">
      <div>
        <strong>{titles[code] ?? 'Something went wrong'}</strong>
        <p>{error.message}</p>
      </div>
      {onRetry && <button className="btn btn-ghost" onClick={onRetry}>Try again</button>}
    </div>
  );
}

export function Empty({ title, children }: { title: string; children?: ReactNode }) {
  return (
    <div className="state state-empty">
      <strong>{title}</strong>
      {children && <div>{children}</div>}
    </div>
  );
}

export function PageHeader({ title, subtitle, actions }: { title: string; subtitle?: ReactNode; actions?: ReactNode }) {
  return (
    <header className="page-header">
      <div>
        <h1>{title}</h1>
        {subtitle && <p className="muted">{subtitle}</p>}
      </div>
      {actions && <div className="page-actions">{actions}</div>}
    </header>
  );
}

export function Chip({ children }: { children: ReactNode }) {
  return <span className="chip">{children}</span>;
}
