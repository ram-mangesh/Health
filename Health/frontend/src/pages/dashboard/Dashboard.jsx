import React from 'react';
import { useAuth } from '../../contexts/AuthContext';
import { User, Activity, Bell, FileText, CheckCircle, AlertTriangle, Thermometer, Droplets } from 'lucide-react';
import api from '../../services/api';
import { useState, useEffect } from 'react';
import DoctorPriorityQueue from '../../components/doctor/DoctorPriorityQueue';
import AppointmentChecklist from '../../components/doctor/AppointmentChecklist';

const Dashboard = () => {
  const { user } = useAuth();
  const [doctorAlerts, setDoctorAlerts] = useState({ vitals: [], wounds: [] });
  const [patientStats, setPatientStats] = useState({ medsCount: 0, tasksCompleted: "0/0", nextReminder: "--", nextReminderDesc: "--", motionGoal: "Pending" });
  const [loadingAlerts, setLoadingAlerts] = useState(false);
  const [sosLoading, setSosLoading] = useState(false);
  const [sosTriggered, setSosTriggered] = useState(false);

  useEffect(() => {
    if (user?.role === 'DOCTOR' || user?.role === 'CAREGIVER') {
      fetchDoctorAlerts();
    } else if (user?.role === 'PATIENT') {
      fetchPatientStats();
    }
  }, [user]);

  const fetchPatientStats = async () => {
    try {
      const response = await api.get('/patient/dashboard');
      if (response.data.success) {
        setPatientStats(response.data.data);
      }
    } catch (error) {
      console.error("Failed to fetch patient stats:", error);
    }
  };

  const fetchDoctorAlerts = async () => {
    setLoadingAlerts(true);
    // Use role-specific endpoint
    const endpoint = user?.role === 'DOCTOR' ? '/doctor/alerts' : '/caregiver/alerts';
    console.log(`Fetching alerts from ${endpoint} for role: ${user?.role}`);
    
    try {
      const response = await api.get(endpoint);
      console.log(`Response received from ${endpoint}:`, response.data);
      if (response.data.success) {
        setDoctorAlerts(response.data.data);
      }
    } catch (error) {
      console.error(`Failed to fetch alerts from ${endpoint}:`, error);
    } finally {
      setLoadingAlerts(false);
    }
  };

  const handleSosTrigger = async () => {
    if (!window.confirm("Are you sure you want to trigger an Emergency SOS? This will call all your caregivers immediately.")) return;
    
    setSosLoading(true);
    try {
      await api.post('/patient/sos');
      setSosTriggered(true);
      setTimeout(() => setSosTriggered(false), 10000); // Reset UI after 10s
    } catch (error) {
      console.error("SOS Trigger failed", error);
    } finally {
      setSosLoading(false);
    }
  };
  
  if (!user) return null;

  const renderStatCard = (Icon, title, value, detail, color, bg) => (
    <div className="card flex items-start gap-4 hover:shadow-md transition-shadow">
      <div className={`p-3 rounded-xl ${bg}`}>
        <Icon className={`h-6 w-6 ${color}`} />
      </div>
      <div>
        <p className="text-sm font-medium text-slate-500">{title}</p>
        <p className="text-2xl font-bold text-slate-900 mt-1">{value}</p>
        {detail && <p className="text-xs text-slate-400 mt-1">{detail}</p>}
      </div>
    </div>
  );

  const renderAlertsSection = (title = "Recent Patient Alerts") => (
    <div className="card border-slate-200">
      <div className="flex items-center justify-between mb-6">
        <h3 className="text-lg font-bold">{title}</h3>
        <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-red-100 text-red-600">
          {doctorAlerts.vitals.length + doctorAlerts.wounds.length} New
        </span>
      </div>
      
      {loadingAlerts ? (
        <div className="flex justify-center py-8">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600"></div>
        </div>
      ) : (
        <div className="space-y-4">
          {doctorAlerts.vitals.length === 0 && doctorAlerts.wounds.length === 0 && (!doctorAlerts.checkIns || doctorAlerts.checkIns.length === 0) && (
            <p className="text-slate-500 text-center py-4">No active anomalies detected in the care circle.</p>
          )}

          {/* Daily Check-In Alerts (AI Flags) */}
          {doctorAlerts.checkIns?.map((check) => (
            <div key={`check-${check.id}`} className="flex items-start gap-4 p-4 rounded-xl bg-slate-50 border border-slate-200 animate-slide-right relative overflow-hidden">
               <div className="absolute top-0 right-0 p-1 bg-red-500 text-white text-[10px] font-bold px-2 rounded-bl-lg">AI FLAG</div>
               <div className="p-2 bg-slate-900 rounded-lg text-white">
                <CheckCircle className="h-5 w-5" />
              </div>
              <div className="flex-1">
                <div className="flex justify-between items-start">
                  <p className="font-bold text-slate-900 line-clamp-1">{check.patient.firstName} {check.patient.lastName}</p>
                  <span className="text-xs text-slate-400 whitespace-nowrap">{new Date(check.createdAt).toLocaleTimeString()}</span>
                </div>
                <div className="flex gap-2 mt-1">
                    <span className="text-[10px] font-bold px-1.5 py-0.5 rounded bg-blue-100 text-blue-800 uppercase">Mood: {check.mood}</span>
                    <span className="text-[10px] font-bold px-1.5 py-0.5 rounded bg-amber-100 text-amber-800 uppercase">Pain: {check.painLevel}/10</span>
                </div>
                <p className="text-sm text-slate-700 font-medium mt-2 italic">“{check.aiRiskAssessment}”</p>
                <div className="mt-3 p-2 bg-white rounded border text-xs text-slate-500 line-clamp-2">
                   <strong>AI Recommendation:</strong> {check.aiRecommendations}
                </div>
              </div>
            </div>
          ))}
          
          {/* Mood Alerts */}
          {doctorAlerts.moods?.map((mood) => (
            <div key={`mood-${mood.id}`} className="flex items-start gap-4 p-4 rounded-xl bg-blue-50/50 border border-blue-100 animate-slide-right relative overflow-hidden">
               <div className="absolute top-0 right-0 p-1 bg-blue-600 text-white text-[10px] font-bold px-2 rounded-bl-lg">WELLBEING</div>
               <div className="p-2 bg-blue-200 rounded-lg text-blue-700">
                <Activity className="h-5 w-5 font-black" />
              </div>
              <div className="flex-1">
                <div className="flex justify-between items-start">
                  <p className="font-bold text-slate-900">{mood.patient.firstName} {mood.patient.lastName}</p>
                  <span className="text-xs text-slate-400 whitespace-nowrap">{new Date(mood.createdAt).toLocaleTimeString()}</span>
                </div>
                <div className="flex gap-2 mt-1">
                    <span className="text-[10px] font-bold px-1.5 py-0.5 rounded bg-blue-100 text-blue-800 uppercase">Status: {mood.moodLevel}</span>
                </div>
                <p className="text-sm text-blue-800 font-medium mt-2 italic line-clamp-2">“{mood.journalEntry}”</p>
                <div className="mt-3 p-2 bg-white rounded border text-xs text-slate-500 line-clamp-2">
                   <strong>AI Detail:</strong> {mood.aiInsights}
                </div>
              </div>
            </div>
          ))}

          {/* Vitals Alerts */}
          {doctorAlerts.vitals.map((vital) => (
            <div key={`vital-${vital.id}`} className="flex items-start gap-4 p-4 rounded-xl bg-red-50/50 border border-red-100 animate-slide-right relative overflow-hidden">
               <div className="absolute top-0 right-0 p-1 bg-red-600 text-white text-[10px] font-bold px-2 rounded-bl-lg">CRITICAL</div>
               <div className="p-2 bg-red-100 rounded-lg text-red-600">
                <Thermometer className="h-5 w-5" />
              </div>
              <div className="flex-1">
                <div className="flex justify-between items-start">
                  <p className="font-bold text-slate-900">{vital.patient.firstName} {vital.patient.lastName}</p>
                  <span className="text-xs text-slate-400">{new Date(vital.recordedAt).toLocaleTimeString()}</span>
                </div>
                <p className="text-sm text-red-700 font-medium mt-0.5">{vital.abnormalityNotes}</p>
                <div className="flex gap-3 mt-2 text-xs text-slate-500">
                  {vital.heartRate && <span>Heart: {vital.heartRate} BPM</span>}
                  {vital.bodyTemperature && <span>Temp: {vital.bodyTemperature}°C</span>}
                  {vital.oxygenSaturation && <span>SpO2: {vital.oxygenSaturation}%</span>}
                </div>
              </div>
            </div>
          ))}

          {/* Wound Alerts */}
          {doctorAlerts.wounds.map((wound) => (
            <div key={`wound-${wound.id}`} className="flex items-start gap-4 p-4 rounded-xl bg-amber-50/50 border border-amber-100 animate-slide-right relative overflow-hidden">
               <div className="absolute top-0 right-0 p-1 bg-amber-600 text-white text-[10px] font-bold px-2 rounded-bl-lg">URGENT</div>
               <div className="p-2 bg-amber-100 rounded-lg text-amber-600">
                <Droplets className="h-5 w-5" />
              </div>
              <div className="flex-1">
                <div className="flex justify-between items-start">
                  <p className="font-bold text-slate-900">{wound.patient.firstName} {wound.patient.lastName}</p>
                  <span className="text-xs text-slate-400">{new Date(wound.capturedAt).toLocaleTimeString()}</span>
                </div>
                <p className="text-sm text-amber-700 font-medium mt-0.5">Urgent Wound Attention: {wound.woundLocation}</p>
                <p className="text-xs text-slate-500 mt-1 line-clamp-1">{wound.riskFactors}</p>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );

  const renderPatientDashboard = () => (
    <div className="space-y-6">
      <div className="bg-gradient-to-r from-primary-600 to-primary-500 rounded-2xl p-8 text-white shadow-lg animate-fade-in relative overflow-hidden">
        <div className="absolute right-0 top-0 -mt-10 -mr-10 opacity-10">
          <Activity className="h-64 w-64" />
        </div>
        <div className="relative z-10">
          <h2 className="text-3xl font-bold mb-2">Hello, {user.name}</h2>
          <p className="text-primary-100 text-lg">Your recovery journey is looking good today.</p>
        </div>
      </div>

      <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-6">
        {renderStatCard(FileText, "Medications Today", patientStats.medsCount.toString(), null, "text-blue-500", "bg-blue-50")}
        {renderStatCard(CheckCircle, "Tasks Completed", patientStats.tasksCompleted, null, "text-emerald-500", "bg-emerald-50")}
        {renderStatCard(Bell, "Next Reminder", patientStats.nextReminder, patientStats.nextReminderDesc, "text-amber-500", "bg-amber-50")}
        {renderStatCard(Activity, "Motion Goal", patientStats.motionGoal, null, "text-purple-500", "bg-purple-50")}
      </div>
      
      <div className="card mt-6 border-l-4 border-l-red-500 overflow-hidden relative">
        {sosTriggered && (
          <div className="absolute inset-0 bg-red-600/90 z-20 flex flex-col items-center justify-center text-white animate-pulse">
             <AlertTriangle className="h-12 w-12 mb-2" />
             <h2 className="text-2xl font-black">SOS ALERT ACTIVE</h2>
             <p className="font-bold">Caregivers are being notified...</p>
          </div>
        )}
        <div className="flex flex-col md:flex-row justify-between items-center gap-6">
          <div className="flex-1">
            <h3 className="text-xl font-black text-slate-900 flex items-center gap-2">
               <AlertTriangle className="h-6 w-6 text-red-600" /> Emergency SOS System
            </h3>
            <p className="text-slate-500 mt-2 max-w-xl">
              Feeling unwell or had a fall? Click the button below. Your AI companion will instantly dial all your caregivers and play an emergency voice message.
            </p>
          </div>
          <button 
            onClick={handleSosTrigger}
            disabled={sosLoading}
            className={`relative group h-32 w-32 rounded-full flex items-center justify-center transition-all active:scale-95 ${sosLoading ? 'opacity-50' : ''}`}
          >
             <div className="absolute inset-0 bg-red-600 rounded-full animate-ping opacity-20"></div>
             <div className="absolute inset-2 bg-red-600 rounded-full group-hover:bg-red-700 shadow-xl shadow-red-200 flex flex-col items-center justify-center text-white">
                <Activity className="h-8 w-8 mb-1" />
                <span className="font-black text-sm uppercase">SOS</span>
             </div>
          </button>
        </div>
      </div>
      
      <div className="card mt-6">
        <h3 className="text-lg font-bold mb-4">Post-Op Recovery Actions</h3>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
           {['Records', 'Bills', 'Medicine', 'Wellness'].map(item => (
             <div key={item} className="p-4 rounded-xl border border-slate-100 bg-slate-50 hover:bg-white hover:shadow-sm transition-all cursor-pointer text-center">
                <span className="text-sm font-bold text-slate-600">{item}</span>
             </div>
           ))}
        </div>
      </div>
    </div>
  );

  const renderCaregiverDashboard = () => (
    <div className="space-y-6 animate-fade-in">
      <div className="bg-white p-8 rounded-2xl border border-slate-100 shadow-sm flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Caregiver Portal</h2>
          <p className="text-slate-500">Welcome back, {user.name}</p>
        </div>
        <div className="h-16 w-16 bg-primary-50 rounded-full flex items-center justify-center text-primary-600">
          <User className="h-8 w-8" />
        </div>
      </div>
      
      {renderAlertsSection("My Patients' Alerts")}

      <div className="card">
        <h3 className="text-lg font-bold mb-4">Help Ledger Overview</h3>
        <p className="text-slate-500">Track claimed tasks and upcoming patient needs.</p>
      </div>
    </div>
  );

  const renderDoctorDashboard = () => (
    <div className="space-y-10 animate-fade-in">
       <div className="bg-slate-900 p-8 rounded-3xl shadow-lg flex items-center justify-between">
        <div>
          <h2 className="text-3xl font-bold text-white">Clinical Oversight</h2>
          <p className="text-slate-400">Dr. {user.name} • Active Session</p>
        </div>
        <Activity className="h-12 w-12 text-primary-500 animate-pulse" />
      </div>
      
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-8">
        <div className="xl:col-span-2 space-y-8">
          <DoctorPriorityQueue />
          {renderAlertsSection("Critical Anomalies Monitor")}
        </div>
        <div className="space-y-8">
          <AppointmentChecklist />
          <div className="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm">
            <h3 className="font-bold text-slate-900 mb-4">Quick Prescription</h3>
            <p className="text-xs text-slate-500 mb-4">Select a patient from the queue to start a new prescription or recovery plan update.</p>
            <button className="w-full bg-slate-100 text-slate-600 py-3 rounded-xl font-bold text-sm hover:bg-slate-200 transition-colors">
              Open Prescription Pad
            </button>
          </div>
        </div>
      </div>
    </div>
  );

  return (
    <div className="animate-slide-up">
      {user.role === 'PATIENT' && renderPatientDashboard()}
      {user.role === 'CAREGIVER' && renderCaregiverDashboard()}
      {user.role === 'DOCTOR' && renderDoctorDashboard()}
    </div>
  );
};

export default Dashboard;
