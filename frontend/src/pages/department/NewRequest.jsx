import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function NewRequest() {
    const [items, setItems] = useState([]);
    const [purpose, setPurpose] = useState('');
    const [lines, setLines] = useState([]);
    const [itemId, setItemId] = useState('');
    const [qty, setQty] = useState(1);
    const [just, setJust] = useState('');
    const [msg, setMsg] = useState('');

    useEffect(() => {
        api.get('/department/items').then(r => setItems(r.data)).catch(() => {});
    }, []);

    const addLine = (e) => {
        e.preventDefault();
        if (!itemId) return;
        setLines([...lines, { itemId: Number(itemId), quantity: Number(qty), justification: just }]);
        setItemId(''); setQty(1); setJust('');
    };

    const submit = async (e) => {
        e.preventDefault();
        try {
            await api.post('/department/requests', { purpose, lines });
            setMsg('Request submitted!');
            setPurpose(''); setLines([]);
        } catch (err) {
            setMsg('Error: ' + (err.response?.data?.message || err.message));
        }
    };

    return (
        <div>
            <h1>New Request</h1>
            <form onSubmit={addLine} style={{ background: '#fff', padding: 20,
                borderRadius: 10, maxWidth: 700, marginBottom: 20 }}>
                <label style={{ display: 'block', marginBottom: 12 }}>
                    Purpose<br />
                    <input value={purpose} onChange={e => setPurpose(e.target.value)}
                           required style={{ width: '100%', padding: 8 }} />
                </label>
                <div style={{ display: 'flex', gap: 12, marginBottom: 12 }}>
                    <select value={itemId} onChange={e => setItemId(e.target.value)}
                            required style={{ flex: 2, padding: 8 }}>
                        <option value="">Select item…</option>
                        {items.map(i => (
                            <option key={i.id} value={i.id}>{i.itemName} ({i.itemCode})</option>
                        ))}
                    </select>
                    <input type="number" min="1" value={qty}
                           onChange={e => setQty(e.target.value)}
                           style={{ width: 90, padding: 8 }} />
                    <input placeholder="Justification" value={just}
                           onChange={e => setJust(e.target.value)}
                           style={{ flex: 1, padding: 8 }} />
                    <button type="submit">+ Add</button>
                </div>
            </form>

            {lines.length > 0 && (
                <div style={{ background: '#fff', padding: 20, borderRadius: 10, marginBottom: 16 }}>
                    <h3>Lines</h3>
                    {lines.map((l, i) => (
                        <div key={i} style={{ padding: '8px 0',
                            borderBottom: '1px solid #e2e8f0' }}>
                            {items.find(it => it.id === l.itemId)?.itemName} — {l.quantity} pcs
                            {l.justification && ` · ${l.justification}`}
                        </div>
                    ))}
                </div>
            )}

            <button onClick={submit} disabled={lines.length === 0 || !purpose}
                    style={{ padding: 12, background: '#177d74', color: '#fff',
                        border: 0, borderRadius: 6, cursor: 'pointer', fontWeight: 600 }}>
                Submit Request
            </button>
            {msg && <p style={{ marginTop: 14 }}>{msg}</p>}
        </div>
    );
}