import React, { useState } from 'react';
import { Outlet, Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { 
  Home, FileText, Activity, CreditCard, 
  ListTodo, Calendar, Pill, Thermometer, 
  Smile, Heart, LogOut, Menu, X, Camera, Trophy, 
  MessageSquare, Video, Shield 
} from 'lucide-react';
import NurseRaviWidget from '../components/NurseRaviWidget';

const MainLayout = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const navItems = [
    { name: 'Dashboard', path: '/dashboard', icon: Home, roles: ['PATIENT', 'CAREGIVER', 'DOCTOR'] },
    { name: 'Medical Records', path: '/records', icon: FileText, roles: ['PATIENT', 'DOCTOR'] },
    { name: 'Motion Recovery', path: '/motion', icon: Activity, roles: ['PATIENT', 'DOCTOR'] },
    { name: 'Medical Bills', path: '/bills', icon: CreditCard, roles: ['PATIENT', 'CAREGIVER'] },
    { name: 'Help Ledger', path: '/ledger', icon: ListTodo, roles: ['PATIENT', 'CAREGIVER'] },
    { name: 'Appointments', path: '/appointments', icon: Calendar, roles: ['PATIENT', 'DOCTOR'] },
    { name: 'Medicine', path: '/medicine', icon: Pill, roles: ['PATIENT', 'CAREGIVER', 'DOCTOR'] },
    { name: 'Daily Check-in', path: '/check-in', icon: Thermometer, roles: ['PATIENT'] },
    { name: 'Mood Journal', path: '/journal', icon: Smile, roles: ['PATIENT'] },
    { name: 'Vitals Monitoring', path: '/vitals', icon: Heart, roles: ['PATIENT', 'DOCTOR'] },
    { name: 'Wound Analysis', path: '/wounds', icon: Camera, roles: ['PATIENT', 'DOCTOR', 'CAREGIVER'] },
    { name: 'Recovery Goals', path: '/goals', icon: Trophy, roles: ['PATIENT', 'CAREGIVER', 'DOCTOR'] },
    { name: 'Emergency Support', path: '/emergency', icon: Heart, roles: ['PATIENT', 'CAREGIVER'] },
    { name: 'Peer Community', path: '/community', icon: MessageSquare, roles: ['PATIENT'] },
    { name: 'Healing Tutorials', path: '/tutorials', icon: Video, roles: ['PATIENT', 'CAREGIVER'] },
    { name: 'Insurance & Claims', path: '/insurance', icon: Shield, roles: ['PATIENT', 'CAREGIVER'] },
  ];

  const filteredNavItems = navItems.filter(item => user && item.roles.includes(user.role));

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="min-h-screen bg-slate-50 flex">
      {/* Mobile sidebar overlay */}
      {sidebarOpen && (
        <div 
          className="fixed inset-0 bg-slate-900/50 z-40 lg:hidden"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      {/* Sidebar */}
      <aside 
        className={`fixed lg:static inset-y-0 left-0 z-50 w-64 bg-white border-r border-slate-200 transform transition-transform duration-200 ease-in-out ${
          sidebarOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'
        }`}
      >
        <div className="h-full flex flex-col">
          <div className="h-16 flex items-center justify-between px-6 border-b border-slate-100">
            <Link to="/dashboard" className="flex items-center gap-2">
              <Activity className="h-6 w-6 text-primary-600" />
              <span className="text-xl font-bold bg-gradient-to-r from-primary-600 to-primary-500 bg-clip-text text-transparent">
                RecoverAI
              </span>
            </Link>
            <button className="lg:hidden text-slate-500 hover:text-slate-700" onClick={() => setSidebarOpen(false)}>
              <X className="h-6 w-6" />
            </button>
          </div>

          <div className="flex-1 py-6 flex flex-col gap-1 px-4 overflow-y-auto">
            {filteredNavItems.map((item) => {
              const Icon = item.icon;
              const isActive = location.pathname === item.path || location.pathname.startsWith(`${item.path}/`);
              return (
                <Link
                  key={item.name}
                  to={item.path}
                  className={`flex items-center gap-3 px-3 py-2.5 rounded-lg font-medium transition-colors ${
                    isActive 
                      ? 'bg-primary-50 text-primary-700' 
                      : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'
                  }`}
                  onClick={() => setSidebarOpen(false)}
                >
                  <Icon className={`h-5 w-5 ${isActive ? 'text-primary-600' : 'text-slate-400'}`} />
                  {item.name}
                </Link>
              );
            })}
          </div>

          <div className="p-4 border-t border-slate-100">
            <div className="flex items-center gap-3 px-3 py-3 rounded-lg bg-slate-50 mb-4">
              <div className="h-8 w-8 rounded-full bg-primary-100 flex items-center justify-center text-primary-700 font-bold">
                {user?.name?.charAt(0) || 'U'}
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium text-slate-900 truncate">{user?.name}</p>
                <p className="text-xs text-slate-500 truncate">{user?.role}</p>
              </div>
            </div>
            
            <button 
              onClick={handleLogout}
              className="w-full flex items-center justify-center gap-2 text-red-600 hover:bg-red-50 font-medium py-2 rounded-lg transition-colors"
            >
              <LogOut className="h-4 w-4" />
              Sign Out
            </button>
          </div>
        </div>
      </aside>

      {/* SOS Floating Button (Commented out per user request)
      {(user?.role === 'PATIENT' || user?.role === 'CAREGIVER') && (
        <button
          onClick={() => {
            if (window.confirm("ARE YOU SURE? This will trigger an EMERGENCY SOS to your caregivers and family!")) {
              const patientId = user.id; 
              // Call API to trigger SOS
              import('../services/api').then(module => {
                module.default.post(`/patient/${patientId}/sos`)
                  .then(() => alert("SOS Alert Sent!"))
                  .catch(err => alert("Failed to send SOS: " + err.message));
              });
            }
          }}
          className="fixed bottom-8 right-8 z-[60] h-16 w-16 bg-red-600 text-white rounded-full shadow-2xl flex items-center justify-center hover:bg-red-700 transition-all hover:scale-110 active:scale-95 group animate-pulse"
          title="EMERGENCY SOS"
        >
          <Heart className="h-8 w-8 fill-white" />
          <span className="absolute -top-12 right-0 bg-red-600 text-white text-xs font-bold px-2 py-1 rounded opacity-0 group-hover:opacity-100 transition-opacity">
            SOS ALERT
          </span>
        </button>
      )}
      */}

      {/* Main Content */}
      <main className="flex-1 flex flex-col min-w-0 overflow-hidden">
        {/* Mobile Header */}
        <header className="lg:hidden h-16 bg-white border-b border-slate-200 flex items-center justify-between px-4">
          <Link to="/dashboard" className="flex items-center gap-2">
            <Activity className="h-6 w-6 text-primary-600" />
            <span className="text-lg font-bold text-slate-900">RecoverAI</span>
          </Link>
          <button 
            className="p-2 text-slate-600 hover:bg-slate-50 rounded-lg"
            onClick={() => setSidebarOpen(true)}
          >
            <Menu className="h-6 w-6" />
          </button>
        </header>

        {/* Page Content */}
        <div className="flex-1 overflow-auto p-4 md:p-6 lg:p-8">
          <div className="max-w-7xl mx-auto">
            <Outlet />
          </div>
        </div>
      </main>

      <NurseRaviWidget />
    </div>
  );
};

export default MainLayout;
