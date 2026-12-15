import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Consolidate() {
    const [pending, setPending] = useState([]);
    const [remarks, setRemarks] = useState('');
    const [busy, setBusy] = useState(false);
    const [msg, setMsg] = useState('');

    const load = () => {
        api.get('/ietw/pending').then(r => setPending(r.data)).catch(() => {});
    };
    useEffect(load, []);

    const consolidate = async () => {
        setBusy(true); setMsg('');
        try {
            await api.post('/ietw/consolidate', { remarks });
            setMsg('✅ Consolidated successfully!');
            load();
        } catch (err) {
            setMsg('❌ ' + (err.response?.data?.message || err.message));
        } finally { setBusy(false); }
    };

    return (
        <div>
            <h1>Consolidate Pending Requests</h1>
            <p style={{ color: '#64748b' }}>
                Merge all pending department requests into a single consolidated request for GSSSR.
            </p>
            <textarea value={remarks} onChange={e => setRemarks(e.target.value)}
                      placeholder="Remarks (optional)"
                      style={{ width: '100%', padding: 10, borderRadius: 6,
                          border: '1px solid #cbd5e1', marginBottom: 12 }} rows={2} />
            <button onClick={consolidate} disabled={busy || pending.length === 0}
                    style={{ padding: 12, background: '#177d74', color: '#fff',
                        border: 0, borderRadius: 6, cursor: 'pointer', fontWeight: 600 }}>
                {busy ? 'Consolidating…' : `Consolidate ${pending.length} Request(s)`}
            </button>
            {msg && <p style={{ marginTop: 14 }}>{msg}</p>}

            <h3 style={{ marginTop: 30 }}>Pending Requests ({pending.length})</h3>
            {pending.map(r => (
                <div key={r.id} style={{ background: '#fff', padding: 16,
                    borderRadius: 8, marginBottom: 10 }}>
                    <b>{r.requestNo}</b> · {r.department?.name} · {r.purpose}
                </div>
            ))}
        </div>
    );
}