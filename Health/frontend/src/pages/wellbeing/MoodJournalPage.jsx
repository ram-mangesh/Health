import React, { useState, useEffect } from 'react';
import { Smile, AlertTriangle, Book, Send } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../../contexts/AuthContext';

const MoodJournalPage = () => {
  const [entries, setEntries] = useState([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();
  
  const [newEntry, setNewEntry] = useState({
    moodLevel: 'CONTENT',
    journalEntry: '',
    triggers: '',
    copingStrategies: '',
    stressLevel: 5,
    energyLevel: 5
  });
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    fetchEntries();
  }, []);

  const fetchEntries = async () => {
    try {
      const response = await api.get('/patient/mood');
      setEntries(response.data.data || []);
      setLoading(false);
    } catch (error) {
      toast.error('Failed to load journal');
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    try {
      await api.post('/patient/mood', newEntry);
      toast.success('Journal entry saved. Sentiment analysis processing.');
      setNewEntry({ moodLevel: 'CONTENT', journalEntry: '', triggers: '', copingStrategies: '', stressLevel: 5, energyLevel: 5 });
      fetchEntries();
    } catch (error) {
      toast.error('Failed to save entry');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Mood & Sentiment Journal</h1>
          <p className="text-slate-500">NLP tracks emotional health trends over time.</p>
        </div>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="lg:col-span-1">
           <form onSubmit={handleSubmit} className="card border-t-4 border-t-pink-500 shadow-md">
            <h2 className="text-lg font-bold mb-4 flex items-center gap-2">
              <Book className="h-5 w-5 text-pink-600" />
              New Journal Entry
            </h2>
            
            <div className="space-y-4">
               <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Overall Mood</label>
                  <select className="input-field" value={newEntry.moodLevel} onChange={e => setNewEntry({...newEntry, moodLevel: e.target.value})}>
                     <option value="VERY_HAPPY">Very Happy</option>
                     <option value="HAPPY">Happy</option>
                     <option value="CONTENT">Content</option>
                     <option value="NEUTRAL">Neutral</option>
                     <option value="SAD">Sad</option>
                     <option value="VERY_SAD">Very Sad</option>
                     <option value="ANXIOUS">Anxious</option>
                     <option value="STRESSED">Stressed</option>
                     <option value="FRUSTRATED">Frustrated</option>
                     <option value="ANGRY">Angry</option>
                  </select>
               </div>
               
               <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">How are you processing your recovery?</label>
                  <textarea 
                    rows={4} 
                    required 
                    className="input-field resize-none" 
                    placeholder="Write whatever is on your mind..."
                    value={newEntry.journalEntry} 
                    onChange={e => setNewEntry({...newEntry, journalEntry: e.target.value})}
                  />
               </div>

               <div className="grid grid-cols-2 gap-4">
                 <div>
                    <label className="block text-sm font-medium text-slate-700 mx-1 flex justify-between">
                      <span>Energy</span> <span>{newEntry.energyLevel}/10</span>
                    </label>
                    <input type="range" min="1" max="10" className="w-full accent-pink-500" value={newEntry.energyLevel} onChange={e => setNewEntry({...newEntry, energyLevel: parseInt(e.target.value)})} />
                 </div>
                 <div>
                    <label className="block text-sm font-medium text-slate-700 mx-1 flex justify-between">
                      <span>Stress</span> <span>{newEntry.stressLevel}/10</span>
                    </label>
                    <input type="range" min="1" max="10" className="w-full accent-pink-500" value={newEntry.stressLevel} onChange={e => setNewEntry({...newEntry, stressLevel: parseInt(e.target.value)})} />
                 </div>
               </div>

              <button type="submit" disabled={isSubmitting} className="w-full bg-pink-600 hover:bg-pink-700 text-white font-medium py-2 px-4 rounded-lg transition-colors flex justify-center items-center gap-2 mt-4">
                {isSubmitting ? 'Analyzing...' : <><Send className="h-4 w-4" /> Save Journal</>}
              </button>
            </div>
           </form>
        </div>

        <div className="lg:col-span-1 space-y-4 max-h-[800px] overflow-y-auto pr-2">
           {loading ? (
            <div className="card text-center p-12 text-slate-500">Loading history...</div>
          ) : entries.length === 0 ? (
            <div className="card text-center p-12 bg-slate-50 border-dashed">
              <Smile className="h-12 w-12 text-slate-300 mx-auto mb-3" />
              <p className="text-slate-500 font-medium">No journal entries yet</p>
            </div>
          ) : (
            entries.map(e => (
              <div key={e.id} className={`card ${e.requiresProfessionalAttention ? 'border-amber-400 bg-amber-50' : 'hover:-translate-y-1'} transition-transform shadow-sm`}>
                 <div className="flex justify-between items-start mb-3">
                   <div className="flex items-center gap-2">
                      <span className="font-bold text-slate-900 bg-slate-100 px-2.5 py-1 rounded-full text-xs">{e.moodLevel.replace('_', ' ')}</span>
                      <span className="text-sm text-slate-500">{new Date(e.createdAt).toLocaleDateString()}</span>
                   </div>
                   {e.requiresProfessionalAttention && (
                     <span className="flex items-center gap-1 text-xs font-bold px-2 py-1 rounded bg-amber-100 text-amber-800">
                        <AlertTriangle className="h-3.5 w-3.5" /> Flagged
                     </span>
                   )}
                 </div>
                 
                 <p className="text-sm text-slate-700 italic border-l-2 border-slate-200 pl-3 mb-4 line-clamp-4">
                   "{e.journalEntry}"
                 </p>

                 {e.aiInsights && (
                    <div className="p-3 bg-pink-50 rounded-lg text-sm text-slate-700 border border-pink-100">
                      <p className="font-bold text-pink-900 mb-1 flex items-center gap-1">
                        AI NLP Sentiment Analysis
                      </p>
                      <p className="whitespace-pre-wrap">{e.aiInsights}</p>
                    </div>
                 )}
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
};

export default MoodJournalPage;
