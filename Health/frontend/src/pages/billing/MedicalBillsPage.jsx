import React, { useState, useEffect } from 'react';
import { Upload, Receipt, CheckCircle, AlertCircle, FilePlus, Copy } from 'lucide-react';
import api from '../../services/api';
import { toast } from 'react-toastify';
import { useAuth } from '../../contexts/AuthContext';

const MedicalBillsPage = () => {
  const [bills, setBills] = useState([]);
  const [loading, setLoading] = useState(true);
  const [file, setFile] = useState(null);
  const [isUploading, setIsUploading] = useState(false);
  const { user } = useAuth();

  useEffect(() => {
    fetchBills();
  }, []);

  const fetchBills = async () => {
    try {
      const response = await api.get(`/billing/bills/patient/${user.id}`);
      setBills(response.data.data || []);
      setLoading(false);
    } catch (error) {
      toast.error('Failed to load medical bills');
      setLoading(false);
    }
  };

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!file) return toast.warning('Please select a file');

    const formData = new FormData();
    formData.append('file', file);

    setIsUploading(true);
    try {
      await api.post('/billing/bill', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      toast.success('Bill uploaded successfully. AI is simplifying it now.');
      setFile(null);
      fetchBills(); // Refresh list to show pending record
    } catch (error) {
      toast.error('Upload failed. ' + (error.response?.data?.message || ''));
    } finally {
      setIsUploading(false);
    }
  };

  const copyToClipboard = async (billId) => {
    try {
      const response = await api.get(`/billing/bill/${billId}/dispute-template`);
      if (response.data.success) {
        navigator.clipboard.writeText(response.data.data);
        toast.success('Dispute template copied to clipboard!');
      }
    } catch (error) {
      toast.error('Failed to generate dispute template');
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Medical Bill Simplifier</h1>
          <p className="text-slate-500">Upload confusing hospital bills. Our AI will break them down into plain English.</p>
        </div>
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        {/* Upload Form */}
        <div className="lg:col-span-1">
          <form onSubmit={handleUpload} className="card border-t-4 border-t-amber-500">
            <h2 className="text-lg font-bold mb-4 flex items-center gap-2">
              <FilePlus className="h-5 w-5 text-amber-600" />
              Upload Bill
            </h2>
            
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">File (PDF/Image)</label>
                <input 
                  type="file" 
                  accept=".pdf,image/*"
                  onChange={(e) => setFile(e.target.files[0])}
                  className="block w-full text-sm text-slate-500 file:mr-4 file:py-2 file:px-4 file:rounded-lg file:border-0 file:text-sm file:font-medium file:bg-amber-50 file:text-amber-700 hover:file:bg-amber-100"
                />
              </div>

              <button 
                type="submit" 
                disabled={isUploading || !file}
                className="w-full bg-amber-600 hover:bg-amber-700 text-white font-medium py-2 px-4 rounded-lg transition-colors shadow-sm flex justify-center items-center gap-2"
              >
                {isUploading ? <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-white"></div> : <Upload className="h-5 w-5" />}
                {isUploading ? 'Analyzing...' : 'Simplify Bill'}
              </button>
            </div>
          </form>
        </div>

        {/* Bills List */}
        <div className="lg:col-span-2 space-y-4">
          {loading ? (
            <div className="card text-center p-12 text-slate-500">Loading bills...</div>
          ) : bills.length === 0 ? (
            <div className="card text-center p-12 bg-slate-50 border-dashed">
              <Receipt className="h-12 w-12 text-slate-300 mx-auto mb-3" />
              <p className="text-slate-500 font-medium">No bills found</p>
              <p className="text-sm text-slate-400">Upload a bill to decode hospital charges and spot errors.</p>
            </div>
          ) : (
            bills.map(bill => (
              <div key={bill.id} className="card hover:border-amber-200 transition-colors">
                <div className="flex justify-between items-start mb-3">
                  <div className="flex items-start gap-3">
                    <div className="p-2 bg-amber-50 text-amber-600 rounded-lg">
                      <Receipt className="h-6 w-6" />
                    </div>
                    <div>
                      <h3 className="font-bold text-slate-900">{bill.fileName}</h3>
                      <p className="text-sm text-slate-500 flex items-center gap-2 mt-1">
                        {new Date(bill.uploadedAt).toLocaleDateString()}
                      </p>
                    </div>
                  </div>
                  {bill.processingStatus === 'COMPLETED' ? (
                    <span className="inline-flex items-center gap-1.5 py-1 px-2.5 rounded-full text-xs font-medium bg-emerald-50 text-emerald-700">
                      <CheckCircle className="h-3.5 w-3.5" /> AI Processed
                    </span>
                  ) : bill.processingStatus === 'FAILED' ? (
                     <span className="inline-flex items-center gap-1.5 py-1 px-2.5 rounded-full text-xs font-medium bg-red-50 text-red-700">
                      <AlertCircle className="h-3.5 w-3.5" /> Failed
                    </span>
                  ) : (
                     <span className="inline-flex items-center gap-1.5 py-1 px-2.5 rounded-full text-xs font-medium bg-amber-50 text-amber-700">
                      <div className="animate-spin rounded-full h-3 w-3 border-b-2 border-amber-600"></div> Processing
                    </span>
                  )}
                </div>
                
                {bill.simplifiedSummary && (
                  <div className="mt-4 p-4 bg-slate-50 rounded-lg text-sm text-slate-700 whitespace-pre-wrap">
                    <h4 className="font-bold text-slate-900 mb-2">Plain English Breakdown:</h4>
                    {bill.simplifiedSummary}
                  </div>
                )}

                {bill.hasPotentialErrors && (
                  <div className="mt-4 p-4 bg-rose-50 rounded-lg border border-rose-100">
                    <div className="flex justify-between items-center mb-2">
                       <h4 className="font-bold text-rose-900 flex items-center gap-2">
                          <AlertCircle className="h-5 w-5" /> Potential Errors Detected
                       </h4>
                       <button 
                         onClick={() => copyToClipboard(bill.id)}
                         className="flex items-center gap-1 text-xs text-rose-700 bg-white px-2 py-1 rounded hover:bg-rose-100 border border-rose-200"
                       >
                         <Copy className="h-3.5 w-3.5" /> Copy Email Template
                       </button>
                    </div>
                    <p className="text-sm text-rose-800 font-medium">
                      {bill.identifiedErrors || "Our AI detected potential billing inconsistencies or duplicate charges in this document."}
                    </p>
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

export default MedicalBillsPage;
