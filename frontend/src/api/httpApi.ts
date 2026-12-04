// Real backend adapter (Spring Boot REST API). Endpoints follow frontend/API_CONTRACT.md.
// Enable it with VITE_USE_MOCKS=false and VITE_API_URL=http://localhost:8080/api/v1 in .env.local

import type { Assignment, AuditEvent, NewCaseInput, Proposal, ProposalResult, Resources, SurgeryCase, User } from '../types';
import { ApiError, session, type SurgiFlowApi } from './types';

const BASE_URL = (import.meta.env.VITE_API_URL as string | undefined) ?? 'http://localhost:8080/api/v1';

async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      method,
      headers: {
        'Content-Type': 'application/json',
        ...(session.token ? { Authorization: `Bearer ${session.token}` } : {}),
      },
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError(0, 'NETWORK_ERROR', 'Cannot reach the server. Is the backend running?');
  }

  if (!response.ok) {
    let payload: { code?: string; message?: string; fieldErrors?: Record<string, string> } = {};
    try { payload = await response.json(); } catch { /* body was not JSON */ }
    throw new ApiError(response.status, payload.code ?? `HTTP_${response.status}`, payload.message ?? response.statusText, payload.fieldErrors ?? {});
  }
  if (response.status === 204) return undefined as T;
  return (await response.json()) as T;
}

const qs = (params: Record<string, string | undefined>) => {
  const entries = Object.entries(params).filter(([, v]) => v) as [string, string][];
  return entries.length ? `?${new URLSearchParams(entries).toString()}` : '';
};

export const httpApi: SurgiFlowApi = {
  listDemoUsers: () => request<User[]>('GET', '/auth/demo-users'),
  login: (email) => request<{ user: User; token: string }>('POST', '/auth/login', { email }),

  listCases: () => request<SurgeryCase[]>('GET', '/cases'),
  getCase: (id) => request<SurgeryCase>('GET', `/cases/${id}`),
  createCase: (input: NewCaseInput) => request<SurgeryCase>('POST', '/cases', input),
  cancelCase: (id, reason) => request<SurgeryCase>('POST', `/cases/${id}/cancel`, { reason }),

  generateProposals: (caseId) => request<ProposalResult>('POST', `/cases/${caseId}/proposals`),
  approveProposal: (proposal: Proposal) => request<Assignment>('POST', `/cases/${proposal.caseId}/assignments`, proposal),

  listAssignments: (date) => request<Assignment[]>('GET', `/assignments${qs({ date })}`),
  getResources: () => request<Resources>('GET', '/resources'),
  listAudit: (entityId) => request<AuditEvent[]>('GET', `/audit${qs({ entityId })}`),
};
