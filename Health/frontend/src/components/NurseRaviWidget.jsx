import React, { useState, useRef, useEffect } from 'react';
import { MessageSquare, X, Send, User, ChevronDown, Mic, MicOff, Loader2, Phone } from 'lucide-react';
import api from '../services/api';

const NurseRaviWidget = () => {
  const [isOpen, setIsOpen] = useState(false);
  const [isCallMode, setIsCallMode] = useState(false);
  const [messages, setMessages] = useState([
    { id: 1, text: "Hello! I'm Nurse Ravi. How can I help you feel better today?", sender: 'bot', timestamp: new Date() }
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [isListening, setIsListening] = useState(false);
  const scrollRef = useRef(null);

  useEffect(() => {
    if (scrollRef.current) {
      scrollRef.current.scrollTop = scrollRef.current.scrollHeight;
    }
  }, [messages]);

  const handleSend = async (text) => {
    const messageText = text || input;
    if (!messageText.trim()) return;

    const newMessage = { id: Date.now(), text: messageText, sender: 'user', timestamp: new Date() };
    setMessages(prev => [...prev, newMessage]);
    setInput('');
    setLoading(true);

    try {
      const response = await api.post('/ai-nurse/ask', { question: messageText });
      const botResponse = { 
        id: Date.now() + 1, 
        text: response.data.response, 
        sender: 'bot', 
        timestamp: new Date() 
      };
      setMessages(prev => [...prev, botResponse]);
    } catch (error) {
      setMessages(prev => [...prev, { 
        id: Date.now() + 1, 
        text: "I'm having trouble connecting right now. Please try again or call our support.", 
        sender: 'bot', 
        timestamp: new Date() 
      }]);
    } finally {
      setLoading(false);
    }
  };

  const toggleSpeech = () => {
    if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
      alert("Speech recognition is not supported in this browser.");
      return;
    }

    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    const recognition = new SpeechRecognition();

    recognition.onstart = () => setIsListening(true);
    recognition.onend = () => setIsListening(false);
    recognition.onresult = (event) => {
      const transcript = event.results[0][0].transcript;
      setInput(transcript);
      handleSend(transcript);
    };

    if (isListening) {
      recognition.stop();
    } else {
      recognition.start();
    }
  };

  return (
    <div className="fixed bottom-28 right-8 z-50">
      {/* Widget Window */}
      {isOpen && (
        isCallMode ? (
          <div className="bg-slate-900 w-80 md:w-96 h-[500px] rounded-[2.5rem] shadow-2xl flex flex-col justify-between overflow-hidden mb-4 animate-in slide-in-from-bottom-4 duration-500 relative">
            {/* Background Effects */}
            <div className={`absolute inset-0 bg-gradient-to-b from-slate-900 via-indigo-900/30 to-slate-900 transition-opacity duration-1000 ${isListening ? 'opacity-100' : 'opacity-50'}`}></div>
            
            <div className="p-6 text-center mt-6 relative z-10">
              <h3 className="text-white text-2xl font-bold tracking-tight">Nurse Ravi</h3>
              <p className="text-primary-400 text-sm font-medium mt-1 uppercase tracking-widest">{isListening ? 'Listening...' : loading ? 'Thinking...' : 'Connected'}</p>
            </div>
            
            <div className="flex-1 flex items-center justify-center relative z-10">
              <div className="relative">
                <div className={`absolute inset-0 bg-primary-500 rounded-full blur-2xl ${isListening ? 'opacity-60 animate-ping' : 'opacity-20 animate-pulse'}`}></div>
                <div className="h-32 w-32 bg-slate-800 rounded-full border-4 border-slate-700 flex items-center justify-center relative z-10 shadow-2xl overflow-hidden">
                   <img src="https://images.unsplash.com/photo-1559839734-2b71ea197ec2?auto=format&fit=crop&q=80&w=200" alt="Nurse Ravi" className="w-full h-full object-cover" />
                </div>
              </div>
            </div>

            {messages.length > 1 && !isListening && (
              <div className="relative z-10 px-8 text-center pb-8">
                 <p className="text-slate-300 text-sm font-medium leading-relaxed italic border-l-2 border-primary-500 pl-4 text-left line-clamp-3">"{messages[messages.length-1].text}"</p>
              </div>
            )}
            
            <div className="bg-white/10 backdrop-blur-xl p-8 pb-10 rounded-t-[2.5rem] flex items-center justify-center gap-8 relative z-10 border-t border-white/5">
              <button 
                onClick={toggleSpeech}
                className={`h-14 w-14 rounded-full flex items-center justify-center transition-all shadow-lg ${isListening ? 'bg-primary-500 text-white shadow-primary-500/40' : 'bg-slate-700 text-slate-300 hover:bg-slate-600'}`}
              >
                 {isListening ? <Mic className="h-6 w-6" /> : <MicOff className="h-6 w-6" />}
              </button>
              <button 
                onClick={() => {
                   setIsCallMode(false);
                   setIsOpen(false);
                   if (isListening && window.SpeechRecognition) {
                     // The actual recognition instance is local to toggleSpeech, 
                     // but React state is updated.
                     window.location.reload(); // Hard reset for safety if needed, replacing this with a simple state flip
                   }
                }}
                className="h-16 w-16 bg-red-500 rounded-full flex items-center justify-center text-white shadow-lg shadow-red-500/50 hover:bg-red-600 hover:scale-105 active:scale-95 transition-all"
              >
                <Phone className="h-7 w-7 rotate-[135deg]" />
              </button>
            </div>
          </div>
        ) : (
          <div className="bg-white w-80 md:w-96 h-[500px] rounded-3xl shadow-2xl border border-slate-200 flex flex-col overflow-hidden mb-4 animate-in slide-in-from-bottom-4 duration-300">
            {/* Header */}
            <div className="bg-primary-600 p-4 text-white flex justify-between items-center">
              <div className="flex items-center gap-3">
                <div className="h-10 w-10 bg-white/20 rounded-full flex items-center justify-center font-bold">
                  NR
                </div>
                <div>
                  <h4 className="font-bold">Nurse Ravi</h4>
                  <div className="flex items-center gap-1">
                    <div className="h-2 w-2 bg-green-400 rounded-full animate-pulse"></div>
                    <span className="text-[10px] opacity-80">Online Assist</span>
                  </div>
                </div>
              </div>
              <button onClick={() => setIsOpen(false)} className="hover:bg-white/10 p-1 rounded-lg">
                <ChevronDown className="h-6 w-6" />
              </button>
            </div>

            {/* Messages */}
            <div ref={scrollRef} className="flex-1 overflow-y-auto p-4 space-y-4 bg-slate-50">
              {messages.map((msg) => (
                <div key={msg.id} className={`flex ${msg.sender === 'user' ? 'justify-end' : 'justify-start'}`}>
                  <div className={`max-w-[80%] rounded-2xl p-3 text-sm ${
                    msg.sender === 'user' 
                      ? 'bg-primary-600 text-white rounded-tr-none' 
                      : 'bg-white text-slate-800 shadow-sm border border-slate-100 rounded-tl-none'
                  }`}>
                    {msg.text}
                  </div>
                </div>
              ))}
              {loading && (
                <div className="flex justify-start">
                  <div className="bg-white border border-slate-100 rounded-2xl rounded-tl-none p-3 shadow-sm">
                    <Loader2 className="h-4 w-4 animate-spin text-primary-500" />
                  </div>
                </div>
              )}
            </div>

            {/* Input */}
            <div className="p-4 bg-white border-t border-slate-100">
              <div className="flex gap-2">
                <button 
                  onClick={toggleSpeech}
                  className={`p-2 rounded-xl transition-colors ${
                    isListening ? 'bg-red-50 text-red-600 animate-pulse' : 'bg-slate-100 text-slate-500 hover:bg-slate-200'
                  }`}
                >
                  {isListening ? <MicOff className="h-5 w-5" /> : <Mic className="h-5 w-5" />}
                </button>
                <input
                  type="text"
                  value={input}
                  onChange={(e) => setInput(e.target.value)}
                  onKeyPress={(e) => e.key === 'Enter' && handleSend()}
                  placeholder="Ask me anything..."
                  className="flex-1 bg-slate-100 rounded-xl px-4 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500 transition-all"
                />
                <button 
                  onClick={() => handleSend()}
                  disabled={!input.trim() || loading}
                  className="bg-primary-600 text-white p-2 rounded-xl hover:bg-primary-700 disabled:opacity-50 disabled:hover:bg-primary-600 transition-colors"
                >
                  <Send className="h-5 w-5" />
                </button>
              </div>
            </div>
          </div>
        )
      )}

      {/* Toggle Buttons */}
      {!isOpen && (
        <div className="flex flex-col gap-4 items-end">
          {/* Call AI Button */}
          <button
            onClick={() => {
              setIsCallMode(true);
              setIsOpen(true);
              setTimeout(() => toggleSpeech(), 500);
            }}
            className="h-14 w-14 bg-indigo-600 text-white rounded-full shadow-2xl flex items-center justify-center hover:bg-indigo-700 transition-all hover:scale-110 active:scale-95 group relative shadow-indigo-200"
          >
            <Phone className="h-6 w-6 fill-white animate-pulse" />
            <div className="absolute -left-28 top-1/2 -translate-y-1/2 bg-white text-slate-900 text-xs font-bold px-3 py-2 rounded-xl shadow-lg border border-slate-100 opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none whitespace-nowrap">
              Call AI 📞
            </div>
          </button>

          {/* Chat Toggle Button */}
          <button
            onClick={() => {
               setIsCallMode(false);
               setIsOpen(true);
            }}
            className="h-16 w-16 bg-primary-600 text-white rounded-full shadow-2xl flex items-center justify-center hover:bg-primary-700 transition-all hover:scale-110 active:scale-95 group relative"
          >
            <MessageSquare className="h-8 w-8" />
            <span className="absolute -top-1 px-2 py-1 bg-red-500 text-[10px] font-bold rounded-full border-2 border-white">
              1
            </span>
            <div className="absolute -left-32 top-1/2 -translate-y-1/2 bg-white text-slate-900 text-xs font-bold px-3 py-2 rounded-xl shadow-lg border border-slate-100 opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none whitespace-nowrap">
              Ask Nurse Ravi 👋
            </div>
          </button>
        </div>
      )}
    </div>
  );
};

export default NurseRaviWidget;
