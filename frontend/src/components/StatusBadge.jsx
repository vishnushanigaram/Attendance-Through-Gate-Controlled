export default function StatusBadge({ status }) {
  const normalized = String(status || '').toUpperCase();
  const map = {
    INSIDE: { cls: 'badge-inside', label: 'INSIDE CAMPUS' },
    OUTSIDE: { cls: 'badge-outside', label: 'OUTSIDE CAMPUS' },
    PRESENT: { cls: 'badge-present', label: 'PRESENT' },
    ABSENT: { cls: 'badge-absent', label: 'ABSENT' },
  };
  const item = map[normalized] || { cls: 'badge-info', label: normalized || 'N/A' };
  return <span className={`badge ${item.cls}`}>{item.label}</span>;
}
