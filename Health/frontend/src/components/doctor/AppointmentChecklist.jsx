import React, { useState } from 'react';
import { CheckSquare, Square, Save, AlertCircle, Plus, Trash2, ListChecks } from 'lucide-react';

const AppointmentChecklist = ({ appointmentId, initialItems = [] }) => {
  const [items, setItems] = useState([
    { id: 1, text: "Review blood pressure history from last 7 days", checked: true },
    { id: 2, text: "Check wound incision for signs of infection", checked: false },
    { id: 3, text: "Verify medication adherence patterns", checked: false },
    { id: 4, text: "Review physical therapy progress logs", checked: false },
    { id: 5, text: "Discuss emotional wellbeing and recovery goals", checked: false }
  ]);
  const [newItem, setNewItem] = useState('');

  const toggleItem = (id) => {
    setItems(items.map(item => 
      item.id === id ? { ...item, checked: !item.checked } : item
    ));
  };

  const addItem = () => {
    if (newItem.trim()) {
      setItems([...items, { id: Date.now(), text: newItem, checked: false }]);
      setNewItem('');
    }
  };

  const deleteItem = (id) => {
    setItems(items.filter(item => item.id !== id));
  };

  const progress = Math.round((items.filter(i => i.checked).length / items.length) * 100);

  return (
    <div className="bg-white rounded-3xl border border-slate-100 shadow-xl overflow-hidden animate-in slide-in-from-right-4 duration-500">
      <div className="bg-primary-600 p-6 text-white">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-xl font-bold flex items-center gap-2">
            <ListChecks className="h-5 w-5" /> 
            Consultation Checklist
          </h3>
          <span className="text-xs bg-white/20 px-3 py-1 rounded-full font-bold">
            {progress}% Done
          </span>
        </div>
        <div className="h-1.5 w-full bg-white/20 rounded-full overflow-hidden">
          <div 
            className="h-full bg-white transition-all duration-500" 
            style={{ width: `${progress}%` }}
          ></div>
        </div>
      </div>

      <div className="p-6 space-y-4">
        <div className="space-y-2">
          {items.map((item) => (
            <div 
              key={item.id} 
              className={`flex items-center justify-between p-3 rounded-2xl transition-all ${
                item.checked ? 'bg-slate-50 opacity-60' : 'bg-white border border-slate-100 hover:border-primary-200'
              }`}
            >
              <div 
                className="flex items-center gap-3 cursor-pointer flex-1" 
                onClick={() => toggleItem(item.id)}
              >
                {item.checked ? (
                  <CheckSquare className="h-5 w-5 text-primary-600" />
                ) : (
                  <Square className="h-5 w-5 text-slate-300" />
                )}
                <span className={`text-sm font-medium ${item.checked ? 'line-through text-slate-500' : 'text-slate-800'}`}>
                  {item.text}
                </span>
              </div>
              <button 
                onClick={() => deleteItem(item.id)}
                className="text-slate-300 hover:text-red-500 p-1 opacity-0 group-hover:opacity-100 transition-opacity"
              >
                <Trash2 className="h-4 w-4" />
              </button>
            </div>
          ))}
        </div>

        <div className="pt-4 border-t border-slate-50 flex gap-2">
          <input 
            type="text" 
            value={newItem}
            onChange={(e) => setNewItem(e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && addItem()}
            placeholder="Add new clinical task..." 
            className="flex-1 bg-slate-50 border border-slate-100 rounded-xl px-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500 transition-all font-medium"
          />
          <button 
            onClick={addItem}
            className="bg-primary-50 text-primary-600 p-2 rounded-xl hover:bg-primary-100 transition-colors"
          >
            <Plus className="h-5 w-5" />
          </button>
        </div>

        <button className="w-full bg-primary-600 text-white rounded-2xl py-4 font-bold flex items-center justify-center gap-2 mt-6 hover:bg-primary-700 shadow-lg shadow-primary-200 active:scale-95 transition-all">
          <Save className="h-5 w-5" /> SAVE CONSULTATION PROGRESS
        </button>
        
        <div className="flex items-center justify-center gap-2 py-2">
           <AlertCircle className="h-3 w-3 text-slate-400" />
           <span className="text-[10px] uppercase font-bold text-slate-400 tracking-widest">Digital Medical Record Integration</span>
        </div>
      </div>
    </div>
  );
};

export default AppointmentChecklist;
