export default function LoadingSpinner({ label = 'Loading...' }) {
  return (
    <div style={{ padding: '2.5rem', textAlign: 'center', color: 'var(--text-muted)', fontWeight: 500 }}>
      {label}
    </div>
  );
}
