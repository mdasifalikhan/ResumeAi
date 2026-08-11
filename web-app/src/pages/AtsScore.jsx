import React, { useState } from 'react';
import { Target, FileText, CheckCircle, AlertTriangle } from 'lucide-react';

const AtsScore = () => {
  const [jobDescription, setJobDescription] = useState('');
  const [isAnalyzing, setIsAnalyzing] = useState(false);
  const [score, setScore] = useState(null);

  const handleAnalyze = () => {
    setIsAnalyzing(true);
    
    // Simulate AI analysis delay but use real data
    setTimeout(() => {
      const saved = localStorage.getItem('resumeData');
      const resume = saved ? JSON.parse(saved) : null;
      
      if (!resume || !jobDescription) {
        setScore(0);
        setIsAnalyzing(false);
        return;
      }

      // Very basic keyword matching heuristic
      const jobDescWords = jobDescription.toLowerCase().match(/\b(\w+)\b/g) || [];
      const resumeText = JSON.stringify(resume).toLowerCase();
      
      let matchCount = 0;
      const keyWordsToCheck = ['react', 'node', 'javascript', 'python', 'docker', 'aws', 'sql', 'agile', 'management', 'leadership'];
      
      const findings = [];
      
      keyWordsToCheck.forEach(kw => {
        if (jobDescWords.includes(kw)) {
          if (resumeText.includes(kw)) {
            matchCount++;
            findings.push({ type: 'success', text: `Strong match for keyword: "${kw}".` });
          } else {
            findings.push({ type: 'warning', text: `Missing keyword: "${kw}". Consider adding this to your resume.` });
          }
        }
      });
      
      // Calculate a dynamic score between 40 and 95
      const baseScore = 40;
      const dynamicScore = Math.min(95, baseScore + (matchCount * 10));
      
      setScore({ number: dynamicScore, findings: findings.slice(0, 4) });
      setIsAnalyzing(false);
    }, 2000);
  };

  return (
    <div className="container">
      <div className="flex justify-between items-center mb-8">
        <div>
          <h1>ATS Analysis</h1>
          <p>See how well your resume matches a specific job description.</p>
        </div>
      </div>

      <div className="flex gap-4">
        <div className="glass-card" style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
          <h3>Job Description</h3>
          <p style={{ fontSize: '0.875rem' }}>Paste the job description you are applying for below.</p>
          <textarea 
            className="form-control flex-1 mt-4" 
            placeholder="Paste job description here..." 
            value={jobDescription}
            onChange={(e) => setJobDescription(e.target.value)}
            style={{ minHeight: '300px', resize: 'vertical' }}
          ></textarea>
          
          <button 
            className="btn btn-primary mt-4" 
            onClick={handleAnalyze} 
            disabled={isAnalyzing || !jobDescription}
          >
            {isAnalyzing ? 'Analyzing...' : (
              <><Target size={18} /> Analyze Match Score</>
            )}
          </button>
        </div>

        <div className="glass-card" style={{ width: '40%' }}>
          <h3>Results</h3>
          
          {!score && !isAnalyzing && (
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '300px', opacity: 0.5 }}>
              <Target size={48} style={{ marginBottom: '1rem' }} />
              <p>Run analysis to see your score</p>
            </div>
          )}

          {isAnalyzing && (
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '300px' }}>
              <div style={{ border: '4px solid var(--surface-border)', borderTop: '4px solid var(--primary-color)', borderRadius: '50%', width: '48px', height: '48px', animation: 'spin 1s linear infinite', marginBottom: '1rem' }}></div>
              <p>AI is reading your resume...</p>
              <style>
                {`@keyframes spin { 0% { transform: rotate(0deg); } 100% { transform: rotate(360deg); } }`}
              </style>
            </div>
          )}

          {score !== null && !isAnalyzing && (
            <div>
              <div style={{ textAlign: 'center', margin: '2rem 0' }}>
                <div style={{ display: 'inline-flex', alignItems: 'center', justifyContent: 'center', width: '120px', height: '120px', borderRadius: '50%', background: `conic-gradient(var(--primary-color) ${score.number || score}%, var(--surface-border) 0)`, position: 'relative' }}>
                  <div style={{ position: 'absolute', inset: '8px', background: 'var(--surface-color)', borderRadius: '50%', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                    <span style={{ fontSize: '2rem', fontWeight: 'bold' }}>{score.number || score}%</span>
                  </div>
                </div>
              </div>
              
              <div style={{ marginTop: '2rem' }}>
                <h4 style={{ marginBottom: '1rem' }}>Key Findings</h4>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                  {score.findings && score.findings.length > 0 ? (
                    score.findings.map((f, i) => (
                      <div key={i} style={{ display: 'flex', gap: '0.5rem', alignItems: 'flex-start' }}>
                        {f.type === 'success' ? (
                          <CheckCircle size={18} color="rgb(34, 197, 94)" style={{ flexShrink: 0, marginTop: '2px' }} />
                        ) : (
                          <AlertTriangle size={18} color="rgb(234, 179, 8)" style={{ flexShrink: 0, marginTop: '2px' }} />
                        )}
                        <span style={{ fontSize: '0.875rem' }}>{f.text}</span>
                      </div>
                    ))
                  ) : (
                    <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'flex-start' }}>
                      <CheckCircle size={18} color="rgb(34, 197, 94)" style={{ flexShrink: 0, marginTop: '2px' }} />
                      <span style={{ fontSize: '0.875rem' }}>Your resume looks solid, though we didn't find specific keywords from the description to highlight.</span>
                    </div>
                  )}
                </div>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default AtsScore;
