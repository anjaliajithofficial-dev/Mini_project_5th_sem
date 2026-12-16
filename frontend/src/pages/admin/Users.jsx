import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Users() {
    const [users, setUsers] = useState([]);
    const [err, setErr] = useState('');

    const load = async () => {
        try {
            const r = await api.get('/admin/users');
            setUsers(Array.isArray(r.data) ? r.data : []);
        } catch (e) {
            console.error('users fetch failed:', e.response?.status, e.response?.data);
            setErr('Failed to load users (' + (e.response?.status || e.message) + ')');
        }
    };

    useEffect(() => { load(); }, []);

    return (
        <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <h1>User Management</h1>
                <button onClick={load}
                    style={{ padding: '8px 14px', borderRadius: 6, border: '1px solid #cbd5e1',
                        background: '#fff', cursor: 'pointer' }}>
                    Refresh
                </button>
            </div>

            {err && <p style={{ color: '#b91c1c' }}>{err}</p>}
            <p style={{ color: '#64748b' }}>{users.length} user(s)</p>

            <table style={{ width: '100%', background: '#fff', borderRadius: 10,
                borderCollapse: 'collapse', overflow: 'hidden' }}>
                <thead>
                    <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                        <th style={{ padding: 12 }}>ID</th>
                        <th style={{ padding: 12 }}>Name</th>
                        <th style={{ padding: 12 }}>Email</th>
                        <th style={{ padding: 12 }}>Role</th>
                        <th style={{ padding: 12 }}>Department</th>
                        <th style={{ padding: 12 }}>Status</th>
                    </tr>
                </thead>
                <tbody>
                    {users.map(u => (
                        <tr key={u.id} style={{ borderTop: '1px solid #e2e8f0' }}>
                            <td style={{ padding: 12 }}>{u.id}</td>
                            <td style={{ padding: 12 }}>{u.name}</td>
                            <td style={{ padding: 12 }}>{u.email}</td>
                            <td style={{ padding: 12 }}>{u.role}</td>
                            <td style={{ padding: 12 }}>{u.department?.name || '—'}</td>
                            <td style={{ padding: 12 }}>{u.status}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}