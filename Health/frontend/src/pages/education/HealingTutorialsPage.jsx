import React, { useState } from 'react';
import { Play, BookOpen, CheckCircle, Clock, Star, ArrowRight, Video, FileText, Activity } from 'lucide-react';

const HealingTutorialsPage = () => {
  const [tutorials, setTutorials] = useState([
    {
      id: 1,
      title: "How to Change a Surgical Dressing",
      description: "Learn the sterile technique to clean and replace your wound bandages at home.",
      duration: "5:30",
      category: "WOUND_CARE",
      thumbnail: "https://images.unsplash.com/photo-1584362946045-121f8af9214d?auto=format&fit=crop&q=80&w=400",
      isPremium: false,
      difficulty: "BEGINNER"
    },
    {
      id: 2,
      title: "Managing Inflammation & Swelling",
      description: "Effective R.I.C.E technique and gentle compression methods.",
      duration: "4:15",
      category: "PAIN_MANAGEMENT",
      thumbnail: "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?auto=format&fit=crop&q=80&w=400",
      isPremium: false,
      difficulty: "BEGINNER"
    },
    {
      id: 3,
      title: "Gentle Post-Op Breathing Exercises",
      description: "Simple techniques to maintain lung health and reduce anxiety during recovery.",
      duration: "8:00",
      category: "BREATHING_EXERCISES",
      thumbnail: "https://images.unsplash.com/photo-1506126613408-eca07ce68773?auto=format&fit=crop&q=80&w=400",
      isPremium: true,
      difficulty: "BEGINNER"
    }
  ]);

  const [activeTab, setActiveTab ] = useState('ALL');

  return (
    <div className="space-y-10 pb-20">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-6 bg-white p-8 rounded-3xl border border-slate-100 shadow-sm">
        <div className="space-y-2">
          <h1 className="text-3xl font-bold text-slate-900">Healing & Recovery Tutorials</h1>
          <p className="text-slate-500 max-w-xl">
            Master your recovery with expert-led video guides and step-by-step instructions for home care.
          </p>
        </div>
        <div className="flex items-center gap-4">
          <div className="text-right">
            <p className="text-sm font-bold text-slate-900">3/12 Completed</p>
            <p className="text-xs text-slate-500">Your Progress</p>
          </div>
          <div className="h-14 w-14 rounded-full border-4 border-primary-100 flex items-center justify-center font-bold text-primary-600 relative">
             25%
             <div className="absolute inset-0 rounded-full border-4 border-primary-500 border-t-transparent animate-spin-slow"></div>
          </div>
        </div>
      </div>

      {/* Featured Video Placeholder */}
      <div className="relative aspect-video max-w-4xl mx-auto bg-slate-900 rounded-[2.5rem] overflow-hidden shadow-2xl group cursor-pointer">
        <img 
          src="https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&q=80" 
          alt="Featured Video"
          className="w-full h-full object-cover opacity-60 group-hover:scale-105 transition-transform duration-700"
        />
        <div className="absolute inset-0 flex flex-col items-center justify-center text-white p-8 text-center bg-gradient-to-t from-slate-900/80 to-transparent">
          <div className="h-20 w-20 bg-primary-600 rounded-full flex items-center justify-center group-hover:scale-110 transition-transform shadow-xl mb-6">
            <Play className="h-10 w-10 fill-white ml-1" />
          </div>
          <span className="bg-primary-500 text-[10px] font-bold px-3 py-1 rounded-full mb-4 uppercase tracking-[0.2em]">Featured Tutorial</span>
          <h2 className="text-3xl md:text-4xl font-bold mb-4 max-w-2xl">Complete Guide to Wound Care & Bandaging</h2>
          <div className="flex items-center gap-6 text-sm font-medium opacity-90">
            <span className="flex items-center gap-2"><Clock className="h-4 w-4" /> 15 mins</span>
            <span className="flex items-center gap-2"><Activity className="h-4 w-4" /> Beginner</span>
          </div>
        </div>
      </div>

      <div className="space-y-6">
        <div className="flex items-center justify-between">
          <h3 className="text-2xl font-bold text-slate-900">Explore Categories</h3>
          <button className="text-primary-600 font-bold hover:underline flex items-center gap-2">
            View All <ArrowRight className="h-4 w-4" />
          </button>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {tutorials.map((video) => (
            <div key={video.id} className="bg-white rounded-3xl border border-slate-100 shadow-sm hover:shadow-xl hover:border-primary-100 transition-all group overflow-hidden">
               <div className="relative aspect-video overflow-hidden">
                  <img src={video.thumbnail} alt={video.title} className="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500" />
                  <div className="absolute inset-0 bg-slate-900/20 group-hover:bg-slate-900/40 transition-colors flex items-center justify-center">
                    <div className="h-12 w-12 bg-white/20 backdrop-blur-md rounded-full flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                       <Play className="h-6 w-6 text-white fill-white" />
                    </div>
                  </div>
                  <div className="absolute bottom-3 right-3 bg-black/60 backdrop-blur-md text-white text-[10px] font-bold px-2 py-1 rounded-lg">
                    {video.duration}
                  </div>
               </div>
               <div className="p-6 space-y-4">
                  <div className="space-y-2">
                    <div className="flex justify-between items-start">
                       <span className="text-[10px] font-bold text-primary-600 uppercase tracking-wider">{video.category}</span>
                       {video.isPremium && <span className="bg-amber-100 text-amber-700 text-[10px] font-bold px-2 py-1 rounded-full">PREMIUM</span>}
                    </div>
                    <h4 className="font-bold text-slate-900 leading-snug group-hover:text-primary-700 transition-colors">{video.title}</h4>
                    <p className="text-xs text-slate-500 line-clamp-2">{video.description}</p>
                  </div>
                  <div className="flex items-center justify-between text-[10px] font-bold text-slate-400 pt-4 border-t border-slate-50">
                    <span className="flex items-center gap-1"><BookOpen className="h-3 w-3" /> Guide Available</span>
                    <span className="flex items-center gap-1"><Star className="h-3 w-3" /> 4.9 Rating</span>
                  </div>
               </div>
            </div>
          ))}
        </div>
      </div>

      {/* Checklist section */}
      <div className="bg-slate-900 rounded-[2.5rem] p-10 text-white relative overflow-hidden">
        <div className="relative z-10 grid md:grid-cols-2 gap-10 items-center">
          <div className="space-y-6">
            <h2 className="text-4xl font-bold leading-tight">Your Weekly Recovery <br/><span className="text-primary-400">Preparation Checklist</span></h2>
            <div className="space-y-4">
              {[ "Check bandages for saturation or smell daily", "Sanitize your hands before touching incision area", "Keep elevation area supported by pillows", "Log any new redness or warmth in 'Wound Analysis'" ].map((item, i) => (
                <div key={i} className="flex items-center gap-4 bg-white/5 p-4 rounded-2xl hover:bg-white/10 transition-colors">
                  <div className="h-6 w-6 rounded-full border-2 border-primary-500 flex items-center justify-center">
                    <CheckCircle className="h-4 w-4 text-primary-500 opacity-0 hover:opacity-100 transition-opacity" />
                  </div>
                  <span className="text-sm font-medium">{item}</span>
                </div>
              ))}
            </div>
          </div>
          <div className="bg-white/10 backdrop-blur-xl rounded-[2rem] p-8 border border-white/20 space-y-6">
            <h4 className="text-xl font-bold flex items-center gap-3">
              <Video className="h-6 w-6 text-primary-400" />
              Upcoming Live Session
            </h4>
            <div className="space-y-2">
              <p className="text-3xl font-bold">Post-Op Care Q&A</p>
              <p className="text-sm opacity-70">Hosted by Dr. Emily Watson</p>
            </div>
            <div className="flex items-center justify-between bg-primary-600/30 p-4 rounded-2xl">
              <div className="space-y-1">
                <p className="text-xs uppercase font-bold tracking-widest text-primary-300">Starts in</p>
                <p className="text-2xl font-bold tabular-nums">02 : 14 : 45</p>
              </div>
              <button className="bg-white text-slate-900 px-6 py-3 rounded-xl font-bold text-sm hover:bg-primary-50 transition-colors">
                Join Waiting Room
              </button>
            </div>
          </div>
        </div>
        {/* Background elements */}
        <div className="absolute top-0 right-0 w-64 h-64 bg-primary-600/20 blur-[120px] -z-0"></div>
        <div className="absolute bottom-0 left-0 w-64 h-64 bg-indigo-600/20 blur-[120px] -z-0"></div>
      </div>
    </div>
  );
};

export default HealingTutorialsPage;
