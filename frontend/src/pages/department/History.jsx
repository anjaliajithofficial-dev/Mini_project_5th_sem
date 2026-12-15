import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function History() {
    const [requests, setRequests] = useState([]);

    useEffect(() => {
        api.get('/department/requests').then(r => setRequests(r.data)).catch(() => {});
    }, []);

    return (
        <div>
            <h1>My Request History</h1>
            {requests.length === 0 && <p>No requests yet.</p>}
            <table style={{ width: '100%', background: '#fff', borderRadius: 10,
                borderCollapse: 'collapse', overflow: 'hidden' }}>
                {requests.length > 0 && (
                    <thead>
                        <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                            <th style={{ padding: 12 }}>Request No</th>
                            <th style={{ padding: 12 }}>Purpose</th>
                            <th style={{ padding: 12 }}>Status</th>
                            <th style={{ padding: 12 }}>Date</th>
                        </tr>
                    </thead>
                )}
                <tbody>
                    {requests.map(r => (
                        <tr key={r.id} style={{ borderTop: '1px solid #e2e8f0' }}>
                            <td style={{ padding: 12 }}>{r.requestNo}</td>
                            <td style={{ padding: 12 }}>{r.purpose}</td>
                            <td style={{ padding: 12 }}>{r.status}</td>
                            <td style={{ padding: 12 }}>{r.createdAt?.slice(0, 10)}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}