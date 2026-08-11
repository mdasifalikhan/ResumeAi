import React, { useState } from 'react';
import { Plus, Trash2, Wand2, Info, GripVertical } from 'lucide-react';
import ReactQuill from 'react-quill';
import 'react-quill/dist/quill.snow.css';
import { Droppable, Draggable } from '@hello-pangea/dnd';

export const DynamicSection = ({ title, listName, data, fields, onAdd, onUpdate, onRemove }) => {
  return (
    <div style={{ paddingBottom: '1rem' }}>
      <div className="flex justify-between items-center mb-4">
        <h3 style={{ margin: 0 }}>{title}</h3>
        <button className="btn btn-secondary" style={{ padding: '0.25rem 0.5rem' }} onClick={() => onAdd(listName)}>
          <Plus size={16} /> Add
        </button>
      </div>
      
      <Droppable droppableId={listName} type={listName}>
        {(provided) => (
          <div {...provided.droppableProps} ref={provided.innerRef}>
            {data.map((item, index) => (
              <Draggable key={item.id.toString()} draggableId={item.id.toString()} index={index}>
                {(provided, snapshot) => (
                  <div 
                    className="glass-card mb-4" 
                    ref={provided.innerRef}
                    {...provided.draggableProps}
                    style={{ 
                      padding: '1rem', 
                      position: 'relative',
                      ...provided.draggableProps.style,
                      boxShadow: snapshot.isDragging ? '0 10px 20px rgba(0,0,0,0.3)' : undefined
                    }}
                  >
                    <div 
                      {...provided.dragHandleProps} 
                      style={{ position: 'absolute', top: '1rem', left: '0.5rem', color: 'var(--text-secondary)', cursor: 'grab' }}
                    >
                      <GripVertical size={16} />
                    </div>
                    
                    <button onClick={() => onRemove(listName, item.id)} style={{ position: 'absolute', top: '1rem', right: '1rem', background: 'transparent', border: 'none', color: '#ef4444', cursor: 'pointer' }}>
                      <Trash2 size={16} />
                    </button>
                    
                    <div style={{ marginLeft: '1.5rem' }}>
                      {fields.map((field) => (
                        <div key={field.key} className="form-group">
                          <label className="form-label" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                            {field.label}
                            {field.expertTip && (
                              <span title={field.expertTip} style={{ color: 'var(--primary-color)', cursor: 'help' }}>
                                <Info size={14} />
                              </span>
                            )}
                            {field.aiSuggest && (
                              <button 
                                className="btn btn-primary" 
                                style={{ padding: '0.15rem 0.4rem', fontSize: '0.7rem', marginLeft: 'auto' }}
                                onClick={() => field.onAiClick(item.id, field.key)}
                              >
                                <Wand2 size={10} style={{ marginRight: '0.25rem' }}/> AI Suggest
                              </button>
                            )}
                          </label>
                          {field.type === 'textarea' ? (
                            <ReactQuill 
                              theme="snow"
                              value={item[field.key] || ''} 
                              onChange={(val) => onUpdate(listName, item.id, field.key, val)}
                              className="custom-quill"
                            />
                          ) : (
                            <input 
                              type={field.type || 'text'} 
                              className="form-control" 
                              value={item[field.key] || ''} 
                              onChange={(e) => onUpdate(listName, item.id, field.key, e.target.value)} 
                            />
                          )}
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </Draggable>
            ))}
            {provided.placeholder}
          </div>
        )}
      </Droppable>
    </div>
  );
};
