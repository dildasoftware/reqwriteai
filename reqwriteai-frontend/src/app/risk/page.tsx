"use client";

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { apiRequest } from '@/lib/api';

export default function RiskPage() {
  const router = useRouter();
  const [projects, setProjects] = useState<any[]>([]);
  const [selectedProjectId, setSelectedProjectId] = useState<string>('');
  const [risks, setRisks] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  // New Project Form
  const [newProjectName, setNewProjectName] = useState('');
  const [isCreatingProject, setIsCreatingProject] = useState(false);

  useEffect(() => {
    if (typeof window !== 'undefined' && !localStorage.getItem('access_token')) {
      router.push('/login');
      return;
    }
    fetchProjects();
  }, [router]);

  const fetchProjects = async () => {
    try {
      const data = await apiRequest<any[]>('/projects');
      setProjects(data);
      if (data.length > 0) setSelectedProjectId(data[0].id);
    } catch (err: any) {
      console.error('Projeler çekilemedi:', err);
    }
  };

  const handleCreateProject = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newProjectName.trim()) return;
    
    setLoading(true);
    try {
      await apiRequest('/projects', {
        method: 'POST',
        body: JSON.stringify({ name: newProjectName, description: 'Created from Risk Dashboard' }),
      });
      setNewProjectName('');
      setIsCreatingProject(false);
      await fetchProjects();
    } catch (err: any) {
      setError(err.message || 'Proje oluşturulamadı.');
    } finally {
      setLoading(false);
    }
  };

  const fetchRisks = async () => {
    if (!selectedProjectId) return;
    setLoading(true);
    setError('');
    
    try {
      const data = await apiRequest<any[]>(`/risks/project/${selectedProjectId}`);
      setRisks(data);
    } catch (err: any) {
      setError(err.message || 'Riskler çekilemedi.');
    } finally {
      setLoading(false);
    }
  };

  const handleAnalyzeRisks = async () => {
    if (!selectedProjectId) return;
    setLoading(true);
    setError('');
    
    try {
      const data = await apiRequest<any[]>(`/risks/analyze/${selectedProjectId}`, {
        method: 'POST'
      });
      setRisks(data);
    } catch (err: any) {
      setError(err.message || 'Risk analizi sırasında hata oluştu. (Projeye atanmış bir gereksinim metni olmayabilir).');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (selectedProjectId) {
      fetchRisks();
    }
  }, [selectedProjectId]);

  const getRiskColor = (level: string) => {
    switch (level?.toUpperCase()) {
      case 'HIGH': return 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-400 border-red-200 dark:border-red-800';
      case 'MEDIUM': return 'bg-orange-100 text-orange-800 dark:bg-orange-900/30 dark:text-orange-400 border-orange-200 dark:border-orange-800';
      case 'LOW': return 'bg-emerald-100 text-emerald-800 dark:bg-emerald-900/30 dark:text-emerald-400 border-emerald-200 dark:border-emerald-800';
      default: return 'bg-slate-100 text-slate-800 dark:bg-slate-800 dark:text-slate-300';
    }
  };

  return (
    <div className="space-y-6 max-w-6xl mx-auto">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 flex items-center">
            <svg className="w-8 h-8 mr-3 text-rose-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" /></svg>
            Risk & Sprint Planlama Analizi
          </h1>
          <p className="mt-2 text-slate-500 dark:text-slate-400">
            Projenizdeki "Gereksinim Analizi" verilerine dayanarak AI tarafından tespit edilen riskleri yönetin.
          </p>
        </div>
        
        <button 
          onClick={() => setIsCreatingProject(!isCreatingProject)}
          className="px-4 py-2 bg-slate-100 hover:bg-slate-200 dark:bg-slate-800 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-300 rounded-lg font-medium transition-colors"
        >
          {isCreatingProject ? 'İptal' : '+ Yeni Proje'}
        </button>
      </div>

      {isCreatingProject && (
        <div className="bg-white dark:bg-slate-900 p-6 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 animate-in fade-in slide-in-from-top-4">
          <h3 className="text-lg font-bold mb-4 text-slate-800 dark:text-slate-100">Yeni Proje Oluştur</h3>
          <form onSubmit={handleCreateProject} className="flex gap-4">
            <input 
              type="text" 
              placeholder="Proje Adı..." 
              value={newProjectName}
              onChange={e => setNewProjectName(e.target.value)}
              className="flex-1 px-4 py-2 rounded-lg border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-900 text-slate-900 dark:text-white outline-none focus:ring-2 focus:ring-blue-500"
              required
            />
            <button type="submit" disabled={loading} className="px-6 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg font-medium transition-colors">
              Oluştur
            </button>
          </form>
        </div>
      )}

      {error && (
        <div className="p-4 rounded-xl bg-red-50 dark:bg-red-900/40 text-red-600 dark:text-red-400 border border-red-200 dark:border-red-800">
          {error}
        </div>
      )}

      <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 overflow-hidden">
        <div className="p-6 border-b border-slate-200 dark:border-slate-800 flex flex-col md:flex-row gap-4 justify-between items-center">
          <div className="w-full md:w-1/2">
            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Proje Seçin</label>
            <select 
              value={selectedProjectId}
              onChange={(e) => setSelectedProjectId(e.target.value)}
              className="w-full p-2.5 rounded-lg border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-800 dark:text-slate-200 outline-none"
            >
              {projects.length === 0 ? (
                <option value="">Lütfen önce bir proje oluşturun</option>
              ) : (
                projects.map(p => (
                  <option key={p.id} value={p.id}>{p.name}</option>
                ))
              )}
            </select>
          </div>
          
          <button 
            onClick={handleAnalyzeRisks}
            disabled={loading || !selectedProjectId}
            className="w-full md:w-auto px-6 py-2.5 bg-rose-600 hover:bg-rose-700 text-white rounded-xl font-medium shadow-md transition-all disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center"
          >
            {loading ? 'Analiz Ediliyor...' : 'Yapay Zeka ile Risk Analizi Yap'}
          </button>
        </div>

        <div className="p-6">
          {risks.length === 0 && !loading ? (
            <div className="text-center py-12 text-slate-500 dark:text-slate-400">
              <svg className="w-16 h-16 mx-auto mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" /></svg>
              <p>Bu proje için henüz tespit edilmiş bir risk bulunmuyor.</p>
              <p className="text-sm mt-2">"Risk Analizi Yap" butonuna tıklayarak projedeki gereksinim metinlerini tarayabilirsiniz.</p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {risks.map((risk, idx) => (
                <div key={idx} className={`rounded-xl border p-5 ${getRiskColor(risk.impact)}`}>
                  <div className="flex justify-between items-start mb-3">
                    <h4 className="font-bold text-lg">{risk.title}</h4>
                  </div>
                  <p className="text-sm opacity-90 mb-4">{risk.description}</p>
                  
                  <div className="space-y-2 mt-auto">
                    <div className="flex justify-between text-xs font-bold opacity-80 uppercase tracking-widest border-t border-black/10 dark:border-white/10 pt-3">
                      <span>Etki: {risk.impact}</span>
                      <span>Olasılık: {risk.probability}</span>
                    </div>
                    <div className="text-sm mt-3 pt-3 border-t border-black/10 dark:border-white/10">
                      <strong>Aksiyon:</strong> {risk.mitigationPlan}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
