import React from 'react';
import { Link } from 'react-router-dom';
import { Activity, ShieldCheck, Clock, BrainCircuit, HeartPulse, ArrowRight } from 'lucide-react';

const LandingPage = () => {
  return (
    <div className="min-h-screen bg-slate-50 font-sans selection:bg-primary-200 selection:text-primary-900 overflow-hidden">
      {/* Navigation */}
      <nav className="container mx-auto px-6 py-6 flex justify-between items-center relative z-10">
        <div className="flex items-center gap-2">
          <Activity className="h-8 w-8 text-primary-600" />
          <span className="text-2xl font-bold bg-gradient-to-r from-primary-600 to-primary-500 bg-clip-text text-transparent">
            RecoverAI
          </span>
        </div>
        <div className="flex gap-4">
          <Link to="/login" className="px-5 py-2.5 text-slate-600 font-medium hover:text-slate-900 transition-colors">
            Sign in
          </Link>
          <Link to="/register" className="btn-primary">
            Get Started
          </Link>
        </div>
      </nav>

      {/* Hero Section */}
      <main className="relative pt-20 pb-32 lg:pt-32 lg:pb-48 overflow-hidden">
        {/* Decorative background blurs */}
        <div className="absolute top-0 right-0 -mr-40 -mt-20 w-[40rem] h-[40rem] bg-primary-200/50 rounded-full blur-3xl opacity-50 mix-blend-multiply pointer-events-none" />
        <div className="absolute bottom-0 left-0 -ml-40 -mb-20 w-[40rem] h-[40rem] bg-secondary-200/40 rounded-full blur-3xl opacity-50 mix-blend-multiply pointer-events-none" />
        
        <div className="container mx-auto px-6 relative z-10">
          <div className="text-center max-w-4xl mx-auto animate-slide-up">
            <div className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-primary-50 border border-primary-100 text-primary-600 text-sm font-semibold mb-8">
              <span className="flex h-2 w-2 rounded-full bg-primary-500 animate-pulse"></span>
              The future of patient care
            </div>
            <h1 className="text-5xl lg:text-7xl font-extrabold text-slate-900 tracking-tight leading-tight mb-8">
              Smarter Recovery,<br />
              <span className="bg-gradient-to-r from-primary-600 via-primary-500 to-secondary-500 bg-clip-text text-transparent">
                Powered by AI
              </span>
            </h1>
            <p className="text-xl text-slate-600 mb-10 max-w-2xl mx-auto leading-relaxed">
              Automated medicine schedules, AI motion tracking, and a smart care-circle ledger. We simplify recovery for patients, caregivers, and doctors.
            </p>
            <div className="flex flex-col sm:flex-row justify-center items-center gap-4">
              <Link to="/register" className="w-full sm:w-auto btn-primary px-8 py-4 text-lg flex items-center justify-center gap-2 group">
                Start Recovery Journey
                <ArrowRight className="h-5 w-5 group-hover:translate-x-1 transition-transform" />
              </Link>
              <a href="#features" className="w-full sm:w-auto btn-secondary px-8 py-4 text-lg flex items-center justify-center">
                Explore Features
              </a>
            </div>
          </div>
        </div>
      </main>

      {/* Features Grid */}
      <section id="features" className="bg-white py-24 border-t border-slate-100">
        <div className="container mx-auto px-6 max-w-6xl">
          <div className="text-center mb-16">
            <h2 className="text-3xl font-bold text-slate-900 mb-4">Everything you need for a safe recovery</h2>
            <p className="text-slate-500 max-w-xl mx-auto">Advanced technology working silently in the background so you can focus on healing.</p>
          </div>
          
          <div className="grid md:grid-cols-3 gap-8">
            <FeatureCard 
              icon={BrainCircuit}
              title="Smart Ingestion"
              desc="Upload discharge papers to instantly schedule your medications and daily tasks."
              color="text-secondary-500"
              bg="bg-secondary-50"
            />
            <FeatureCard 
              icon={Clock}
              title="Automated Call Reminders"
              desc="Our Twilio-integrated AI calls you when it's time for meds, speaking exactly what you need to take."
              color="text-primary-600"
              bg="bg-primary-50"
            />
            <FeatureCard 
              icon={Activity}
              title="AI Motion Tracking"
              desc="Upload your exercise videos. Our Gemini AI analyzes your form and tracks consistency."
              color="text-purple-500"
              bg="bg-purple-50"
            />
            <FeatureCard 
              icon={HeartPulse}
              title="Daily Vital Alerts"
              desc="Log your pain and vitals. If signs of complication arise, your doctor is instantly notified."
              color="text-rose-500"
              bg="bg-rose-50"
            />
            <FeatureCard 
              icon={ShieldCheck}
              title="Help Ledger"
              desc="A collaborative board where patients request help and caregivers can claim specific tasks."
              color="text-amber-500"
              bg="bg-amber-50"
            />
          </div>
        </div>
      </section>
    </div>
  );
};

const FeatureCard = ({ icon: Icon, title, desc, color, bg }) => (
  <div className="p-8 rounded-2xl bg-white border border-slate-100 shadow-sm hover:shadow-md transition-shadow group">
    <div className={`w-14 h-14 ${bg} rounded-xl flex items-center justify-center mb-6 group-hover:scale-110 transition-transform duration-300`}>
      <Icon className={`h-7 w-7 ${color}`} />
    </div>
    <h3 className="text-xl font-bold text-slate-900 mb-3">{title}</h3>
    <p className="text-slate-500 leading-relaxed">{desc}</p>
  </div>
);

export default LandingPage;
