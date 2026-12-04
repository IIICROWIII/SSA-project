// The contract between the frontend and the backend.
// Two implementations exist: mockApi (in-browser fake data) and httpApi (real Spring Boot REST API).
// Screens only talk to this interface, so switching to the real backend needs no screen changes
// (Adapter / Ports-and-Adapters pattern on the frontend side).

import type { Assignment, AuditEvent, NewCaseInput, Proposal, ProposalResult, Resources, SurgeryCase, User } from '../types';

export interface SurgiFlowApi {
  /** Users offered on the demo login screen. */
  listDemoUsers(): Promise<User[]>;
  login(email: string): Promise<{ user: User; token: string }>;

  listCases(): Promise<SurgeryCase[]>;
  getCase(id: string): Promise<SurgeryCase>;
  createCase(input: NewCaseInput): Promise<SurgeryCase>;
  cancelCase(id: string, reason: string): Promise<SurgeryCase>;

  generateProposals(caseId: string): Promise<ProposalResult>;
  approveProposal(proposal: Proposal): Promise<Assignment>;

  listAssignments(date?: string): Promise<Assignment[]>;
  getResources(): Promise<Resources>;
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
