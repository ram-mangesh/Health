import React, { useState, useEffect } from 'react';
import { AlertCircle, Clock, CheckCircle2, User, ChevronRight, Activity, Filter, Search } from 'lucide-react';
import api from '../../services/api';

const DoctorPriorityQueue = () => {
  const [queue, setQueue] = useState({
    critical: [
      { id: 101, name: "Amit Verma", flag: "MISSED_MEDS", riskLevel: "High", lastCheckIn: "2 hours ago", diagnosis: "Post-ACL Surgery" },
      { id: 105, name: "Suresh Raina", flag: "ABNORMAL_VITALS", riskLevel: "High", lastCheckIn: "30 mins ago", diagnosis: "Hypertension" }
    ],
    urgent: [
      { id: 108, name: "Neha Sharma", flag: "POOR_MOOD", riskLevel: "Medium", lastCheckIn: "5 hours ago", diagnosis: "Chronic Pain" }
    ],
    stable: [
      { id: 112, name: "Rohan Das", flag: "ON_TRACK", riskLevel: "Low", lastCheckIn: "1 day ago", diagnosis: "Recovery" }
    ]
  });
  const [loading, setLoading] = useState(false);

  const getFlagColor = (flag) => {
    switch (flag) {
      case 'MISSED_MEDS': return 'bg-red-100 text-red-700';
      case 'ABNORMAL_VITALS': return 'bg-orange-100 text-orange-700';
      case 'POOR_MOOD': return 'bg-amber-100 text-amber-700';
      default: return 'bg-green-100 text-green-700';
    }
  };

  return (
    <div className="space-y-8">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Patient Priority Queue</h2>
          <p className="text-sm text-slate-500">AI-driven sorting based on adherence, vitals, and mood flags.</p>
        </div>
        <div className="flex items-center gap-2">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400" />
            <input type="text" placeholder="Search patients..." className="pl-9 pr-4 py-2 bg-white border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-primary-500" />
          </div>
          <button className="p-2 bg-white border border-slate-200 rounded-xl hover:bg-slate-50">
            <Filter className="h-5 w-5 text-slate-600" />
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Critical Column */}
        <div className="space-y-4">
          <div className="flex items-center justify-between px-2">
            <h3 className="font-bold text-red-600 flex items-center gap-2">
              <AlertCircle className="h-5 w-5" /> Critical ({queue.critical.length})
            </h3>
            <span className="h-2 w-2 bg-red-500 rounded-full animate-pulse"></span>
          </div>
          <div className="space-y-3">
            {queue.critical.map(p => (
              <PatientCard key={p.id} patient={p} colorClass="border-l-red-500" badgeColor={getFlagColor(p.flag)} />
            ))}
          </div>
        </div>

        {/* Urgent Column */}
        <div className="space-y-4">
          <div className="flex items-center justify-between px-2">
            <h3 className="font-bold text-amber-600 flex items-center gap-2">
              <Clock className="h-5 w-5" /> Urgent ({queue.urgent.length})
            </h3>
          </div>
          <div className="space-y-3">
            {queue.urgent.map(p => (
              <PatientCard key={p.id} patient={p} colorClass="border-l-amber-500" badgeColor={getFlagColor(p.flag)} />
            ))}
          </div>
        </div>

        {/* Stable Column */}
        <div className="space-y-4">
          <div className="flex items-center justify-between px-2">
            <h3 className="font-bold text-slate-600 flex items-center gap-2">
              <CheckCircle2 className="h-5 w-5" /> Stable ({queue.stable.length})
            </h3>
          </div>
          <div className="space-y-3">
            {queue.stable.map(p => (
              <PatientCard key={p.id} patient={p} colorClass="border-l-slate-300" badgeColor={getFlagColor(p.flag)} />
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

const PatientCard = ({ patient, colorClass, badgeColor }) => (
  <div className={`bg-white p-4 rounded-2xl border border-slate-100 border-l-4 ${colorClass} shadow-sm hover:shadow-md transition-all cursor-pointer group`}>
    <div className="flex justify-between items-start mb-3">
      <div className="flex items-center gap-3">
        <div className="h-10 w-10 bg-slate-50 rounded-full flex items-center justify-center">
          <User className="h-5 w-5 text-slate-400" />
        </div>
        <div>
          <h4 className="font-bold text-slate-900 group-hover:text-primary-600 transition-colors uppercase text-xs tracking-tight">{patient.name}</h4>
          <p className="text-[10px] text-slate-500">{patient.diagnosis}</p>
        </div>
      </div>
      <ChevronRight className="h-4 w-4 text-slate-300 group-hover:text-primary-400 transition-all" />
    </div>
    <div className="flex items-center justify-between mt-4">
      <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold uppercase tracking-wider ${badgeColor}`}>
        {patient.flag.replace('_', ' ')}
      </span>
      <span className="text-[10px] text-slate-400 flex items-center gap-1">
        <Activity className="h-3 w-3" /> {patient.lastCheckIn}
      </span>
    </div>
  </div>
);

export default DoctorPriorityQueue;
