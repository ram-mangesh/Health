import React, { useState, useEffect } from 'react';
import { Pill, Clock, CheckCircle, AlertCircle, Phone, Plus, User, Trash2, Settings, Globe } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../../contexts/AuthContext';

const MedicineSchedulePage = () => {
  const [schedules, setSchedules] = useState([]);
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [medicineList, setMedicineList] = useState([]); // Array for multiple medicines
  const [selectedFilterPatientId, setSelectedFilterPatientId] = useState('');
  const { user } = useAuth();
  
  const [formData, setFormData] = useState({
    patientId: '',
    medicineName: '',
    dosage: '1 Tablet',
    instructions: '',
    medicineType: 'TABLET',
    startDate: new Date().toISOString().split('T')[0],
    endDate: '',
    morningDose: false,
    afternoonDose: false,
    eveningDose: false,
    nightDose: false,
    morningTime: '08:00',
    afternoonTime: '13:00',
    eveningTime: '18:00',
    nightTime: '21:00',
    enableAiCalling: true,
    voiceLanguage: 'ENGLISH_IN',
    voiceGender: 'FEMALE',
    maxCallAttempts: 3
  });

  useEffect(() => {
    fetchSchedules();
    if (user.role === 'DOCTOR' || user.role === 'CAREGIVER') {
      fetchPatients();
    }
  }, []);

  useEffect(() => {
    fetchSchedules();
  }, [selectedFilterPatientId]);

  const fetchSchedules = async () => {
    setLoading(true);
    try {
      let endpoint;
      if (selectedFilterPatientId) {
        endpoint = `/medicine/schedule/patient/${selectedFilterPatientId}`;
      } else if (user.role === 'DOCTOR') {
        endpoint = `/medicine/schedule/doctor/${user.id}`;
      } else if (user.role === 'CAREGIVER') {
        endpoint = `/medicine/schedule/caregiver/${user.id}`;
      } else {
        endpoint = `/medicine/schedule/patient/${user.id}`;
      }
      
      const response = await api.get(endpoint);
      setSchedules(response.data.data || []);
      setLoading(false);
    } catch (error) {
      toast.error('Failed to load schedule');
      setLoading(false);
    }
  };

  const fetchPatients = async () => {
    try {
      const endpoint = user.role === 'DOCTOR' ? '/doctor/patients' : '/caregiver/patients';
      const response = await api.get(endpoint);
      setPatients(response.data.data || []);
    } catch (error) {
      console.error("Patient fetch fail");
    }
  };

  const addMedicineToList = (e) => {
    e.preventDefault();
    if (!formData.medicineName || !formData.patientId) {
       toast.warning("Check Patient & Medicine Name");
       return;
    }
    setMedicineList([...medicineList, { ...formData, tempId: Date.now() }]);
    setFormData({ ...formData, medicineName: '', dosage: '1 Tablet', instructions: '' });
    toast.info("Medicine added to list. Click 'Confirm All' below to save.");
  };

  const removeFromList = (tempId) => {
    setMedicineList(medicineList.filter(m => m.tempId !== tempId));
  };

  const submitAllPrescriptions = async () => {
    if (medicineList.length === 0) return;
    setLoading(true);
    try {
      for (const med of medicineList) {
        const submitData = {
          ...med,
          patientId: parseInt(med.patientId),
          morningTime: med.morningDose ? `${med.morningTime}:00` : null,
          afternoonTime: med.afternoonDose ? `${med.afternoonTime}:00` : null,
          eveningTime: med.eveningDose ? `${med.eveningTime}:00` : null,
          nightTime: med.nightDose ? `${med.nightTime}:00` : null,
          medicineType: med.medicineType || 'TABLET'
        };
        await api.post('/medicine/schedule', submitData);
      }
      toast.success(`Registered ${medicineList.length} medicines & Synced with Reminders!`);
      setMedicineList([]);
      setShowForm(false);
      fetchSchedules();
    } catch (error) {
      toast.error('Multiple prescription failed. Check date/types.');
    } finally {
      setLoading(false);
    }
  };

  const handleTestCall = async (id) => {
     try {
        await api.post(`/medicine/schedule/${id}/test-call`);
        toast.info("Twilio Call Sent! (Check Logs)");
     } catch (error) {
        toast.error("Call failed. Check Twilio Credits.");
     }
  };

  const updateScheduleStatus = async (id, status) => {
    try {
      await api.patch(`/medicine/schedule/${id}/${status.toLowerCase()}`);
      toast.success(`Schedule ${status.toLowerCase()}ed successfully`);
      fetchSchedules();
    } catch (error) {
      toast.error(`Failed to ${status.toLowerCase()} schedule`);
    }
  };

  const deleteSchedule = async (id) => {
    if (!window.confirm("Are you sure you want to cancel this prescription?")) return;
    try {
      await api.patch(`/medicine/schedule/${id}/cancel`);
      toast.success('Prescription Cancelled');
      fetchSchedules();
    } catch (error) {
      toast.error('Action failed');
    }
  };

  return (
    <div className="space-y-6 animate-fade-in pb-20">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Medical Management (MRM)</h1>
          <p className="text-slate-500 flex items-center gap-2"><Settings className="h-4 w-4" /> Automating Medication Adherence & Voice Reminders</p>
        </div>
        {(user.role === 'DOCTOR' || user.role === 'CAREGIVER') && (
          <div className="flex items-center gap-4">
            <div className="relative">
              <select 
                className="input-field pl-10 pr-8 bg-white border-primary-200 focus:ring-primary-500 min-w-[200px]"
                value={selectedFilterPatientId}
                onChange={(e) => setSelectedFilterPatientId(e.target.value)}
              >
                <option value="">All Patients</option>
                {patients.map(p => (
                  <option key={p.id} value={p.id}>{p.firstName} {p.lastName}</option>
                ))}
              </select>
              <User className="absolute left-3 top-2.5 h-5 w-5 text-slate-400" />
            </div>
            
            <button onClick={() => { setShowForm(!showForm); setMedicineList([]); }} className="btn-primary flex items-center gap-2">
              {showForm ? 'Exit Prescription Panel' : <><Plus className="h-5 w-5" /> Start New Prescription</>}
            </button>
          </div>
        )}
      </div>

      {showForm && (
        <div className="space-y-6 animate-slide-in">
          <form className="card bg-teal-50 border-teal-100">
             <h3 className="text-lg font-bold mb-4 flex items-center gap-2 text-teal-800 underline">
              <Pill className="h-5 w-5" /> Add Medicine to Prescription List
            </h3>
            <div className="grid md:grid-cols-4 gap-6">
              <div>
                <label className="block text-sm font-bold text-slate-700 mb-1">Select Patient</label>
                <select required className="input-field bg-white" value={formData.patientId} onChange={(e) => setFormData({...formData, patientId: e.target.value})}>
                  <option value="">-- Select Patient --</option>
                  {patients.map(p => <option key={p.id} value={p.id}>{p.firstName} {p.lastName}</option>)}
                </select>
              </div>
              <div>
                <label className="block text-sm font-bold text-slate-700 mb-1">Medicine Name</label>
                <input required type="text" className="input-field bg-white" placeholder="e.g. Paracetamol" value={formData.medicineName} onChange={(e) => setFormData({...formData, medicineName: e.target.value})} />
              </div>
              <div>
                <label className="block text-sm font-bold text-slate-700 mb-1">Dosage</label>
                <input type="text" className="input-field bg-white" placeholder="1 Tablet" value={formData.dosage} onChange={(e) => setFormData({...formData, dosage: e.target.value})} />
              </div>
              <div>
                <label className="block text-sm font-bold text-slate-700 mb-1">Medicine Type</label>
                <select className="input-field bg-white" value={formData.medicineType} onChange={(e) => setFormData({...formData, medicineType: e.target.value})}>
                   <option value="TABLET">Tablet</option>
                   <option value="SYRUP">Syrup</option>
                   <option value="CAPSULE">Capsule</option>
                   <option value="INJECTION">Injection</option>
                </select>
              </div>
            </div>

            <div className="mt-6 grid md:grid-cols-2 gap-6 pb-6 border-b border-teal-100">
               <div>
                  <label className="block text-sm font-bold text-slate-700 mb-1">Start Date</label>
                  <input required type="date" className="input-field bg-white" value={formData.startDate} onChange={(e) => setFormData({...formData, startDate: e.target.value})} />
               </div>
               <div>
                  <label className="block text-sm font-bold text-slate-700 mb-1">End Date (Optional)</label>
                  <input type="date" className="input-field bg-white" value={formData.endDate} onChange={(e) => setFormData({...formData, endDate: e.target.value})} />
               </div>
            </div>

            <div className="mt-6 grid md:grid-cols-4 gap-4">
               {['morning', 'afternoon', 'evening', 'night'].map(time => (
                 <div key={time} className="flex flex-col gap-2 p-2 border rounded-lg bg-white">
                    <label className="flex items-center gap-2 font-bold capitalize cursor-pointer">
                      <input type="checkbox" checked={formData[`${time}Dose`]} onChange={(e) => setFormData({...formData, [`${time}Dose`]: e.target.checked})} />
                      {time}
                    </label>
                    <input type="time" className="text-xs p-1 rounded border bg-slate-50" value={formData[`${time}Time`]} onChange={(e) => setFormData({...formData, [`${time}Time`]: e.target.value})} disabled={!formData[`${time}Dose`]} />
                 </div>
               ))}
            </div>

            <div className="mt-8 flex gap-4">
               <button type="button" onClick={addMedicineToList} className="btn-primary px-8 flex items-center gap-2 shadow-lg shadow-teal-100">
                 <Plus className="h-5 w-5" /> Add to List
               </button>
            </div>
          </form>

          {medicineList.length > 0 && (
            <div className="card bg-slate-50 border-slate-200 animate-slide-up">
               <h3 className="text-lg font-bold mb-4 flex items-center justify-between">
                 <span>Items Ready for Prescription ({medicineList.length})</span>
                 <button onClick={submitAllPrescriptions} className="btn-primary bg-slate-900 px-6 py-2 rounded-xl transition-all shadow-lg flex items-center gap-2">
                    <CheckCircle className="h-5 w-5 text-teal-400" /> Confirm All & Sync
                 </button>
               </h3>
               <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
                  {medicineList.map((med) => (
                    <div key={med.tempId} className="bg-white p-3 rounded-xl border flex justify-between items-center shadow-sm">
                       <div>
                         <p className="font-bold text-slate-900">{med.medicineName}</p>
                         <p className="text-xs text-slate-500 font-medium">{med.dosage} - {med.medicineType}</p>
                         <div className="flex gap-1 mt-1">
                            {['morning', 'afternoon', 'evening', 'night'].filter(t => med[`${t}Dose`]).map(t => (
                              <span key={t} className="text-[8px] bg-teal-50 text-teal-700 px-1 rounded border uppercase">{t}</span>
                            ))}
                         </div>
                       </div>
                       <button onClick={() => removeFromList(med.tempId)} className="p-2 text-red-600 hover:bg-red-50 rounded-lg">
                          <Trash2 className="h-4 w-4" />
                       </button>
                    </div>
                  ))}
               </div>
            </div>
          )}
        </div>
      )}

      {loading ? (
        <div className="text-center p-12 text-slate-500 text-lg">Processing Records...</div>
      ) : (
        <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
          {schedules.map((med) => (
            <div key={med.id} className="card border-l-4 border-l-teal-600 hover:shadow-xl transition-all relative group overflow-hidden">
                <div className="absolute top-2 right-2 flex gap-2">
                  {med.status === 'ACTIVE' && med.enableAiCalling && (
                    <button onClick={() => handleTestCall(med.id)} className="bg-blue-600 text-white p-2 rounded-full shadow-lg hover:scale-110 transition-transform active:bg-blue-800" title="Trigger Manual Test Call">
                      <Phone className="h-4 w-4" />
                    </button>
                  )}
                  
                  {med.status === 'ACTIVE' && (user.role === 'DOCTOR' || user.role === 'CAREGIVER') && (
                    <>
                      <button 
                        onClick={() => updateScheduleStatus(med.id, 'COMPLETE')} 
                        className="p-2 bg-emerald-50 text-emerald-600 rounded-full hover:bg-emerald-600 hover:text-white transition-colors"
                        title="Mark as Completed"
                      >
                        <CheckCircle className="h-4 w-4" />
                      </button>
                      <button 
                        onClick={() => deleteSchedule(med.id)} 
                        className="p-2 bg-red-50 text-red-600 rounded-full hover:bg-red-600 hover:text-white transition-colors"
                        title="Cancel Prescription"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </>
                  )}
                </div>
              
              <div className="flex items-center gap-3 mb-6">
                <div className="p-3 bg-teal-100 text-teal-700 rounded-2xl shadow-inner">
                  <Pill className="h-7 w-7" />
                </div>
                <div className="flex items-center justify-between">
                  <div>
                    <h3 className="text-xl font-black text-slate-900">{med.medicineName}</h3>
                    <p className="text-sm font-bold text-slate-400 flex items-center gap-1">
                      <User className="h-3 w-3" /> {(user.role === 'DOCTOR' || user.role === 'CAREGIVER') ? `${med.patient?.firstName} ${med.patient?.lastName}` : `Dr. ${med.doctor?.firstName}`}
                    </p>
                  </div>
                  {med.status === 'COMPLETED' && (
                    <span className="bg-emerald-100 text-emerald-700 text-[10px] font-bold px-2 py-1 rounded-full flex items-center gap-1">
                      <CheckCircle className="h-3 w-3" /> Finished
                    </span>
                  )}
                </div>
              </div>
              
              <div className="space-y-3 bg-slate-50 p-4 rounded-2xl border border-slate-100 shadow-inner mb-6">
                 {['morning', 'afternoon', 'evening', 'night'].filter(t => med[`${t}Dose`]).map(time => (
                   <div key={time} className="flex items-center justify-between text-sm font-bold bg-white px-3 py-2 rounded-xl text-slate-700">
                      <span className="flex items-center gap-2 capitalize"><Clock className="h-4 w-4 text-teal-500" /> {time}</span>
                      <span className="bg-slate-100 px-2 py-1 rounded text-[10px]">{med[`${time}Time`]}</span>
                   </div>
                 ))}
              </div>

               <div className="flex items-center justify-between">
                  <div className="flex items-center gap-2 text-[10px] font-black text-blue-600">
                    <Globe className="h-3 w-3" /> Reminders: {med.voiceLanguage?.replace('_', ' ') || 'ENGLISH IN'}
                  </div>
                  <span className="text-[10px] font-bold text-slate-400">{med.dosage}</span>
               </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MedicineSchedulePage;
