// Mock scheduling engine, used ONLY by the mock API so the UI can be demoed before the backend is ready.
// It follows the same steps as the backend plan (section 6):
//   generate candidates -> apply hard constraints (Specifications) -> rank with a Strategy.
// When the real API is connected, the backend does this work and this file is not used.

import type { Assignment, Equipment, OperatingRoom, Proposal, ProposalResult, Rejection, StaffMember, SurgeryCase } from '../types';
import { DAY_END_MIN, DAY_START_MIN, TURNOVER_MIN, datePart, fromMinutes, nowIso, overlaps, toMinutes } from '../utils/time';

const SLOT_STEP_MIN = 30;
const MAX_PROPOSALS = 3;

interface Snapshot {
  rooms: OperatingRoom[];
  staff: StaffMember[];
  equipment: Equipment[];
  assignments: Assignment[]; // approved assignments only
}

function busyOnDate(assignments: Assignment[], date: string) {
  return assignments.filter((a) => a.status === 'APPROVED' && datePart(a.start) === date);
}

// ---------- Hard constraints (Specification style: each check returns a reason or null) ----------

function roomIsFree(roomId: string, start: number, end: number, day: Assignment[]): boolean {
  // A new case also needs its own turnover buffer, and existing cases keep theirs.
  return day
    .filter((a) => a.roomId === roomId)
    .every((a) => !overlaps(start, end + TURNOVER_MIN, toMinutes(a.start), toMinutes(a.turnoverEnd)));
}

function personIsFree(staffId: string, start: number, end: number, day: Assignment[]): boolean {
  return day
    .filter((a) => a.staffIds.includes(staffId))
    .every((a) => !overlaps(start, end, toMinutes(a.start), toMinutes(a.end)));
}

function equipmentIsFree(equipmentId: string, start: number, end: number, day: Assignment[]): boolean {
  return day
    .filter((a) => a.equipmentIds.includes(equipmentId))
    .every((a) => !overlaps(start, end, toMinutes(a.start), toMinutes(a.end)));
}

function covers(qualifications: string[], required: string[]): boolean {
  return required.every((c) => qualifications.includes(c));
}

function pickFreeStaff(
  snapshot: Snapshot, role: StaffMember['role'], c: SurgeryCase, start: number, end: number, day: Assignment[],
): StaffMember | undefined {
  return snapshot.staff.find(
    (s) => s.active && s.role === role && covers(s.qualifications, c.requiredCapabilities) && personIsFree(s.id, start, end, day),
  );
}

// ---------- Ranking (Strategy): score feasible options and explain the score ----------

function scoreCandidate(c: SurgeryCase, roomId: string, start: number, day: Assignment[]) {
  let score = 45;
  const reasons: string[] = [];

  // Preferred time window of the surgeon
  const isMorning = start < 12 * 60;
  if (c.preferredWindow === 'ANY') {
    score += 10;
    reasons.push('+10 no time preference, any slot fits');
  } else if ((c.preferredWindow === 'MORNING') === isMorning) {
    score += 20;
    reasons.push(`+20 matches the preferred ${c.preferredWindow.toLowerCase()} window`);
  } else {
    score -= 10;
    reasons.push(`−10 outside the preferred ${c.preferredWindow.toLowerCase()} window`);
  }

  // Priority: urgent cases should start as early as possible
  if (c.priority !== 'ELECTIVE') {
    const earlyBonus = Math.round(((DAY_END_MIN - start) / (DAY_END_MIN - DAY_START_MIN)) * 15);
    score += earlyBonus;
    reasons.push(`+${earlyBonus} early start for ${c.priority.toLowerCase()} case`);
  }

  // Reduce idle gaps: starting right after the previous turnover is better
  const roomDay = day.filter((a) => a.roomId === roomId);
  const previousEnd = roomDay.map((a) => toMinutes(a.turnoverEnd)).filter((t) => t <= start);
  const gap = previousEnd.length ? start - Math.max(...previousEnd) : start - DAY_START_MIN;
  if (gap === 0) {
    score += 10;
    reasons.push('+10 no idle gap in the room before this case');
  } else if (gap <= 60) {
    score += 5;
    reasons.push(`+5 short idle gap (${gap} min)`);
  }

  // Balance room load
  const loadMin = roomDay.reduce((sum, a) => sum + (toMinutes(a.end) - toMinutes(a.start)), 0);
  const balance = Math.max(0, 10 - Math.round(loadMin / 60) * 2);
  if (balance > 0) {
    score += balance;
    reasons.push(`+${balance} room is lightly loaded today`);
  }

  return { score: Math.min(100, Math.max(0, score)), reasons };
}

// ---------- Main entry ----------

export function generateProposals(c: SurgeryCase, snapshot: Snapshot): ProposalResult {
  const date = c.preferredDate;
  const day = busyOnDate(snapshot.assignments, date);
  const rejections: Rejection[] = [];
  const candidates: Proposal[] = [];

  for (const room of snapshot.rooms) {
    if (!room.active) {
      rejections.push({ roomId: room.id, reason: `${room.name} is inactive (out of service)` });
      continue;
    }
    const missing = c.requiredCapabilities.filter((cap) => !room.capabilities.includes(cap));
    if (missing.length) {
      rejections.push({ roomId: room.id, reason: `${room.name} lacks required capability: ${missing.join(', ')}` });
      continue;
    }

    let lastReason = '';
    let found = 0;
    for (let start = DAY_START_MIN; start + c.durationMin <= DAY_END_MIN; start += SLOT_STEP_MIN) {
      const end = start + c.durationMin;
      if (!roomIsFree(room.id, start, end, day)) { lastReason = 'no free slot left (including turnover buffer)'; continue; }

      const surgeon = snapshot.staff.find((s) => s.id === c.surgeonId);
      if (!surgeon || !personIsFree(surgeon.id, start, end, day)) { lastReason = 'requested surgeon is busy in every free slot'; continue; }

      const anesthesiologist = pickFreeStaff(snapshot, 'ANESTHESIOLOGIST', c, start, end, day);
      if (!anesthesiologist) { lastReason = 'no qualified anesthesiologist available in free slots'; continue; }

      const nurse = pickFreeStaff(snapshot, 'SCRUB_NURSE', c, start, end, day);
      if (!nurse) { lastReason = 'no qualified scrub nurse available in free slots'; continue; }

      const equipmentIds: string[] = [];
      let equipmentMissing = '';
      for (const type of c.requiredEquipmentTypes) {
        const item = snapshot.equipment.find(
          (e) => e.type === type && e.status === 'AVAILABLE' && !equipmentIds.includes(e.id) && equipmentIsFree(e.id, start, end, day),
        );
        if (!item) { equipmentMissing = type; break; }
        equipmentIds.push(item.id);
      }
      if (equipmentMissing) { lastReason = `required equipment "${equipmentMissing}" is not available`; continue; }

      const { score, reasons } = scoreCandidate(c, room.id, start, day);
      candidates.push({
        id: `${c.id}-${room.id}-${start}`,
        caseId: c.id,
        roomId: room.id,
        start: fromMinutes(date, start),
        end: fromMinutes(date, end),
        staffIds: [surgeon.id, anesthesiologist.id, nurse.id],
        equipmentIds,
        score,
        reasons,
      });
      found++;
    }
    if (found === 0) rejections.push({ roomId: room.id, reason: `${room.name}: ${lastReason || 'no feasible slot'}` });
  }

  // Best option per room first (so the scheduler sees real alternatives), then fill with the next best.
  candidates.sort((a, b) => b.score - a.score || a.start.localeCompare(b.start));
  const chosen: Proposal[] = [];
  for (const p of candidates) {
    if (chosen.length >= MAX_PROPOSALS) break;
    if (!chosen.some((x) => x.roomId === p.roomId)) chosen.push(p);
  }
  for (const p of candidates) {
    if (chosen.length >= MAX_PROPOSALS) break;
    if (!chosen.includes(p)) chosen.push(p);
  }
  chosen.sort((a, b) => b.score - a.score);

  return { caseId: c.id, generatedAt: nowIso(), proposals: chosen, rejections };
}

/** Re-check at approval time: the proposal may be stale if someone approved another case meanwhile. */
export function findConflict(p: Proposal, snapshot: Snapshot): string | null {
  const date = datePart(p.start);
  const day = busyOnDate(snapshot.assignments, date);
  const start = toMinutes(p.start);
  const end = toMinutes(p.end);
  const room = snapshot.rooms.find((r) => r.id === p.roomId);
  if (!roomIsFree(p.roomId, start, end, day)) return `${room?.name ?? 'Room'} is no longer free at this time`;
  for (const id of p.staffIds) {
    if (!personIsFree(id, start, end, day)) {
      const person = snapshot.staff.find((s) => s.id === id);
      return `${person?.name ?? 'A staff member'} was booked for another case meanwhile`;
    }
  }
  for (const id of p.equipmentIds) {
    if (!equipmentIsFree(id, start, end, day)) {
      const item = snapshot.equipment.find((e) => e.id === id);
      return `${item?.name ?? 'Equipment'} was booked for another case meanwhile`;
    }
  }
  return null;
}
