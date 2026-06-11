import React, { useState, useEffect } from 'react';
import { Mic, MicOff, Loader2, Volume2, Smile, AlertCircle } from 'lucide-react';
import api from '../services/api';

const VoiceMoodCheck = ({ onComplete }) => {
  const [isListening, setIsListening] = useState(false);
  const [transcript, setTranscript] = useState('');
  const [status, setStatus] = useState('idle'); // idle, listening, analyzing, completed
  const [mood, setMood] = useState(null);

  const startVoiceCheck = () => {
    if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
      alert("Speech recognition is not supported in this browser.");
      onComplete();
      return;
    }

    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    const recognition = new SpeechRecognition();

    recognition.onstart = () => {
      setIsListening(true);
      setStatus('listening');
    };

    recognition.onend = () => {
      setIsListening(false);
    };

    recognition.onresult = async (event) => {
      const text = event.results[0][0].transcript;
      setTranscript(text);
      setStatus('analyzing');
      
      try {
        // Send to sentiment analysis API
        const response = await api.post('/ai/analyze-sentiment', { text });
        setMood(response.data); // Assuming response contains sentiment and advice
        setStatus('completed');
        setTimeout(() => onComplete(response.data), 3000);
      } catch (error) {
        console.error("Mood analysis failed", error);
        setStatus('idle');
      }
    };

    recognition.start();
  };

  return (
    <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-sm z-[100] flex items-center justify-center p-4">
      <div className="bg-white rounded-3xl shadow-2xl max-w-md w-full p-8 text-center space-y-6 animate-in zoom-in-95 duration-300">
        <div className="h-20 w-20 bg-primary-100 rounded-full flex items-center justify-center mx-auto">
          {status === 'listening' ? (
            <Mic className="h-10 w-10 text-primary-600 animate-pulse" />
          ) : status === 'analyzing' ? (
            <Loader2 className="h-10 w-10 text-primary-600 animate-spin" />
          ) : status === 'completed' ? (
            <Smile className="h-10 w-10 text-green-600" />
          ) : (
            <Volume2 className="h-10 w-10 text-primary-600" />
          )}
        </div>

        <div className="space-y-2">
          <h2 className="text-2xl font-bold text-slate-900">
            {status === 'idle' ? "How are you feeling today?" : 
             status === 'listening' ? "I'm listening..." : 
             status === 'analyzing' ? "Analyzing your voice..." : 
             "Mood Tracked!"}
          </h2>
          <p className="text-slate-500">
            {status === 'idle' ? "Please speak clearly. Tell me about your mood or how your recovery is going." : 
             status === 'listening' ? "Say something like 'I am feeling much better today'..." : 
             status === 'analyzing' ? "Just a moment while I sense your emotional state..." : 
             "Thank you for sharing. Your mood has been recorded for your doctor."}
          </p>
        </div>

        {transcript && (
          <div className="bg-slate-50 rounded-2xl p-4 text-sm italic text-slate-600 border border-slate-100">
            "{transcript}"
          </div>
        )}

        {status === 'idle' && (
          <div className="space-y-3">
            <button
              onClick={startVoiceCheck}
              className="w-full bg-primary-600 text-white rounded-2xl py-4 font-bold hover:bg-primary-700 transition-all flex items-center justify-center gap-3"
            >
              <Mic className="h-5 w-5" />
              START VOICE CHECK
            </button>
            <button 
              onClick={() => onComplete()}
              className="text-slate-400 text-sm hover:text-slate-600 underline"
            >
              Skip for now
            </button>
          </div>
        )}

        {status === 'completed' && mood && (
          <div className="bg-green-50 text-green-700 p-4 rounded-2xl text-sm font-medium animate-in fade-in slide-in-from-bottom-2">
            Detected: {mood.sentiment || "Positive"} Mood
            <p className="mt-1 text-xs opacity-80">{mood.advice || "Keep up the great progress in your recovery!"}</p>
          </div>
        )}
        
        <div className="flex items-center justify-center gap-2 text-[10px] text-slate-400 uppercase tracking-widest font-bold">
          <AlertCircle className="h-3 w-3" />
          AI Voice Mood Analysis
        </div>
      </div>
    </div>
  );
};

export default VoiceMoodCheck;
