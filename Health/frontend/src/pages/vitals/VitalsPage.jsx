import React, { useState, useEffect } from 'react';
import { Thermometer, Heart, Activity, AlertTriangle, Scale } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../../contexts/AuthContext';

const VitalsPage = () => {
  const [vitals, setVitals] = useState([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();
  
  const [newVital, setNewVital] = useState({
    heartRate: '',
    systolicBP: '',
    diastolicBP: '',
    bloodOxygenLevel: '',
    bodyTemperature: '',
    source: 'MANUAL_ENTRY'
  });
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    fetchVitals();
  }, []);

  const fetchVitals = async () => {
    try {
      const response = await api.get('/patient/vitals');
      setVitals(response.data.data || []);
      setLoading(false);
    } catch (error) {
      toast.error('Failed to load vitals');
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    try {
      await api.post('/patient/vitals', newVital);
      toast.success('Vitals recorded successfully. AI analyzed your data.');
      setNewVital({ heartRate: '', systolicBP: '', diastolicBP: '', bloodOxygenLevel: '', bodyTemperature: '', source: 'MANUAL_ENTRY' });
      fetchVitals();
    } catch (error) {
      toast.error('Failed to record vitals');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Vitals Monitoring</h1>
          <p className="text-slate-500">Log core health metrics for AI anomaly detection.</p>
        </div>
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        {/* Input Form */}
        <div className="lg:col-span-1">
           <form onSubmit={handleSubmit} className="card border-t-4 border-t-rose-500 sticky top-6">
            <h2 className="text-lg font-bold mb-4 flex items-center gap-2">
              <Heart className="h-5 w-5 text-rose-600" />
              Log New Reading
            </h2>
            
            <div className="space-y-4">
               <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Heart Rate (bpm)</label>
                  <input type="number" required className="input-field" value={newVital.heartRate} onChange={e => setNewVital({...newVital, heartRate: parseInt(e.target.value)})} />
               </div>
               <div className="grid grid-cols-2 gap-2">
                 <div>
                    <label className="block text-sm font-medium text-slate-700 mb-1">Systolic BP</label>
                    <input type="number" required className="input-field" value={newVital.systolicBP} onChange={e => setNewVital({...newVital, systolicBP: parseInt(e.target.value)})} />
                 </div>
                 <div>
                    <label className="block text-sm font-medium text-slate-700 mb-1">Diastolic BP</label>
                    <input type="number" required className="input-field" value={newVital.diastolicBP} onChange={e => setNewVital({...newVital, diastolicBP: parseInt(e.target.value)})} />
                 </div>
               </div>
               <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Blood Oxygen (%)</label>
                  <input type="number" required className="input-field" value={newVital.bloodOxygenLevel} onChange={e => setNewVital({...newVital, bloodOxygenLevel: parseInt(e.target.value)})} />
               </div>
               <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Body Temp (°C)</label>
                  <input type="number" required step="0.1" className="input-field" value={newVital.bodyTemperature} onChange={e => setNewVital({...newVital, bodyTemperature: parseFloat(e.target.value)})} />
               </div>
               
              <button type="submit" disabled={isSubmitting} className="w-full bg-rose-600 hover:bg-rose-700 text-white font-medium py-2 px-4 rounded-lg transition-colors shadow-sm mt-4">
                {isSubmitting ? 'Processing...' : 'Save & Analyze'}
              </button>
            </div>
           </form>
        </div>

        {/* Readings History */}
        <div className="lg:col-span-2 space-y-4">
           {loading ? (
            <div className="card text-center p-12 text-slate-500">Loading vitals...</div>
          ) : vitals.length === 0 ? (
            <div className="card text-center p-12 bg-slate-50 border-dashed">
              <Heart className="h-12 w-12 text-slate-300 mx-auto mb-3" />
              <p className="text-slate-500 font-medium">No readings found</p>
            </div>
          ) : (
            vitals.map(v => (
              <div key={v.id} className={`card ${v.isAbnormal ? 'bg-rose-50 border-rose-200' : 'hover:border-slate-300'} transition-colors`}>
                 <div className="flex justify-between items-start mb-4">
                   <div className="text-sm text-slate-500">{new Date(v.readingTime).toLocaleString()}</div>
                   {v.isAbnormal && (
                     <span className="flex items-center gap-1 text-xs font-bold px-2 py-1 rounded bg-rose-100 text-rose-800">
                        <AlertTriangle className="h-3.5 w-3.5" /> Abnormal
                     </span>
                   )}
                 </div>
                 
                 <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-4">
                    <div className="bg-white p-3 rounded-xl border border-slate-100 shadow-sm">
                       <p className="text-xs text-slate-500 mb-1">Heart Rate</p>
                       <p className="text-lg font-bold text-slate-900">{v.heartRate} <span className="text-xs font-normal text-slate-400">bpm</span></p>
                    </div>
                    <div className="bg-white p-3 rounded-xl border border-slate-100 shadow-sm">
                       <p className="text-xs text-slate-500 mb-1">Blood Pressure</p>
                       <p className="text-lg font-bold text-slate-900">{v.systolicBP}/{v.diastolicBP}</p>
                    </div>
                    <div className="bg-white p-3 rounded-xl border border-slate-100 shadow-sm">
                       <p className="text-xs text-slate-500 mb-1">Oxygen</p>
                       <p className="text-lg font-bold text-slate-900">{v.bloodOxygenLevel}%</p>
                    </div>
                    <div className="bg-white p-3 rounded-xl border border-slate-100 shadow-sm">
                       <p className="text-xs text-slate-500 mb-1">Temp</p>
                       <p className="text-lg font-bold text-slate-900">{v.bodyTemperature}°C</p>
                    </div>
                 </div>

                 {v.aiAnalysisNotes && (
                    <div className="mt-4 p-4 bg-white bg-opacity-60 rounded-lg text-sm text-slate-700 border border-slate-200">
                      <p className="font-semibold text-slate-900 mb-1">AI Analysis:</p>
                      {v.aiAnalysisNotes}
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

export default VitalsPage;
