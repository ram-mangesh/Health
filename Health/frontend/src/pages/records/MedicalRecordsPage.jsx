import React, { useState, useEffect } from 'react';
import { Upload, FileText, CheckCircle, AlertCircle, FilePlus } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../../contexts/AuthContext';
import { Users } from 'lucide-react';

const MedicalRecordsPage = () => {
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(true);
  const [file, setFile] = useState(null);
  const [isUploading, setIsUploading] = useState(false);
  const [recordType, setRecordType] = useState('DISCHARGE_SUMMARY');
  const [patients, setPatients] = useState([]);
  const [selectedPatientId, setSelectedPatientId] = useState('');
  const { user } = useAuth();

  useEffect(() => {
    if (user.role === 'DOCTOR' || user.role === 'CAREGIVER') {
      fetchPatients();
    } else {
      fetchRecords();
    }
  }, []);

  const fetchPatients = async () => {
    try {
      const endpoint = user.role === 'DOCTOR' ? '/doctor/patients' : '/caregiver/patients';
      const response = await api.get(endpoint);
      const patientList = response.data.data || [];
      setPatients(patientList);
      if (patientList.length > 0) {
        setSelectedPatientId(patientList[0].id);
      }
    } catch (error) {
      toast.error('Failed to load patients');
    }
  };

  useEffect(() => {
    if (user.role === 'PATIENT' || selectedPatientId) {
      fetchRecords();
    }
  }, [selectedPatientId]);

  const fetchRecords = async () => {
    setLoading(true);
    try {
      const params = selectedPatientId ? `?patientId=${selectedPatientId}` : '';
      const response = await api.get(`/patient/medical-records${params}`);
      setRecords(response.data.data || []);
      setLoading(false);
    } catch (error) {
      toast.error('Failed to load medical records');
      setLoading(false);
    }
  };

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!file) return toast.warning('Please select a file');

    const formData = new FormData();
    formData.append('file', file);
    formData.append('recordType', recordType);
    if (selectedPatientId) {
      formData.append('patientId', selectedPatientId);
    }

    setIsUploading(true);
    try {
      await api.post('/patient/medical-records/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      toast.success('Document uploaded successfully. AI is analyzing it now.');
      setFile(null);
      fetchRecords(); // Refresh list to show pending record
    } catch (error) {
      toast.error('Upload failed. ' + (error.response?.data?.message || ''));
    } finally {
      setIsUploading(false);
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Smart Ingestion</h1>
          <p className="text-slate-500">Upload records, let AI extract medications and tasks automatically.</p>
        </div>
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        {/* Upload Form */}
        <div className="lg:col-span-1">
          <form onSubmit={handleUpload} className="card">
            <h2 className="text-lg font-bold mb-4 flex items-center gap-2">
              <FilePlus className="h-5 w-5 text-primary-600" />
              Upload Document
            </h2>
            
            <div className="space-y-4">
              {(user.role === 'DOCTOR' || user.role === 'CAREGIVER') && (
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Select Patient</label>
                  <div className="relative">
                    <select 
                      className="input-field pl-10"
                      value={selectedPatientId}
                      onChange={(e) => setSelectedPatientId(e.target.value)}
                    >
                      {patients.map(p => (
                        <option key={p.id} value={p.id}>
                          {p.firstName} {p.lastName}
                        </option>
                      ))}
                    </select>
                    <Users className="absolute left-3 top-2.5 h-5 w-5 text-slate-400" />
                  </div>
                </div>
              )}

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Document Type</label>
                <select 
                  className="input-field"
                  value={recordType}
                  onChange={(e) => setRecordType(e.target.value)}
                >
                  <option value="DISCHARGE_SUMMARY">Discharge Summary</option>
                  <option value="LAB_RESULT">Lab Result</option>
                  <option value="PRESCRIPTION">Prescription</option>
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">File (PDF/Image)</label>
                <input 
                  type="file" 
                  accept=".pdf,image/*"
                  onChange={(e) => setFile(e.target.files[0])}
                  className="block w-full text-sm text-slate-500 file:mr-4 file:py-2 file:px-4 file:rounded-lg file:border-0 file:text-sm file:font-medium file:bg-primary-50 file:text-primary-700 hover:file:bg-primary-100"
                />
              </div>

              <button 
                type="submit" 
                disabled={isUploading || !file}
                className="w-full btn-primary flex justify-center items-center gap-2"
              >
                {isUploading ? <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-white"></div> : <Upload className="h-5 w-5" />}
                {isUploading ? 'Analyzing...' : 'Upload & Analyze'}
              </button>
            </div>
          </form>
        </div>

        {/* Records List */}
        <div className="lg:col-span-2 space-y-4">
          {loading ? (
            <div className="card text-center p-12 text-slate-500">Loading records...</div>
          ) : records.length === 0 ? (
            <div className="card text-center p-12 bg-slate-50 border-dashed">
              <FileText className="h-12 w-12 text-slate-300 mx-auto mb-3" />
              <p className="text-slate-500 font-medium">No records found</p>
              <p className="text-sm text-slate-400">Upload a discharge summary to auto-populate your schedule.</p>
            </div>
          ) : (
            records.map(record => (
              <div key={record.id} className="card hover:border-primary-200 transition-colors">
                <div className="flex justify-between items-start mb-3">
                  <div className="flex items-start gap-3">
                    <div className="p-2 bg-primary-50 text-primary-600 rounded-lg">
                      <FileText className="h-6 w-6" />
                    </div>
                    <div>
                      <h3 className="font-bold text-slate-900">{record.fileName}</h3>
                      <p className="text-sm text-slate-500 flex items-center gap-2 mt-1">
                        {record.recordType} • {new Date(record.uploadedAt).toLocaleDateString()}
                      </p>
                    </div>
                  </div>
                  {record.processingStatus === 'COMPLETED' ? (
                    <span className="inline-flex items-center gap-1.5 py-1 px-2.5 rounded-full text-xs font-medium bg-emerald-50 text-emerald-700">
                      <CheckCircle className="h-3.5 w-3.5" /> AI Processed
                    </span>
                  ) : record.processingStatus === 'FAILED' ? (
                     <span className="inline-flex items-center gap-1.5 py-1 px-2.5 rounded-full text-xs font-medium bg-red-50 text-red-700">
                      <AlertCircle className="h-3.5 w-3.5" /> Failed
                    </span>
                  ) : (
                     <span className="inline-flex items-center gap-1.5 py-1 px-2.5 rounded-full text-xs font-medium bg-amber-50 text-amber-700">
                      <div className="animate-spin rounded-full h-3 w-3 border-b-2 border-amber-600"></div> Processing
                    </span>
                  )}
                </div>
                
                {record.nlpSummary && (
                  <div className="mt-4 p-4 bg-slate-50 rounded-lg text-sm text-slate-700">
                    <p className="font-medium text-slate-900 mb-1">AI Summary:</p>
                    {record.nlpSummary}
                  </div>
                )}
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
};

export default MedicalRecordsPage;
