import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

export default function Dashboard() {
    const { user } = useAuth();
    const nav = useNavigate();

    const cards = {
        DEPARTMENT: [
            ['Raise a Request', '/department/new'],
            ['View History', '/department/history'],
            ['My Stock', '/department/inventory'],
        ],
        IETW: [
            ['Consolidate Requests', '/ietw/consolidate'],
            ['Distribute Stock', '/ietw/allocate'],
            ['Record Transaction', '/ietw/transactions'],
        ],
        GSSSR: [
            ['Approval Desk', '/admin/approval'],
            ['Manage Items', '/admin/items'],
            ['Manage Users', '/admin/users'],
        ],
    };

    return (
        <div>
            <h1 style={{ marginTop: 0 }}>Welcome, {user?.name}</h1>
            <p style={{ color: '#64748b' }}>
                Role: <b>{user?.role}</b>
                {user?.departmentName && ` · ${user.departmentName}`}
            </p>
            <div style={{ display: 'grid', gap: 16, marginTop: 24,
                gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))' }}>
                {cards[user?.role]?.map(([label, path]) => (
                    <button key={path} onClick={() => nav(path)}
                            style={{ background: '#fff', padding: 20, borderRadius: 10,
                                border: '1px solid #e2e8f0', textAlign: 'left',
                                cursor: 'pointer', fontSize: 15, fontWeight: 600,
                                color: '#102a43' }}>
                        {label} →
                    </button>
                ))}
            </div>
        </div>
    );
}