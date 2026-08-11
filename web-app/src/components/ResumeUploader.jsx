import React, { useState, useRef } from 'react';
import { Upload, FileText, Loader2, AlertCircle } from 'lucide-react';
import { extractTextFromPDF, parseResumeWithAI } from '../utils/resumeParser';

export const ResumeUploader = ({ onParseSuccess, apiKey }) => {
  const [isDragging, setIsDragging] = useState(false);
  const [isProcessing, setIsProcessing] = useState(false);
  const [status, setStatus] = useState('');
  const [error, setError] = useState(null);
  const fileInputRef = useRef(null);

  const handleDrag = (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === 'dragenter' || e.type === 'dragover') {
      setIsDragging(true);
    } else if (e.type === 'dragleave') {
      setIsDragging(false);
    }
  };

  const handleDrop = async (e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);
    
    if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
      await processFile(e.dataTransfer.files[0]);
    }
  };

  const handleFileSelect = async (e) => {
    if (e.target.files && e.target.files.length > 0) {
      await processFile(e.target.files[0]);
    }
  };

  const processFile = async (file) => {
    if (file.type !== 'application/pdf') {
      setError('Please upload a valid PDF file.');
      return;
    }

    if (!apiKey) {
      setError('OpenAI API key is missing. Cannot parse resume.');
      return;
    }

    try {
      setIsProcessing(true);
      setError(null);
      
      setStatus('Extracting text from PDF...');
      const rawText = await extractTextFromPDF(file);
      
      setStatus('AI is structuring your resume...');
      const structuredData = await parseResumeWithAI(rawText, apiKey);
      
      setStatus('Done!');
      onParseSuccess(structuredData);
    } catch (err) {
      console.error(err);
      setError(err.message || 'An error occurred while parsing the resume.');
    } finally {
      setIsProcessing(false);
    }
  };

  return (
    <div style={{ padding: '2rem' }}>
      <div 
        className={`glass-card ${isDragging ? 'dragging' : ''}`}
        onDragEnter={handleDrag}
        onDragLeave={handleDrag}
        onDragOver={handleDrag}
        onDrop={handleDrop}
        style={{
          border: `2px dashed ${isDragging ? 'var(--primary-color)' : 'var(--surface-border)'}`,
          padding: '4rem 2rem',
          textAlign: 'center',
          cursor: 'pointer',
          transition: 'all 0.2s ease',
          backgroundColor: isDragging ? 'rgba(79, 70, 229, 0.05)' : 'var(--surface-color)',
          display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '1rem'
        }}
        onClick={() => !isProcessing && fileInputRef.current?.click()}
      >
        <input 
          type="file" 
          ref={fileInputRef} 
          style={{ display: 'none' }} 
          accept="application/pdf"
          onChange={handleFileSelect}
        />
        
        {isProcessing ? (
          <>
            <Loader2 size={48} color="var(--primary-color)" style={{ animation: 'spin 1s linear infinite' }} />
            <h3 style={{ margin: 0, color: 'var(--primary-color)' }}>{status}</h3>
            <p style={{ color: 'var(--text-color)', opacity: 0.7 }}>This usually takes 5-10 seconds.</p>
          </>
        ) : (
          <>
            <div style={{ background: 'var(--surface-border)', padding: '1rem', borderRadius: '50%' }}>
              <Upload size={32} color="var(--text-color)" />
            </div>
            <h3 style={{ margin: 0 }}>Drag & Drop your Resume or LinkedIn PDF</h3>
            <p style={{ color: 'var(--text-color)', opacity: 0.7, margin: 0 }}>or click to browse files (.pdf only)</p>
            <div style={{ marginTop: '1rem', fontSize: '0.85rem', color: 'var(--text-color)', opacity: 0.8, background: 'rgba(0,0,0,0.05)', padding: '0.5rem 1rem', borderRadius: 'var(--radius-md)' }}>
              <strong>LinkedIn Import:</strong> Go to your LinkedIn Profile &gt; More &gt; Save to PDF
            </div>
          </>
        )}
      </div>

      {error && (
        <div style={{ marginTop: '1rem', padding: '1rem', background: 'rgba(239, 68, 68, 0.1)', color: '#ef4444', borderRadius: 'var(--radius-md)', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <AlertCircle size={20} />
          {error}
        </div>
      )}
      
      <style>{`
        @keyframes spin { 100% { transform: rotate(360deg); } }
      `}</style>
    </div>
  );
};
