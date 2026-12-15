import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Logs() {
    const [logs, setLogs] = useState([]);

    useEffect(() => {
        api.get('/admin/logs').then(r => setLogs(r.data)).catch(() => {});
    }, []);

    return (
        <div>
            <h1>Activity Logs</h1>
            <table style={{ width: '100%', background: '#fff', borderRadius: 10,
                borderCollapse: 'collapse' }}>
                <thead>
                    <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                        <th style={{ padding: 12 }}>ID</th>
                        <th style={{ padding: 12 }}>User</th>
                        <th style={{ padding: 12 }}>Action</th>
                        <th style={{ padding: 12 }}>IP</th>
                        <th style={{ padding: 12 }}>Time</th>
                    </tr>
                </thead>
                <tbody>
                    {logs.map(l => (
                        <tr key={l.id} style={{ borderTop: '1px solid #e2e8f0' }}>
                            <td style={{ padding: 12 }}>{l.id}</td>
                            <td style={{ padding: 12 }}>{l.user?.name || '—'}</td>
                            <td style={{ padding: 12 }}>{l.action}</td>
                            <td style={{ padding: 12 }}>{l.ipAddress}</td>
                            <td style={{ padding: 12 }}>{l.createdAt?.slice(0, 19)}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}