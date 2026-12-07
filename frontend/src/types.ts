// Domain types shared by every screen.
// They mirror the backend entities in the SurgiFlow architecture plan (section 7).
// Date-times are local ISO strings without a time zone, e.g. "2026-12-07T08:30".

export type Role = 'SCHEDULER' | 'SURGEON' | 'ANESTHESIA' | 'NURSE' | 'ADMIN';

export interface User {
  id: string;
  name: string;
  email: string;
  role: Role;
  staffId?: string; // link to StaffMember for clinical users
}

export type Capability = 'GENERAL' | 'CARDIAC' | 'ORTHO' | 'NEURO' | 'LAPAROSCOPIC';

export type Priority = 'ELECTIVE' | 'URGENT' | 'EMERGENCY';

export type CaseStatus = 'SUBMITTED' | 'SCHEDULED' | 'CANCELLED' | 'COMPLETED';

export type PreferredWindow = 'MORNING' | 'AFTERNOON' | 'ANY';

export interface SurgeryCase {
  id: string;
  code: string; // synthetic identifier, never a real patient id
  procedure: string;
  surgeonId: string;
  requestedById: string;
  priority: Priority;
  durationMin: number;
  requiredCapabilities: Capability[];
  requiredEquipmentTypes: string[];
  preferredDate: string; // YYYY-MM-DD
  preferredWindow: PreferredWindow;
  status: CaseStatus;
  createdAt: string;
  notes?: string;
}

export interface NewCaseInput {
  procedure: string;
  surgeonId: string;
  priority: Priority;
  durationMin: number;
  requiredCapabilities: Capability[];
  requiredEquipmentTypes: string[];
  preferredDate: string;
  preferredWindow: PreferredWindow;
  notes?: string;
}

export interface OperatingRoom {
  id: string;
  name: string;
  capabilities: Capability[];
  active: boolean;
}

export type StaffRole = 'SURGEON' | 'ANESTHESIOLOGIST' | 'SCRUB_NURSE' | 'NURSE' | 'TECHNICIAN' | 'OTHER';

export interface StaffMember {
  id: string;
  name: string;
  role: StaffRole;
  qualifications: Capability[];
  active: boolean;
}

export interface Equipment {
  id: string;
  name: string;
  type: string;
  status: 'AVAILABLE' | 'MAINTENANCE';
}

export interface Assignment {
  id: string;
  caseId: string;
  roomId: string;
  start: string;
  end: string;
  turnoverEnd: string; // room is blocked until this time for cleaning/setup
  staffIds: string[];
  equipmentIds: string[];
  status: 'APPROVED' | 'CANCELLED';
  version: number;
}

export interface Proposal {
  id: string;
  caseId: string;
  roomId: string;
  start: string;
  end: string;
  staffIds: string[];
  equipmentIds: string[];
  score: number;
  reasons: string[]; // why this option got its score
}

export interface Rejection {
  roomId: string;
  reason: string;
}

export interface ProposalResult {
  caseId: string;
  generatedAt: string;
  proposals: Proposal[];
  rejections: Rejection[];
  ranking?: 'SCORED' | 'FEASIBILITY_ONLY';
  scopeNote?: string;
}

export interface AuditEvent {
  id: string;
  at: string;
  actorName: string;
  actorRole: Role;
  action: string;
  entity: 'CASE' | 'ASSIGNMENT' | 'AUTH';
  entityId: string;
  summary: string;
}

export interface Resources {
  rooms: OperatingRoom[];
  staff: StaffMember[];
  equipment: Equipment[];
}
