// Categories.jsx
import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Categories() {
    const [cats, setCats] = useState([]);
    useEffect(() => {
        api.get('/ietw/categories').then(r => setCats(r.data)).catch(() => {});
    }, []);
    return (
        <div>
            <h1>Categories</h1>
            {cats.map(c => (
                <div key={c.id} style={{ background: '#fff', padding: 12,
                    marginBottom: 8, borderRadius: 6 }}>
                    <b>{c.name}</b> — {c.description}
                </div>
            ))}
        </div>
    );
}