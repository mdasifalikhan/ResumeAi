import React, { useState, useEffect, useRef } from 'react';
import { User, Briefcase, GraduationCap, Wand2, Download, Code, Award, LayoutTemplate, ShieldCheck, Languages, HeartHandshake, BookOpen, Users, GripVertical, Share2, Check } from 'lucide-react';
import LZString from 'lz-string';
import { useReactToPrint } from 'react-to-print';
import { DragDropContext, Droppable, Draggable } from '@hello-pangea/dnd';
import { DynamicSection } from '../components/DynamicSection';
import { ResumePreview } from '../components/ResumePreview';
import { AISuggestionModal } from '../components/AISuggestionModal';
import { ResumeUploader } from '../components/ResumeUploader';
import { Upload } from 'lucide-react';

const Builder = () => {
  const [activeTab, setActiveTab] = useState('personal');
  const [aiModalOpen, setAiModalOpen] = useState(false);
  const [aiTarget, setAiTarget] = useState(null); // { listName, itemId, fieldKey, type }
  const [isCopied, setIsCopied] = useState(false);
  const printRef = useRef(null);
  
  const defaultData = {
    personalInfo: { firstName: 'John', lastName: 'Doe', email: 'john@example.com', jobTitle: 'Software Engineer', phone: '+1 234 567 8900' },
    summary: 'A passionate developer with experience in React and Node.js.',
    experiences: [{ id: 1, company: 'Tech Corp', role: 'Frontend Developer', duration: '2020 - Present' }],
    educations: [{ id: 1, school: 'State University', degree: 'BS Computer Science', duration: '2016 - 2020' }],
    skills: [{ id: 1, name: 'React' }, { id: 2, name: 'JavaScript' }],
    projects: [],
    certifications: [],
    awards: [],
    languages: [],
    volunteer: [],
    publications: [],
    references: [],
    sectionOrder: ['summary', 'experiences', 'educations', 'skills', 'projects', 'certifications', 'awards', 'languages', 'volunteer', 'publications', 'references'],
    templateConfig: {
      primaryColor: '#4f46e5',
      backgroundColor: '#ffffff',
      textColor: '#334155',
      fontFamily: 'serif',
      layoutStyle: 'SINGLE_COLUMN'
    }
  };

  const [resumeData, setResumeData] = useState(() => {
    const saved = localStorage.getItem('resumeData');
    if (saved) return JSON.parse(saved);
    return defaultData;
  });

  useEffect(() => {
    localStorage.setItem('resumeData', JSON.stringify(resumeData));
  }, [resumeData]);

  const handleExportPDF = useReactToPrint({
    contentRef: printRef,
    documentTitle: `${resumeData.personalInfo.firstName}_Resume`
  });

  const handleShareLink = () => {
    try {
      const jsonString = JSON.stringify(resumeData);
      const encoded = LZString.compressToEncodedURIComponent(jsonString);
      const url = `${window.location.origin}${window.location.pathname}#/view?data=${encoded}`;
      
      navigator.clipboard.writeText(url).then(() => {
        setIsCopied(true);
        setTimeout(() => setIsCopied(false), 2000);
      });
    } catch (err) {
      console.error("Failed to generate share link", err);
    }
  };

  const onDragEnd = (result) => {
    if (!result.destination) return;
    const { source, destination, type } = result;

    if (type === 'sectionOrder') {
      const items = Array.from(resumeData.sectionOrder);
      const [reorderedItem] = items.splice(source.index, 1);
      items.splice(destination.index, 0, reorderedItem);
      setResumeData({...resumeData, sectionOrder: items});
      return;
    }

    const listName = type;
    if (resumeData[listName]) {
      const items = Array.from(resumeData[listName]);
      const [reorderedItem] = items.splice(source.index, 1);
      items.splice(destination.index, 0, reorderedItem);
      setResumeData({...resumeData, [listName]: items});
    }
  };

  const handleAiSelect = (text) => {
    if (!aiTarget) return;
    
    if (aiTarget.listName === 'summary') {
      const currentText = resumeData.summary;
      setResumeData({...resumeData, summary: currentText ? currentText + ' ' + text : text});
    } else {
      const newList = resumeData[aiTarget.listName].map(item => {
        if (item.id === aiTarget.itemId) {
          const currentText = item[aiTarget.fieldKey] || '';
          return { ...item, [aiTarget.fieldKey]: currentText ? currentText + '\n• ' + text : '• ' + text };
        }
        return item;
      });
      setResumeData({ ...resumeData, [aiTarget.listName]: newList });
    }
  };

  const updateList = (listName, id, field, value) => {
    const newList = resumeData[listName].map(item => 
      item.id === id ? { ...item, [field]: value } : item
    );
    setResumeData({ ...resumeData, [listName]: newList });
  };

  const addItem = (listName) => {
    const newItem = { id: Date.now() };
    setResumeData({ ...resumeData, [listName]: [...resumeData[listName], newItem] });
  };

  const removeItem = (listName, id) => {
    const newList = resumeData[listName].filter(item => item.id !== id);
    setResumeData({ ...resumeData, [listName]: newList });
  };

  const tabs = [
    { id: 'import', icon: Upload, title: 'Import Data' },
    { id: 'personal', icon: User, title: 'Personal Info' },
    { id: 'summary', icon: Wand2, title: 'Summary' },
    { id: 'experience', icon: Briefcase, title: 'Experience' },
    { id: 'education', icon: GraduationCap, title: 'Education' },
    { id: 'skills', icon: Code, title: 'Skills' },
    { id: 'projects', icon: Award, title: 'Projects' },
    { id: 'certifications', icon: ShieldCheck, title: 'Certifications' },
    { id: 'awards', icon: Award, title: 'Awards' },
    { id: 'languages', icon: Languages, title: 'Languages' },
    { id: 'volunteer', icon: HeartHandshake, title: 'Volunteer' },
    { id: 'publications', icon: BookOpen, title: 'Publications' },
    { id: 'references', icon: Users, title: 'References' },
    { id: 'template', icon: LayoutTemplate, title: 'Template Settings' },
  ];

  return (
    <div className="flex h-full gap-4">
      {/* Builder Form Panel */}
      <DragDropContext onDragEnd={onDragEnd}>
        <div className="glass" style={{ width: '45%', display: 'flex', flexDirection: 'column', borderRadius: 'var(--radius-lg)' }}>
        <div style={{ padding: '1.5rem', borderBottom: '1px solid var(--surface-border)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h2 style={{ margin: 0 }}>Resume Builder</h2>
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button className="btn btn-secondary" onClick={handleShareLink} style={{ padding: '0.5rem 1rem' }}>
              {isCopied ? <Check size={16} color="#10b981" /> : <Share2 size={16} />} 
              <span style={{ marginLeft: '0.25rem' }}>{isCopied ? 'Copied!' : 'Share Link'}</span>
            </button>
            <button className="btn btn-primary" onClick={handleExportPDF} style={{ padding: '0.5rem 1rem' }}>
              <Download size={16} /> Export PDF
            </button>
          </div>
        </div>
        
        <div style={{ display: 'flex', borderBottom: '1px solid var(--surface-border)', overflowX: 'auto', padding: '0.5rem' }}>
          {tabs.map(tab => (
            <button 
              key={tab.id}
              title={tab.title}
              className={`btn ${activeTab === tab.id ? 'btn-primary' : 'btn-secondary'}`} 
              style={{ flexShrink: 0, borderRadius: 'var(--radius-md)', border: 'none', padding: '0.75rem', marginRight: '0.5rem' }} 
              onClick={() => setActiveTab(tab.id)}>
              <tab.icon size={18} />
            </button>
          ))}
        </div>

        <div style={{ padding: '1.5rem', flex: 1, overflowY: 'auto' }}>
          {activeTab === 'import' && (
            <div>
              <h3>Import Data</h3>
              <p style={{ color: 'var(--text-color)', opacity: 0.8, marginBottom: '2rem' }}>
                Upload a PDF of your old resume or your LinkedIn Profile (Save to PDF), and our AI will automatically parse it and fill out the builder sections below.
              </p>
              <ResumeUploader 
                apiKey={import.meta.env.VITE_GEMINI_API_KEY}
                onParseSuccess={(parsedData) => {
                  // Merge parsed data with current template config so we don't lose the design
                  setResumeData({
                    ...parsedData,
                    templateConfig: resumeData.templateConfig
                  });
                  setActiveTab('personal'); // jump to personal to see results
                }}
              />
            </div>
          )}

          {activeTab === 'personal' && (
            <div>
              <h3>Personal Information</h3>
              <div className="form-group mt-4">
                <label className="form-label">First Name</label>
                <input type="text" className="form-control" value={resumeData.personalInfo.firstName} onChange={(e) => setResumeData({...resumeData, personalInfo: {...resumeData.personalInfo, firstName: e.target.value}})} />
              </div>
              <div className="form-group">
                <label className="form-label">Last Name</label>
                <input type="text" className="form-control" value={resumeData.personalInfo.lastName} onChange={(e) => setResumeData({...resumeData, personalInfo: {...resumeData.personalInfo, lastName: e.target.value}})} />
              </div>
              <div className="form-group">
                <label className="form-label">Email</label>
                <input type="email" className="form-control" value={resumeData.personalInfo.email} onChange={(e) => setResumeData({...resumeData, personalInfo: {...resumeData.personalInfo, email: e.target.value}})} />
              </div>
              <div className="form-group">
                <label className="form-label">Phone</label>
                <input type="tel" className="form-control" value={resumeData.personalInfo.phone} onChange={(e) => setResumeData({...resumeData, personalInfo: {...resumeData.personalInfo, phone: e.target.value}})} />
              </div>
              <div className="form-group">
                <label className="form-label">Job Title</label>
                <input type="text" className="form-control" value={resumeData.personalInfo.jobTitle} onChange={(e) => setResumeData({...resumeData, personalInfo: {...resumeData.personalInfo, jobTitle: e.target.value}})} />
              </div>
            </div>
          )}

          {activeTab === 'summary' && (
            <div>
              <h3 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>Professional Summary</h3>
              <div className="form-group mt-4">
                <label className="form-label" style={{ display: 'flex', alignItems: 'center' }}>
                  Summary 
                  <button 
                    className="btn btn-primary" 
                    style={{ padding: '0.25rem 0.5rem', fontSize: '0.75rem', marginLeft: 'auto' }}
                    onClick={() => {
                      setAiTarget({ listName: 'summary', type: 'summary' });
                      setAiModalOpen(true);
                    }}
                  >
                    <Wand2 size={12} style={{ marginRight: '0.25rem' }}/> AI Generate
                  </button>
                </label>
                <textarea className="form-control" rows="8" value={resumeData.summary} onChange={(e) => setResumeData({...resumeData, summary: e.target.value})}></textarea>
              </div>
            </div>
          )}

          {activeTab === 'experience' && (
            <DynamicSection title="Experience" listName="experiences" data={resumeData.experiences} onAdd={addItem} onRemove={removeItem} onUpdate={updateList} fields={[
              { key: 'company', label: 'Company' }, 
              { key: 'role', label: 'Role' }, 
              { key: 'duration', label: 'Duration' },
              { 
                key: 'description', label: 'Description', type: 'textarea', 
                aiSuggest: true, 
                expertTip: "Use action verbs and quantify your achievements (e.g., 'Increased sales by 20%').",
                onAiClick: (id, key) => { setAiTarget({ listName: 'experiences', itemId: id, fieldKey: key, type: 'experience' }); setAiModalOpen(true); }
              }
            ]} />
          )}

          {activeTab === 'education' && (
            <DynamicSection title="Education" listName="educations" data={resumeData.educations} onAdd={addItem} onRemove={removeItem} onUpdate={updateList} fields={[
              { key: 'school', label: 'School' }, { key: 'degree', label: 'Degree' }, { key: 'duration', label: 'Duration' }
            ]} />
          )}

          {activeTab === 'skills' && (
            <DynamicSection title="Skills" listName="skills" data={resumeData.skills} onAdd={addItem} onRemove={removeItem} onUpdate={updateList} fields={[
              { key: 'name', label: 'Skill Name', expertTip: "Include hard skills like programming languages, tools, and methodologies." }
            ]} />
          )}

          {activeTab === 'projects' && (
            <DynamicSection title="Projects" listName="projects" data={resumeData.projects} onAdd={addItem} onRemove={removeItem} onUpdate={updateList} fields={[
              { key: 'name', label: 'Project Name' }, 
              { 
                key: 'description', label: 'Description', type: 'textarea',
                aiSuggest: true,
                onAiClick: (id, key) => { setAiTarget({ listName: 'projects', itemId: id, fieldKey: key, type: 'projects' }); setAiModalOpen(true); }
              }
            ]} />
          )}
          
          {activeTab === 'certifications' && (
            <DynamicSection title="Certifications" listName="certifications" data={resumeData.certifications} onAdd={addItem} onRemove={removeItem} onUpdate={updateList} fields={[
              { key: 'name', label: 'Certification Name' }, { key: 'issuer', label: 'Issuer' }, { key: 'date', label: 'Date' }
            ]} />
          )}

          {activeTab === 'awards' && (
            <DynamicSection title="Awards" listName="awards" data={resumeData.awards} onAdd={addItem} onRemove={removeItem} onUpdate={updateList} fields={[
              { key: 'title', label: 'Award Title' }, { key: 'issuer', label: 'Issuer' }, { key: 'date', label: 'Date' }
            ]} />
          )}

          {activeTab === 'languages' && (
            <DynamicSection title="Languages" listName="languages" data={resumeData.languages} onAdd={addItem} onRemove={removeItem} onUpdate={updateList} fields={[
              { key: 'name', label: 'Language' }, { key: 'proficiency', label: 'Proficiency' }
            ]} />
          )}

          {activeTab === 'volunteer' && (
            <DynamicSection title="Volunteer Experience" listName="volunteer" data={resumeData.volunteer} onAdd={addItem} onRemove={removeItem} onUpdate={updateList} fields={[
              { key: 'organization', label: 'Organization' }, { key: 'role', label: 'Role' }, { key: 'duration', label: 'Duration' }
            ]} />
          )}

          {activeTab === 'publications' && (
            <DynamicSection title="Publications" listName="publications" data={resumeData.publications} onAdd={addItem} onRemove={removeItem} onUpdate={updateList} fields={[
              { key: 'title', label: 'Title' }, { key: 'publisher', label: 'Publisher' }, { key: 'date', label: 'Date' }
            ]} />
          )}

          {activeTab === 'references' && (
            <DynamicSection title="References" listName="references" data={resumeData.references} onAdd={addItem} onRemove={removeItem} onUpdate={updateList} fields={[
              { key: 'name', label: 'Name' }, { key: 'company', label: 'Company' }, { key: 'email', label: 'Email' }
            ]} />
          )}

          {activeTab === 'template' && (
            <div>
              <h3 style={{ marginBottom: '1.5rem' }}>Template Settings</h3>
              
              <div className="form-group">
                <label className="form-label">Color Theme</label>
                
                <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', background: 'var(--bg-color)', padding: '1rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--surface-border)' }}>
                  {/* Primary Color */}
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <div>
                      <div style={{ fontWeight: 500, fontSize: '0.9rem', color: 'var(--text-primary)' }}>Primary / Accent Color</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>Used for headings, icons, and lines</div>
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      <input 
                        type="color" 
                        value={resumeData.templateConfig.primaryColor || '#4f46e5'}
                        onChange={(e) => setResumeData({...resumeData, templateConfig: {...resumeData.templateConfig, primaryColor: e.target.value}})}
                        style={{ width: '40px', height: '40px', padding: '0', border: 'none', borderRadius: '4px', cursor: 'pointer', background: 'transparent' }}
                      />
                      <span style={{ fontSize: '0.8rem', fontFamily: 'monospace', width: '60px' }}>{resumeData.templateConfig.primaryColor || '#4f46e5'}</span>
                    </div>
                  </div>

                  {/* Background Color */}
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <div>
                      <div style={{ fontWeight: 500, fontSize: '0.9rem', color: 'var(--text-primary)' }}>Background Color</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>Page background color</div>
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      <input 
                        type="color" 
                        value={resumeData.templateConfig.backgroundColor || '#ffffff'}
                        onChange={(e) => setResumeData({...resumeData, templateConfig: {...resumeData.templateConfig, backgroundColor: e.target.value}})}
                        style={{ width: '40px', height: '40px', padding: '0', border: 'none', borderRadius: '4px', cursor: 'pointer', background: 'transparent' }}
                      />
                      <span style={{ fontSize: '0.8rem', fontFamily: 'monospace', width: '60px' }}>{resumeData.templateConfig.backgroundColor || '#ffffff'}</span>
                    </div>
                  </div>

                  {/* Text Color */}
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <div>
                      <div style={{ fontWeight: 500, fontSize: '0.9rem', color: 'var(--text-primary)' }}>Text Color</div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>Main body text color</div>
                    </div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      <input 
                        type="color" 
                        value={resumeData.templateConfig.textColor || '#334155'}
                        onChange={(e) => setResumeData({...resumeData, templateConfig: {...resumeData.templateConfig, textColor: e.target.value}})}
                        style={{ width: '40px', height: '40px', padding: '0', border: 'none', borderRadius: '4px', cursor: 'pointer', background: 'transparent' }}
                      />
                      <span style={{ fontSize: '0.8rem', fontFamily: 'monospace', width: '60px' }}>{resumeData.templateConfig.textColor || '#334155'}</span>
                    </div>
                  </div>
                </div>
              </div>

              <div className="form-group mt-6">
                <label className="form-label">Font Family</label>
                <select 
                  className="form-control"
                  value={resumeData.templateConfig.fontFamily}
                  onChange={(e) => setResumeData({...resumeData, templateConfig: {...resumeData.templateConfig, fontFamily: e.target.value}})}
                >
                  <option value="'Inter', sans-serif">Inter (Clean & Modern)</option>
                  <option value="'Roboto', sans-serif">Roboto (Professional Sans)</option>
                  <option value="'Merriweather', serif">Merriweather (Classic Serif)</option>
                  <option value="'Playfair Display', serif">Playfair Display (Elegant)</option>
                  <option value="'Fira Code', monospace">Fira Code (Tech/Code)</option>
                </select>
              </div>

              <div className="form-group mt-6">
                <label className="form-label">Layout Style</label>
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '1rem', marginTop: '0.5rem' }}>
                  {[
                    { id: 'SINGLE_COLUMN', name: 'Classic' },
                    { id: 'TWO_COLUMN', name: 'Modern' },
                    { id: 'CREATIVE', name: 'Creative' },
                    { id: 'MINIMALIST', name: 'Minimalist' },
                    { id: 'EXECUTIVE', name: 'Executive' },
                    { id: 'ELEGANT', name: 'Elegant' },
                    { id: 'TECH_FOCUSED', name: 'Tech' },
                    { id: 'ACADEMIC', name: 'Academic' }
                  ].map(layout => (
                    <div 
                      key={layout.id}
                      onClick={() => setResumeData({...resumeData, templateConfig: {...resumeData.templateConfig, layoutStyle: layout.id}})}
                      style={{ 
                        padding: '1rem', textAlign: 'center', cursor: 'pointer', borderRadius: 'var(--radius-md)',
                        background: resumeData.templateConfig.layoutStyle === layout.id ? 'var(--primary-color)' : 'var(--surface-color)',
                        color: resumeData.templateConfig.layoutStyle === layout.id ? 'white' : 'var(--text-color)',
                        border: '1px solid var(--surface-border)'
                      }}
                    >
                      {layout.name}
                    </div>
                  ))}
                </div>
              </div>

              <div className="form-group mt-6">
                <label className="form-label">Reorder Sections</label>
                <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginBottom: '0.5rem' }}>Drag to change the order in the final resume.</p>
                <Droppable droppableId="sectionOrder" type="sectionOrder">
                  {(provided) => (
                    <div {...provided.droppableProps} ref={provided.innerRef} style={{ background: 'var(--surface-color)', padding: '0.5rem', borderRadius: 'var(--radius-md)' }}>
                      {resumeData.sectionOrder.map((sectionId, index) => {
                        const tabInfo = tabs.find(t => t.id === sectionId);
                        if (!tabInfo) return null;
                        return (
                          <Draggable key={sectionId} draggableId={sectionId} index={index}>
                            {(provided, snapshot) => (
                              <div
                                ref={provided.innerRef}
                                {...provided.draggableProps}
                                style={{
                                  display: 'flex', alignItems: 'center', gap: '0.5rem', padding: '0.5rem',
                                  background: snapshot.isDragging ? 'var(--primary-color)' : 'rgba(15, 23, 42, 0.6)',
                                  color: snapshot.isDragging ? 'white' : 'var(--text-primary)',
                                  marginBottom: '0.25rem', borderRadius: '4px',
                                  ...provided.draggableProps.style
                                }}
                              >
                                <div {...provided.dragHandleProps} style={{ cursor: 'grab', display: 'flex', alignItems: 'center' }}>
                                  <GripVertical size={14} />
                                </div>
                                <tabInfo.icon size={14} />
                                <span style={{ fontSize: '0.85rem' }}>{tabInfo.title}</span>
                              </div>
                            )}
                          </Draggable>
                        );
                      })}
                      {provided.placeholder}
                    </div>
                  )}
                </Droppable>
              </div>
            </div>
          )}
        </div>
        
        {/* Wizard Navigation */}
        <div style={{ padding: '1.5rem', borderTop: '1px solid var(--surface-border)', display: 'flex', justifyContent: 'space-between', background: 'var(--surface-color)', borderBottomLeftRadius: 'var(--radius-lg)' }}>
          <button 
            className="btn btn-secondary" 
            onClick={() => setActiveTab(tabs[Math.max(0, tabs.findIndex(t => t.id === activeTab) - 1)].id)}
            disabled={tabs.findIndex(t => t.id === activeTab) === 0}
          >
            Back
          </button>
          <button 
            className="btn btn-primary" 
            onClick={() => setActiveTab(tabs[Math.min(tabs.length - 1, tabs.findIndex(t => t.id === activeTab) + 1)].id)}
            disabled={tabs.findIndex(t => t.id === activeTab) === tabs.length - 1}
          >
            Next Step
          </button>
        </div>
      </div>
      </DragDropContext>

      {/* Live Preview Panel */}
      <div className="glass" style={{ flex: 1, borderRadius: 'var(--radius-lg)', background: '#e2e8f0', overflowY: 'auto', padding: '2rem', display: 'flex', justifyContent: 'center' }}>
        <ResumePreview ref={printRef} resumeData={resumeData} />
      </div>
    </div>
  );
};

export default Builder;
