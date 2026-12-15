import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Allocate() {
    const [pending, setPending] = useState([]);
    const [sources, setSources] = useState({}); // consolidatedId → [sourceRequests]
    const [alloc, setAlloc] = useState({});     // `${reqId}-${itemId}-${srcId}` → qty
    const [busy, setBusy] = useState(false);
    const [msg, setMsg] = useState('');

    const load = async () => {
        try {
            const r = await api.get('/ietw/pending-distribution');
            const list = Array.isArray(r.data) ? r.data : [];
            setPending(list);

            const map = {};
            for (const req of list) {
                const srcIds = (req.sourceRequestIds || '')
                    .split(',')
                    .map(s => s.trim())
                    .filter(Boolean);
                const srcs = [];
                for (const sid of srcIds) {
                    // fetch each original department request
                    try {
                        const res = await api.get(`/ietw/source/${sid}`);
                        srcs.push(res.data);
                    } catch (e) {
                        console.error('source fetch failed', sid, e.response?.status);
                    }
                }
                map[req.id] = srcs;
            }
            setSources(map);
        } catch (err) {
            console.error('pending-distribution failed:', err.response?.status, err.response?.data);
            setMsg('Failed to load: ' + (err.response?.status || err.message));
        }
    };

    useEffect(() => { load(); }, []);

    const distribute = async (reqId) => {
        setBusy(true);
        setMsg('');
        try {
            const req = pending.find(r => r.id === reqId);
            const srcs = sources[reqId] || [];
            const allocation = {};

            // Build map: itemId → { sourceRequestId → qty }
            for (const it of req.items || []) {
                const itemId = it.item?.id;
                if (!itemId) continue;
                const approved = Number(it.gsssrApprovedQty || 0);
                if (approved <= 0) continue;

                // Default: give the entire approved qty to the first source dept
                // (for multiple departments, you'd split per UI inputs)
                const firstSrc = srcs[0]?.id;
                if (!firstSrc) continue;

                const key = `${reqId}-${itemId}-${firstSrc}`;
                const qty = Number(alloc[key] ?? approved);
                if (qty > 0) {
                    allocation[itemId] = allocation[itemId] || {};
                    allocation[itemId][firstSrc] = qty;
                }
            }

            await api.post(`/ietw/allocate/${reqId}`, { allocation });
            setMsg('✅ Distributed');
            load();
        } catch (err) {
            console.error('allocate failed:', err.response?.status, err.response?.data);
            setMsg('❌ ' + (err.response?.data?.message || err.response?.data?.error || err.message));
        } finally {
            setBusy(false);
        }
    };

    return (
        <div>
            <h1>Distribution</h1>
            {msg && <p style={{ color: msg.startsWith('❌') ? '#b91c1c' : '#15803d' }}>{msg}</p>}
            {pending.length === 0 && !msg && <p>No approved requests awaiting distribution.</p>}

            {pending.map(req => {
                const srcs = sources[req.id] || [];
                return (
                    <div key={req.id} style={{ background: '#fff', padding: 18,
                        borderRadius: 10, marginBottom: 14, border: '1px solid #e2e8f0' }}>
                        <div style={{ fontWeight: 600 }}>
                            {req.requestNo} — {req.purpose}
                        </div>
                        <div style={{ color: '#64748b', margin: '6px 0 12px' }}>
                            Status: {req.status} · Source request(s): {req.sourceRequestIds || '—'}
                        </div>

                        <table style={{ width: '100%', borderCollapse: 'collapse', marginBottom: 12 }}>
                            <thead>
                                <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                                    <th style={{ padding: 8 }}>Item</th>
                                    <th style={{ padding: 8 }}>Approved</th>
                                    <th style={{ padding: 8 }}>To Source Req</th>
                                    <th style={{ padding: 8 }}>Qty</th>
                                </tr>
                            </thead>
                            <tbody>
                                {(req.items || []).map(it => {
                                    const firstSrc = srcs[0]?.id || '';
                                    const key = `${req.id}-${it.item?.id}-${firstSrc}`;
                                    return (
                                        <tr key={it.id} style={{ borderTop: '1px solid #e2e8f0' }}>
                                            <td style={{ padding: 8 }}>{it.item?.itemName || '—'}</td>
                                            <td style={{ padding: 8 }}>{it.gsssrApprovedQty ?? 0}</td>
                                            <td style={{ padding: 8 }}>{firstSrc || '—'}</td>
                                            <td style={{ padding: 8 }}>
                                                <input
                                                    type="number" min="0" step="1"
                                                    value={alloc[key] ?? it.gsssrApprovedQty ?? 0}
                                                    onChange={e => setAlloc({ ...alloc, [key]: e.target.value })}
                                                    style={{ width: 80, padding: 6 }}
                                                />
                                            </td>
                                        </tr>
                                    );
                                })}
                            </tbody>
                        </table>

                        <button
                            disabled={busy}
                            onClick={() => distribute(req.id)}
                            style={{ padding: 10, background: '#177d74', color: '#fff',
                                border: 0, borderRadius: 6, cursor: 'pointer', fontWeight: 600 }}>
                            {busy ? 'Distributing…' : 'Distribute & Issue'}
                        </button>
                    </div>
                );
            })}
        </div>
    );
}