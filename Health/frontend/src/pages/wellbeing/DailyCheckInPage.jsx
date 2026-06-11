import React, { useState, useEffect } from 'react';
import { Target, AlertCircle, Save, Camera, X } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../../contexts/AuthContext';

const DailyCheckInPage = () => {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();
  
  const [formData, setFormData] = useState({
    painLevel: 1,
    mood: 'GOOD',
    sleepQuality: 5,
    symptoms: '',
    tookAllMedications: true,
    completedExercises: true
  });
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    fetchHistory();
  }, []);

  const fetchHistory = async () => {
    try {
      const response = await api.get(`/patient/check-in?patientId=${user.id}`);
      setHistory(response.data.data || []);
      setLoading(false);
    } catch (error) {
      toast.error('Failed to load check-in history');
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    try {
      await api.post('/patient/check-in', formData);
      toast.success('Daily check-in completed. Doctor will review flagged signs.');
      fetchHistory();
    } catch (error) {
      toast.error('Failed to submit check-in');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Daily Health Check-In</h1>
          <p className="text-slate-500">Log symptoms and progress so algorithms can flag complications early.</p>
        </div>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="lg:col-span-1">
           <form onSubmit={handleSubmit} className="card border-t-4 border-t-indigo-500">
            <h2 className="text-lg font-bold mb-4 flex items-center gap-2">
              <Target className="h-5 w-5 text-indigo-600" />
              Today's Status
            </h2>
            
            <div className="space-y-4">
               <div>
                  <label className="block text-sm font-medium text-slate-700 mx-1 flex justify-between">
                    <span>Physical Pain</span> <span>{formData.painLevel}/10</span>
                  </label>
                  <input type="range" min="1" max="10" className="w-full accent-indigo-500" value={formData.painLevel} onChange={e => setFormData({...formData, painLevel: parseInt(e.target.value)})} />
               </div>

               <div>
                  <label className="block text-sm font-medium text-slate-700 mx-1 flex justify-between">
                    <span>Sleep Quality</span> <span>{formData.sleepQuality}/10</span>
                  </label>
                  <input type="range" min="1" max="10" className="w-full accent-indigo-500" value={formData.sleepQuality} onChange={e => setFormData({...formData, sleepQuality: parseInt(e.target.value)})} />
               </div>
               
               <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Current Mood</label>
                  <select className="input-field" value={formData.mood} onChange={e => setFormData({...formData, mood: e.target.value})}>
                     <option value="EXCELLENT">Excellent</option>
                     <option value="GOOD">Good</option>
                     <option value="FAIR">Fair</option>
                     <option value="POOR">Poor</option>
                     <option value="TERRIBLE">Terrible</option>
                  </select>
               </div>

               <div>
                 <label className="block text-sm font-medium text-slate-700 mb-1">New or Worsening Symptoms</label>
                 <textarea 
                   rows={2} 
                   className="input-field" 
                   placeholder="E.g., swelling, redness, chills..."
                   value={formData.symptoms} 
                   onChange={e => setFormData({...formData, symptoms: e.target.value})}
                 />
               </div>

               <div className="flex items-center gap-3 bg-slate-50 p-3 rounded-lg">
                 <input type="checkbox" id="meds" className="h-5 w-5 text-indigo-600" checked={formData.tookAllMedications} onChange={e => setFormData({...formData, tookAllMedications: e.target.checked})} />
                 <label htmlFor="meds" className="text-sm font-medium text-slate-700">I took all prescribed medications today</label>
               </div>

               <div className="flex items-center gap-3 bg-slate-50 p-3 rounded-lg">
                 <input type="checkbox" id="exercises" className="h-5 w-5 text-indigo-600" checked={formData.completedExercises} onChange={e => setFormData({...formData, completedExercises: e.target.checked})} />
                 <label htmlFor="exercises" className="text-sm font-medium text-slate-700">I completed all physical therapy exercises</label>
               </div>

                <div className="space-y-3 bg-indigo-50/50 p-4 rounded-2xl border border-indigo-100/50">
                  <div className="flex items-center justify-between">
                    <label className="text-sm font-bold text-indigo-900 flex items-center gap-2">
                       <Camera className="h-4 w-4" /> Environment Check
                    </label>
                    <span className="text-[10px] bg-indigo-100 text-indigo-700 px-2 py-0.5 rounded-full font-bold">FEAT-14</span>
                  </div>
                  <p className="text-[10px] text-slate-500 mb-2">Upload a photo of your recovery area for AI cleanliness & safety analysis.</p>
                  
                  <div className="flex items-center gap-4">
                    <label className="cursor-pointer bg-white border-2 border-dashed border-indigo-200 hover:border-indigo-400 rounded-2xl h-24 w-24 flex flex-col items-center justify-center transition-all group">
                      <Camera className="h-6 w-6 text-indigo-400 group-hover:text-indigo-600 mb-1" />
                      <span className="text-[10px] font-bold text-indigo-400">Scan Room</span>
                      <input type="file" accept="image/*" className="hidden" onChange={(e) => {
                        const file = e.target.files[0];
                        if (file) {
                          const reader = new FileReader();
                          reader.onloadend = () => setFormData({...formData, environmentImage: reader.result});
                          reader.readAsDataURL(file);
                        }
                      }} />
                    </label>
                    {formData.environmentImage && (
                      <div className="relative h-24 w-24 rounded-2xl overflow-hidden border border-indigo-100">
                        <img src={formData.environmentImage} alt="Environment" className="h-full w-full object-cover" />
                        <button onClick={() => setFormData({...formData, environmentImage: null})} className="absolute top-1 right-1 bg-red-500 text-white rounded-full p-0.5">
                          <X className="h-3 w-3" />
                        </button>
                      </div>
                    )}
                  </div>
                </div>

              <button type="submit" disabled={isSubmitting} className="w-full bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-2 px-4 rounded-lg transition-colors flex justify-center items-center gap-2 mt-4">
                {isSubmitting ? 'Submitting...' : <><Save className="h-4 w-4" /> Save Check-In</>}
              </button>
            </div>
           </form>
        </div>

        <div className="lg:col-span-1 space-y-4 max-h-[800px] overflow-y-auto pr-2">
           {loading ? (
            <div className="card text-center p-12 text-slate-500">Loading history...</div>
          ) : history.length === 0 ? (
            <div className="card text-center p-12 bg-slate-50 border-dashed">
              <Target className="h-12 w-12 text-slate-300 mx-auto mb-3" />
              <p className="text-slate-500 font-medium">No check-ins yet</p>
            </div>
          ) : (
            history.map(c => (
              <div key={c.id} className={`card ${c.requiresAttention ? 'bg-amber-50 border-amber-200' : 'hover:-translate-y-1 transition-transform'} shadow-sm`}>
                 <div className="flex justify-between items-start mb-3">
                   <div className="text-slate-500 font-medium">{new Date(c.checkInDate).toLocaleDateString()}</div>
                   {c.requiresAttention && (
                     <span className="flex items-center gap-1 text-xs font-bold px-2 py-1 rounded bg-amber-100 text-amber-800">
                        <AlertCircle className="h-3.5 w-3.5" /> Attention Needed
                     </span>
                   )}
                 </div>
                 
                 <div className="grid grid-cols-2 gap-4 mt-2 mb-3">
                   <div>
                     <p className="text-xs text-slate-500 uppercase font-semibold">Pain Level</p>
                     <p className="text-lg font-bold text-slate-900">{c.painLevel}/10</p>
                   </div>
                   <div>
                     <p className="text-xs text-slate-500 uppercase font-semibold">Mood</p>
                     <p className="text-lg font-bold text-slate-900">{c.mood}</p>
                   </div>
                 </div>

                 {c.symptoms && (
                   <p className="text-sm text-slate-600 mb-2"><strong>Symptoms:</strong> {c.symptoms}</p>
                 )}

                 {c.aiAnalysisNotes && (
                    <div className="p-3 bg-indigo-50 rounded-lg text-sm text-slate-700 border border-indigo-100 mt-2">
                      <p className="font-bold text-indigo-900 mb-1">AI Recommendation:</p>
                      <p>{c.aiAnalysisNotes}</p>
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

export default DailyCheckInPage;
