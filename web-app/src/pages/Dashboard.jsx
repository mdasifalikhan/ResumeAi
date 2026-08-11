import React from 'react';
import { Plus, FileText, Download } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const Dashboard = () => {
  const navigate = useNavigate();

  return (
    <div className="container">
      <div className="flex justify-between items-center mb-8">
        <div>
          <h1>My Resumes</h1>
          <p>Create, manage and export your AI-powered resumes.</p>
        </div>
        <button className="btn btn-primary" onClick={() => navigate('/builder')}>
          <Plus size={18} /> Create New
        </button>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: '1.5rem' }}>
        <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', minHeight: '200px', cursor: 'pointer', border: '2px dashed var(--surface-border)' }} onClick={() => navigate('/builder')}>
          <div style={{ background: 'rgba(99, 102, 241, 0.1)', padding: '1rem', borderRadius: '50%', marginBottom: '1rem' }}>
            <Plus size={24} color="var(--primary-color)" />
          </div>
          <h3>Start from Scratch</h3>
          <p style={{ textAlign: 'center', margin: 0 }}>Create a new blank resume</p>
        </div>

        {/* Placeholder for existing resume */}
        <div className="glass-card">
          <div className="flex justify-between items-center mb-4">
            <FileText size={24} color="var(--accent-color)" />
            <span style={{ fontSize: '0.75rem', background: 'rgba(236, 72, 153, 0.2)', color: 'var(--accent-color)', padding: '0.25rem 0.5rem', borderRadius: '1rem' }}>Software Engineer</span>
          </div>
          <h3 style={{ fontSize: '1.25rem' }}>Untitled Resume</h3>
          <p style={{ fontSize: '0.875rem' }}>Updated 2 days ago</p>
          <div className="flex gap-2 mt-4">
            <button className="btn btn-secondary" style={{ flex: 1 }} onClick={() => navigate('/builder')}>Edit</button>
            <button className="btn btn-secondary" style={{ padding: '0.625rem' }}><Download size={18} /></button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
