import React from 'react';
import { useNavigate } from 'react-router-dom';
import { UserPlus } from 'lucide-react';

const SignUp = () => {
  const navigate = useNavigate();
  return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100vh', background: 'var(--bg-color)', width: '100vw' }}>
      <div className="glass-card" style={{ width: '400px', padding: '2.5rem' }}>
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div style={{ display: 'inline-block', width: '3rem', height: '3rem', background: 'linear-gradient(135deg, var(--primary-color), var(--accent-color))', borderRadius: '0.75rem', marginBottom: '1rem' }}></div>
          <h2>Create Account</h2>
          <p style={{ margin: 0 }}>Join Resume Ai today</p>
        </div>
        
        <form onSubmit={(e) => { e.preventDefault(); navigate('/'); }}>
          <div className="form-group">
            <label className="form-label">Full Name (Optional)</label>
            <input type="text" className="form-control" placeholder="John Doe" />
          </div>
          <div className="form-group">
            <label className="form-label">Email Address</label>
            <input type="email" className="form-control" placeholder="you@example.com" required />
          </div>
          <div className="form-group mb-8">
            <label className="form-label">Password</label>
            <input type="password" className="form-control" placeholder="••••••••" required />
          </div>
          <button type="submit" className="btn btn-primary w-full" style={{ width: '100%' }}>
            <UserPlus size={18} /> Sign Up
          </button>
        </form>
        
        <div style={{ textAlign: 'center', marginTop: '1.5rem' }}>
          <p style={{ fontSize: '0.875rem' }}>Already have an account? <span style={{ color: 'var(--primary-color)', cursor: 'pointer' }} onClick={() => navigate('/login')}>Sign in</span></p>
        </div>
      </div>
    </div>
  );
};

export default SignUp;
