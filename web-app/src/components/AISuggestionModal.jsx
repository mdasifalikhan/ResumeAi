import React from 'react';
import { X, Check } from 'lucide-react';

export const AISuggestionModal = ({ isOpen, onClose, onSelect, fieldType }) => {
  if (!isOpen) return null;

  // Mock data for AI suggestions based on common roles
  const suggestions = {
    experience: [
      "Spearheaded a cross-functional team of 10 to deliver a highly scalable microservices architecture, reducing latency by 40%.",
      "Optimized database queries and indexing strategies, resulting in a 25% improvement in application performance.",
      "Developed and maintained RESTful APIs for third-party integrations, increasing user engagement by 15%.",
      "Implemented automated CI/CD pipelines using GitHub Actions, reducing deployment time from hours to minutes.",
      "Mentored junior developers and conducted code reviews to ensure best practices and code quality standards."
    ],
    projects: [
      "Built a full-stack e-commerce platform using React and Node.js, supporting over 10,000 monthly active users.",
      "Designed an AI-powered recommendation engine using Python and TensorFlow, increasing sales conversion by 12%.",
      "Created a real-time chat application leveraging WebSockets, ensuring seamless communication with sub-second latency."
    ],
    summary: [
      "Results-driven Software Engineer with 5+ years of experience in full-stack development. Proven track record of delivering scalable web applications and leading cross-functional teams.",
      "Detail-oriented professional with a strong foundation in frontend technologies. Passionate about creating intuitive user experiences and optimizing web performance.",
      "Innovative developer with expertise in cloud architecture and microservices. Dedicated to continuous learning and solving complex technical challenges."
    ]
  };

  const currentSuggestions = suggestions[fieldType] || suggestions.experience;

  return (
    <div style={{
      position: 'fixed', top: 0, left: 0, right: 0, bottom: 0,
      backgroundColor: 'rgba(0, 0, 0, 0.5)', zIndex: 1000,
      display: 'flex', justifyContent: 'center', alignItems: 'center',
      backdropFilter: 'blur(4px)'
    }}>
      <div className="glass-card" style={{
        width: '90%', maxWidth: '600px', maxHeight: '80vh',
        backgroundColor: 'var(--surface-color)', padding: '2rem',
        position: 'relative', overflowY: 'auto'
      }}>
        <button 
          onClick={onClose}
          style={{ position: 'absolute', top: '1rem', right: '1rem', background: 'none', border: 'none', cursor: 'pointer' }}
        >
          <X size={24} color="var(--text-color)" />
        </button>
        
        <h2 style={{ marginTop: 0, marginBottom: '1.5rem', color: 'var(--primary-color)' }}>AI Content Suggestions</h2>
        <p style={{ color: 'var(--text-color)', opacity: 0.8, marginBottom: '1.5rem' }}>
          Select a pre-written bullet point below to add it to your resume.
        </p>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {currentSuggestions.map((text, idx) => (
            <div key={idx} style={{
              padding: '1rem', border: '1px solid var(--surface-border)',
              borderRadius: 'var(--radius-md)', cursor: 'pointer',
              display: 'flex', justifyContent: 'space-between', alignItems: 'center',
              backgroundColor: 'rgba(255, 255, 255, 0.05)'
            }}
            onClick={() => {
              onSelect(text);
              onClose();
            }}
            onMouseOver={(e) => e.currentTarget.style.borderColor = 'var(--primary-color)'}
            onMouseOut={(e) => e.currentTarget.style.borderColor = 'var(--surface-border)'}
            >
              <p style={{ margin: 0, fontSize: '0.95rem', lineHeight: 1.5 }}>{text}</p>
              <Check size={18} color="var(--primary-color)" style={{ flexShrink: 0, marginLeft: '1rem' }} />
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
