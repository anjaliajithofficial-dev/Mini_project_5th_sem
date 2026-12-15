import { Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './components/Layout';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';

// Department
import NewRequest from './pages/department/NewRequest';
import History from './pages/department/History';
import Inventory from './pages/department/Inventory';

// IETW
import Consolidate from './pages/ietw/Consolidate';
import Allocate from './pages/ietw/Allocate';
import Transactions from './pages/ietw/Transactions';
import IetwItems from './pages/ietw/Items';
import IetwCategories from './pages/ietw/Categories';

// Admin
import ApprovalDesk from './pages/admin/ApprovalDesk';
import AdminItems from './pages/admin/Items';
import AdminCategories from './pages/admin/Categories';
import Users from './pages/admin/Users';
import Logs from './pages/admin/Logs';

export default function App() {
    return (
        <AuthProvider>
            <Routes>
                <Route path="/login" element={<Login />} />
                <Route path="/" element={<Navigate to="/dashboard" replace />} />

                <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
                    <Route path="/dashboard" element={<Dashboard />} />

                    {/* Department */}
                    <Route path="/department/new"
                           element={<ProtectedRoute allowedRole="DEPARTMENT"><NewRequest /></ProtectedRoute>} />
                    <Route path="/department/history"
                           element={<ProtectedRoute allowedRole="DEPARTMENT"><History /></ProtectedRoute>} />
                    <Route path="/department/inventory"
                           element={<ProtectedRoute allowedRole="DEPARTMENT"><Inventory /></ProtectedRoute>} />

                    {/* IETW */}
                    <Route path="/ietw/consolidate"
                           element={<ProtectedRoute allowedRole="IETW"><Consolidate /></ProtectedRoute>} />
                    <Route path="/ietw/allocate"
                           element={<ProtectedRoute allowedRole="IETW"><Allocate /></ProtectedRoute>} />
                    <Route path="/ietw/transactions"
                           element={<ProtectedRoute allowedRole="IETW"><Transactions /></ProtectedRoute>} />
                    <Route path="/ietw/items"
                           element={<ProtectedRoute allowedRole="IETW"><IetwItems /></ProtectedRoute>} />
                    <Route path="/ietw/categories"
                           element={<ProtectedRoute allowedRole="IETW"><IetwCategories /></ProtectedRoute>} />

                    {/* Admin */}
                    <Route path="/admin/approval"
                           element={<ProtectedRoute allowedRole="GSSSR"><ApprovalDesk /></ProtectedRoute>} />
                    <Route path="/admin/items"
                           element={<ProtectedRoute allowedRole="GSSSR"><AdminItems /></ProtectedRoute>} />
                    <Route path="/admin/categories"
                           element={<ProtectedRoute allowedRole="GSSSR"><AdminCategories /></ProtectedRoute>} />
                    <Route path="/admin/users"
                           element={<ProtectedRoute allowedRole="GSSSR"><Users /></ProtectedRoute>} />
                    <Route path="/admin/logs"
                           element={<ProtectedRoute allowedRole="GSSSR"><Logs /></ProtectedRoute>} />
                </Route>
            </Routes>
        </AuthProvider>
    );
}