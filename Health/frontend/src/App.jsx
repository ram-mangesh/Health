import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import { AuthProvider } from './contexts/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import MainLayout from './layouts/MainLayout';

// Pages
import LandingPage from './pages/LandingPage';
import LoginPage from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';
import Dashboard from './pages/dashboard/Dashboard';
import NotFound from './pages/NotFound';

import MedicalRecordsPage from './pages/records/MedicalRecordsPage';
import MotionTrackingPage from './pages/motion/MotionTrackingPage';
import MedicalBillsPage from './pages/billing/MedicalBillsPage';
import HelpLedgerPage from './pages/ledger/HelpLedgerPage';
import AppointmentsPage from './pages/appointments/AppointmentsPage';
import MedicineSchedulePage from './pages/medicine/MedicineSchedulePage';
import DailyCheckInPage from './pages/wellbeing/DailyCheckInPage';
import MoodJournalPage from './pages/wellbeing/MoodJournalPage';
import VitalsPage from './pages/vitals/VitalsPage';
import WoundAnalysisPage from './pages/records/WoundAnalysisPage';
import RecoveryGoalsPage from './pages/wellbeing/RecoveryGoalsPage';
import EmergencyMapPage from './pages/emergency/EmergencyMapPage';
import CommunityPage from './pages/community/CommunityPage';
import HealingTutorialsPage from './pages/education/HealingTutorialsPage';
import InsurancePage from './pages/insurance/InsurancePage';

function App() {
  return (
    <AuthProvider>
      <Router>
        <div className="min-h-screen bg-slate-50 font-sans">
          <Routes>
            {/* Public Routes */}
            <Route path="/" element={<LandingPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />

            {/* Protected Routes Wrapper */}
            <Route element={<ProtectedRoute />}>
              <Route element={<MainLayout />}>
                <Route path="/dashboard" element={<Dashboard />} />
                
                <Route path="/records" element={<MedicalRecordsPage />} />
                <Route path="/motion" element={<MotionTrackingPage />} />
                <Route path="/bills" element={<MedicalBillsPage />} />
                <Route path="/ledger" element={<HelpLedgerPage />} />
                <Route path="/appointments" element={<AppointmentsPage />} />
                <Route path="/medicine" element={<MedicineSchedulePage />} />
                <Route path="/check-in" element={<DailyCheckInPage />} />
                <Route path="/journal" element={<MoodJournalPage />} />
                <Route path="/vitals" element={<VitalsPage />} />
                <Route path="/wounds" element={<WoundAnalysisPage />} />
                <Route path="/goals" element={<RecoveryGoalsPage />} />
                <Route path="/emergency" element={<EmergencyMapPage />} />
                <Route path="/community" element={<CommunityPage />} />
                <Route path="/tutorials" element={<HealingTutorialsPage />} />
                <Route path="/insurance" element={<InsurancePage />} />
              </Route>
            </Route>

            {/* Fallback */}
            <Route path="*" element={<NotFound />} />
          </Routes>
          <ToastContainer position="top-right" autoClose={3000} />
        </div>
      </Router>
    </AuthProvider>
  );
}

export default App;
