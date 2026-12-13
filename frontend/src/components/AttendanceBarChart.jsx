export default function AttendanceBarChart({ subjects = [] }) {
  if (!subjects.length) {
    return (
      <div style={{ color: 'var(--text-light)', fontSize: '0.88rem', padding: '1rem 0' }}>
        No submitted attendance sessions yet.
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem' }}>
      {subjects.map((sub) => {
        const pct = Math.min(100, Math.max(0, Number(sub.attendancePercentage || 0)));
        const barColor = pct >= 75 ? '#047857' : pct >= 60 ? '#d97706' : '#dc2626';
        return (
          <div key={sub.subjectId}>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: '0.3rem' }}>
              <span style={{ fontWeight: 600 }}>
                {sub.subjectCode} — {sub.subjectName}
              </span>
              <span style={{ fontWeight: 700, color: barColor }}>
                {pct.toFixed(1)}% ({sub.presentHours}/{sub.totalHours} hrs)
              </span>
            </div>
            <div style={{ height: '10px', background: '#e2e8f0', borderRadius: '999px', overflow: 'hidden' }}>
              <div
                style={{
                  width: `${pct}%`,
                  height: '100%',
                  background: barColor,
                  borderRadius: '999px',
                  transition: 'width 0.3s ease',
                }}
              />
            </div>
          </div>
        );
      })}
    </div>
  );
}
