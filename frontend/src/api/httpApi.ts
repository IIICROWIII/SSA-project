// Real backend adapter (Spring Boot REST API). Endpoints follow frontend/API_CONTRACT.md.
// Enable it with VITE_USE_MOCKS=false and VITE_API_URL=http://localhost:8080/api/v1 in .env.local

import type { Assignment, AuditEvent, NewCaseInput, Proposal, Resources, StaffMember, StaffRole, SurgeryCase, User } from '../types';
import { ApiError, session, type SurgiFlowApi } from './types';

interface BackendScheduleCandidates {
  caseId: string;
  generatedAt: string;
  candidates: { id: string; roomId: string; startsAt: string; endsAt: string; staffIds: string[]; equipmentIds: string[]; score: number; reasons: string[]; explanation: string }[];
  excludedRooms: { roomId: string; reason: string }[];
  scopeNote: string;
}

interface BackendScheduledAssignment {
  id: string;
  caseId: string;
  roomId: string;
  startsAt: string;
  endsAt: string;
  turnoverEnd: string;
  staffIds: string[];
  equipmentIds: string[];
  status: 'APPROVED' | 'CANCELLED';
}

// GET /assignments uses the frontend adapter DTO (start/end); the approval
// endpoint returns the domain DTO (startsAt/endsAt). Accept both shapes.
interface BackendAssignmentListItem {
  id: string;
  caseId: string;
  roomId: string;
  start: string;
  end: string;
  turnoverEnd: string;
  staffIds: string[];
  equipmentIds: string[];
  status: 'APPROVED' | 'CANCELLED';
  version: number;
}

interface BackendStaffMember {
  id: string;
  staffCode: string;
  role: Exclude<StaffRole, 'SCRUB_NURSE'>;
  capabilities: string[];
  active: boolean;
}

function toFrontendAssignment(value: BackendScheduledAssignment | BackendAssignmentListItem): Assignment {
  const start = 'startsAt' in value ? value.startsAt : value.start;
  const end = 'endsAt' in value ? value.endsAt : value.end;
  return {
    id: value.id,
    caseId: value.caseId,
    roomId: value.roomId,
    start,
    end,
    turnoverEnd: value.turnoverEnd,
    staffIds: value.staffIds,
    equipmentIds: value.equipmentIds,
    status: value.status,
    version: 'version' in value ? value.version : 0,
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
  listUsers: () => request<User[]>('GET', '/auth/users'),
  bootstrapState: () => request<{ required: boolean }>('GET', '/auth/bootstrap-state'),
  bootstrapAdmin: (input) => request<User>('POST', '/auth/bootstrap', input),
  createUser: (input) => request<User>('POST', '/auth/users', input),
  createStaffMember: async (input) => {
    const value = await request<BackendStaffMember>('POST', '/staff-members', input);
    return {
      id: value.id,
      name: value.staffCode,
      role: value.role as StaffRole,
      qualifications: value.capabilities as StaffMember['qualifications'],
      active: value.active,
    };
  },
  login: (email, password) => request<{ user: User; token: string; expiresAt?: string }>('POST', '/auth/login', { email, password }),
  logout: () => request<void>('POST', '/auth/logout'),

  listCases: () => request<SurgeryCase[]>('GET', '/ui/cases'),
  getCase: (id) => request<SurgeryCase>('GET', `/ui/cases/${id}`),
  createCase: (input: NewCaseInput) => request<SurgeryCase>('POST', '/ui/cases', input),
  cancelCase: (id, reason) => request<SurgeryCase>('POST', `/ui/cases/${id}/cancel`, { reason }),

  generateProposals: async (caseId) => {
    const result = await request<BackendScheduleCandidates>('GET', `/cases/${caseId}/schedule-candidates`);
    return {
      caseId: result.caseId,
      generatedAt: result.generatedAt,
      proposals: result.candidates.map((candidate) => ({
        id: candidate.id,
        caseId: result.caseId,
        roomId: candidate.roomId,
        start: candidate.startsAt,
        end: candidate.endsAt,
        staffIds: candidate.staffIds,
        equipmentIds: candidate.equipmentIds,
        score: candidate.score,
        reasons: candidate.reasons,
      })),
      rejections: result.excludedRooms,
      ranking: 'SCORED' as const,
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
    const assignments = await request<BackendAssignmentListItem[]>('GET', `/assignments${qs({ date })}`);
    return assignments.map(toFrontendAssignment);
  },
  getResources: (managementView = false) => request<Resources>('GET', managementView ? '/resources' : '/ui/resources'),
  listAudit: (entityId) => request<AuditEvent[]>('GET', `/audit${qs({ entityId })}`),
};
