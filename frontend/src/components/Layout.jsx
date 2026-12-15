import { Outlet, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const MENUS = {
    GSSSR: [
        ['/admin/approval', 'Approval Desk'],
        ['/admin/items', 'Items'],
        ['/admin/categories', 'Categories'],
        ['/admin/users', 'Users'],
        ['/admin/logs', 'Logs'],
        ['/dashboard', 'Overview'],
    ],
    IETW: [
        ['/ietw/consolidate', 'Consolidate'],
        ['/ietw/allocate', 'Distribution'],
        ['/ietw/transactions', 'Transactions'],
        ['/ietw/items', 'Items'],
        ['/ietw/categories', 'Categories'],
        ['/dashboard', 'Overview'],
    ],
    DEPARTMENT: [
        ['/department/new', 'New Request'],
        ['/department/history', 'History'],
        ['/department/inventory', 'My Stock'],
        ['/dashboard', 'Overview'],
    ],
};

export default function Layout() {
    const { user, logout } = useAuth();
    const nav = useNavigate();

    const handleLogout = () => {
        logout();
        nav('/login');
    };

    return (
        <div style={{ display: 'flex', minHeight: '100vh', fontFamily: 'system-ui, sans-serif' }}>
            <aside style={{
                width: 240, background: '#102a43', color: '#fff', padding: 20,
                display: 'flex', flexDirection: 'column'
            }}>
                <h2 style={{ margin: '0 0 30px', fontSize: 18 }}>GSSSIETW Stock</h2>
                <nav style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                    {MENUS[user?.role]?.map(([path, label]) => (
                        <Link key={path} to={path}
                              style={{
                                  color: '#cfdce6', textDecoration: 'none',
                                  padding: '10px 12px', borderRadius: 8
                              }}>
                            {label}
                        </Link>
                    ))}
                </nav>
                <div style={{ marginTop: 'auto', fontSize: 13 }}>
                    <div style={{ fontWeight: 600 }}>{user?.name}</div>
                    <div style={{ color: '#8ba3b8' }}>{user?.role}</div>
                    <button onClick={handleLogout}
                            style={{ marginTop: 12, width: '100%',
                                background: '#ef4444', color: '#fff', border: 0,
                                padding: '8px 12px', borderRadius: 6, cursor: 'pointer' }}>
                        Logout
                    </button>
                </div>
            </aside>
            <main style={{ flex: 1, padding: 30, background: '#f5f7fb' }}>
                <Outlet />
            </main>
        </div>
    );
}