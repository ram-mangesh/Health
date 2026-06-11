import React, { useState, useEffect } from 'react';
import { Trophy, Target, TrendingUp, CheckCircle, Zap, Droplets, Footprints, Plus, Award } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../../contexts/AuthContext';

const RecoveryGoalsPage = () => {
    const [goals, setGoals] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showForm, setShowForm] = useState(false);
    const { user } = useAuth();

    const [newGoal, setNewGoal] = useState({
        goalTitle: '',
        description: '',
        category: 'MOBILITY',
        targetValue: '',
        targetDate: new Date().toISOString().split('T')[0],
        priority: 'MEDIUM'
    });

    useEffect(() => {
        fetchGoals();
    }, []);

    const fetchGoals = async () => {
        try {
            const response = await api.get('/api/goals');
            setGoals(response.data || []);
        } catch (error) {
            toast.error("Failed to load goals");
        } finally {
            setLoading(false);
        }
    };

    const handleCreateGoal = async (e) => {
        e.preventDefault();
        try {
            await api.post('/api/goals', {
                ...newGoal,
                startDate: new Date().toISOString().split('T')[0]
            });
            toast.success("New achievement goal set!");
            setShowForm(false);
            fetchGoals();
        } catch (error) {
            toast.error("Failed to set goal");
        }
    };

    const updateProgress = async (id, current, target) => {
        const increment = 10;
        const newProgress = Math.min(100, current + increment);
        try {
            await api.patch(`/api/goals/${id}/progress`, {
                progress: newProgress,
                currentValue: `${newProgress}% done`
            });
            toast.success("Great job! Keep going! 🚀");
            fetchGoals();
        } catch (error) {
            toast.error("Failed to update achievement");
        }
    };

    const getCategoryIcon = (cat) => {
        switch (cat) {
            case 'MOBILITY': return <Footprints className="h-6 w-6 text-blue-500" />;
            case 'NUTRITION': return <Droplets className="h-6 w-6 text-cyan-500" />;
            case 'EXERCISE': return <Zap className="h-6 w-6 text-amber-500" />;
            default: return <Target className="h-6 w-6 text-indigo-500" />;
        }
    };

    return (
        <div className="space-y-6 animate-fade-in pb-20">
            <div className="flex justify-between items-center">
                <div>
                    <h1 className="text-3xl font-black text-slate-900 flex items-center gap-2">
                        <Trophy className="h-8 w-8 text-amber-500" /> Recovery Achievements
                    </h1>
                    <p className="text-slate-500">Milestones for a stronger you. Complete goals to earn badges!</p>
                </div>
                <button 
                  onClick={() => setShowForm(!showForm)}
                  className="btn-primary bg-slate-900 border-none px-6 py-3 flex items-center gap-2 hover:translate-y-[-2px] transition-all"
                >
                    <Plus className="h-5 w-5" /> Set New Goal
                </button>
            </div>

            {showForm && (
                <form onSubmit={handleCreateGoal} className="card bg-white border-none shadow-2xl relative overflow-hidden animate-slide-up mb-8">
                    <div className="absolute right-0 top-0 opacity-5 pointer-events-none transition-transform group-hover:scale-110">
                        <Award className="h-64 w-64 text-indigo-900" />
                    </div>
                    <div className="relative z-10 p-6">
                        <div className="flex items-center gap-2 mb-6">
                            <div className="h-8 w-8 bg-indigo-100 rounded-lg flex items-center justify-center">
                                <Target className="h-5 w-5 text-indigo-600" />
                            </div>
                            <h2 className="text-xl font-black text-slate-900">Define Recovery Milestone</h2>
                        </div>

                        <div className="grid md:grid-cols-2 gap-8">
                            <div className="space-y-5">
                                <div>
                                    <label className="block text-[10px] font-black uppercase text-slate-400 mb-1.5 tracking-widest">Goal Name</label>
                                    <input 
                                        required 
                                        className="w-full bg-slate-50 border-2 border-slate-100 rounded-2xl p-4 text-slate-900 focus:border-indigo-500 focus:ring-0 transition-all placeholder:text-slate-300" 
                                        placeholder="e.g. Walk 1km daily" 
                                        value={newGoal.goalTitle} 
                                        onChange={e => setNewGoal({...newGoal, goalTitle: e.target.value})} 
                                    />
                                </div>
                                <div>
                                    <label className="block text-[10px] font-black uppercase text-slate-400 mb-1.5 tracking-widest">Actionable Description</label>
                                    <textarea 
                                        className="w-full bg-slate-50 border-2 border-slate-100 rounded-2xl p-4 text-slate-900 h-32 focus:border-indigo-500 focus:ring-0 transition-all placeholder:text-slate-300" 
                                        placeholder="Describe the steps to achieve this... AI will guide you." 
                                        value={newGoal.description} 
                                        onChange={e => setNewGoal({...newGoal, description: e.target.value})} 
                                    />
                                </div>
                            </div>

                            <div className="space-y-5 flex flex-col justify-between">
                                <div className="grid grid-cols-2 gap-4">
                                    <div>
                                        <label className="block text-[10px] font-black uppercase text-slate-400 mb-1.5 tracking-widest">Metric Category</label>
                                        <select 
                                            className="w-full bg-slate-50 border-2 border-slate-100 rounded-2xl p-4 text-slate-900 focus:border-indigo-500 transition-all" 
                                            value={newGoal.category} 
                                            onChange={e => setNewGoal({...newGoal, category: e.target.value})}
                                        >
                                            <option value="MOBILITY">🏃‍♂️ Mobility</option>
                                            <option value="EXERCISE">⚡ Exercise</option>
                                            <option value="NUTRITION">💧 Nutrition</option>
                                            <option value="SLEEP">😴 Sleep</option>
                                            <option value="PAIN_MANAGEMENT">🩹 Pain Control</option>
                                        </select>
                                    </div>
                                    <div>
                                        <label className="block text-[10px] font-black uppercase text-slate-400 mb-1.5 tracking-widest">Deadline</label>
                                        <input 
                                            type="date" 
                                            className="w-full bg-slate-50 border-2 border-slate-100 rounded-2xl p-4 text-slate-900 focus:border-indigo-500 transition-all" 
                                            value={newGoal.targetDate} 
                                            onChange={e => setNewGoal({...newGoal, targetDate: e.target.value})} 
                                        />
                                    </div>
                                </div>
                                
                                <div className="p-4 bg-indigo-50 rounded-2xl border border-indigo-100 border-dashed">
                                    <p className="text-xs text-indigo-700 font-medium leading-relaxed">
                                        <strong>AI Tip:</strong> Smart recovery is 20% faster when goals are specific. Our AI analysis will track this against your daily vitals.
                                    </p>
                                </div>

                                <button type="submit" className="w-full bg-slate-900 hover:bg-indigo-600 text-white font-black py-4 rounded-2xl mt-4 transition-all hover:translate-y-[-2px] shadow-lg shadow-indigo-100 flex items-center justify-center gap-2">
                                    <Zap className="h-5 w-5 text-amber-400" /> Initialize Recovery Plan
                                </button>
                            </div>
                        </div>
                    </div>
                </form>
            )}

            <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
                {loading ? <div className="text-center col-span-3 py-20 font-bold text-slate-400">Syncing goals with cloud...</div> : 
                 goals.map(goal => (
                    <div key={goal.id} className={`card border-t-4 transition-all hover:translate-y-[-4px] hover:shadow-xl ${goal.status === 'COMPLETED' ? 'border-t-emerald-500 bg-emerald-50/50' : 'border-t-indigo-500'}`}>
                        <div className="flex justify-between mb-4">
                            <div className="p-3 bg-white rounded-2xl shadow-sm">
                                {getCategoryIcon(goal.category)}
                            </div>
                            {goal.status === 'COMPLETED' ? (
                                <span className="bg-emerald-100 text-emerald-700 text-[10px] font-black px-2 py-1 rounded-full flex items-center gap-1">
                                    <Award className="h-3 w-3" /> BADGE EARNED
                                </span>
                            ) : (
                                <span className="text-[10px] font-black text-slate-400 uppercase tracking-tighter">Ends: {goal.targetDate}</span>
                            )}
                        </div>

                        <h3 className="text-xl font-black text-slate-900 mb-1">{goal.goalTitle}</h3>
                        <p className="text-sm text-slate-500 mb-6 line-clamp-2">{goal.description}</p>

                        <div className="space-y-4">
                            <div className="flex justify-between items-end">
                                <span className="text-xs font-black text-slate-400 uppercase">Progress</span>
                                <span className="text-lg font-black text-slate-900">{goal.currentProgress}%</span>
                            </div>
                            <div className="h-3 bg-slate-100 rounded-full overflow-hidden border border-slate-50">
                                <div 
                                  className={`h-full transition-all duration-1000 ${goal.status === 'COMPLETED' ? 'bg-emerald-500' : 'bg-gradient-to-r from-indigo-500 to-primary-500'}`}
                                  style={{ width: `${goal.currentProgress}%` }}
                                ></div>
                            </div>

                            {goal.status !== 'COMPLETED' && (
                                <button 
                                  onClick={() => updateProgress(goal.id, goal.currentProgress, goal.targetValue)}
                                  className="w-full flex items-center justify-center gap-2 py-3 rounded-xl bg-white border-2 border-slate-100 hover:border-indigo-200 hover:bg-indigo-50 text-slate-700 font-bold transition-all"
                                >
                                    <TrendingUp className="h-4 w-4 text-indigo-500" /> Log Progress
                                </button>
                            )}
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
};

export default RecoveryGoalsPage;
