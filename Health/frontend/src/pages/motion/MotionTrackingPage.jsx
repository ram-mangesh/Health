import React, { useState, useEffect } from 'react';
import { Activity, PlayCircle, AlertTriangle } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../../contexts/AuthContext';

const MotionTrackingPage = () => {
  const [sessions, setSessions] = useState([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();

  useEffect(() => {
    fetchSessions();
  }, []);

  const fetchSessions = async () => {
    try {
      const response = await api.get(`/motion/sessions/patient/${user.id}`);
      setSessions(response.data.data || []);
    } catch (error) {
      toast.error('Failed to load motion sessions');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">AI Motion Tracking</h1>
        <p className="text-slate-500">Track your daily 5-minute activity and get AI feedback on your form.</p>
      </div>

      <div className="card bg-gradient-to-r from-purple-600 to-indigo-600 text-white">
        <div className="flex justify-between items-center">
          <div>
            <h2 className="text-xl font-bold flex items-center gap-2">
              <PlayCircle className="h-6 w-6" /> Start New Session
            </h2>
            <p className="text-purple-100 mt-2 max-w-lg">
              Position your camera so your full body is visible. Perform your prescribed exercises. The AI will analyze your form automatically.
            </p>
          </div>
          <button className="bg-white text-purple-600 px-6 py-3 rounded-lg font-bold hover:bg-purple-50 transition-colors shadow-sm">
            Launch Camera
          </button>
        </div>
      </div>

      <h2 className="text-lg font-bold text-slate-900 mt-8 mb-4">Past Sessions</h2>
      
      {loading ? (
        <div className="text-center p-12 text-slate-500">Loading...</div>
      ) : sessions.length === 0 ? (
        <div className="card text-center p-12 bg-slate-50 border-dashed">
          <Activity className="h-12 w-12 text-slate-300 mx-auto mb-3" />
          <p className="text-slate-500 font-medium">No sessions recorded yet</p>
        </div>
      ) : (
        <div className="grid md:grid-cols-2 gap-6">
          {sessions.map(session => (
            <div key={session.id} className="card border-l-4 border-l-purple-500">
              <div className="flex justify-between mb-4">
                <span className="font-bold text-slate-900">{session.exerciseType}</span>
                <span className="text-sm text-slate-500">{new Date(session.sessionDate).toLocaleDateString()}</span>
              </div>
              
              <div className="grid grid-cols-2 gap-4 mb-4">
                <div className="bg-slate-50 p-3 rounded-lg text-center">
                  <p className="text-xs text-slate-500 uppercase font-semibold">Duration</p>
                  <p className="text-lg font-bold text-slate-900">{session.durationMinutes} min</p>
                </div>
                <div className="bg-slate-50 p-3 rounded-lg text-center">
                  <p className="text-xs text-slate-500 uppercase font-semibold">Reps</p>
                  <p className="text-lg font-bold text-slate-900">{session.repetitions}</p>
                </div>
              </div>

              {session.aiFormFeedback && (
                <div className="mt-4">
                  <p className="text-sm font-semibold text-slate-700 mb-1">AI Feedback:</p>
                  <p className="text-sm text-slate-600 bg-purple-50 p-3 rounded-lg border border-purple-100">
                    {session.aiFormFeedback}
                  </p>
                </div>
              )}

              {session.detectedComplications && (
                <div className="mt-4 flex gap-2 items-start bg-rose-50 p-3 rounded-lg border border-rose-100">
                  <AlertTriangle className="h-5 w-5 text-rose-600 shrink-0" />
                  <p className="text-sm text-rose-800 font-medium">
                    {session.detectedComplications}
                  </p>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MotionTrackingPage;
