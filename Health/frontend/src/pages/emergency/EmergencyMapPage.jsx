import React, { useState, useEffect } from 'react';
import { MapPin, Phone, Navigation, Heart, Plus } from 'lucide-react';

const EmergencyMapPage = () => {
  const [hospitals, setHospitals] = useState([
    { id: 1, name: "City General Hospital", distance: "0.8 km", phone: "+91 9876543210", lat: 19.0760, lng: 72.8777, isEmergency: true },
    { id: 2, name: "St. Mary Medical Center", distance: "1.2 km", phone: "+91 9988776655", lat: 19.0800, lng: 72.8800, isEmergency: true },
    { id: 3, name: "HealthCare Plus Clinic", distance: "2.5 km", phone: "+91 8877665544", lat: 19.0700, lng: 72.8700, isEmergency: false },
    { id: 4, name: "LifeLine Multi-speciality", distance: "3.1 km", phone: "+91 7766554433", lat: 19.0900, lng: 72.8900, isEmergency: true },
  ]);

  const handleCallAmbulance = (phone) => {
    window.location.href = `tel:${phone}`;
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold text-slate-900">Emergency & Hospitals</h1>
          <p className="text-slate-500">Quickly locate and contact medical facilities near you.</p>
        </div>
        <button 
          onClick={() => handleCallAmbulance("102")}
          className="bg-red-600 text-white px-8 py-4 rounded-2xl font-bold flex items-center gap-3 shadow-lg shadow-red-200 hover:bg-red-700 transition-all hover:scale-105 active:scale-95"
        >
          <Phone className="h-6 w-6 animate-bounce" />
          CALL AMBULANCE (102)
        </button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Map View Placeholder */}
        <div className="lg:col-span-2 bg-slate-100 rounded-3xl border border-slate-200 overflow-hidden relative min-h-[500px]">
          <iframe 
            width="100%" 
            height="100%" 
            style={{ border: 0, position: 'absolute', inset: 0 }} 
            loading="lazy" 
            allowFullScreen 
            src="https://maps.google.com/maps?q=hospitals%20near%20me&t=&z=14&ie=UTF8&iwloc=&output=embed"
            title="Google Maps Hospitals"
          ></iframe>
        </div>

        {/* List of Hospitals */}
        <div className="space-y-4">
          <h3 className="font-bold text-slate-900 flex items-center gap-2">
            <Plus className="h-5 w-5 text-primary-500" />
            Nearby Facilities
          </h3>
          <div className="space-y-3">
            {hospitals.map((hospital) => (
              <div key={hospital.id} className="bg-white p-4 rounded-2xl border border-slate-100 hover:border-primary-200 hover:shadow-md transition-all group">
                <div className="flex justify-between items-start mb-2">
                  <h4 className="font-bold text-slate-900 group-hover:text-primary-700 transition-colors">
                    {hospital.name}
                  </h4>
                  {hospital.isEmergency && (
                    <span className="bg-red-50 text-red-600 text-[10px] font-bold px-2 py-0.5 rounded-full uppercase">
                      24/7 ER
                    </span>
                  )}
                </div>
                <div className="space-y-2 text-sm text-slate-500">
                  <div className="flex items-center gap-2">
                    <Navigation className="h-4 w-4" />
                    <span>{hospital.distance} from my location</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <Phone className="h-4 w-4" />
                    <span>{hospital.phone}</span>
                  </div>
                </div>
                <div className="mt-4 flex gap-2">
                  <button 
                    onClick={() => handleCallAmbulance(hospital.phone)}
                    className="flex-1 bg-primary-50 text-primary-700 py-2 rounded-xl font-bold text-xs hover:bg-primary-100 transition-colors flex items-center justify-center gap-2"
                  >
                    <Phone className="h-4 w-4" />
                    Call Hospital
                  </button>
                  <button className="flex-1 bg-slate-900 text-white py-2 rounded-xl font-bold text-xs hover:bg-slate-800 transition-colors flex items-center justify-center gap-2">
                    <Navigation className="h-4 w-4" />
                    Directions
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Emergency Contacts Section (Feature 1) */}
      <div className="bg-gradient-to-br from-primary-600 to-primary-700 rounded-3xl p-8 text-white">
        <div className="flex flex-col md:flex-row justify-between items-center gap-6">
          <div className="space-y-2">
            <div className="flex items-center gap-3">
              <Heart className="h-8 w-8 text-primary-200 fill-primary-200" />
              <h2 className="text-2xl font-bold">Emergency Contacts</h2>
            </div>
            <p className="text-primary-100">These people will be notified immediately when you trigger an SOS.</p>
          </div>
          <button className="bg-white text-primary-600 px-6 py-3 rounded-xl font-bold hover:bg-primary-50 transition-colors">
            Manage Contacts
          </button>
        </div>
      </div>
    </div>
  );
};

export default EmergencyMapPage;
