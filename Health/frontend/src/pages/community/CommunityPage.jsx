import React, { useState, useEffect } from 'react';
import { MessageSquare, Heart, Share2, Tag, Filter, User, Search, PlusCircle, Bookmark } from 'lucide-react';
import { useAuth } from '../../contexts/AuthContext';
import api from '../../services/api';

const CommunityPage = () => {
  const { user } = useAuth();
  const [posts, setPosts] = useState([
    {
      id: 1,
      author: { firstName: "Rahul", lastName: "S.", role: "PATIENT" },
      content: "I just completed my first week of post-surgery rehab! The knee pain is finally subsiding. Anyone else going through ACL recovery? Stay strong!",
      category: "RECOVERY_JOURNEY",
      likeCount: 24,
      commentCount: 8,
      createdAt: "2026-03-30T10:00:00",
      tags: ["ACL", "KneeSurgery", "Recovery"]
    },
    {
      id: 2,
      author: { firstName: "Priya", lastName: "M.", role: "PATIENT" },
      content: "Question: How do you guys manage sleep discomfort after shoulder surgery? The pillow setup seems tricky.",
      category: "MEDICAL_QUESTIONS",
      likeCount: 12,
      commentCount: 15,
      createdAt: "2026-03-30T09:30:00",
      tags: ["Shoulder", "SleepTips"]
    }
  ]);
  const [loading, setLoading] = useState(false);
  const [activeCategory, setActiveCategory] = useState("ALL");
  const [searchQuery, setSearchQuery] = useState("");

  const categories = [
    { id: "ALL", name: "All Stories" },
    { id: "RECOVERY_JOURNEY", name: "Journeys" },
    { id: "MEDICAL_QUESTIONS", name: "Questions" },
    { id: "PRACTICAL_TIPS", name: "Tips" },
    { id: "MOTIVATION", name: "Daily Dose" }
  ];

  return (
    <div className="space-y-8">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div>
          <h1 className="text-3xl font-bold text-slate-900">Peer Support Community</h1>
          <p className="text-slate-500">Connect with others who share your recovery journey.</p>
        </div>
        <button className="bg-primary-600 text-white px-6 py-3 rounded-2xl font-bold flex items-center gap-2 hover:bg-primary-700 transition-all shadow-lg shadow-primary-100">
          <PlusCircle className="h-5 w-5" />
          Share Your Story
        </button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-4 gap-8">
        {/* Sidebar - Categories */}
        <div className="space-y-6">
          <div className="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm">
            <h3 className="font-bold text-slate-900 mb-4 flex items-center gap-2">
              <Filter className="h-4 w-4 text-primary-500" />
              Categories
            </h3>
            <div className="space-y-2">
              {categories.map((cat) => (
                <button
                  key={cat.id}
                  onClick={() => setActiveCategory(cat.id)}
                  className={`w-full text-left px-4 py-2.5 rounded-xl text-sm font-medium transition-all ${
                    activeCategory === cat.id 
                      ? 'bg-primary-50 text-primary-700' 
                      : 'text-slate-600 hover:bg-slate-50'
                  }`}
                >
                  {cat.name}
                </button>
              ))}
            </div>
          </div>

          <div className="bg-gradient-to-br from-indigo-500 to-primary-600 p-6 rounded-3xl text-white">
            <h4 className="font-bold mb-2">Privacy First</h4>
            <p className="text-xs opacity-90 leading-relaxed">
              Your safety is our priority. Posts are monitored by AI to ensure a supportive environment.
            </p>
          </div>
        </div>

        {/* Main Feed */}
        <div className="lg:col-span-3 space-y-6">
          {/* Search Bar */}
          <div className="relative">
            <Search className="absolute left-4 top-1/2 -translate-y-1/2 h-5 w-5 text-slate-400" />
            <input 
              type="text"
              placeholder="Search by condition, surgery type, or tags..."
              className="w-full bg-white border border-slate-100 rounded-2xl pl-12 pr-4 py-4 focus:ring-2 focus:ring-primary-500 focus:outline-none shadow-sm transition-all"
            />
          </div>

          {/* Posts Feed */}
          <div className="space-y-6">
            {posts.map((post) => (
              <div key={post.id} className="bg-white rounded-3xl border border-slate-100 shadow-sm hover:shadow-md transition-shadow overflow-hidden group">
                <div className="p-6">
                  <div className="flex justify-between items-start mb-4">
                    <div className="flex items-center gap-3">
                      <div className="h-10 w-10 bg-slate-100 rounded-full flex items-center justify-center font-bold text-slate-600">
                        {post.author.firstName.charAt(0)}
                      </div>
                      <div>
                        <h4 className="font-bold text-slate-900">{post.author.firstName} {post.author.lastName}</h4>
                        <span className="text-[10px] text-primary-600 font-bold uppercase tracking-wider bg-primary-50 px-2 py-0.5 rounded-full">
                          {post.category}
                        </span>
                      </div>
                    </div>
                    <button className="text-slate-400 hover:text-primary-600">
                      <Bookmark className="h-5 w-5" />
                    </button>
                  </div>
                  
                  <p className="text-slate-700 leading-relaxed mb-6">
                    {post.content}
                  </p>

                  <div className="flex flex-wrap gap-2 mb-6">
                    {post.tags.map(tag => (
                      <span key={tag} className="text-xs bg-slate-50 text-slate-500 px-3 py-1 rounded-lg border border-slate-100">
                        #{tag}
                      </span>
                    ))}
                  </div>

                  <div className="flex items-center justify-between pt-6 border-t border-slate-50">
                    <div className="flex items-center gap-6">
                      <button className="flex items-center gap-2 text-slate-500 hover:text-red-500 transition-colors">
                        <Heart className="h-5 w-5" />
                        <span className="text-sm font-medium">{post.likeCount}</span>
                      </button>
                      <button className="flex items-center gap-2 text-slate-500 hover:text-primary-600 transition-colors">
                        <MessageSquare className="h-5 w-5" />
                        <span className="text-sm font-medium">{post.commentCount}</span>
                      </button>
                    </div>
                    <button className="flex items-center gap-2 text-slate-400 hover:text-slate-600 transition-colors">
                      <Share2 className="h-4 w-4" />
                      <span className="text-xs font-medium">Share</span>
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

export default CommunityPage;
