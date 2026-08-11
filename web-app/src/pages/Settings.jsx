import React from 'react';

const Settings = () => {
  return (
    <div className="container">
      <h1>Settings</h1>
      <p>Configure your preferences and AI options here.</p>
      
      <div className="glass-card mt-8" style={{ maxWidth: '600px' }}>
        <h3>AI Configuration</h3>
        <p style={{ fontSize: '0.875rem' }}>Add your API keys for custom AI providers if you prefer not to use the default.</p>
        
        <div className="form-group mt-4">
          <label className="form-label">Gemini API Key (Optional)</label>
          <input type="password" className="form-control" placeholder="AIzaSy..." />
        </div>
        
        <button className="btn btn-primary mt-4">Save Changes</button>
      </div>
    </div>
  );
};

export default Settings;
