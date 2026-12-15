import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Allocate() {
    const [pending, setPending] = useState([]);
    const [msg, setMsg] = useState('');

    useEffect(() => {
        api.get('/ietw/pending-distribution')
            .then(r => setPending(r.data))
            .catch(() => setPending([]));
    }, []);

    const distribute = async (consolidatedId) => {
        try {
            await api.post(`/ietw/allocate/${consolidatedId}`, {});
            setMsg('✅ Distribution complete');
        } catch (err) {
            setMsg('❌ ' + (err.response?.data?.message || err.message));
        }
    };

    return (
        <div>
            <h1>Distribution</h1>
            {pending.length === 0 && <p>No approved requests awaiting distribution.</p>}
            {pending.map(r => (
                <div key={r.id} style={{ background: '#fff', padding: 16,
                    borderRadius: 8, marginBottom: 10 }}>
                    <b>{r.requestNo}</b> — {r.purpose}
                    <button onClick={() => distribute(r.id)}
                            style={{ marginLeft: 12, padding: 8, background: '#177d74',
                                color: '#fff', border: 0, borderRadius: 6, cursor: 'pointer' }}>
                        Distribute
                    </button>
                </div>
            ))}
            {msg && <p>{msg}</p>}
        </div>
    );
}