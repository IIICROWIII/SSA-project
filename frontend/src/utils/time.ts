// Small helpers for local "YYYY-MM-DDTHH:mm" strings.
// We keep times as minutes since midnight inside the UI to avoid time-zone bugs.

export const DAY_START_MIN = 8 * 60; // 08:00
export const DAY_END_MIN = 18 * 60; // 18:00
export const TURNOVER_MIN = 30; // cleaning + setup buffer after every case

export function toMinutes(iso: string): number {
  const { hour, minute } = wallClockParts(iso);
  return Number(hour) * 60 + Number(minute);
}

export function datePart(iso: string): string {
  const { year, month, day } = wallClockParts(iso);
  return `${year}-${month}-${day}`;
}

export function fromMinutes(date: string, minutes: number): string {
  const h = String(Math.floor(minutes / 60)).padStart(2, '0');
  const m = String(minutes % 60).padStart(2, '0');
  return `${date}T${h}:${m}`;
}

export function formatTime(iso: string): string {
  const { hour, minute } = wallClockParts(iso);
  return `${hour}:${minute}`;
}

export function formatRange(start: string, end: string): string {
  return `${formatTime(start)} – ${formatTime(end)}`;
}

export function formatDate(date: string): string {
  const d = new Date(`${date}T12:00:00`);
  return d.toLocaleDateString('en-GB', { weekday: 'short', day: '2-digit', month: 'short', year: 'numeric' });
}

export function formatDateTime(iso: string): string {
  return `${formatDate(datePart(iso))}, ${formatTime(iso)}`;
}

export function shiftDate(date: string, days: number): string {
  const d = new Date(`${date}T12:00:00`);
  d.setDate(d.getDate() + days);
  return d.toISOString().slice(0, 10);
}

export function nowIso(): string {
  const d = new Date();
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

export function durationLabel(min: number): string {
  const h = Math.floor(min / 60);
  const m = min % 60;
  if (h === 0) return `${m} min`;
  return m === 0 ? `${h} h` : `${h} h ${m} min`;
}

/** Two half-open intervals [aStart, aEnd) and [bStart, bEnd) overlap. */
export function overlaps(aStart: number, aEnd: number, bStart: number, bEnd: number): boolean {
  return aStart < bEnd && bStart < aEnd;
}

/** API Instants are UTC; display them in the hospital's operating time zone. */
function wallClockParts(iso: string): { year: string; month: string; day: string; hour: string; minute: string } {
  const hasExplicitZone = /(?:Z|[+-]\d{2}:?\d{2})$/i.test(iso);
  if (!hasExplicitZone) {
    const [date = '', time = '00:00'] = iso.split('T');
    const [year = '', month = '', day = ''] = date.split('-');
    const [hour = '00', minute = '00'] = time.split(':');
    return { year, month, day, hour, minute };
  }

  const parts = new Intl.DateTimeFormat('en-GB', {
    timeZone: 'Europe/Istanbul',
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', hourCycle: 'h23',
  }).formatToParts(new Date(iso));
  const value = (type: Intl.DateTimeFormatPartTypes) => parts.find((part) => part.type === type)?.value ?? '';
  return {
    year: value('year'), month: value('month'), day: value('day'),
    hour: value('hour'), minute: value('minute'),
  };
}
