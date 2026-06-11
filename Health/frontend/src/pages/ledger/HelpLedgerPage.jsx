import React, { useState, useEffect } from 'react';
import { useAuth } from '../../contexts/AuthContext';
import { ListTodo, CheckCircle, Clock, Plus, UserPlus } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';

const HelpLedgerPage = () => {
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();
  const [showForm, setShowForm] = useState(false);
  
  // New task form state
  const [newTask, setNewTask] = useState({
    title: '',
    description: '',
    taskType: 'MEAL_PREPARATION',
    priority: 'MEDIUM',
    dueDateTime: ''
  });

  useEffect(() => {
    fetchTasks();
  }, []);

  const fetchTasks = async () => {
    try {
      // Patients see their tasks, Caregivers see unassigned or their claimed tasks
      const endpoint = user.role === 'PATIENT' ? `/care-circle/tasks/patient/${user.id}` : `/care-circle/tasks/caregiver/${user.id}`;
      const response = await api.get(endpoint);
      setTasks(response.data.data || []);
      setLoading(false);
    } catch (error) {
      toast.error('Failed to load tasks');
      setLoading(false);
    }
  };

  const handleCreateTask = async (e) => {
    e.preventDefault();
    try {
      await api.post('/care-circle/task', { ...newTask, patientId: user.id });
      toast.success('Help request posted to the ledger! Caretakers will be notified.');
      setShowForm(false);
      setNewTask({ title: '', description: '', taskType: 'MEAL_PREPARATION', priority: 'MEDIUM', dueDateTime: '' });
      fetchTasks();
    } catch (error) {
      toast.error('Failed to create request');
    }
  };

  const handleClaimTask = async (taskId) => {
    try {
      await api.patch(`/care-circle/task/${taskId}/claim`);
      toast.success('Task claimed! Thank you for helping.');
      fetchTasks();
    } catch (error) {
      toast.error('Failed to claim task');
    }
  };

  const handleCompleteTask = async (taskId) => {
    try {
      await api.patch(`/care-circle/task/${taskId}/status?status=COMPLETED`);
      toast.success('Task marked as completed!');
      fetchTasks();
    } catch (error) {
      toast.error('Failed to complete task');
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Care-Circle Help Ledger</h1>
          <p className="text-slate-500">Collaborative micro-volunteering for patient recovery.</p>
        </div>
        {user.role === 'PATIENT' && (
          <button 
            onClick={() => setShowForm(!showForm)} 
            className="btn-primary flex items-center gap-2"
          >
            {showForm ? 'Cancel' : <><Plus className="h-5 w-5" /> Request Help</>}
          </button>
        )}
      </div>

      {showForm && user.role === 'PATIENT' && (
        <form onSubmit={handleCreateTask} className="card bg-primary-50 border-primary-100">
          <h2 className="text-lg font-bold text-slate-900 mb-4">What do you need help with?</h2>
          <div className="grid md:grid-cols-2 gap-4">
            <div className="md:col-span-2">
              <label className="block text-sm font-medium text-slate-700 mb-1">Title</label>
              <input 
                type="text" 
                required
                className="input-field bg-white" 
                value={newTask.title}
                onChange={(e) => setNewTask({...newTask, title: e.target.value})}
                placeholder="E.g., Need help picking up prolonged prescriptions"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Task Type</label>
              <select className="input-field bg-white" value={newTask.taskType} onChange={(e) => setNewTask({...newTask, taskType: e.target.value})}>
                <option value="MEAL_PREPARATION">Meal Preparation</option>
                <option value="MOBILITY_ASSISTANCE">Mobility Assistance</option>
                <option value="HYGIENE_ASSISTANCE">Hygiene Assistance</option>
                <option value="MEDICATION_ADMINISTRATION">Medication Help</option>
                <option value="OTHER">Other</option>
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Due Date & Time</label>
              <input 
                type="datetime-local" 
                required
                className="input-field bg-white" 
                value={newTask.dueDateTime}
                onChange={(e) => setNewTask({...newTask, dueDateTime: e.target.value})}
              />
            </div>
          </div>
          <button type="submit" className="mt-4 btn-primary">Post to Ledger</button>
        </form>
      )}

      {loading ? (
        <div className="text-center p-12 text-slate-500">Loading tasks...</div>
      ) : tasks.length === 0 ? (
        <div className="card text-center p-12 bg-slate-50 border-dashed">
          <ListTodo className="h-12 w-12 text-slate-300 mx-auto mb-3" />
          <p className="text-slate-500 font-medium">No tasks on the ledger.</p>
        </div>
      ) : (
        <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
          {tasks.map((task) => (
            <div key={task.id} className="card flex flex-col hover:-translate-y-1 transition-transform shadow-md border-l-4" 
              style={{ borderLeftColor: task.status === 'COMPLETED' ? '#10b981' : task.status === 'CLAIMED' ? '#3b82f6' : '#f59e0b' }}>
              <div className="flex justify-between items-start mb-2">
                <span className="text-xs font-bold text-slate-500 uppercase tracking-wider">{task.taskType.replace('_', ' ')}</span>
                <span className={`text-xs font-bold px-2 py-1 rounded-full ${
                  task.status === 'COMPLETED' ? 'bg-emerald-100 text-emerald-800' :
                  task.status === 'CLAIMED' ? 'bg-blue-100 text-blue-800' :
                  'bg-amber-100 text-amber-800'
                }`}>
                  {task.status}
                </span>
              </div>
              <h3 className="text-lg font-bold text-slate-900 mb-2">{task.title}</h3>
              <p className="text-sm text-slate-600 flex-grow mb-4">{task.description}</p>
              
               <div className="flex items-center text-xs text-slate-500 mb-4 gap-2">
                 <Clock className="h-4 w-4" /> Due: {new Date(task.dueDateTime).toLocaleString()}
               </div>

              {/* Action Buttons */}
              <div className="mt-auto pt-4 border-t border-slate-100 flex gap-2">
                {user.role === 'CAREGIVER' && task.status === 'PENDING' && (
                  <button onClick={() => handleClaimTask(task.id)} className="w-full bg-blue-50 hover:bg-blue-100 text-blue-700 font-medium py-2 rounded-lg transition-colors flex justify-center items-center gap-2">
                    <UserPlus className="h-4 w-4" /> Claim Task
                  </button>
                )}
                {user.role === 'CAREGIVER' && task.status === 'CLAIMED' && (
                  <button onClick={() => handleCompleteTask(task.id)} className="w-full bg-emerald-50 hover:bg-emerald-100 text-emerald-700 font-medium py-2 rounded-lg transition-colors flex justify-center items-center gap-2">
                    <CheckCircle className="h-4 w-4" /> Mark Complete
                  </button>
                )}
                {user.role === 'PATIENT' && (
                  <div className="w-full text-center text-sm font-medium text-slate-500 py-2">
                     {task.caregiver ? `Assigned to: ${task.caregiver.firstName}` : 'Waiting for caregiver...'}
                  </div>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default HelpLedgerPage;
