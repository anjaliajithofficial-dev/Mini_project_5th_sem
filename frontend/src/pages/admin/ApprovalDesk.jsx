import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function ApprovalDesk() {
    const [requests, setRequests] = useState([]);
    const [msg, setMsg] = useState('');

    const load = () => api.get('/admin/approvals').then(r => setRequests(r.data)).catch(() => {});
    useEffect(load, []);

    const decide = async (id, decision) => {
        try {
            await api.post(`/admin/requests/${id}/decision`, {
                decision, approvedQty: {}, remarks: ''
            });
            setMsg('✅ Decision saved');
            load();
        } catch (err) {
            setMsg('❌ ' + (err.response?.data?.message || err.message));
        }
    };

    return (
        <div>
            <h1>GSSSR Approval Desk</h1>
            {requests.length === 0 && <p>No consolidated requests pending approval.</p>}
            {msg && <p>{msg}</p>}
            {requests.map(r => (
                <div key={r.id} style={{ background: '#fff', padding: 18,
                    borderRadius: 10, marginBottom: 14 }}>
                    <div style={{ fontWeight: 600 }}>{r.requestNo} — {r.purpose}</div>
                    <div style={{ color: '#64748b', margin: '6px 0 12px' }}>
                        {r.items?.length || 0} item lines · {r.department?.name}
                    </div>
                    <button onClick={() => decide(r.id, 'approve')}
                            style={{ padding: 8, marginRight: 8, background: '#16a34a',
                                color: '#fff', border: 0, borderRadius: 6, cursor: 'pointer' }}>
                        Approve
                    </button>
                    <button onClick={() => decide(r.id, 'reject')}
                            style={{ padding: 8, background: '#dc2626',
                                color: '#fff', border: 0, borderRadius: 6, cursor: 'pointer' }}>
                        Reject
                    </button>
                </div>
            ))}
        </div>
    );
}