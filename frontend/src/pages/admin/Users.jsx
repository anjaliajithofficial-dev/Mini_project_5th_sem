// Users.jsx
import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Users() {
    const [users, setUsers] = useState([]);
    useEffect(() => {
        api.get('/admin/users').then(r => setUsers(r.data)).catch(() => {});
    }, []);
    return (
        <div>
            <h1>User Management</h1>
            <table style={{ width: '100%', background: '#fff', borderRadius: 10,
                borderCollapse: 'collapse' }}>
                <thead>
                    <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                        <th style={{ padding: 12 }}>ID</th>
                        <th style={{ padding: 12 }}>Name</th>
                        <th style={{ padding: 12 }}>Email</th>
                        <th style={{ padding: 12 }}>Role</th>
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
                            <td style={{ padding: 12 }}>{u.status}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}