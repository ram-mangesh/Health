import React, { useState, useEffect } from 'react';
import { Camera, Upload, ShieldAlert, CheckCircle, TrendingUp, History, Info, AlertTriangle, User, ExternalLink, Activity } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../../contexts/AuthContext';

const WoundAnalysisPage = () => {
  const [wounds, setWounds] = useState([]);
  const [patients, setPatients] = useState([]);
  const [selectedPatientId, setSelectedPatientId] = useState('');
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();

  // Upload Form State
  const [file, setFile] = useState(null);
  const [preview, setPreview] = useState(null);
  const [isUploading, setIsUploading] = useState(false);
  const [formData, setFormData] = useState({
    woundLocation: 'Abdomen',
    woundType: 'SURGICAL_INCISION',
    patientNotes: ''
  });

  useEffect(() => {
    if (user.role === 'DOCTOR' || user.role === 'CAREGIVER') {
      fetchPatients();
    } else {
      fetchWounds();
    }
  }, []);

  const fetchPatients = async () => {
    try {
      const endpoint = user.role === 'DOCTOR' ? '/doctor/patients' : '/caregiver/patients';
      const response = await api.get(endpoint);
      const patientList = response.data.data || [];
      setPatients(patientList);
      if (patientList.length > 0) {
          setSelectedPatientId(patientList[0].id);
      }
    } catch (error) {
      toast.error('Failed to load patients');
    }
  };

  useEffect(() => {
    if (selectedPatientId || user.role === 'PATIENT') {
        fetchWounds();
    }
  }, [selectedPatientId]);

  const fetchWounds = async () => {
    setLoading(true);
    try {
      const params = selectedPatientId ? `?patientId=${selectedPatientId}` : '';
      const response = await api.get(`/patient/wounds${params}`);
      setWounds(response.data.data || []);
    } catch (error) {
      toast.error('Failed to load wound records');
    } finally {
      setLoading(false);
    }
  };

  const handleFileChange = (e) => {
    const selectedFile = e.target.files[0];
    if (selectedFile) {
      setFile(selectedFile);
      const reader = new FileReader();
      reader.onloadend = () => setPreview(reader.result);
      reader.readAsDataURL(selectedFile);
    }
  };

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!file) return toast.warning('Please select an image');

    const uploadData = new FormData();
    uploadData.append('image', file);
    uploadData.append('woundLocation', formData.woundLocation);
    uploadData.append('woundType', formData.woundType);
    uploadData.append('patientNotes', formData.patientNotes);
    if (selectedPatientId) {
        uploadData.append('patientId', selectedPatientId);
    }

    setIsUploading(true);
    try {
      await api.post('/patient/wounds/upload', uploadData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      toast.success('Wound image uploaded! AI is analyzing healing progress...');
      setFile(null);
      setPreview(null);
      setFormData({ ...formData, patientNotes: '' });
      fetchWounds();
    } catch (error) {
      toast.error('Upload failed. Ensure image format is correct.');
    } finally {
      setIsUploading(false);
    }
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'SIGNIFICANT_IMPROVEMENT':
      case 'NEARLY_HEALED':
      case 'FULLY_HEALED': return 'text-emerald-600 bg-emerald-50';
      case 'DETERIORATING': return 'text-rose-600 bg-rose-50';
      case 'MODERATE_IMPROVEMENT':
      case 'SLIGHT_IMPROVEMENT': return 'text-blue-600 bg-blue-50';
      default: return 'text-slate-600 bg-slate-50';
    }
  };

  const getRiskColor = (risk) => {
    switch (risk) {
      case 'CRITICAL': return 'bg-red-600 text-white';
      case 'HIGH': return 'bg-orange-500 text-white';
      case 'MODERATE': return 'bg-amber-100 text-amber-700';
      case 'LOW': return 'bg-emerald-100 text-emerald-700';
      default: return 'bg-slate-100 text-slate-700';
    }
  };

  return (
    <div className="space-y-6 animate-fade-in pb-20">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">AI Wound Analysis</h1>
          <p className="text-slate-500">Visual healing tracking with infection risk assessment.</p>
        </div>
      </div>

      <div className="grid lg:grid-cols-3 gap-8">
        {/* Upload Column */}
        <div className="lg:col-span-1 space-y-6">
          <form onSubmit={handleUpload} className="card border-t-4 border-t-indigo-600 shadow-xl shadow-indigo-50">
             <h2 className="text-lg font-bold mb-6 flex items-center gap-2">
              <Camera className="h-5 w-5 text-indigo-600" />
              Capture Wound Progress
            </h2>

            <div className="space-y-4">
              {(user.role === 'DOCTOR' || user.role === 'CAREGIVER') && (
                <div className="p-3 bg-slate-50 rounded-xl border border-slate-200">
                  <label className="block text-xs font-black text-slate-500 uppercase mb-2">Patient Selection</label>
                  <div className="relative">
                    <select 
                      className="w-full bg-white border border-slate-200 rounded-lg py-2 pl-10 pr-4 text-sm"
                      value={selectedPatientId}
                      onChange={(e) => setSelectedPatientId(e.target.value)}
                    >
                      {patients.map(p => <option key={p.id} value={p.id}>{p.firstName} {p.lastName}</option>)}
                    </select>
                    <User className="absolute left-3 top-2 h-5 w-5 text-slate-400" />
                  </div>
                </div>
              )}

              <div className="grid grid-cols-2 gap-3">
                 <div className="space-y-1">
                    <label className="text-xs font-bold text-slate-500">Location</label>
                    <input type="text" className="input-field py-2 text-sm" placeholder="e.g. Abdomen" value={formData.woundLocation} onChange={e => setFormData({...formData, woundLocation: e.target.value})} />
                 </div>
                 <div className="space-y-1">
                    <label className="text-xs font-bold text-slate-500">Wound Type</label>
                    <select className="input-field py-2 text-sm" value={formData.woundType} onChange={e => setFormData({...formData, woundType: e.target.value})}>
                        <option value="SURGICAL_INCISION">Surgical</option>
                        <option value="BURN">Burn</option>
                        <option value="LACERATION">Laceration</option>
                        <option value="OTHER">Other</option>
                    </select>
                 </div>
              </div>

              <div className="relative group">
                 <div className={`mt-2 border-2 border-dashed rounded-2xl flex flex-col items-center justify-center p-8 transition-all h-48 overflow-hidden ${preview ? 'border-indigo-400 bg-indigo-50' : 'border-slate-300 hover:border-indigo-300 bg-slate-50'}`}>
                    {preview ? (
                        <img src={preview} alt="Wound preview" className="absolute inset-0 w-full h-full object-cover" />
                    ) : (
                        <>
                           <Upload className="h-10 w-10 text-slate-300 mb-3" />
                           <p className="text-xs font-medium text-slate-500">Upload high-res wound image</p>
                        </>
                    )}
                    <input type="file" accept="image/*" capture="environment" className="absolute inset-0 opacity-0 cursor-pointer" onChange={handleFileChange} />
                 </div>
                 {preview && (
                     <div className="flex justify-center mt-2">
                        <button type="button" onClick={() => {setFile(null); setPreview(null);}} className="text-xs text-rose-600 font-bold hover:underline">Clear Photo</button>
                     </div>
                 )}
              </div>

              <div className="space-y-1">
                <label className="text-xs font-bold text-slate-500">Observations</label>
                <textarea className="input-field py-2 text-sm h-20" placeholder="Redness, swelling, etc..." value={formData.patientNotes} onChange={e => setFormData({...formData, patientNotes: e.target.value})}></textarea>
              </div>

              <button type="submit" disabled={isUploading || !file} className="w-full btn-primary bg-indigo-600 hover:bg-slate-900 py-3 flex justify-center items-center gap-2 shadow-lg shadow-indigo-100">
                {isUploading ? <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-white"></div> : <TrendingUp className="h-5 w-5" />}
                {isUploading ? 'AI Analyzing Wound...' : 'Upload & Start Healing Logic'}
              </button>
            </div>
          </form>
        </div>

        {/* Timeline column */}
        <div className="lg:col-span-2 space-y-6">
          <div className="flex items-center gap-3 mb-2">
            <History className="h-5 w-5 text-slate-400" />
            <h2 className="text-lg font-bold text-slate-900">Healing Timeline & Progression</h2>
          </div>

          {loading ? (
             <div className="text-center p-20 card text-slate-400 font-medium">Syncing with AI Vision...</div>
          ) : wounds.length === 0 ? (
             <div className="card text-center p-20 bg-slate-50 border-dashed">
                <Activity className="h-16 w-16 text-slate-200 mx-auto mb-4" />
                <p className="text-slate-500 text-lg">No wound analysis records found.</p>
                <p className="text-sm text-slate-400">Start by capturing a photo of the recovery area.</p>
             </div>
          ) : (
             <div className="space-y-6">
                {wounds.map((wound, index) => (
                    <div key={wound.id} className="card relative group hover:border-indigo-200 transition-all">
                        <div className="flex flex-col md:flex-row gap-6">
                           <div className="w-full md:w-48 h-48 rounded-2xl overflow-hidden shadow-md border-2 border-white">
                               <img src={`http://localhost:8080/api/files/${wound.imagePath.split(/[\\/]/).pop()}`} alt="Wound" className="w-full h-full object-cover" />
                           </div>
                           
                           <div className="flex-1">
                              <div className="flex justify-between items-start mb-3">
                                 <div>
                                    <div className="flex items-center gap-3">
                                        <h3 className="text-xl font-black text-slate-900">{wound.woundLocation}</h3>
                                        <span className={`px-2 py-0.5 rounded text-[10px] font-black uppercase ${getStatusColor(wound.healingStatus)}`}>
                                            {wound.healingStatus?.replace('_', ' ')}
                                        </span>
                                    </div>
                                    <p className="text-xs text-slate-400 font-bold mt-1 uppercase tracking-wider">{new Date(wound.capturedAt).toLocaleString()} • {wound.woundType}</p>
                                 </div>
                                 <span className={`px-3 py-1 rounded-full text-xs font-black ${getRiskColor(wound.infectionRisk)}`}>
                                    RISK: {wound.infectionRisk}
                                 </span>
                              </div>

                              <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mt-6">
                                 <div className="flex flex-col gap-1">
                                    <span className="text-[10px] font-bold text-slate-400 uppercase">Redness</span>
                                    {wound.hasRedness ? <ShieldAlert className="h-4 w-4 text-rose-500" /> : <CheckCircle className="h-4 w-4 text-emerald-500" />}
                                 </div>
                                 <div className="flex flex-col gap-1">
                                    <span className="text-[10px] font-bold text-slate-400 uppercase">Pus/Disch.</span>
                                    {wound.hasPus ? <ShieldAlert className="h-4 w-4 text-rose-500" /> : <CheckCircle className="h-4 w-4 text-emerald-500" />}
                                 </div>
                                 <div className="flex flex-col gap-1">
                                    <span className="text-[10px] font-bold text-slate-400 uppercase">Color Analysis</span>
                                    <span className="text-xs font-bold text-slate-700">{wound.dominantColor || 'Processing...'}</span>
                                 </div>
                                 <div className="flex flex-col gap-1">
                                    <span className="text-[10px] font-bold text-slate-400 uppercase">Healing Progression</span>
                                    <span className="text-lg font-black text-indigo-600">{wound.healingPercentage || 0}%</span>
                                 </div>
                              </div>

                              {wound.aiAnalysis && (
                                  <div className="mt-6 p-4 bg-slate-50 rounded-2xl border border-slate-100 relative">
                                      <div className="flex items-center gap-1.5 mb-2">
                                          <Info className="h-4 w-4 text-indigo-500" />
                                          <span className="text-xs font-black text-indigo-900 uppercase">AI Clinical Insight</span>
                                      </div>
                                      <p className="text-sm text-slate-700 line-clamp-3 hover:line-clamp-none transition-all cursor-default">
                                          {wound.aiAnalysis}
                                      </p>
                                  </div>
                              )}

                              {wound.requiresImmediateAttention && (
                                <div className="mt-4 flex items-center gap-2 p-3 bg-red-50 text-red-700 rounded-xl border border-red-100">
                                    <AlertTriangle className="h-5 w-5 animate-pulse" />
                                    <p className="text-xs font-black">ACTION REQUIRED: Contact healthcare provider immediately.</p>
                                </div>
                              )}
                           </div>
                        </div>

                        {/* Connection line for timeline effect */}
                        {index < wounds.length - 1 && (
                            <div className="absolute -bottom-6 left-24 w-0.5 h-6 bg-slate-200 hidden md:block"></div>
                        )}
                    </div>
                ))}
             </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default WoundAnalysisPage;
