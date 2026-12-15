import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Categories() {
    const [cats, setCats] = useState([]);

    useEffect(() => {
        api.get('/admin/categories').then(r => setCats(r.data)).catch(() => {});
    }, []);

    return (
        <div>
            <h1>Category Management</h1>
            <table style={{ width: '100%', background: '#fff', borderRadius: 10,
                borderCollapse: 'collapse' }}>
                <thead>
                    <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                        <th style={{ padding: 12 }}>ID</th>
                        <th style={{ padding: 12 }}>Name</th>
                        <th style={{ padding: 12 }}>Description</th>
                    </tr>
                </thead>
                <tbody>
                    {cats.map(c => (
                        <tr key={c.id} style={{ borderTop: '1px solid #e2e8f0' }}>
                            <td style={{ padding: 12 }}>{c.id}</td>
                            <td style={{ padding: 12 }}>{c.name}</td>
                            <td style={{ padding: 12 }}>{c.description}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}