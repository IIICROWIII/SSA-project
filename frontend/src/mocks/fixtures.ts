// Synthetic demo data. Every name and case code here is fictional (privacy / KVKK).
// The backend seed data should follow the same shape so the UI works the same with the real API.

import type { Assignment, AuditEvent, Equipment, OperatingRoom, StaffMember, SurgeryCase, User } from '../types';

export const DEMO_DATE = '2026-12-07';

export const users: User[] = [
  { id: 'u1', name: 'Nur Yilmaz', email: 'scheduler@surgiflow.test', role: 'SCHEDULER' },
  { id: 'u2', name: 'Dr. Elif Kaya', email: 'elif.kaya@surgiflow.test', role: 'SURGEON', staffId: 's1' },
  { id: 'u3', name: 'Dr. Murat Demir', email: 'murat.demir@surgiflow.test', role: 'SURGEON', staffId: 's2' },
  { id: 'u5', name: 'Zeynep Acar', email: 'nurse@surgiflow.test', role: 'NURSE', staffId: 'n1' },
  { id: 'u4', name: 'Ali Korkmaz', email: 'admin@surgiflow.test', role: 'ADMIN' },
];

export const rooms: OperatingRoom[] = [
  { id: 'r1', name: 'OR-1', capabilities: ['GENERAL', 'LAPAROSCOPIC'], active: true },
  { id: 'r2', name: 'OR-2', capabilities: ['GENERAL', 'CARDIAC'], active: true },
  { id: 'r3', name: 'OR-3', capabilities: ['GENERAL', 'ORTHO'], active: true },
  { id: 'r4', name: 'OR-4', capabilities: ['GENERAL', 'NEURO'], active: true },
  { id: 'r5', name: 'OR-5', capabilities: ['GENERAL', 'ORTHO'], active: false },
];

export const staff: StaffMember[] = [
  { id: 's1', name: 'Dr. Elif Kaya', role: 'SURGEON', qualifications: ['GENERAL', 'LAPAROSCOPIC'], active: true },
  { id: 's2', name: 'Dr. Murat Demir', role: 'SURGEON', qualifications: ['CARDIAC'], active: true },
  { id: 's3', name: 'Dr. Selin Arslan', role: 'SURGEON', qualifications: ['ORTHO'], active: true },
  { id: 's4', name: 'Dr. Kerem Yildiz', role: 'SURGEON', qualifications: ['NEURO', 'GENERAL'], active: true },
  { id: 'a1', name: 'Dr. Ayse Celik', role: 'ANESTHESIOLOGIST', qualifications: ['GENERAL', 'ORTHO', 'LAPAROSCOPIC', 'NEURO'], active: true },
  { id: 'a2', name: 'Dr. Can Ozturk', role: 'ANESTHESIOLOGIST', qualifications: ['GENERAL', 'ORTHO', 'LAPAROSCOPIC'], active: true },
  { id: 'a3', name: 'Dr. Deniz Sahin', role: 'ANESTHESIOLOGIST', qualifications: ['CARDIAC', 'NEURO', 'GENERAL'], active: true },
  { id: 'n1', name: 'Zeynep Acar', role: 'SCRUB_NURSE', qualifications: ['GENERAL', 'LAPAROSCOPIC'], active: true },
  { id: 'n2', name: 'Emre Koc', role: 'SCRUB_NURSE', qualifications: ['CARDIAC', 'GENERAL'], active: true },
  { id: 'n3', name: 'Burak Aydin', role: 'SCRUB_NURSE', qualifications: ['ORTHO', 'GENERAL'], active: true },
  { id: 'n4', name: 'Hande Polat', role: 'SCRUB_NURSE', qualifications: ['NEURO', 'ORTHO', 'GENERAL'], active: true },
];

export const equipment: Equipment[] = [
  { id: 'e1', name: 'Laparoscopy tower #1', type: 'Laparoscopy tower', status: 'AVAILABLE' },
  { id: 'e2', name: 'Laparoscopy tower #2', type: 'Laparoscopy tower', status: 'AVAILABLE' },
  { id: 'e3', name: 'Heart-lung machine #1', type: 'Heart-lung machine', status: 'AVAILABLE' },
  { id: 'e4', name: 'C-arm X-ray #1', type: 'C-arm X-ray', status: 'AVAILABLE' },
  { id: 'e5', name: 'C-arm X-ray #2', type: 'C-arm X-ray', status: 'MAINTENANCE' },
  { id: 'e6', name: 'Neuro microscope #1', type: 'Neuro microscope', status: 'AVAILABLE' },
];

export const equipmentTypes = Array.from(new Set(equipment.map((e) => e.type)));

export const cases: SurgeryCase[] = [
  {
    id: 'c1', code: 'SC-1001', procedure: 'Laparoscopic cholecystectomy', surgeonId: 's1', requestedById: 'u2',
    priority: 'ELECTIVE', durationMin: 90, requiredCapabilities: ['GENERAL', 'LAPAROSCOPIC'],
    requiredEquipmentTypes: ['Laparoscopy tower'], preferredDate: DEMO_DATE, preferredWindow: 'MORNING',
    status: 'SCHEDULED', createdAt: '2026-12-01T09:12',
  },
  {
    id: 'c2', code: 'SC-1002', procedure: 'Coronary artery bypass graft', surgeonId: 's2', requestedById: 'u3',
    priority: 'URGENT', durationMin: 240, requiredCapabilities: ['CARDIAC'],
    requiredEquipmentTypes: ['Heart-lung machine'], preferredDate: DEMO_DATE, preferredWindow: 'MORNING',
    status: 'SCHEDULED', createdAt: '2026-12-01T10:40',
  },
  {
    id: 'c3', code: 'SC-1003', procedure: 'Total knee replacement', surgeonId: 's3', requestedById: 'u1',
    priority: 'ELECTIVE', durationMin: 120, requiredCapabilities: ['ORTHO'],
    requiredEquipmentTypes: ['C-arm X-ray'], preferredDate: DEMO_DATE, preferredWindow: 'AFTERNOON',
    status: 'SCHEDULED', createdAt: '2026-12-02T08:05',
  },
  {
    id: 'c4', code: 'SC-1004', procedure: 'Inguinal hernia repair', surgeonId: 's1', requestedById: 'u2',
    priority: 'ELECTIVE', durationMin: 60, requiredCapabilities: ['GENERAL'],
    requiredEquipmentTypes: [], preferredDate: DEMO_DATE, preferredWindow: 'AFTERNOON',
    status: 'SUBMITTED', createdAt: '2026-12-03T11:20',
  },
  {
    id: 'c5', code: 'SC-1005', procedure: 'Lumbar discectomy', surgeonId: 's4', requestedById: 'u1',
    priority: 'URGENT', durationMin: 150, requiredCapabilities: ['NEURO'],
    requiredEquipmentTypes: ['Neuro microscope'], preferredDate: DEMO_DATE, preferredWindow: 'MORNING',
    status: 'SUBMITTED', createdAt: '2026-12-03T14:02',
  },
  {
    id: 'c6', code: 'SC-1006', procedure: 'Aortic valve replacement', surgeonId: 's2', requestedById: 'u3',
    priority: 'ELECTIVE', durationMin: 210, requiredCapabilities: ['CARDIAC'],
    requiredEquipmentTypes: ['Heart-lung machine'], preferredDate: DEMO_DATE, preferredWindow: 'AFTERNOON',
    status: 'SUBMITTED', createdAt: '2026-12-04T09:30',
  },
  {
    id: 'c7', code: 'SC-1007', procedure: 'Appendectomy', surgeonId: 's4', requestedById: 'u1',
    priority: 'EMERGENCY', durationMin: 60, requiredCapabilities: ['GENERAL'],
    requiredEquipmentTypes: [], preferredDate: DEMO_DATE, preferredWindow: 'ANY',
    status: 'SUBMITTED', createdAt: '2026-12-04T12:15',
  },
  {
    id: 'c8', code: 'SC-1008', procedure: 'Shoulder arthroscopy', surgeonId: 's3', requestedById: 'u1',
    priority: 'ELECTIVE', durationMin: 90, requiredCapabilities: ['ORTHO'],
    requiredEquipmentTypes: ['C-arm X-ray'], preferredDate: '2026-12-08', preferredWindow: 'MORNING',
    status: 'CANCELLED', createdAt: '2026-12-02T15:45',
  },
];

export const assignments: Assignment[] = [
  {
    id: 'as1', caseId: 'c1', roomId: 'r1', start: `${DEMO_DATE}T08:00`, end: `${DEMO_DATE}T09:30`,
    turnoverEnd: `${DEMO_DATE}T10:00`, staffIds: ['s1', 'a2', 'n1'], equipmentIds: ['e1'], status: 'APPROVED', version: 1,
  },
  {
    id: 'as2', caseId: 'c2', roomId: 'r2', start: `${DEMO_DATE}T08:30`, end: `${DEMO_DATE}T12:30`,
    turnoverEnd: `${DEMO_DATE}T13:00`, staffIds: ['s2', 'a3', 'n2'], equipmentIds: ['e3'], status: 'APPROVED', version: 1,
  },
  {
    id: 'as3', caseId: 'c3', roomId: 'r3', start: `${DEMO_DATE}T13:00`, end: `${DEMO_DATE}T15:00`,
    turnoverEnd: `${DEMO_DATE}T15:30`, staffIds: ['s3', 'a1', 'n3'], equipmentIds: ['e4'], status: 'APPROVED', version: 1,
  },
];

export const auditEvents: AuditEvent[] = [
  { id: 'ev1', at: '2026-12-01T09:12', actorName: 'Dr. Elif Kaya', actorRole: 'SURGEON', action: 'CASE_SUBMITTED', entity: 'CASE', entityId: 'c1', summary: 'Submitted SC-1001 Laparoscopic cholecystectomy (ELECTIVE, 90 min)' },
  { id: 'ev2', at: '2026-12-01T10:40', actorName: 'Dr. Murat Demir', actorRole: 'SURGEON', action: 'CASE_SUBMITTED', entity: 'CASE', entityId: 'c2', summary: 'Submitted SC-1002 Coronary artery bypass graft (URGENT, 240 min)' },
  { id: 'ev3', at: '2026-12-02T08:05', actorName: 'Nur Yilmaz', actorRole: 'SCHEDULER', action: 'CASE_SUBMITTED', entity: 'CASE', entityId: 'c3', summary: 'Submitted SC-1003 Total knee replacement (ELECTIVE, 120 min)' },
  { id: 'ev9', at: '2026-12-03T11:20', actorName: 'Dr. Elif Kaya', actorRole: 'SURGEON', action: 'CASE_SUBMITTED', entity: 'CASE', entityId: 'c4', summary: 'Submitted SC-1004 Inguinal hernia repair (ELECTIVE, 60 min)' },
  { id: 'ev10', at: '2026-12-03T14:02', actorName: 'Nur Yilmaz', actorRole: 'SCHEDULER', action: 'CASE_SUBMITTED', entity: 'CASE', entityId: 'c5', summary: 'Submitted SC-1005 Lumbar discectomy (URGENT, 150 min)' },
  { id: 'ev11', at: '2026-12-04T09:30', actorName: 'Dr. Murat Demir', actorRole: 'SURGEON', action: 'CASE_SUBMITTED', entity: 'CASE', entityId: 'c6', summary: 'Submitted SC-1006 Aortic valve replacement (ELECTIVE, 210 min)' },
  { id: 'ev12', at: '2026-12-04T12:15', actorName: 'Nur Yilmaz', actorRole: 'SCHEDULER', action: 'CASE_SUBMITTED', entity: 'CASE', entityId: 'c7', summary: 'Submitted SC-1007 Appendectomy (EMERGENCY, 60 min)' },
  { id: 'ev4', at: '2026-12-02T15:45', actorName: 'Nur Yilmaz', actorRole: 'SCHEDULER', action: 'CASE_SUBMITTED', entity: 'CASE', entityId: 'c8', summary: 'Submitted SC-1008 Shoulder arthroscopy (ELECTIVE, 90 min)' },
  { id: 'ev5', at: '2026-12-03T09:00', actorName: 'Nur Yilmaz', actorRole: 'SCHEDULER', action: 'ASSIGNMENT_APPROVED', entity: 'ASSIGNMENT', entityId: 'c1', summary: 'Approved SC-1001 in OR-1, 08:00–09:30' },
  { id: 'ev6', at: '2026-12-03T09:05', actorName: 'Nur Yilmaz', actorRole: 'SCHEDULER', action: 'ASSIGNMENT_APPROVED', entity: 'ASSIGNMENT', entityId: 'c2', summary: 'Approved SC-1002 in OR-2, 08:30–12:30' },
  { id: 'ev7', at: '2026-12-03T09:10', actorName: 'Nur Yilmaz', actorRole: 'SCHEDULER', action: 'ASSIGNMENT_APPROVED', entity: 'ASSIGNMENT', entityId: 'c3', summary: 'Approved SC-1003 in OR-3, 13:00–15:00' },
  { id: 'ev8', at: '2026-12-03T10:30', actorName: 'Nur Yilmaz', actorRole: 'SCHEDULER', action: 'CASE_CANCELLED', entity: 'CASE', entityId: 'c8', summary: 'Cancelled SC-1008: surgeon requested a later date' },
];
