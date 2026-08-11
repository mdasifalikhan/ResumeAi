import React, { useEffect, useState, useRef } from 'react';
import { useSearchParams, Link } from 'react-router-dom';
import LZString from 'lz-string';
import { ResumePreview } from '../components/ResumePreview';
import { FileText, Download } from 'lucide-react';
import { useReactToPrint } from 'react-to-print';

const SharedViewer = () => {
  const [searchParams] = useSearchParams();
  const [resumeData, setResumeData] = useState(null);
  const [error, setError] = useState(null);
  const printRef = useRef(null);

  useEffect(() => {
    const dataParam = searchParams.get('data');
    if (dataParam) {
      try {
        const decompressed = LZString.decompressFromEncodedURIComponent(dataParam);
        if (decompressed) {
          const parsed = JSON.parse(decompressed);
          setResumeData(parsed);
        } else {
          setError("Invalid or corrupted link.");
        }
      } catch (err) {
        console.error("Failed to parse shared resume:", err);
        setError("Failed to load the resume. The link might be broken.");
      }
    } else {
      setError("No resume data found in the URL.");
    }
  }, [searchParams]);

  const handleExportPDF = useReactToPrint({
    contentRef: printRef,
    documentTitle: resumeData ? `${resumeData.personalInfo?.firstName}_Resume` : 'Resume'
  });

  if (error) {
    return (
      <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100vh', background: 'var(--background-color)' }}>
        <h2 style={{ color: 'var(--accent-color)', marginBottom: '1rem' }}>Oops!</h2>
        <p style={{ color: 'var(--text-color)', marginBottom: '2rem' }}>{error}</p>
        <Link to="/" className="btn btn-primary">Go to Resume Ai</Link>
      </div>
    );
  }

  if (!resumeData) {
    return (
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100vh', background: 'var(--background-color)' }}>
        <p>Loading resume...</p>
      </div>
    );
  }

  return (
    <div style={{ minHeight: '100vh', background: '#e2e8f0', display: 'flex', flexDirection: 'column' }}>
      {/* Top Banner */}
      <div style={{ background: 'var(--surface-color)', padding: '1rem 2rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center', boxShadow: '0 2px 10px rgba(0,0,0,0.05)', position: 'sticky', top: 0, zIndex: 100 }}>
        <Link to="/" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', textDecoration: 'none', color: 'var(--text-color)', fontWeight: 600 }}>
          <div style={{ width: '1.5rem', height: '1.5rem', background: 'linear-gradient(135deg, var(--primary-color), var(--accent-color))', borderRadius: '0.25rem' }}></div>
          Resume Ai
        </Link>
        <div style={{ display: 'flex', gap: '1rem' }}>
          <button className="btn btn-secondary" onClick={handleExportPDF} style={{ padding: '0.5rem 1rem' }}>
            <Download size={16} /> Download PDF
          </button>
          <Link to="/builder" className="btn btn-primary" style={{ padding: '0.5rem 1rem' }}>
            Create Your Own
          </Link>
        </div>
      </div>
      
      {/* Resume Container */}
      <div style={{ flex: 1, overflowY: 'auto', padding: '2rem', display: 'flex', justifyContent: 'center' }}>
        <ResumePreview ref={printRef} resumeData={resumeData} />
      </div>
    </div>
  );
};

export default SharedViewer;
