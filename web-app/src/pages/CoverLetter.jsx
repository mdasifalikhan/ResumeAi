import React, { useState } from 'react';
import { Mail, Wand2, Download } from 'lucide-react';

const CoverLetter = () => {
  const [prompt, setPrompt] = useState('Write a cover letter for a Senior React Developer position at TechCorp.');
  const [letter, setLetter] = useState('');
  const [isGenerating, setIsGenerating] = useState(false);

  const [resumeData, setResumeData] = useState(() => {
    const saved = localStorage.getItem('resumeData');
    return saved ? JSON.parse(saved) : null;
  });

  const handleGenerate = () => {
    setIsGenerating(true);
    
    // Simulate AI generation but personalize it
    setTimeout(() => {
      const name = resumeData ? `${resumeData.personalInfo.firstName} ${resumeData.personalInfo.lastName}` : 'John Doe';
      
      setLetter(`Dear Hiring Manager,

I am writing to express my strong interest in the position. With my background and experience, I am confident in my ability to contribute effectively to your team.

At my previous role, I consistently delivered high-quality results and demonstrated a strong passion for solving complex problems. I am eager to bring my expertise to your exciting upcoming projects.

Thank you for considering my application. I look forward to discussing how my skills and experiences align with your team's needs.

Sincerely,
${name}`);
      setIsGenerating(false);
    }, 2000);
  };

  return (
    <div className="container">
      <div className="flex justify-between items-center mb-8">
        <div>
          <h1>Cover Letter Generator</h1>
          <p>Let AI write a personalized cover letter for you instantly.</p>
        </div>
      </div>

      <div className="flex gap-4 h-[calc(100vh-200px)]">
        <div className="glass-card" style={{ width: '40%', display: 'flex', flexDirection: 'column' }}>
          <h3>Prompt</h3>
          <p style={{ fontSize: '0.875rem' }}>Tell the AI what role you are applying for and any specific details you want included.</p>
          
          <textarea 
            className="form-control mt-4 mb-4" 
            rows="6"
            value={prompt}
            onChange={(e) => setPrompt(e.target.value)}
          ></textarea>

          <button 
            className="btn btn-primary w-full"
            onClick={handleGenerate}
            disabled={isGenerating || !prompt}
          >
            {isGenerating ? 'Writing...' : (
              <><Wand2 size={18} /> Generate Letter</>
            )}
          </button>
        </div>

        <div className="glass-card" style={{ flex: 1, display: 'flex', flexDirection: 'column', background: 'white', color: 'black' }}>
          <div className="flex justify-between items-center mb-4" style={{ borderBottom: '1px solid #e2e8f0', paddingBottom: '1rem' }}>
            <h3 style={{ color: '#1e293b', margin: 0 }}>Preview</h3>
            <button className="btn btn-secondary" style={{ background: '#f1f5f9', color: '#0f172a', border: 'none' }} disabled={!letter}>
              <Download size={18} /> Export
            </button>
          </div>
          
          <div style={{ flex: 1, overflowY: 'auto', padding: '1rem' }}>
            {!letter && !isGenerating && (
              <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', color: '#94a3b8' }}>
                <Mail size={48} style={{ marginBottom: '1rem', opacity: 0.5 }} />
                <p>Your generated cover letter will appear here.</p>
              </div>
            )}

            {isGenerating && (
              <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', color: '#94a3b8' }}>
                <Wand2 size={48} style={{ marginBottom: '1rem', animation: 'pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite' }} />
                <p>Crafting the perfect letter...</p>
                <style>
                  {`@keyframes pulse { 0%, 100% { opacity: 1; transform: scale(1); } 50% { opacity: .5; transform: scale(1.1); } }`}
                </style>
              </div>
            )}

            {letter && !isGenerating && (
              <div style={{ 
                  whiteSpace: 'pre-wrap', color: '#334155', lineHeight: 1.6,
                  fontFamily: resumeData?.templateConfig?.fontFamily || 'sans-serif',
                  padding: '1rem', background: 'white', borderRadius: '8px',
                  boxShadow: '0 4px 6px -1px rgba(0, 0, 0, 0.1)'
                }}>
                {resumeData && (
                  <div style={{ borderBottom: `2px solid ${resumeData.templateConfig.primaryColor}`, paddingBottom: '1rem', marginBottom: '2rem' }}>
                    <h1 style={{ color: resumeData.templateConfig.primaryColor, fontSize: '1.5rem', marginBottom: '0.25rem' }}>
                      {resumeData.personalInfo.firstName} {resumeData.personalInfo.lastName}
                    </h1>
                    <p style={{ margin: 0, fontSize: '0.9rem', color: '#64748b' }}>
                      {resumeData.personalInfo.email} • {resumeData.personalInfo.phone}
                    </p>
                  </div>
                )}
                {letter}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default CoverLetter;
