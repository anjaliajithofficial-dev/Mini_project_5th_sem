import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function ApprovalDesk() {
    const [requests, setRequests] = useState([]);
    const [busy, setBusy] = useState(false);
    const [msg, setMsg] = useState('');
    const [partial, setPartial] = useState({});

    const load = async () => {
        try {
            const r = await api.get('/admin/approvals');
            setRequests(Array.isArray(r.data) ? r.data : []);
        } catch (err) {
            console.error('approvals fetch failed:', err.response?.status, err.response?.data);
            setMsg('Failed to load approvals: ' + (err.response?.status || err.message));
        }
    };

    useEffect(() => { load(); }, []);

    const decide = async (id, decision) => {
        setBusy(true);
        setMsg('');
        try {
            const req = requests.find(x => x.id === id);
            const approvedQty = {};
            if (decision === 'partial' && req?.items) {
                req.items.forEach(it => {
                    approvedQty[it.id] = Number(partial[it.id] ?? it.ietwRecommendedQty ?? 0);
                });
            }
            await api.post(`/admin/requests/${id}/decision`, {
                decision,
                approvedQty,
                remarks: '',
            });
            setMsg('✅ Decision saved');
            load();
        } catch (err) {
            console.error('decision failed:', err.response?.status, err.response?.data);
            setMsg('❌ ' + (err.response?.data?.message || err.response?.data?.error || err.message));
        } finally {
            setBusy(false);
        }
    };

    return (
        <div>
            <h1>Approval Desk</h1>
            {msg && <p style={{ color: msg.startsWith('❌') ? '#b91c1c' : '#15803d' }}>{msg}</p>}
            {requests.length === 0 && !msg && <p>No consolidated requests pending approval.</p>}

            {requests.map(r => (
                <div key={r.id} style={{ background: '#fff', padding: 18, borderRadius: 10, marginBottom: 14, border: '1px solid #e2e8f0' }}>
                    <div style={{ fontWeight: 600 }}>
                        {r.requestNo} — {r.purpose}
                    </div>
                    <div style={{ color: '#64748b', margin: '6px 0 12px' }}>
                        {r.department?.name || '—'} · {r.items?.length || 0} item lines
                    </div>

                    <table style={{ width: '100%', borderCollapse: 'collapse', marginBottom: 12 }}>
                        <thead>
                            <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                                <th style={{ padding: 8 }}>Item</th>
                                <th style={{ padding: 8 }}>Requested</th>
                                <th style={{ padding: 8 }}>IETW Recommended</th>
                                <th style={{ padding: 8 }}>Approved Qty</th>
                            </tr>
                        </thead>
                        <tbody>
                            {(r.items || []).map(it => (
                                <tr key={it.id} style={{ borderTop: '1px solid #e2e8f0' }}>
                                    <td style={{ padding: 8 }}>{it.item?.itemName || '—'}</td>
                                    <td style={{ padding: 8 }}>{it.requestedQuantity ?? 0}</td>
                                    <td style={{ padding: 8 }}>{it.ietwRecommendedQty ?? 0}</td>
                                    <td style={{ padding: 8 }}>
                                        <input
                                            type="number"
                                            min="0"
                                            step="1"
                                            value={partial[it.id] ?? it.ietwRecommendedQty ?? 0}
                                            onChange={e => setPartial({ ...partial, [it.id]: e.target.value })}
                                            style={{ width: 80, padding: 6 }}
                                        />
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>

                    <button
                        disabled={busy}
                        onClick={() => decide(r.id, 'approve')}
                        style={{ padding: 8, marginRight: 8, background: '#16a34a', color: '#fff', border: 0, borderRadius: 6, cursor: 'pointer' }}>
                        Approve All
                    </button>
                    <button
                        disabled={busy}
                        onClick={() => decide(r.id, 'partial')}
                        style={{ padding: 8, marginRight: 8, background: '#f59e0b', color: '#111', border: 0, borderRadius: 6, cursor: 'pointer' }}>
                        Save Partial Approval
                    </button>
                    <button
                        disabled={busy}
                        onClick={() => decide(r.id, 'reject')}
                        style={{ padding: 8, background: '#dc2626', color: '#fff', border: 0, borderRadius: 6, cursor: 'pointer' }}>
                        Reject
                    </button>
                </div>
            ))}
        </div>
    );
}