export default function StatCard({ label, value, subtext, icon: Icon, tone = 'blue' }) {
  const tones = {
    blue: { bg: '#dbeafe', color: '#1e40af' },
    green: { bg: '#d1fae5', color: '#047857' },
    red: { bg: '#fee2e2', color: '#b91c1c' },
    amber: { bg: '#fef3c7', color: '#b45309' },
  };
  const t = tones[tone] || tones.blue;

  return (
    <div className="stat-card">
      <div>
        <div className="stat-label">{label}</div>
        <div className="stat-value">{value}</div>
        {subtext && <div className="stat-sub">{subtext}</div>}
      </div>
      {Icon && (
        <div className="stat-icon" style={{ backgroundColor: t.bg, color: t.color }}>
          <Icon size={20} />
        </div>
      )}
    </div>
  );
}
