import React, { forwardRef } from 'react';

export const ResumePreview = forwardRef(({ resumeData }, ref) => {
  const { layoutStyle, primaryColor, fontFamily, backgroundColor = '#ffffff', textColor = '#334155' } = resumeData.templateConfig;
  const sectionOrder = resumeData.sectionOrder || ['summary', 'experiences', 'educations', 'skills', 'projects'];

  const renderRichText = (html, layout) => {
    if (!html) return null;
    const color = layout === 'TECH_FOCUSED' ? '#d4d4d4' : textColor;
    return <div dangerouslySetInnerHTML={{ __html: html }} style={{ color, lineHeight: 1.6, fontSize: '0.95rem' }} className="rich-text-content" />;
  };

  // Helper for rendering section header based on layout
  const renderHeader = (title, layout) => {
    switch (layout) {
      case 'TECH_FOCUSED':
        return <h2 style={{ color: primaryColor, fontSize: '1.25rem', marginBottom: '1rem', textTransform: 'uppercase', letterSpacing: '1px', borderBottom: `2px solid ${primaryColor}40`, paddingBottom: '0.25rem', fontFamily: "'Fira Code', monospace" }}>{`// ${title}`}</h2>;
      case 'ACADEMIC':
        return <h2 style={{ color: textColor, fontSize: '1.3rem', marginBottom: '1rem', textTransform: 'uppercase', borderBottom: `1px solid ${textColor}50`, paddingBottom: '0.25rem', textAlign: 'center', fontFamily: "'Merriweather', serif" }}>{title}</h2>;
      case 'MINIMALIST':
        return <h2 style={{ color: textColor, opacity: 0.7, fontSize: '0.85rem', marginBottom: '1rem', textTransform: 'uppercase', letterSpacing: '3px', fontWeight: 600 }}>{title}</h2>;
      case 'CREATIVE':
        return <h2 style={{ color: primaryColor, fontSize: '1.5rem', marginBottom: '1rem', textTransform: 'uppercase', letterSpacing: '2px' }}>{title}</h2>;
      case 'ELEGANT':
        return (
          <div style={{ textAlign: 'center', marginBottom: '1.5rem' }}>
            <h2 style={{ color: textColor, fontSize: '1.4rem', textTransform: 'uppercase', letterSpacing: '2px', display: 'inline-block', borderBottom: `1px solid ${primaryColor}`, paddingBottom: '0.25rem' }}>{title}</h2>
          </div>
        );
      case 'EXECUTIVE':
      case 'TWO_COLUMN':
      case 'SINGLE_COLUMN':
      default:
        return <h2 style={{ color: textColor, fontSize: '1.25rem', marginBottom: '1rem', textTransform: 'uppercase', letterSpacing: '1px', borderBottom: `1px solid ${textColor}30`, paddingBottom: '0.25rem' }}>{title}</h2>;
    }
  };

  const renderSection = (sectionId, layout) => {
    switch (sectionId) {
      case 'summary':
        if (!resumeData.summary) return null;
        return (
          <section key="summary" style={{ marginBottom: '2rem', pageBreakInside: 'avoid' }}>
            {renderHeader((layout === 'TWO_COLUMN' || layout === 'EXECUTIVE') ? 'Profile' : 'Professional Summary', layout)}
            {layout === 'CREATIVE' ? (
              <div style={{ textAlign: 'center' }}>
                <div dangerouslySetInnerHTML={{ __html: resumeData.summary }} style={{ color: '#334155', lineHeight: 1.8, fontSize: '1.05rem', fontStyle: 'italic', maxWidth: '90%', margin: '0 auto' }} className="rich-text-content" />
              </div>
            ) : renderRichText(resumeData.summary, layout)}
          </section>
        );
      
      case 'experiences':
        if (!resumeData.experiences || resumeData.experiences.length === 0) return null;
        return (
          <section key="experiences" style={{ marginBottom: '2rem', pageBreakInside: 'avoid' }}>
            {renderHeader('Experience', layout)}
            {resumeData.experiences.map((exp) => (
              <div key={exp.id} style={{ marginBottom: '1.5rem', pageBreakInside: 'avoid', ...(layout === 'CREATIVE' ? { background: backgroundColor === '#ffffff' ? '#f8fafc' : `${backgroundColor}dd`, padding: '1.25rem', borderRadius: '12px', boxShadow: '0 2px 10px rgba(0,0,0,0.05)' } : {}) }}>
                {layout === 'EXECUTIVE' ? (
                  <div style={{ display: 'flex', gap: '2rem' }}>
                    <div style={{ width: '120px', flexShrink: 0, color: textColor, opacity: 0.8, fontSize: '0.9rem', fontWeight: 600 }}>{exp.duration}</div>
                    <div style={{ flex: 1 }}>
                      <h3 style={{ color: textColor, fontSize: '1.125rem', margin: '0 0 0.25rem 0' }}>{exp.role}</h3>
                      <h4 style={{ color: primaryColor, fontWeight: 600, fontSize: '1rem', margin: '0 0 0.5rem 0' }}>{exp.company}</h4>
                      {renderRichText(exp.description, layout)}
                    </div>
                  </div>
                ) : (
                  <>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'baseline', marginBottom: '0.25rem' }}>
                      <h3 style={{ color: layout === 'TECH_FOCUSED' ? '#dcdcaa' : textColor, fontSize: '1.125rem', margin: 0, fontWeight: layout === 'MINIMALIST' ? 500 : 700 }}>{exp.role}</h3>
                      <span style={{ color: layout === 'MINIMALIST' ? textColor : primaryColor, opacity: layout === 'MINIMALIST' ? 0.7 : 1, fontSize: '0.875rem', fontWeight: 600 }}>{exp.duration}</span>
                    </div>
                    <h4 style={{ color: layout === 'TECH_FOCUSED' ? '#569cd6' : textColor, opacity: layout === 'TECH_FOCUSED' ? 1 : 0.85, fontWeight: 600, fontSize: '1rem', margin: '0 0 0.5rem 0' }}>{exp.company}</h4>
                    {renderRichText(exp.description, layout)}
                  </>
                )}
              </div>
            ))}
          </section>
        );

      case 'educations':
        if (!resumeData.educations || resumeData.educations.length === 0) return null;
        return (
          <section key="educations" style={{ marginBottom: '2rem', pageBreakInside: 'avoid' }}>
            {renderHeader('Education', layout)}
            {resumeData.educations.map((edu) => (
              <div key={edu.id} style={{ marginBottom: '1.25rem', pageBreakInside: 'avoid', ...(layout === 'CREATIVE' ? { background: backgroundColor === '#ffffff' ? '#f8fafc' : `${backgroundColor}dd`, padding: '1.25rem', borderRadius: '12px', boxShadow: '0 2px 10px rgba(0,0,0,0.05)' } : {}) }}>
                {layout === 'EXECUTIVE' ? (
                  <div style={{ display: 'flex', gap: '2rem' }}>
                    <div style={{ width: '120px', flexShrink: 0, color: textColor, opacity: 0.8, fontSize: '0.9rem', fontWeight: 600 }}>{edu.duration}</div>
                    <div>
                      <h3 style={{ color: textColor, fontSize: '1.125rem', margin: '0 0 0.25rem 0' }}>{edu.degree}</h3>
                      <h4 style={{ color: primaryColor, fontWeight: 600, fontSize: '1rem', margin: 0 }}>{edu.school}</h4>
                    </div>
                  </div>
                ) : (
                  <>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'baseline', marginBottom: '0.25rem' }}>
                      <h3 style={{ color: layout === 'TECH_FOCUSED' ? '#dcdcaa' : textColor, fontSize: '1.125rem', margin: 0, fontWeight: layout === 'MINIMALIST' ? 500 : 700 }}>{edu.degree}</h3>
                      <span style={{ color: layout === 'MINIMALIST' ? textColor : primaryColor, opacity: layout === 'MINIMALIST' ? 0.7 : 1, fontSize: '0.875rem', fontWeight: 600 }}>{edu.duration}</span>
                    </div>
                    <h4 style={{ color: layout === 'TECH_FOCUSED' ? '#569cd6' : textColor, opacity: layout === 'TECH_FOCUSED' ? 1 : 0.85, fontWeight: 600, fontSize: '1rem', margin: 0 }}>{edu.school}</h4>
                  </>
                )}
              </div>
            ))}
          </section>
        );

      case 'skills':
        if (!resumeData.skills || resumeData.skills.length === 0) return null;
        return (
          <section key="skills" style={{ marginBottom: '2rem', pageBreakInside: 'avoid' }}>
            {renderHeader('Skills', layout)}
            {layout === 'MINIMALIST' || layout === 'EXECUTIVE' || layout === 'ACADEMIC' ? (
              <div style={{ color: '#334155', fontSize: '0.95rem', lineHeight: 1.8 }}>
                {resumeData.skills.map(s => s.name).join(' • ')}
              </div>
            ) : layout === 'TECH_FOCUSED' ? (
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
                {resumeData.skills.map((skill) => (
                  <span key={skill.id} style={{ padding: '0.25rem 0.5rem', background: '#2d2d2d', color: '#ce9178', border: `1px solid #ce917840`, borderRadius: '4px', fontSize: '0.875rem', fontFamily: "'Fira Code', monospace" }}>
                    {skill.name}
                  </span>
                ))}
              </div>
            ) : (
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
                {resumeData.skills.map((skill) => (
                  <span key={skill.id} style={{ padding: layout === 'CREATIVE' ? '0.5rem 1rem' : '0.25rem 0.75rem', background: layout === 'CREATIVE' || layout === 'ELEGANT' ? 'white' : `${primaryColor}15`, border: layout === 'CREATIVE' || layout === 'ELEGANT' ? `1px solid ${primaryColor}40` : 'none', color: layout === 'CREATIVE' || layout === 'ELEGANT' ? '#334155' : primaryColor, borderRadius: layout === 'CREATIVE' ? '8px' : '1rem', fontSize: '0.875rem', fontWeight: 500, boxShadow: layout === 'CREATIVE' ? '0 2px 5px rgba(0,0,0,0.02)' : 'none' }}>
                    {skill.name}
                  </span>
                ))}
              </div>
            )}
          </section>
        );

      case 'projects':
        if (!resumeData.projects || resumeData.projects.length === 0) return null;
        return (
          <section key="projects" style={{ marginBottom: '2rem', pageBreakInside: 'avoid' }}>
            {renderHeader('Projects', layout)}
            {resumeData.projects.map((proj) => (
              <div key={proj.id} style={{ marginBottom: '1.5rem', pageBreakInside: 'avoid', ...(layout === 'CREATIVE' ? { background: backgroundColor === '#ffffff' ? '#f8fafc' : `${backgroundColor}dd`, padding: '1.25rem', borderRadius: '12px', boxShadow: '0 2px 10px rgba(0,0,0,0.05)' } : {}) }}>
                <h3 style={{ color: layout === 'TECH_FOCUSED' ? '#dcdcaa' : textColor, fontSize: '1.125rem', margin: '0 0 0.5rem 0', fontWeight: layout === 'MINIMALIST' ? 500 : 700 }}>{proj.name}</h3>
                {renderRichText(proj.description, layout)}
              </div>
            ))}
          </section>
        );

      default:
        return null;
    }
  };

  const getContainerStyle = () => ({
    width: '816px', minHeight: '1056px', background: backgroundColor, padding: layoutStyle === 'TWO_COLUMN' ? 0 : '40px', 
    boxShadow: '0 10px 25px rgba(0,0,0,0.1)', flexShrink: 0, fontFamily: fontFamily, color: textColor,
    display: layoutStyle === 'TWO_COLUMN' ? 'flex' : 'block'
  });

  // Two Column Modern Layout
  if (layoutStyle === 'TWO_COLUMN') {
    return (
      <div ref={ref} className="resume-document" style={getContainerStyle()}>
        {/* Left Sidebar */}
        <div style={{ width: '35%', background: `${primaryColor}10`, padding: '40px 30px', borderRight: `1px solid ${primaryColor}30` }}>
          <h1 style={{ color: primaryColor, fontSize: '2.5rem', marginBottom: '0.25rem', fontWeight: 700, lineHeight: 1.1 }}>
            {resumeData.personalInfo.firstName}<br/>{resumeData.personalInfo.lastName}
          </h1>
          <h3 style={{ color: '#475569', fontSize: '1.125rem', marginBottom: '2rem', fontWeight: 500 }}>{resumeData.personalInfo.jobTitle}</h3>
          
          <div style={{ marginBottom: '2rem' }}>
            <h4 style={{ color: primaryColor, textTransform: 'uppercase', letterSpacing: '1px', marginBottom: '0.75rem', fontSize: '0.875rem' }}>Contact</h4>
            <div style={{ color: '#334155', fontSize: '0.9rem', marginBottom: '0.5rem' }}>{resumeData.personalInfo.phone}</div>
            <div style={{ color: '#334155', fontSize: '0.9rem', wordBreak: 'break-all' }}>{resumeData.personalInfo.email}</div>
          </div>
        </div>

        {/* Right Content Area */}
        <div style={{ width: '65%', padding: '40px' }}>
           {sectionOrder.map(sectionId => renderSection(sectionId, 'TWO_COLUMN'))}
        </div>
      </div>
    );
  }

  // Creative Layout (Bold Headers, Centered)
  if (layoutStyle === 'CREATIVE') {
    return (
      <div ref={ref} className="resume-document" style={{...getContainerStyle(), background: backgroundColor}}>
        <div style={{ background: primaryColor, padding: '2.5rem', borderRadius: '16px', color: 'white', textAlign: 'center', marginBottom: '2rem' }}>
          <h1 style={{ fontSize: '3rem', margin: '0 0 0.5rem 0', fontWeight: 800 }}>
            {resumeData.personalInfo.firstName} {resumeData.personalInfo.lastName}
          </h1>
          <p style={{ fontSize: '1.25rem', opacity: 0.9, margin: '0 0 1rem 0' }}>{resumeData.personalInfo.jobTitle}</p>
          <div style={{ display: 'flex', justifyContent: 'center', gap: '1.5rem', fontSize: '0.9rem', opacity: 0.8 }}>
            <span>{resumeData.personalInfo.phone}</span>
            <span>•</span>
            <span>{resumeData.personalInfo.email}</span>
          </div>
        </div>

        <div style={{ padding: '0 1rem' }}>
           {sectionOrder.map(sectionId => renderSection(sectionId, 'CREATIVE'))}
        </div>
      </div>
    );
  }

  // Elegant Layout
  if (layoutStyle === 'ELEGANT') {
    return (
      <div ref={ref} className="resume-document" style={getContainerStyle()}>
        <header style={{ textAlign: 'center', marginBottom: '3rem' }}>
          <h1 style={{ color: textColor, fontSize: '2.8rem', marginBottom: '0.5rem', fontWeight: 700, letterSpacing: '1px' }}>
            {resumeData.personalInfo.firstName} {resumeData.personalInfo.lastName}
          </h1>
          <p style={{ color: primaryColor, fontSize: '1.125rem', textTransform: 'uppercase', letterSpacing: '2px', marginBottom: '1rem' }}>
            {resumeData.personalInfo.jobTitle}
          </p>
          <div style={{ display: 'flex', justifyContent: 'center', gap: '1rem', fontSize: '0.9rem', color: textColor, opacity: 0.8 }}>
            <span>{resumeData.personalInfo.phone}</span>
            <span>|</span>
            <span>{resumeData.personalInfo.email}</span>
          </div>
        </header>
        
        {sectionOrder.map(sectionId => renderSection(sectionId, 'ELEGANT'))}
      </div>
    );
  }

  // Minimalist Layout
  if (layoutStyle === 'MINIMALIST') {
    return (
      <div ref={ref} className="resume-document" style={getContainerStyle()}>
        <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: '3rem', borderBottom: `1px solid ${textColor}30`, paddingBottom: '1.5rem' }}>
          <div>
            <h1 style={{ color: textColor, fontSize: '2.5rem', margin: 0, fontWeight: 400, letterSpacing: '-0.5px' }}>
              {resumeData.personalInfo.firstName} <strong style={{ fontWeight: 600 }}>{resumeData.personalInfo.lastName}</strong>
            </h1>
            <p style={{ color: textColor, opacity: 0.8, fontSize: '1.1rem', margin: '0.5rem 0 0 0' }}>{resumeData.personalInfo.jobTitle}</p>
          </div>
          <div style={{ textAlign: 'right', color: textColor, opacity: 0.8, fontSize: '0.9rem', lineHeight: 1.6 }}>
            <div>{resumeData.personalInfo.phone}</div>
            <div>{resumeData.personalInfo.email}</div>
          </div>
        </header>
        
        {sectionOrder.map(sectionId => renderSection(sectionId, 'MINIMALIST'))}
      </div>
    );
  }

  // Executive Layout
  if (layoutStyle === 'EXECUTIVE') {
    return (
      <div ref={ref} className="resume-document" style={{...getContainerStyle(), padding: '50px'}}>
        <header style={{ marginBottom: '3rem', borderBottom: `3px solid ${primaryColor}`, paddingBottom: '1.5rem' }}>
          <h1 style={{ color: textColor, fontSize: '2.5rem', margin: '0 0 0.5rem 0', fontWeight: 700 }}>
            {resumeData.personalInfo.firstName} {resumeData.personalInfo.lastName}
          </h1>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <p style={{ color: textColor, opacity: 0.8, fontSize: '1.25rem', margin: 0, fontWeight: 500 }}>{resumeData.personalInfo.jobTitle}</p>
            <div style={{ color: textColor, opacity: 0.8, fontSize: '0.9rem', textAlign: 'right' }}>
              <span>{resumeData.personalInfo.phone} • {resumeData.personalInfo.email}</span>
            </div>
          </div>
        </header>
        
        {sectionOrder.map(sectionId => renderSection(sectionId, 'EXECUTIVE'))}
      </div>
    );
  }

  // Tech Focused Layout
  if (layoutStyle === 'TECH_FOCUSED') {
    return (
      <div ref={ref} className="resume-document" style={{...getContainerStyle(), background: '#1e1e1e', color: '#d4d4d4', fontFamily: "'Fira Code', monospace"}}>
        <header style={{ borderBottom: `2px solid ${primaryColor}`, paddingBottom: '1.5rem', marginBottom: '2rem' }}>
          <h1 style={{ color: primaryColor, fontSize: '2.5rem', margin: '0 0 0.5rem 0' }}>
            <span style={{color: '#569cd6'}}>const</span> name = <span style={{color: '#ce9178'}}>"{resumeData.personalInfo.firstName} {resumeData.personalInfo.lastName}"</span>;
          </h1>
          <p style={{ color: '#6a9955', fontSize: '1.1rem', margin: '0 0 0.5rem 0' }}>// {resumeData.personalInfo.jobTitle}</p>
          <div style={{ color: '#dcdcaa', fontSize: '0.9rem' }}>
            {resumeData.personalInfo.email} | {resumeData.personalInfo.phone}
          </div>
        </header>
        {sectionOrder.map(sectionId => renderSection(sectionId, 'TECH_FOCUSED'))}
      </div>
    );
  }

  // Academic Layout
  if (layoutStyle === 'ACADEMIC') {
    return (
      <div ref={ref} className="resume-document" style={{...getContainerStyle(), fontFamily: "'Merriweather', serif", lineHeight: 1.6}}>
        <header style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <h1 style={{ color: textColor, fontSize: '2.2rem', margin: '0 0 0.25rem 0', textTransform: 'uppercase' }}>
            {resumeData.personalInfo.firstName} {resumeData.personalInfo.lastName}
          </h1>
          <p style={{ color: textColor, opacity: 0.9, fontSize: '1rem', margin: '0 0 0.5rem 0' }}>
            {resumeData.personalInfo.phone} • {resumeData.personalInfo.email}
          </p>
          <hr style={{ border: 'none', borderTop: `1px solid ${textColor}`, margin: '0' }} />
          <hr style={{ border: 'none', borderTop: `3px solid ${textColor}`, margin: '3px 0 0 0' }} />
        </header>
        {sectionOrder.map(sectionId => renderSection(sectionId, 'ACADEMIC'))}
      </div>
    );
  }

  // Default: Single Column Classic Layout
  return (
    <div ref={ref} className="resume-document" style={getContainerStyle()}>
      <header style={{ textAlign: 'center', marginBottom: '2rem', borderBottom: `2px solid ${primaryColor}40`, paddingBottom: '1rem' }}>
        <h1 style={{ color: primaryColor, fontSize: '2.5rem', marginBottom: '0.5rem', fontWeight: 700 }}>
          {resumeData.personalInfo.firstName} {resumeData.personalInfo.lastName}
        </h1>
        <p style={{ color: textColor, opacity: 0.8, fontSize: '1.125rem', margin: 0 }}>
          {resumeData.personalInfo.jobTitle} | {resumeData.personalInfo.email} | {resumeData.personalInfo.phone}
        </p>
      </header>
      
      {sectionOrder.map(sectionId => renderSection(sectionId, 'SINGLE_COLUMN'))}
    </div>
  );
});
