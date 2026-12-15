import { useEffect, useState } from 'react';
import api from '../../api/axios';

export default function Inventory() {
    const [rows, setRows] = useState([]);

    useEffect(() => {
        api.get('/department/inventory').then(r => setRows(r.data)).catch(() => {});
    }, []);

    return (
        <div>
            <h1>My Department Stock</h1>
            {rows.length === 0 && <p>No stock received yet.</p>}
            <table style={{ width: '100%', background: '#fff', borderRadius: 10,
                borderCollapse: 'collapse' }}>
                {rows.length > 0 && (
                    <thead>
                        <tr style={{ background: '#f1f5f9', textAlign: 'left' }}>
                            <th style={{ padding: 12 }}>Item</th>
                            <th style={{ padding: 12 }}>Quantity</th>
                            <th style={{ padding: 12 }}>Updated</th>
                        </tr>
                    </thead>
                )}
                <tbody>
                    {rows.map(r => (
                        <tr key={`${r.id?.departmentId}-${r.id?.itemId}`}
                            style={{ borderTop: '1px solid #e2e8f0' }}>
                            <td style={{ padding: 12 }}>{r.item?.itemName}</td>
                            <td style={{ padding: 12 }}>{r.quantity}</td>
                            <td style={{ padding: 12 }}>{r.updatedAt?.slice(0, 10)}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}