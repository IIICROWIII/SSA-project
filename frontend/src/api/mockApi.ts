// In-browser fake backend. Data is kept in localStorage so two browser tabs share it.
// This lets us demo the "stale proposal" rule: approve in one tab, then try the same slot in another tab.

import * as fx from '../mocks/fixtures';
import { findConflict, generateProposals } from '../scheduling/mockScheduler';
import type { Assignment, AuditEvent, NewCaseInput, Role, SurgeryCase, User } from '../types';
import { TURNOVER_MIN, datePart, formatRange, fromMinutes, nowIso, toMinutes } from '../utils/time';
import { ApiError, session, type SurgiFlowApi } from './types';

const STORAGE_KEY = 'surgiflow-mock-db-v1';
const LATENCY_MS = 250;

interface Db {
  cases: SurgeryCase[];
  assignments: Assignment[];
  audit: AuditEvent[];
  seq: number;
}

function freshDb(): Db {
  return {
    cases: structuredClone(fx.cases),
    assignments: structuredClone(fx.assignments),
    audit: structuredClone(fx.auditEvents).sort((a, b) => b.at.localeCompare(a.at)),
    seq: 100,
  };
}

let memoryDb: Db | null = null; // fallback when localStorage is not available

function load(): Db {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return JSON.parse(raw) as Db;
  } catch { /* storage blocked: use memory */ }
  if (!memoryDb) memoryDb = freshDb();
  return memoryDb;
}

function save(db: Db) {
  memoryDb = db;
  try { localStorage.setItem(STORAGE_KEY, JSON.stringify(db)); } catch { /* ignore */ }
}

export function resetMockData() {
  memoryDb = freshDb();
  save(memoryDb);
}

const delay = <T,>(value: T) => new Promise<T>((resolve) => setTimeout(() => resolve(value), LATENCY_MS));

function requireUser(): User {
  if (!session.user) throw new ApiError(401, 'UNAUTHENTICATED', 'Please sign in first.');
  return session.user;
}

function requireRole(...roles: Role[]): User {
  const user = requireUser();
  if (!roles.includes(user.role)) {
    throw new ApiError(403, 'FORBIDDEN', `Your role (${user.role}) is not allowed to do this. Required: ${roles.join(' or ')}.`);
  }
  return user;
}

function audit(db: Db, user: User, action: string, entity: AuditEvent['entity'], entityId: string, summary: string) {
  db.seq++;
  db.audit.unshift({ id: `ev${db.seq}`, at: nowIso(), actorName: user.name, actorRole: user.role, action, entity, entityId, summary });
}

function snapshot(db: Db) {
  return {
    rooms: fx.rooms,
    staff: fx.staff,
    equipment: fx.equipment,
    assignments: db.assignments.filter((a) => a.status === 'APPROVED'),
  };
}

function validate(input: NewCaseInput) {
  const errors: Record<string, string> = {};
  if (!input.procedure.trim()) errors.procedure = 'Procedure name is required.';
  if (!input.surgeonId) errors.surgeonId = 'Choose the responsible surgeon.';
  if (!Number.isFinite(input.durationMin) || input.durationMin <= 0) errors.durationMin = 'Duration must be a positive number.';
  else if (input.durationMin > 600) errors.durationMin = 'Duration cannot exceed the 10-hour operating day.';
  else if (input.durationMin % 15 !== 0) errors.durationMin = 'Use steps of 15 minutes.';
  if (input.requiredCapabilities.length === 0) errors.requiredCapabilities = 'Select at least one required room capability.';
  if (!input.preferredDate) errors.preferredDate = 'Choose a planning date.';
  if (Object.keys(errors).length) throw new ApiError(400, 'VALIDATION_FAILED', 'Some fields need attention.', errors);
}

export const mockApi: SurgiFlowApi = {
  async listUsers() { return delay(fx.users); },

  async bootstrapState() { return delay({ required: false }); },
  async bootstrapAdmin() { throw new ApiError(409, 'BOOTSTRAP_DISABLED', 'Initial account setup is available only in the real backend.'); },
  async createUser() { throw new ApiError(501, 'NOT_IMPLEMENTED', 'Account management is available only in the real backend.'); },
  async createStaffMember() { throw new ApiError(501, 'NOT_IMPLEMENTED', 'Staff management is available only in the real backend.'); },

  async login(email, password) {
    if (!password.trim()) throw new ApiError(400, 'VALIDATION_FAILED', 'Password is required.');
    const user = fx.users.find((u) => u.email.toLowerCase() === email.toLowerCase());
    if (!user) throw new ApiError(401, 'INVALID_LOGIN', 'No demo account with this e-mail.');
    return delay({ user, token: `mock-token-${user.id}` });
  },

  async logout() { return delay(undefined); },

  async listCases() {
    requireUser();
    return delay(load().cases);
  },

  async getCase(id) {
    requireUser();
    const c = load().cases.find((x) => x.id === id);
    if (!c) throw new ApiError(404, 'NOT_FOUND', 'Case not found.');
    return delay(c);
  },

  async createCase(input) {
    const user = requireRole('SURGEON', 'SCHEDULER');
    validate(input);
    const db = load();
    db.seq++;
    const code = `SC-${1000 + db.cases.length + 1}`;
    const c: SurgeryCase = {
      ...input,
      procedure: input.procedure.trim(),
      id: `c${db.seq}`,
      code,
      requestedById: user.id,
      status: 'SUBMITTED',
      createdAt: nowIso(),
    };
    db.cases.unshift(c);
    audit(db, user, 'CASE_SUBMITTED', 'CASE', c.id, `Submitted ${code} ${c.procedure} (${c.priority}, ${c.durationMin} min)`);
    save(db);
    return delay(c);
  },

  async cancelCase(id, reason) {
    const user = requireRole('SCHEDULER', 'SURGEON');
    const db = load();
    const c = db.cases.find((x) => x.id === id);
    if (!c) throw new ApiError(404, 'NOT_FOUND', 'Case not found.');
    if (c.status === 'CANCELLED' || c.status === 'COMPLETED') {
      throw new ApiError(409, 'INVALID_TRANSITION', `A ${c.status.toLowerCase()} case cannot be cancelled.`);
    }
    if (user.role === 'SURGEON' && c.surgeonId !== user.staffId) {
      throw new ApiError(403, 'FORBIDDEN', 'Surgeons can only cancel their own cases.');
    }
    if (!reason.trim()) throw new ApiError(400, 'VALIDATION_FAILED', 'A reason is required.', { reason: 'A reason is required.' });
    c.status = 'CANCELLED';
    db.assignments.filter((a) => a.caseId === id && a.status === 'APPROVED').forEach((a) => {
      a.status = 'CANCELLED';
      a.version++;
    });
    audit(db, user, 'CASE_CANCELLED', 'CASE', c.id, `Cancelled ${c.code}: ${reason.trim()}`);
    save(db);
    return delay(c);
  },

  async generateProposals(caseId) {
    requireRole('SCHEDULER');
    const db = load();
    const c = db.cases.find((x) => x.id === caseId);
    if (!c) throw new ApiError(404, 'NOT_FOUND', 'Case not found.');
    if (c.status !== 'SUBMITTED') throw new ApiError(409, 'INVALID_TRANSITION', 'Only submitted cases can be scheduled.');
    return delay(generateProposals(c, snapshot(db)));
  },

  async approveProposal(p) {
    const user = requireRole('SCHEDULER');
    const db = load(); // fresh read = the "transaction" sees the latest state
    const c = db.cases.find((x) => x.id === p.caseId);
    if (!c) throw new ApiError(404, 'NOT_FOUND', 'Case not found.');
    if (c.status !== 'SUBMITTED') throw new ApiError(409, 'INVALID_TRANSITION', `Case is already ${c.status.toLowerCase()}.`);
    const conflict = findConflict(p, snapshot(db));
    if (conflict) {
      throw new ApiError(409, 'STALE_PROPOSAL', `This proposal is no longer valid: ${conflict}. Generate new proposals.`);
    }
    db.seq++;
    const turnoverEnd = fromMinutes(datePart(p.end), toMinutes(p.end) + TURNOVER_MIN);
    const assignment: Assignment = {
      id: `as${db.seq}`, caseId: p.caseId, roomId: p.roomId, start: p.start, end: p.end, turnoverEnd,
      staffIds: p.staffIds, equipmentIds: p.equipmentIds, status: 'APPROVED', version: 1,
    };
    db.assignments.push(assignment);
    c.status = 'SCHEDULED';
    const room = fx.rooms.find((r) => r.id === p.roomId);
    audit(db, user, 'ASSIGNMENT_APPROVED', 'ASSIGNMENT', c.id, `Approved ${c.code} in ${room?.name}, ${formatRange(p.start, p.end)}`);
    save(db);
    return delay(assignment);
  },

  async listAssignments(date) {
    requireUser();
    const all = load().assignments.filter((a) => a.status === 'APPROVED');
    return delay(date ? all.filter((a) => datePart(a.start) === date) : all);
  },

  async getResources() {
    requireUser();
    return delay({ rooms: fx.rooms, staff: fx.staff, equipment: fx.equipment });
  },

  async listAudit(entityId) {
    requireUser();
    const events = load().audit;
    return delay(entityId ? events.filter((e) => e.entityId === entityId) : events);
  },
};
