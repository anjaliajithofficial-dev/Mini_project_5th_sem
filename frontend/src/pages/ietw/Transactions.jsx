import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Transactions() {
    const [items, setItems] = useState([]);
    const [txns, setTxns] = useState([]);
    const [form, setForm] = useState({ itemId: '', type: 'INWARD', quantity: 1, remarks: '' });
    const [msg, setMsg] = useState('');

    const load = () => {
        api.get('/ietw/items').then(r => setItems(r.data)).catch(() => {});
        api.get('/ietw/transactions').then(r => setTxns(r.data)).catch(() => {});
    };
    useEffect(load, []);

    const submit = async (e) => {
        e.preventDefault();
        try {
            await api.post('/ietw/transactions', {
                ...form,
                itemId: Number(form.itemId),
                quantity: Number(form.quantity)
            });
            setMsg('✅ Recorded');
            load();
        } catch (err) {
            setMsg('❌ ' + (err.response?.data?.message || err.message));
        }
    };

    return (
        <div>
            <h1>Stock Transactions</h1>
            <form onSubmit={submit} style={{ background: '#fff', padding: 20,
                borderRadius: 10, marginBottom: 20, display: 'flex', gap: 10, flexWrap: 'wrap' }}>
                <select required value={form.itemId}
                        onChange={e => setForm({ ...form, itemId: e.target.value })}
                        style={{ padding: 8 }}>
                    <option value="">Item…</option>
                    {items.map(i => (
                        <option key={i.id} value={i.id}>{i.itemName}</option>
                    ))}
                </select>
                <select value={form.type}
                        onChange={e => setForm({ ...form, type: e.target.value })}
                        style={{ padding: 8 }}>
                    {['INWARD', 'OUTWARD', 'RETURN', 'ADJUSTMENT'].map(t => (
                        <option key={t}>{t}</option>
                    ))}
                </select>
                <input type="number" min="1" value={form.quantity}
                       onChange={e => setForm({ ...form, quantity: e.target.value })}
                       style={{ width: 90, padding: 8 }} />
                <input placeholder="Remarks" value={form.remarks}
                       onChange={e => setForm({ ...form, remarks: e.target.value })}
                       style={{ flex: 1, padding: 8 }} />
                <button type="submit"
                        style={{ padding: '8px 16px', background: '#177d74',
                            color: '#fff', border: 0, borderRadius: 6, cursor: 'pointer' }}>
                    Record
                </button>
            </form>
            {msg && <p>{msg}</p>}
            <table style={{ width: '100%', background: '#fff', borderRadius: 10,
                borderCollapse: 'collapse' }}>
                <thead>
                    <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                        <th style={{ padding: 12 }}>Txn No</th>
                        <th style={{ padding: 12 }}>Item</th>
                        <th style={{ padding: 12 }}>Type</th>
                        <th style={{ padding: 12 }}>Qty</th>
                        <th style={{ padding: 12 }}>Balance</th>
                    </tr>
                </thead>
                <tbody>
                    {txns.map(t => (
                        <tr key={t.id} style={{ borderTop: '1px solid #e2e8f0' }}>
                            <td style={{ padding: 12 }}>{t.transactionNo}</td>
                            <td style={{ padding: 12 }}>{t.item?.itemName}</td>
                            <td style={{ padding: 12 }}>{t.type}</td>
                            <td style={{ padding: 12 }}>{t.quantity}</td>
                            <td style={{ padding: 12 }}>{t.newQuantity}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}