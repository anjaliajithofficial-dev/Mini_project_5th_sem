import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Login() {
    const { login } = useAuth();
    const nav = useNavigate();
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [busy, setBusy] = useState(false);

    const submit = async (e) => {
        e.preventDefault();
        setError('');
        if (!email || !password) {
            setError('Please enter email and password');
            return;
        }
        setBusy(true);
        try {
            await login(email, password);
            nav('/dashboard');
        } catch (err) {
            setError(err.response?.data?.message || 'Invalid credentials');
        } finally {
            setBusy(false);
        }
    };

    return (
        <div style={{ display: 'grid', placeItems: 'center', minHeight: '100vh',
            background: '#f5f7fb', fontFamily: 'system-ui' }}>
            <form onSubmit={submit}
                  style={{ background: '#fff', padding: 32, borderRadius: 12,
                      width: 380, boxShadow: '0 10px 30px rgba(0,0,0,.08)' }}>
                <h1 style={{ margin: '0 0 6px', fontSize: 22 }}>College Stock Portal</h1>
                <p style={{ margin: '0 0 24px', color: '#64748b', fontSize: 13 }}>
                    Sign in to continue
                </p>

                {error && <div style={{ background: '#fee', color: '#b91c1c',
                    padding: 10, borderRadius: 6, marginBottom: 14, fontSize: 13 }}>
                    {error}
                </div>}

                <label style={{ display: 'block', fontSize: 12, color: '#475569', marginBottom: 6 }}>
                    Email
                </label>
                <input
                    type="email"
                    value={email}
                    onChange={e => setEmail(e.target.value)}
                    onInput={e => setEmail(e.target.value)}
                    autoComplete="off"
                    style={{ width: '100%', padding: 10, marginBottom: 14,
                        border: '1px solid #cbd5e1', borderRadius: 6 }}
                />

                <label style={{ display: 'block', fontSize: 12, color: '#475569', marginBottom: 6 }}>
                    Password
                </label>
                <input
                    type="password"
                    value={password}
                    onChange={e => setPassword(e.target.value)}
                    onInput={e => setPassword(e.target.value)}
                    autoComplete="new-password"
                    style={{ width: '100%', padding: 10, marginBottom: 18,
                        border: '1px solid #cbd5e1', borderRadius: 6 }}
                />

                <button type="submit" disabled={busy}
                        style={{ width: '100%', padding: 11, background: '#177d74',
                            color: '#fff', border: 0, borderRadius: 6, cursor: 'pointer',
                            fontWeight: 600 }}>
                    {busy ? 'Signing in…' : 'Sign In'}
                </button>

                <p style={{ marginTop: 16, fontSize: 11, color: '#94a3b8' }}>
                    Demo: gsssr@college.test · ietw@college.test · cse@college.test / password
                </p>
            </form>
        </div>
    );
}