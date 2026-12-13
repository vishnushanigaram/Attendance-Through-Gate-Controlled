import { X } from 'lucide-react';

export default function ToastNotification({ toast, onClose }) {
  if (!toast) return null;

  return (
    <div className={`toast-banner ${toast.type === 'error' ? 'toast-error' : 'toast-success'}`}>
      <span>{toast.message}</span>
      <button
        type="button"
        onClick={onClose}
        style={{ background: 'transparent', border: 'none', color: '#fff', cursor: 'pointer' }}
        aria-label="Close notification"
      >
        <X size={16} />
      </button>
    </div>
  );
}
