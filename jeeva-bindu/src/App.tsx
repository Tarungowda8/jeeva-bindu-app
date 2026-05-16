import React, { useState } from 'react';
import { 
  Plus, 
  MapPin, 
  Droplet, 
  AlertCircle, 
  CheckCircle2, 
  Send, 
  User, 
  Search,
  Loader2,
  Calendar
} from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';
import { GoogleGenAI } from "@google/genai";

// Initialize Gemini (Web Version)
const ai = new GoogleGenAI({ apiKey: process.env.GEMINI_API_KEY || '' });

interface Donor {
  id: string;
  name: string;
  bloodGroup: string;
  age: number;
  location: string;
  lastDonationDate?: string;
}

const INITIAL_DONORS: Donor[] = [
  { id: '1', name: "Ramesh", bloodGroup: "O+", age: 28, location: "Madikeri", lastDonationDate: "2026-01-10" },
  { id: '2', name: "Suresh", bloodGroup: "O+", age: 35, location: "Madikeri", lastDonationDate: "2026-04-15" },
  { id: '3', name: "Mahesh", bloodGroup: "A+", age: 24, location: "Somwarpet" },
  { id: '4', name: "Ganesh", bloodGroup: "O+", age: 30, location: "Madikeri", lastDonationDate: "2025-12-20" },
];

export default function App() {
  const [donors, setDonors] = useState<Donor[]>(INITIAL_DONORS);
  const [showRegForm, setShowRegForm] = useState(false);
  const [confirmedDonors, setConfirmedDonors] = useState<Record<string, boolean>>({});
  
  // AI State
  const [searchQuery, setSearchQuery] = useState("");
  const [aiResponse, setAiResponse] = useState("");
  const [isAiLoading, setIsAiLoading] = useState(false);

  // Registration Form State
  const [formData, setFormData] = useState({ name: '', bloodGroup: 'O+', age: '', location: '' });

  const isEligible = (lastDate?: string) => {
    if (!lastDate) return true;
    const diffTime = Math.abs(new Date().getTime() - new Date(lastDate).getTime());
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return diffDays >= 90;
  };

  const handleRegister = (e: React.FormEvent) => {
    e.preventDefault();
    const newDonor: Donor = {
      id: Math.random().toString(36).substr(2, 9),
      name: formData.name,
      bloodGroup: formData.bloodGroup,
      age: parseInt(formData.age),
      location: formData.location
    };
    setDonors([newDonor, ...donors]);
    setShowRegForm(false);
    setFormData({ name: '', bloodGroup: 'O+', age: '', location: '' });
  };

  const handleAiSearch = async () => {
    if (!searchQuery) return;
    setIsAiLoading(true);
    setAiResponse("");
    
    try {
      const donorListStr = donors.map(d => `${d.name} (${d.bloodGroup}) in ${d.location}`).join(", ");
      const prompt = `
        You are a blood donor assistant for Jeeva-Bindu.
        Donors: ${donorListStr}
        User says: "${searchQuery}"
        
        Analyze the request correctly. If they ask for a group in a location, list matching donors and count them.
        Format:
        - [Donors found]
        - [Short summarized message]
      `;
      
      const response = await ai.models.generateContent({
        model: "gemini-3-flash-preview",
        contents: prompt
      });
      
      setAiResponse(response.text || "No donors found according to AI.");
    } catch (err) {
      setAiResponse("Sorry, there was an error processing your AI search.");
    } finally {
      setIsAiLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-neutral-50 flex flex-col font-sans max-w-md mx-auto border-x border-neutral-200 shadow-xl overflow-hidden relative">
      {/* Header */}
      <header className="bg-white border-b border-neutral-200 p-4 sticky top-0 z-10 flex items-center justify-between">
        <div className="flex items-center gap-2">
          <div className="bg-red-600 p-1.5 rounded-lg">
            <Droplet className="text-white w-5 h-5" />
          </div>
          <h1 className="text-xl font-bold text-neutral-900 tracking-tight">Jeeva-Bindu</h1>
        </div>
        <button 
          onClick={() => setShowRegForm(true)}
          className="bg-red-600 hover:bg-red-700 text-white p-2 rounded-full transition-colors shadow-sm"
        >
          <Plus className="w-5 h-5" />
        </button>
      </header>

      <main className="flex-1 overflow-y-auto pb-20">
        {/* Emergency Alert */}
        <motion.div 
          initial={{ opacity: 0, y: -20 }}
          animate={{ opacity: 1, y: 0 }}
          className="m-4 bg-red-600 rounded-2xl p-4 text-white shadow-lg shadow-red-200 border border-red-500 overflow-hidden relative"
        >
          <div className="absolute top-0 right-0 p-4 opacity-10">
            <AlertCircle size={80} />
          </div>
          <div className="flex items-center gap-2 mb-1">
            <AlertCircle className="w-5 h-5 animate-pulse" />
            <span className="text-xs font-bold uppercase tracking-wider">Urgent Requirement</span>
          </div>
          <h2 className="text-xl font-black mb-1">O+ Needed Immediately!</h2>
          <p className="text-red-100 text-sm font-medium">City Hospital, Madikeri. Contact: 9876543210</p>
        </motion.div>

        {/* AI Search Section */}
        <section className="px-4 mb-6">
          <div className="bg-white rounded-2xl border border-neutral-200 p-4 shadow-sm">
            <h3 className="text-sm font-bold text-neutral-900 mb-3 flex items-center gap-2">
              <Search className="w-4 h-4 text-neutral-500" />
              AI Donor Assistant
            </h3>
            <div className="flex gap-2">
              <input 
                type="text" 
                placeholder="Find O+ donors in Madikeri..." 
                className="flex-1 bg-neutral-100 border-none rounded-xl px-4 py-2 text-sm focus:ring-2 focus:ring-red-500 outline-none"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && handleAiSearch()}
              />
              <button 
                onClick={handleAiSearch}
                disabled={isAiLoading || !searchQuery}
                className="bg-neutral-900 text-white p-2 rounded-xl disabled:opacity-50 transition-opacity"
              >
                {isAiLoading ? <Loader2 className="w-5 h-5 animate-spin" /> : <Send className="w-5 h-5" />}
              </button>
            </div>

            <AnimatePresence>
              {aiResponse && (
                <motion.div 
                  initial={{ height: 0, opacity: 0 }}
                  animate={{ height: 'auto', opacity: 1 }}
                  exit={{ height: 0, opacity: 0 }}
                  className="mt-4 p-3 bg-red-50 border border-red-100 rounded-xl"
                >
                  <p className="text-xs text-red-900 leading-relaxed font-medium">
                    {aiResponse}
                  </p>
                </motion.div>
              )}
            </AnimatePresence>
          </div>
        </section>

        {/* Donors List */}
        <section className="px-4 pb-4">
          <div className="flex items-center justify-between mb-4">
            <h3 className="font-bold text-neutral-900">Nearby Donors</h3>
            <span className="text-xs font-medium text-neutral-500 bg-neutral-200 px-2 py-1 rounded-full">
              {donors.length} Available
            </span>
          </div>

          <div className="space-y-3">
            {donors.map((donor) => {
              const eligible = isEligible(donor.lastDonationDate);
              const confirmed = confirmedDonors[donor.id];

              return (
                <motion.div 
                  layout
                  key={donor.id} 
                  className={`p-4 rounded-2xl border transition-all ${
                    eligible ? 'bg-white border-neutral-200 shadow-sm' : 'bg-neutral-100 border-transparent opacity-60'
                  }`}
                >
                  <div className="flex justify-between items-start mb-2">
                    <div>
                      <h4 className="font-bold text-neutral-900 flex items-center gap-2">
                        {donor.name}
                        {eligible && <div className="w-2 h-2 rounded-full bg-green-500 shadow-[0_0_8px_rgba(34,197,94,0.5)]" />}
                      </h4>
                      <div className="flex items-center gap-3 mt-1 text-xs text-neutral-500">
                        <span className="flex items-center gap-1"><MapPin size={12} /> {donor.location}</span>
                        <span className="flex items-center gap-1"><User size={12} /> {donor.age} yrs</span>
                      </div>
                    </div>
                    <div className="bg-red-50 text-red-600 px-3 py-1 rounded-xl font-black text-sm border border-red-100">
                      {donor.bloodGroup}
                    </div>
                  </div>

                  <div className="flex items-center justify-between mt-4">
                    <div className="flex items-center gap-2">
                      <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full uppercase tracking-tighter ${
                        eligible ? 'bg-green-100 text-green-700' : 'bg-neutral-200 text-neutral-600'
                      }`}>
                        {eligible ? 'Eligible' : '90 Days Recovery'}
                      </span>
                      {donor.lastDonationDate && (
                        <span className="text-[10px] text-neutral-400 flex items-center gap-1">
                          <Calendar size={10} /> {donor.lastDonationDate}
                        </span>
                      )}
                    </div>

                    {eligible && (
                      <button 
                        onClick={() => setConfirmedDonors({ ...confirmedDonors, [donor.id]: true })}
                        disabled={confirmed}
                        className={`text-xs font-bold px-4 py-2 rounded-xl transition-all ${
                          confirmed 
                            ? 'bg-green-100 text-green-700 flex items-center gap-1' 
                            : 'bg-red-600 text-white hover:bg-red-700 active:scale-95'
                        }`}
                      >
                        {confirmed ? <><CheckCircle2 size={12} /> Coming</> : "I'm Coming"}
                      </button>
                    )}
                  </div>
                </motion.div>
              );
            })}
          </div>
        </section>
      </main>

      {/* Registration Modal Overflow */}
      <AnimatePresence>
        {showRegForm && (
          <motion.div 
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="fixed inset-0 bg-black/60 backdrop-blur-sm z-50 flex items-end sm:items-center justify-center p-4"
          >
            <motion.div 
              initial={{ y: '100%' }}
              animate={{ y: 0 }}
              exit={{ y: '100%' }}
              className="bg-white w-full max-w-sm rounded-t-3xl sm:rounded-3xl p-6 shadow-2xl"
            >
              <div className="flex justify-between items-center mb-6">
                <h3 className="text-xl font-black text-neutral-900 italic uppercase">Join Jeeva-Bindu</h3>
                <button onClick={() => setShowRegForm(false)} className="text-neutral-400 hover:text-neutral-600">
                  <Plus className="rotate-45 w-8 h-8" />
                </button>
              </div>

              <form onSubmit={handleRegister} className="space-y-4">
                <div>
                  <label className="text-[10px] font-black text-neutral-400 uppercase tracking-widest block mb-1">Full Name</label>
                  <input 
                    required
                    type="text" 
                    placeholder="Enter donor name"
                    className="w-full bg-neutral-100 rounded-xl px-4 py-3 text-sm focus:ring-2 focus:ring-red-500 outline-none border-none"
                    value={formData.name}
                    onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  />
                </div>
                
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <label className="text-[10px] font-black text-neutral-400 uppercase tracking-widest block mb-1">Blood Group</label>
                    <select 
                      className="w-full bg-neutral-100 rounded-xl px-4 py-3 text-sm focus:ring-2 focus:ring-red-500 outline-none border-none appearance-none"
                      value={formData.bloodGroup}
                      onChange={(e) => setFormData({ ...formData, bloodGroup: e.target.value })}
                    >
                      {['O+', 'O-', 'A+', 'A-', 'B+', 'B-', 'AB+', 'AB-'].map(bg => <option key={bg} value={bg}>{bg}</option>)}
                    </select>
                  </div>
                  <div>
                    <label className="text-[10px] font-black text-neutral-400 uppercase tracking-widest block mb-1">Age</label>
                    <input 
                      required
                      type="number" 
                      placeholder="e.g. 25"
                      className="w-full bg-neutral-100 rounded-xl px-4 py-3 text-sm focus:ring-2 focus:ring-red-500 outline-none border-none"
                      value={formData.age}
                      onChange={(e) => setFormData({ ...formData, age: e.target.value })}
                    />
                  </div>
                </div>

                <div>
                  <label className="text-[10px] font-black text-neutral-400 uppercase tracking-widest block mb-1">Location (Town)</label>
                  <input 
                    required
                    type="text" 
                    placeholder="e.g. Madikeri"
                    className="w-full bg-neutral-100 rounded-xl px-4 py-3 text-sm focus:ring-2 focus:ring-red-500 outline-none border-none"
                    value={formData.location}
                    onChange={(e) => setFormData({ ...formData, location: e.target.value })}
                  />
                </div>

                <button 
                  type="submit"
                  className="w-full bg-red-600 hover:bg-red-700 text-white font-bold py-4 rounded-2xl shadow-lg shadow-red-200 mt-4 transition-transform active:scale-95"
                >
                  Complete Registration
                </button>
              </form>
            </motion.div>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}
