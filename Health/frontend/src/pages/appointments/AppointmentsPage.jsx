import React, { useState, useEffect } from 'react';
import { Calendar, Video, Clock, CheckCircle, Plus, User, MessageCircle, Info, Play, Check, Users } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../../contexts/AuthContext';

const AppointmentsPage = () => {
  const [appointments, setAppointments] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [doctorSchedule, setDoctorSchedule] = useState({}); // To store the day's queue for various doctors
  const { user } = useAuth();
  
  const [formData, setFormData] = useState({
    doctorId: '',
    appointmentDate: '',
    appointmentTime: '',
    appointmentType: 'INITIAL_CONSULTATION',
    isTelemedicine: false,
    chiefComplaint: '',
    notes: ''
  });

  useEffect(() => {
    fetchAppointments();
    if (user.role === 'PATIENT') {
      fetchDoctors();
    }
  }, []);

  const fetchAppointments = async () => {
    try {
      const endpoint = user.role === 'DOCTOR' ? `/appointments/doctor/${user.id}` : `/appointments/patient/${user.id}`;
      const response = await api.get(endpoint);
      const sortedApts = (response.data.data || []).sort((a, b) => 
        new Date(a.appointmentDateTime) - new Date(b.appointmentDateTime)
      );
      setAppointments(sortedApts);
      
      // If patient, fetch the doctor's day schedule to find queue position
      if (user.role === 'PATIENT' && sortedApts.length > 0) {
        sortedApts.forEach(apt => {
            if (apt.status !== 'COMPLETED' && apt.status !== 'CANCELLED') {
                fetchDoctorDayQueue(apt.doctor.id, apt.appointmentDateTime.split('T')[0]);
            }
        });
      }
      
      setLoading(false);
    } catch (error) {
      toast.error('Failed to load appointments');
      setLoading(false);
    }
  };

  const fetchDoctors = async () => {
    try {
      const response = await api.get('/appointments/doctors');
      setDoctors(response.data.data || []);
    } catch (error) {
      console.error('Failed to load doctors');
    }
  };

  const fetchDoctorDayQueue = async (doctorId, date) => {
    try {
        const response = await api.get(`/appointments/doctor/${doctorId}/day?date=${date}`);
        const dayQueue = (response.data.data || []).sort((a, b) => 
          new Date(a.appointmentDateTime) - new Date(b.appointmentDateTime)
        );
        setDoctorSchedule(prev => ({ ...prev, [`${doctorId}-${date}`]: dayQueue }));
    } catch (error) {
        console.error("Queue fetch failure:", error);
    }
  };

  const updateAptStatus = async (aptId, newStatus) => {
    try {
      await api.patch(`/appointments/${aptId}/status?status=${newStatus}`);
      toast.success(`Status updated to ${newStatus}`);
      fetchAppointments();
    } catch (error) {
      toast.error('Failed to update status');
    }
  };

  const handleBookAppointment = async (e) => {
    e.preventDefault();
    try {
      const appointmentDateTime = `${formData.appointmentDate}T${formData.appointmentTime}:00`;
      
      const requestData = {
        patientId: user.id,
        doctorId: parseInt(formData.doctorId),
        appointmentDateTime,
        appointmentType: formData.appointmentType,
        isTelemedicine: formData.isTelemedicine,
        chiefComplaint: formData.chiefComplaint,
        notes: formData.notes
      };

      await api.post('/appointments/schedule', requestData);
      toast.success('Appointment scheduled! Check your token number below.');
      setShowForm(false);
      fetchAppointments();
    } catch (error) {
      toast.error('Scheduling failed. Pick a different time.');
    }
  };

  // Helper to get queue info
  const getQueueInfo = (apt) => {
    const key = `${apt.doctor.id}-${apt.appointmentDateTime.split('T')[0]}`;
    const dayQueue = doctorSchedule[key] || [];
    if (dayQueue.length === 0) return null;

    const myIndex = dayQueue.findIndex(a => a.id === apt.id);
    const inProgressIndex = dayQueue.findIndex(a => a.status === 'IN_PROGRESS');
    const currentlyCalled = inProgressIndex !== -1 ? inProgressIndex + 1 : "Waiting...";
    
    return {
        token: myIndex + 1,
        currentlyServing: currentlyCalled,
        aheadCount: inProgressIndex !== -1 ? Math.max(0, myIndex - inProgressIndex) : myIndex
    };
  };

  return (
    <div className="space-y-6 animate-fade-in pb-20">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Appointments & Telemedicine</h1>
          <p className="text-slate-500 flex items-center gap-1"><Users className="h-4 w-4" /> Real-time Clinic Queue Oversight</p>
        </div>
        {user.role === 'PATIENT' && (
          <button onClick={() => setShowForm(!showForm)} className="btn-primary flex items-center gap-2">
            {showForm ? 'Cancel' : <><Plus className="h-5 w-5" /> Book Session</>}
          </button>
        )}
      </div>

      {showForm && (
        <form onSubmit={handleBookAppointment} className="card bg-blue-50 border-blue-100 animate-slide-in">
          <h2 className="text-lg font-bold text-slate-900 mb-4 flex items-center gap-2">
             <Calendar className="h-5 w-5 text-blue-600" /> Clinic Booking
          </h2>
          <div className="grid md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Select Doctor</label>
              <select required className="input-field bg-white" value={formData.doctorId} onChange={(e) => setFormData({...formData, doctorId: e.target.value})}>
                <option value="">-- Choose physician --</option>
                {doctors.map(doc => <option key={doc.id} value={doc.id}>Dr. {doc.firstName} {doc.lastName}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Consultation Type</label>
              <select className="input-field bg-white" value={formData.appointmentType} onChange={(e) => setFormData({...formData, appointmentType: e.target.value})}>
                <option value="INITIAL_CONSULTATION">Initial Consultation</option>
                <option value="FOLLOW_UP">Follow-up Visit</option>
                <option value="WOUND_CARE">Wound Care Oversight</option>
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Date</label>
              <input type="date" required className="input-field bg-white" value={formData.appointmentDate} onChange={(e) => setFormData({...formData, appointmentDate: e.target.value})} />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Time</label>
              <input type="time" required className="input-field bg-white" value={formData.appointmentTime} onChange={(e) => setFormData({...formData, appointmentTime: e.target.value})} />
            </div>
          </div>
          <div className="flex items-center gap-4 mt-6">
               <label className="relative inline-flex items-center cursor-pointer">
                <input type="checkbox" className="sr-only peer" checked={formData.isTelemedicine} onChange={(e) => setFormData({...formData, isTelemedicine: e.target.checked})} />
                <div className="w-11 h-6 bg-slate-200 peer-focus:outline-none rounded-full peer peer-checked:after:translate-x-full peer-checked:bg-blue-600 after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:rounded-full after:h-5 after:w-5 after:transition-all"></div>
                <span className="ml-3 text-sm font-medium text-slate-700">Request Telemedicine (Video Meet)</span>
              </label>
            </div>
          <div className="mt-8 flex gap-3">
            <button type="submit" className="btn-primary px-8 shadow-lg shadow-blue-200">Confirm Schedule</button>
            <button type="button" onClick={() => setShowForm(false)} className="px-6 py-2 text-slate-600 font-medium font-bold">Cancel</button>
          </div>
        </form>
      )}

      {loading ? (
        <div className="text-center p-12 text-slate-500">Syncing with clinic schedule...</div>
      ) : appointments.length === 0 ? (
        <div className="card text-center p-12 bg-slate-50 border-dashed">
          <Calendar className="h-12 w-12 text-slate-300 mx-auto mb-3" />
          <p className="text-slate-500 font-medium">Your schedule is clear. Book above!</p>
        </div>
      ) : (
        <div className="grid lg:grid-cols-2 gap-6">
          {appointments.map((apt) => {
            const queue = getQueueInfo(apt);
            return (
              <div key={apt.id} className={`card border-l-4 ${
                  apt.status === 'IN_PROGRESS' ? 'border-l-orange-500 bg-orange-50/30' : 
                  apt.status === 'COMPLETED' ? 'border-l-emerald-500' : 'border-l-blue-500'
                } hover:shadow-xl transition-all relative overflow-hidden`}>
                
                {apt.status === 'IN_PROGRESS' && (
                  <div className="absolute top-0 right-0 py-1 px-3 bg-orange-500 text-white text-[10px] font-bold uppercase tracking-widest rounded-bl-lg animate-pulse">
                    Current Consultation
                  </div>
                )}

                <div className="flex justify-between items-start mb-6">
                  <div className="flex gap-4">
                    <div className="hidden sm:flex flex-col items-center justify-center h-14 w-14 rounded-2xl bg-slate-100 text-slate-900 shadow-inner">
                        <span className="text-[10px] font-bold uppercase text-slate-400">Token</span>
                        <span className="text-xl font-black">{queue?.token || '??'}</span>
                    </div>
                    <div>
                      <h3 className="text-xl font-bold text-slate-900">{apt.chiefComplaint || "Regular Consultation"}</h3>
                      <p className="text-sm text-slate-500 flex items-center gap-1 font-medium">
                        <User className="h-4 w-4 text-blue-500" /> 
                        {user.role === 'PATIENT' ? `Dr. ${apt.doctor.firstName} ${apt.doctor.lastName}` : `Patient: ${apt.patient.firstName} ${apt.patient.lastName}`}
                      </p>
                    </div>
                  </div>
                  <span className={`text-xs font-bold px-3 py-1 rounded-full border shadow-sm ${
                    apt.status === 'SCHEDULED' ? 'bg-blue-100 text-blue-800 border-blue-200' :
                    apt.status === 'IN_PROGRESS' ? 'bg-orange-100 text-orange-800 border-orange-200' :
                    apt.status === 'COMPLETED' ? 'bg-emerald-100 text-emerald-800 border-emerald-200' :
                    'bg-slate-100 text-slate-600'
                  }`}>
                    {apt.status.replace('_', ' ')}
                  </span>
                </div>
                
                {/* Clinic Status (Queue Info) */}
                {user.role === 'PATIENT' && apt.status !== 'COMPLETED' && (
                    <div className="grid grid-cols-2 gap-2 mb-6 text-center">
                        <div className="bg-white/80 p-2 rounded-xl border border-slate-100">
                             <div className="text-[10px] font-bold text-slate-400 uppercase">Current Number</div>
                             <div className="text-lg font-bold text-blue-600">{queue?.currentlyServing || "-"}</div>
                        </div>
                        <div className="bg-white/80 p-2 rounded-xl border border-slate-100">
                             <div className="text-[10px] font-bold text-slate-400 uppercase">Wait List</div>
                             <div className="text-lg font-bold text-slate-700">{queue?.aheadCount > 0 ? `${queue?.aheadCount} People` : "You're Next!"}</div>
                        </div>
                    </div>
                )}

                <div className="flex flex-wrap items-center gap-4 text-sm text-slate-600 mb-6 bg-white p-3 rounded-xl border border-slate-50">
                  <div className="flex items-center gap-2">
                    <Calendar className="h-4 w-4 text-blue-500" />
                    {new Date(apt.appointmentDateTime).toLocaleDateString(undefined, { day: 'numeric', month: 'short' })}
                  </div>
                  <div className="flex items-center gap-2 border-l border-slate-100 pl-4">
                    <Clock className="h-4 w-4 text-blue-500" />
                    {new Date(apt.appointmentDateTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                  </div>
                  <div className="flex items-center gap-2 border-l border-slate-100 pl-4 capitalize">
                    <Info className="h-4 w-4 text-blue-500" />
                    {apt.appointmentType.toLowerCase().replace('_', ' ')}
                  </div>
                </div>

                {/* Actions */}
                <div className="flex gap-2">
                  {user.role === 'DOCTOR' && apt.status === 'SCHEDULED' && (
                    <button onClick={() => updateAptStatus(apt.id, 'IN_PROGRESS')} className="flex-1 bg-blue-600 hover:bg-blue-700 text-white font-bold py-3 rounded-xl flex justify-center items-center gap-2 shadow-lg shadow-blue-200 transition-all">
                      <Play className="h-4 w-4" /> Start Consultation
                    </button>
                  )}
                  {user.role === 'DOCTOR' && apt.status === 'IN_PROGRESS' && (
                    <button onClick={() => updateAptStatus(apt.id, 'COMPLETED')} className="flex-1 bg-emerald-600 hover:bg-emerald-700 text-white font-bold py-3 rounded-xl flex justify-center items-center gap-2 shadow-lg shadow-emerald-200 transition-all">
                      <Check className="h-4 w-4" /> Finish & Mark Done
                    </button>
                  )}
                  
                  {apt.isTelemedicine && (apt.status === 'SCHEDULED' || apt.status === 'IN_PROGRESS') && (
                    <a href={apt.meetingLink || "#"} target="_blank" rel="noopener noreferrer" className={`flex-1 ${apt.meetingLink ? 'bg-slate-900 hover:bg-black' : 'bg-slate-300 cursor-not-allowed'} text-white font-bold py-3 rounded-xl flex justify-center items-center gap-2 transition-all shadow-lg shadow-slate-300`}>
                      <Video className="h-5 w-5" /> Video Call
                    </a>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};

export default AppointmentsPage;
