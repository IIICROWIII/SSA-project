// Real backend adapter (Spring Boot REST API). Endpoints follow frontend/API_CONTRACT.md.
// Enable it with VITE_USE_MOCKS=false and VITE_API_URL=http://localhost:8080/api/v1 in .env.local

import type { Assignment, AuditEvent, NewCaseInput, Proposal, ProposalResult, Resources, SurgeryCase, User } from '../types';
import { ApiError, session, type SurgiFlowApi } from './types';

interface BackendScheduleCandidates {
  caseId: string;
  generatedAt: string;
  candidates: { roomId: string; startsAt: string; endsAt: string; explanation: string }[];
  excludedRooms: { roomId: string; reason: string }[];
  scopeNote: string;
}

interface BackendScheduledAssignment {
  id: string;
  caseId: string;
  roomId: string;
  startsAt: string;
  endsAt: string;
}

function toFrontendAssignment(value: BackendScheduledAssignment): Assignment {
  return {
    id: value.id,
    caseId: value.caseId,
    roomId: value.roomId,
    start: value.startsAt,
    end: value.endsAt,
    // The current backend does not derive turnover or assign staff/equipment.
    turnoverEnd: value.endsAt,
    staffIds: [],
    equipmentIds: [],
    status: 'APPROVED',
    version: 0,
  };
}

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
    let payload: {
      code?: string;
      message?: string;
      fieldErrors?: Record<string, string>;
      title?: string;
      detail?: string;
      errors?: Record<string, string>;
    } = {};
    try { payload = await response.json(); } catch { /* body was not JSON */ }
    throw new ApiError(
      response.status,
      payload.code ?? `HTTP_${response.status}`,
      payload.message ?? payload.detail ?? payload.title ?? response.statusText,
      payload.fieldErrors ?? payload.errors ?? {},
    );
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

  listCases: () => request<SurgeryCase[]>('GET', '/ui/cases'),
  getCase: (id) => request<SurgeryCase>('GET', `/ui/cases/${id}`),
  createCase: (input: NewCaseInput) => request<SurgeryCase>('POST', '/ui/cases', input),
  cancelCase: (id, reason) => request<SurgeryCase>('POST', `/cases/${id}/cancel`, { reason }),

  generateProposals: async (caseId) => {
    const result = await request<BackendScheduleCandidates>('GET', `/cases/${caseId}/schedule-candidates`);
    return {
      caseId: result.caseId,
      generatedAt: result.generatedAt,
      proposals: result.candidates.map((candidate, index) => ({
        id: `${result.caseId}:${candidate.roomId}:${index}`,
        caseId: result.caseId,
        roomId: candidate.roomId,
        start: candidate.startsAt,
        end: candidate.endsAt,
        staffIds: [],
        equipmentIds: [],
        score: 0,
        reasons: [candidate.explanation],
      })),
      rejections: result.excludedRooms,
      ranking: 'FEASIBILITY_ONLY' as const,
      scopeNote: result.scopeNote,
    };
  },
  approveProposal: async (proposal: Proposal) => {
    const assigned = await request<BackendScheduledAssignment>('POST', '/schedule-assignments', {
      caseId: proposal.caseId,
      roomId: proposal.roomId,
      startsAt: proposal.start,
    });
    return toFrontendAssignment(assigned);
  },

  listAssignments: async (date) => {
    const assignments = await request<BackendScheduledAssignment[]>('GET', `/assignments${qs({ date })}`);
    return assignments.map(toFrontendAssignment);
  },
  getResources: () => request<Resources>('GET', '/resources'),
  listAudit: (entityId) => request<AuditEvent[]>('GET', `/audit${qs({ entityId })}`),
};
