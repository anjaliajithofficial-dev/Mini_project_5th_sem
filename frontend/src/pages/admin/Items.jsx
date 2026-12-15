import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Items() {
    const [items, setItems] = useState([]);

    useEffect(() => {
        api.get('/admin/items').then(r => setItems(r.data)).catch(() => {});
    }, []);

    return (
        <div>
            <h1>Item Management</h1>
            <table style={{ width: '100%', background: '#fff', borderRadius: 10,
                borderCollapse: 'collapse' }}>
                <thead>
                    <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                        <th style={{ padding: 12 }}>Code</th>
                        <th style={{ padding: 12 }}>Name</th>
                        <th style={{ padding: 12 }}>Quantity</th>
                        <th style={{ padding: 12 }}>Unit</th>
                        <th style={{ padding: 12 }}>Min Stock</th>
                        <th style={{ padding: 12 }}>Status</th>
                    </tr>
                </thead>
                <tbody>
                    {items.map(i => (
                        <tr key={i.id} style={{ borderTop: '1px solid #e2e8f0' }}>
                            <td style={{ padding: 12 }}>{i.itemCode}</td>
                            <td style={{ padding: 12 }}>{i.itemName}</td>
                            <td style={{ padding: 12 }}>{i.quantity}</td>
                            <td style={{ padding: 12 }}>{i.unit}</td>
                            <td style={{ padding: 12 }}>{i.minimumStock}</td>
                            <td style={{ padding: 12 }}>{i.status}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}