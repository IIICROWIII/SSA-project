// The contract between the frontend and the backend.
// Two implementations exist: mockApi (in-browser fake data) and httpApi (real Spring Boot REST API).
// Screens only talk to this interface, so switching to the real backend needs no screen changes
// (Adapter / Ports-and-Adapters pattern on the frontend side).

import type { Assignment, AuditEvent, NewCaseInput, Proposal, ProposalResult, Resources, StaffMember, StaffRole, SurgeryCase, User } from '../types';

export interface SurgiFlowApi {
  listUsers(): Promise<User[]>;
  createUser(input: { name: string; email: string; password: string; role: User['role']; staffId?: string }): Promise<User>;
  createStaffMember(input: { staffCode: string; role: Exclude<StaffRole, 'SCRUB_NURSE'>; capabilities: string[] }): Promise<StaffMember>;
  bootstrapState(): Promise<{ required: boolean }>;
  bootstrapAdmin(input: { name: string; email: string; password: string }): Promise<User>;
  login(email: string, password: string): Promise<{ user: User; token: string; expiresAt?: string }>;
  logout(): Promise<void>;

  listCases(): Promise<SurgeryCase[]>;
  getCase(id: string): Promise<SurgeryCase>;
  createCase(input: NewCaseInput): Promise<SurgeryCase>;
  cancelCase(id: string, reason: string): Promise<SurgeryCase>;

  generateProposals(caseId: string): Promise<ProposalResult>;
  approveProposal(proposal: Proposal): Promise<Assignment>;

  listAssignments(date?: string): Promise<Assignment[]>;
  getResources(managementView?: boolean): Promise<Resources>;
  listAudit(entityId?: string): Promise<AuditEvent[]>;
}

/** Error shape agreed with the backend: { code, message, fieldErrors? } */
export class ApiError extends Error {
  status: number;
  code: string;
  fieldErrors: Record<string, string>;

  constructor(status: number, code: string, message: string, fieldErrors: Record<string, string> = {}) {
    super(message);
    this.status = status;
    this.code = code;
    this.fieldErrors = fieldErrors;
  }
}

/** Session shared by both implementations (set by the AuthContext after login). */
export const session: { user: User | null; token: string | null } = { user: null, token: null };
