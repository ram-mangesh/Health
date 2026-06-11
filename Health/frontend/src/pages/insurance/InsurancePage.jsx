import React, { useState } from 'react';
import { Shield, FileText, CheckCircle, Clock, AlertCircle, TrendingUp, DollarSign, ArrowRight, Download, Plus } from 'lucide-react';

const InsurancePage = () => {
  const [claims, setClaims] = useState([
    {
      id: 1,
      claimNumber: "CLM-882910",
      provider: "BlueCross Health",
      date: "2026-03-15",
      service: "Knee Arthroscopy Surgery",
      amount: 12500,
      status: "APPROVED",
      approvedAmount: 11000,
      patientResponsibility: 1500
    },
    {
      id: 2,
      claimNumber: "CLM-883045",
      provider: "BlueCross Health",
      date: "2026-03-22",
      service: "Post-Op Physical Therapy (Session 1-4)",
      amount: 800,
      status: "UNDER_REVIEW",
      approvedAmount: 0,
      patientResponsibility: 0
    },
    {
      id: 3,
      claimNumber: "CLM-881276",
      provider: "BlueCross Health",
      date: "2026-02-10",
      service: "Pre-Op MRI Scan",
      amount: 1200,
      status: "PAID",
      approvedAmount: 1200,
      patientResponsibility: 0
    }
  ]);

  const stats = [
    { label: "Total Coverage", value: "$45,000", icon: Shield, color: "text-blue-600", bg: "bg-blue-50" },
    { label: "Used This Year", value: "$13,000", icon: TrendingUp, color: "text-primary-600", bg: "bg-primary-50" },
    { label: "Pending Claims", value: "1", icon: Clock, color: "text-amber-600", bg: "bg-amber-50" },
    { label: "Out of Pocket", value: "$1,500", icon: DollarSign, color: "text-green-600", bg: "bg-green-50" }
  ];

  return (
    <div className="space-y-10">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div>
          <h1 className="text-3xl font-bold text-slate-900">Insurance & Claims</h1>
          <p className="text-slate-500">Track your medical insurance coverage and claim status.</p>
        </div>
        <button className="bg-primary-600 text-white px-6 py-3 rounded-2xl font-bold flex items-center gap-2 hover:bg-primary-700 transition-all shadow-lg shadow-primary-100">
          <Plus className="h-5 w-5" />
          Submit New Claim
        </button>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {stats.map((stat, i) => (
          <div key={i} className="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm space-y-4">
            <div className={`h-12 w-12 ${stat.bg} ${stat.color} rounded-2xl flex items-center justify-center`}>
              <stat.icon className="h-6 w-6" />
            </div>
            <div>
              <p className="text-xs font-bold text-slate-400 uppercase tracking-wider">{stat.label}</p>
              <h3 className="text-2xl font-bold text-slate-900">{stat.value}</h3>
            </div>
          </div>
        ))}
      </div>

      {/* Main Content */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Claims List */}
        <div className="lg:col-span-2 space-y-6">
          <h3 className="text-xl font-bold text-slate-900">Recent Claims</h3>
          <div className="space-y-4">
            {claims.map((claim) => (
              <div key={claim.id} className="bg-white rounded-3xl border border-slate-100 p-6 hover:shadow-md transition-shadow group">
                <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 mb-6">
                  <div className="flex items-center gap-4">
                    <div className="h-12 w-12 bg-slate-50 rounded-2xl flex items-center justify-center text-slate-400 group-hover:text-primary-600 transition-colors">
                      <FileText className="h-6 w-6" />
                    </div>
                    <div>
                      <h4 className="font-bold text-slate-900">{claim.service}</h4>
                      <p className="text-xs text-slate-500">{claim.claimNumber} • {claim.provider}</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-3">
                    <span className={`px-3 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider ${
                      claim.status === 'APPROVED' ? 'bg-green-50 text-green-600' :
                      claim.status === 'PAID' ? 'bg-blue-50 text-blue-600' :
                      'bg-amber-50 text-amber-600'
                    }`}>
                      {claim.status}
                    </span>
                    <button className="p-2 hover:bg-slate-50 rounded-xl transition-colors">
                      <Download className="h-5 w-5 text-slate-400" />
                    </button>
                  </div>
                </div>

                <div className="grid grid-cols-2 md:grid-cols-4 gap-4 pt-6 border-t border-slate-50">
                  <div>
                    <p className="text-[10px] font-bold text-slate-400 uppercase">Service Date</p>
                    <p className="text-sm font-bold text-slate-700">{claim.date}</p>
                  </div>
                  <div>
                    <p className="text-[10px] font-bold text-slate-400 uppercase">Claimed</p>
                    <p className="text-sm font-bold text-slate-700">${claim.amount}</p>
                  </div>
                  <div>
                    <p className="text-[10px] font-bold text-slate-400 uppercase">Approved</p>
                    <p className="text-sm font-bold text-green-600">${claim.approvedAmount}</p>
                  </div>
                  <div>
                    <p className="text-[10px] font-bold text-slate-400 uppercase">Your Share</p>
                    <p className="text-sm font-bold text-slate-700">${claim.patientResponsibility}</p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Insurance Details Card */}
        <div className="space-y-6">
          <h3 className="text-xl font-bold text-slate-900">Policy Details</h3>
          <div className="bg-gradient-to-br from-slate-900 to-slate-800 rounded-[2.5rem] p-8 text-white relative overflow-hidden">
            <div className="relative z-10 space-y-8">
              <div className="flex justify-between items-start">
                <Shield className="h-10 w-10 text-primary-400" />
                <div className="text-right">
                  <p className="text-[10px] font-bold opacity-60 uppercase tracking-widest">Active Plan</p>
                  <p className="font-bold">Platinum Care+</p>
                </div>
              </div>

              <div className="space-y-4">
                <p className="text-xs opacity-60 uppercase tracking-widest font-bold">Policy Number</p>
                <p className="text-2xl font-bold tabular-nums tracking-wider text-primary-200">BC-449-001-922</p>
              </div>

              <div className="pt-8 border-t border-white/10 flex justify-between items-center">
                <div>
                  <p className="text-[10px] opacity-60 font-bold uppercase">Expires</p>
                  <p className="text-sm font-bold tabular-nums">12/2026</p>
                </div>
                <div className="text-right">
                  <p className="text-[10px] opacity-60 font-bold uppercase">Provider</p>
                  <p className="text-sm font-bold">BlueCross Health</p>
                </div>
              </div>
            </div>
            {/* Background pattern */}
            <div className="absolute -bottom-10 -right-10 h-40 w-40 bg-primary-500/20 blur-[60px]"></div>
          </div>

          <div className="bg-amber-50 border border-amber-100 rounded-3xl p-6 space-y-4">
             <div className="flex items-center gap-3 text-amber-700">
                <AlertCircle className="h-5 w-5" />
                <h4 className="font-bold">AI Assistance</h4>
             </div>
             <p className="text-xs text-amber-800 leading-relaxed">
               I've analyzed your recent pharmacy bill. The medication 'Lipitor' is currently under appeal. 
               We expect a resolution by Friday.
             </p>
             <button className="w-full bg-amber-200/50 text-amber-900 py-3 rounded-2xl font-bold text-xs hover:bg-amber-200 transition-colors flex items-center justify-center gap-2">
                View AI Recommendations <ArrowRight className="h-4 w-4" />
             </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default InsurancePage;
