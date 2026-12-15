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
    const [busy, setBusy] = useState(false);

    useEffect(() => {
        api.get('/department/items')
            .then(r => setItems(Array.isArray(r.data) ? r.data : []))
            .catch(err => console.error('items fetch failed:', err.response?.status));
    }, []);

    const addLine = (e) => {
        e.preventDefault();
        if (!itemId) return;
        setLines([
            ...lines,
            { itemId: Number(itemId), quantity: Number(qty), justification: just }
        ]);
        setItemId('');
        setQty(1);
        setJust('');
    };

    const submit = async (e) => {
        e.preventDefault();
        setBusy(true);
        setMsg('');
        try {
            await api.post('/department/requests', { purpose, lines });
            setMsg('✅ Request submitted!');
            setPurpose('');
            setLines([]);
        } catch (err) {
            console.error('submit failed:', err.response?.status, err.response?.data);
            setMsg('❌ ' + (err.response?.data?.message || err.message));
        } finally {
            setBusy(false);
        }
    };

    const tealButton = {
        padding: '10px 16px',
        background: '#177d74',
        color: '#fff',
        border: 0,
        borderRadius: 6,
        cursor: 'pointer',
        fontWeight: 600,
        whiteSpace: 'nowrap'
    };

    return (
        <div>
            <h1>New Request</h1>

            <form
                onSubmit={addLine}
                style={{ background: '#fff', padding: 20, borderRadius: 10, maxWidth: 700, marginBottom: 20 }}
            >
                <label style={{ display: 'block', marginBottom: 12 }}>
                    Purpose
                    <input
                        value={purpose}
                        onChange={e => setPurpose(e.target.value)}
                        required
                        style={{ width: '100%', padding: 8, marginTop: 6, border: '1px solid #cbd5e1', borderRadius: 6 }}
                    />
                </label>

                <div style={{ display: 'flex', gap: 12, marginBottom: 0, alignItems: 'center' }}>
                    <select
                        value={itemId}
                        onChange={e => setItemId(e.target.value)}
                        required
                        style={{ flex: 2, padding: 8, borderRadius: 6, border: '1px solid #cbd5e1' }}
                    >
                        <option value="">Select item…</option>
                        {items.map(i => (
                            <option key={i.id} value={i.id}>
                                {i.itemName} ({i.itemCode})
                            </option>
                        ))}
                    </select>

                    <input
                        type="number"
                        min="1"
                        value={qty}
                        onChange={e => setQty(e.target.value)}
                        style={{ width: 90, padding: 8, borderRadius: 6, border: '1px solid #cbd5e1' }}
                    />

                    <input
                        placeholder="Justification"
                        value={just}
                        onChange={e => setJust(e.target.value)}
                        style={{ flex: 1, padding: 8, borderRadius: 6, border: '1px solid #cbd5e1' }}
                    />

                    <button
                        type="submit"
                        disabled={!itemId}
                        style={{ ...tealButton, opacity: itemId ? 1 : 0.55 }}
                    >
                        + Add
                    </button>
                </div>
            </form>

            {lines.length > 0 && (
                <div style={{ background: '#fff', padding: 20, borderRadius: 10, marginBottom: 16 }}>
                    <h3>Lines</h3>
                    {lines.map((l, i) => (
                        <div
                            key={i}
                            style={{ padding: '8px 0', borderBottom: '1px solid #e2e8f0', display: 'flex', justifyContent: 'space-between' }}
                        >
                            <span>
                                {items.find(it => it.id === l.itemId)?.itemName || '—'} — {l.quantity} pcs
                                {l.justification && ` · ${l.justification}`}
                            </span>
                            <button
                                type="button"
                                onClick={() => setLines(lines.filter((_, idx) => idx !== i))}
                                style={{
                                    background: 'transparent',
                                    color: '#b91c1c',
                                    border: 0,
                                    cursor: 'pointer',
                                    fontWeight: 600
                                }}
                            >
                                ✕
                            </button>
                        </div>
                    ))}
                </div>
            )}

            <button
                type="button"
                onClick={submit}
                disabled={busy || lines.length === 0 || !purpose}
                style={{
                    ...tealButton,
                    padding: 12,
                    opacity: (busy || lines.length === 0 || !purpose) ? 0.55 : 1
                }}
            >
                {busy ? 'Submitting…' : 'Submit Request'}
            </button>

            {msg && (
                <p style={{ marginTop: 14, color: msg.startsWith('❌') ? '#b91c1c' : '#15803d' }}>
                    {msg}
                </p>
            )}
        </div>
    );
}