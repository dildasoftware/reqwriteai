"use client";

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { apiRequest } from '@/lib/api';

export default function SprintPage() {
  const router = useRouter();
  const [projects, setProjects] = useState<any[]>([]);
  const [selectedProjectId, setSelectedProjectId] = useState<string>('');
  const [sprints, setSprints] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  // New Sprint Form
  const [showForm, setShowForm] = useState(false);
  const [newSprintName, setNewSprintName] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [goal, setGoal] = useState('');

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

  const fetchSprints = async () => {
    if (!selectedProjectId) return;
    setLoading(true);
    setError('');
    
    try {
      const data = await apiRequest<any[]>(`/sprints/project/${selectedProjectId}`);
      setSprints(data);
    } catch (err: any) {
      setError(err.message || 'Sprintler çekilemedi.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (selectedProjectId) {
      fetchSprints();
    }
  }, [selectedProjectId]);

  const handleCreateSprint = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedProjectId) return;
    
    setLoading(true);
    try {
      await apiRequest(`/sprints/project/${selectedProjectId}`, {
        method: 'POST',
        body: JSON.stringify({ name: newSprintName, startDate, endDate, goal }),
      });
      setShowForm(false);
      setNewSprintName('');
      setStartDate('');
      setEndDate('');
      setGoal('');
      await fetchSprints();
    } catch (err: any) {
      setError(err.message || 'Sprint oluşturulamadı.');
    } finally {
      setLoading(false);
    }
  };

  const startSprint = async (id: string) => {
    try {
      await apiRequest(`/sprints/${id}/start`, { method: 'PUT' });
      await fetchSprints();
    } catch (err: any) {
      setError(err.message || 'Sprint başlatılamadı.');
    }
  };

  const completeSprint = async (id: string) => {
    try {
      await apiRequest(`/sprints/${id}/complete`, { method: 'PUT' });
      await fetchSprints();
    } catch (err: any) {
      setError(err.message || 'Sprint tamamlanamadı.');
    }
  };

  return (
    <div className="space-y-6 max-w-6xl mx-auto flex flex-col min-h-[80vh]">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 flex items-center">
            <svg className="w-8 h-8 mr-3 text-cyan-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
            Sprint & Hedef Yönetimi
          </h1>
          <p className="mt-2 text-slate-500 dark:text-slate-400">
            Projenizdeki AI yapılı analiz ve risklere göre sprintlerinizi yönetin.
          </p>
        </div>
        
        <button 
          onClick={() => setShowForm(!showForm)}
          disabled={!selectedProjectId}
          className="px-4 py-2 bg-blue-600 hover:bg-blue-700 disabled:opacity-50 text-white rounded-lg font-medium transition-colors"
        >
          {showForm ? 'İptal' : '+ Yeni Sprint'}
        </button>
      </div>

      <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 p-4">
        <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Proje Seçin</label>
        <select 
          value={selectedProjectId}
          onChange={(e) => setSelectedProjectId(e.target.value)}
          className="w-full md:w-1/3 p-2.5 rounded-lg border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-800 dark:text-slate-200 outline-none focus:ring-2 focus:ring-cyan-500"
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

      {showForm && (
        <div className="bg-gradient-to-r from-slate-50 to-blue-50 dark:from-slate-800 dark:to-slate-900 p-6 rounded-2xl shadow-sm border border-blue-100 dark:border-slate-700 animate-in fade-in slide-in-from-top-4">
          <h3 className="text-lg font-bold mb-4 text-slate-800 dark:text-slate-100">Yeni Sprint Planla</h3>
          <form onSubmit={handleCreateSprint} className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            <div>
              <label className="block text-xs text-slate-500 mb-1">Sprint Adı</label>
              <input type="text" required placeholder="Örn: Sprint 1" value={newSprintName} onChange={e => setNewSprintName(e.target.value)} className="w-full px-3 py-2 rounded-lg border bg-white dark:bg-slate-900 border-slate-300 dark:border-slate-700 outline-none" />
            </div>
            <div>
              <label className="block text-xs text-slate-500 mb-1">Başlama Tarihi</label>
              <input type="date" required value={startDate} onChange={e => setStartDate(e.target.value)} className="w-full px-3 py-2 rounded-lg border bg-white dark:bg-slate-900 border-slate-300 dark:border-slate-700 outline-none" />
            </div>
            <div>
              <label className="block text-xs text-slate-500 mb-1">Bitiş Tarihi</label>
              <input type="date" required value={endDate} onChange={e => setEndDate(e.target.value)} className="w-full px-3 py-2 rounded-lg border bg-white dark:bg-slate-900 border-slate-300 dark:border-slate-700 outline-none" />
            </div>
            <div>
              <label className="block text-xs text-slate-500 mb-1">Sprint Hedefi</label>
              <input type="text" required placeholder="Auth entegrasyonu bitirilecek..." value={goal} onChange={e => setGoal(e.target.value)} className="w-full px-3 py-2 rounded-lg border bg-white dark:bg-slate-900 border-slate-300 dark:border-slate-700 outline-none" />
            </div>
            <div className="md:col-span-2 lg:col-span-4 mt-2">
              <button type="submit" disabled={loading} className="px-6 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg font-medium transition-colors">
                Sprint Kaydet
              </button>
            </div>
          </form>
        </div>
      )}

      {error && (
        <div className="p-4 rounded-xl bg-red-50 dark:bg-red-900/40 text-red-600 dark:text-red-400 border border-red-200 dark:border-red-800">
          {error}
        </div>
      )}

      <div className="flex-1 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 overflow-hidden">
        {sprints.length === 0 && !loading ? (
          <div className="h-full flex flex-col items-center justify-center py-20 text-slate-500">
            <svg className="w-16 h-16 mb-4 opacity-30" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" /></svg>
            <p>Seçilen proje için planlanmış bir sprint bulunmuyor.</p>
          </div>
        ) : (
          <div className="divide-y divide-slate-100 dark:divide-slate-800">
            {sprints.map((sprint, idx) => (
              <div key={idx} className="p-6 flex flex-col md:flex-row justify-between items-start md:items-center hover:bg-slate-50 dark:hover:bg-slate-800/50 transition-colors">
                <div className="mb-4 md:mb-0">
                  <div className="flex items-center space-x-3 mb-2">
                    <h4 className="text-lg font-bold text-slate-800 dark:text-slate-100">{sprint.name}</h4>
                    <span className={`px-2.5 py-0.5 rounded-full text-xs font-bold ${
                      sprint.status === 'ACTIVE' ? 'bg-emerald-100 text-emerald-800 dark:bg-emerald-900/40 dark:text-emerald-400' :
                      sprint.status === 'COMPLETED' ? 'bg-slate-100 text-slate-600 dark:bg-slate-800 dark:text-slate-400' :
                      'bg-blue-100 text-blue-800 dark:bg-blue-900/40 dark:text-blue-400'
                    }`}>
                      {sprint.status === 'PLANNING' ? 'PLANLAMADA' : sprint.status === 'ACTIVE' ? 'AKTİF' : 'TAMAMLANDI'}
                    </span>
                  </div>
                  <div className="text-sm text-slate-500 dark:text-slate-400 flex items-center space-x-4">
                    <span className="flex items-center"><svg className="w-4 h-4 mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" /></svg>{sprint.startDate} - {sprint.endDate}</span>
                  </div>
                  <p className="mt-2 text-sm text-slate-700 dark:text-slate-300"><strong>Hedef:</strong> {sprint.goal}</p>
                </div>
                
                <div className="flex space-x-2">
                  {sprint.status === 'PLANNING' && (
                    <button onClick={() => startSprint(sprint.id)} className="px-4 py-2 bg-emerald-500 hover:bg-emerald-600 text-white rounded-lg text-sm font-medium transition-colors">Başlat</button>
                  )}
                  {sprint.status === 'ACTIVE' && (
                    <button onClick={() => completeSprint(sprint.id)} className="px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white rounded-lg text-sm font-medium transition-colors">Tamamla</button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
