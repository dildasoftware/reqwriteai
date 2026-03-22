"use client";

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { apiRequest } from '@/lib/api';

export default function AnalysisPage() {
  const router = useRouter();
  const [rawText, setRawText] = useState('');
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<any>(null);
  const [error, setError] = useState('');

  // Check auth
  useEffect(() => {
    if (typeof window !== 'undefined' && !localStorage.getItem('access_token')) {
      router.push('/login');
    }
  }, [router]);

  const handleAnalyze = async () => {
    if (!rawText.trim()) return;
    
    setLoading(true);
    setError('');
    
    try {
      const data = await apiRequest('/analysis/requirements', {
        method: 'POST',
        body: JSON.stringify({ rawText, language: 'tr' }),
      });
      setResult(data);
    } catch (err: any) {
      setError(err.message || 'Analiz sırasında bir hata oluştu.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6 max-w-6xl mx-auto">
      <div>
        <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 flex items-center">
          <svg className="w-8 h-8 mr-3 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19.428 15.428a2 2 0 00-1.022-.547l-2.387-.477a6 6 0 00-3.86.517l-.318.158a6 6 0 01-3.86.517L6.05 15.21a2 2 0 00-1.806.547M8 4h8l-1 1v5.172a2 2 0 00.586 1.414l5 5c1.26 1.26.367 3.414-1.415 3.414H4.828c-1.782 0-2.674-2.154-1.414-3.414l5-5A2 2 0 009 10.172V5L8 4z" /></svg>
          Yapay Zeka Destekli Gereksinim Analizi
        </h1>
        <p className="mt-2 text-slate-500 dark:text-slate-400">
          Uygulama fikrinizi, müşteri taleplerini veya ham toplantı notlarını aşağıya yapıştırın. Yapay zeka bu metni User Story, Kabul Kriterleri ve teknik risklere dönüştürecektir.
        </p>
      </div>

      <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 overflow-hidden">
        <div className="p-1">
          <textarea
            className="w-full h-48 p-5 bg-transparent border-none focus:ring-0 resize-none outline-none text-slate-700 dark:text-slate-300 placeholder-slate-400"
            placeholder="Örn: Kullanıcılar sisteme e-posta ve şifre ile giriş yapabilmeli. Sisteme giriş yapan adminler, tüm raporları PDF olarak indirebilmelidir..."
            value={rawText}
            onChange={(e) => setRawText(e.target.value)}
          ></textarea>
        </div>
        <div className="bg-slate-50 dark:bg-slate-800/50 px-6 py-4 flex items-center justify-between border-t border-slate-200 dark:border-slate-800">
          <div className="text-xs text-slate-500">
            {rawText.length} karakter — Ortalama analiz süresi: 10-30 saniye
          </div>
          <button
            onClick={handleAnalyze}
            disabled={loading || rawText.length < 10}
            className="px-6 py-2.5 bg-blue-600 hover:bg-blue-700 text-white rounded-xl font-medium shadow-md transition-all disabled:opacity-50 disabled:cursor-not-allowed flex items-center"
          >
            {loading ? (
              <>
                <svg className="animate-spin -ml-1 mr-2 h-5 w-5 text-white" fill="none" viewBox="0 0 24 24"><circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle><path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
                Analiz Ediliyor...
              </>
            ) : (
              'Analizi Başlat'
            )}
          </button>
        </div>
      </div>

      {error && (
        <div className="p-4 rounded-xl bg-red-50 dark:bg-red-900/40 text-red-600 dark:text-red-400 border border-red-200 dark:border-red-800">
          <strong>Hata:</strong> {error}
        </div>
      )}

      {/* Results Section */}
      {result && (
        <div className="mt-8 space-y-8 animate-in fade-in slide-in-from-bottom-4 duration-500">
          
          <div className="bg-gradient-to-r from-blue-50 to-indigo-50 dark:from-blue-900/20 dark:to-indigo-900/20 p-6 rounded-2xl border border-blue-100 dark:border-blue-800">
            <h3 className="text-lg font-bold text-blue-900 dark:text-blue-100 mb-2">Yönetici Özeti</h3>
            <p className="text-blue-800 dark:text-blue-200">{result.summary}</p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 p-6 border-t-4 border-t-emerald-500">
              <h3 className="text-lg font-bold text-slate-800 dark:text-slate-100 mb-4 flex items-center">
                <svg className="w-5 h-5 mr-2 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" /></svg>
                Fonksiyonel Gereksinimler
              </h3>
              <ul className="space-y-2">
                {result.functionalRequirements?.map((req: string, i: number) => (
                  <li key={i} className="flex items-start">
                    <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 mt-2 mr-2 flex-shrink-0"></span>
                    <span className="text-slate-700 dark:text-slate-300">{req}</span>
                  </li>
                ))}
              </ul>
            </div>

            <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 p-6 border-t-4 border-t-orange-500">
              <h3 className="text-lg font-bold text-slate-800 dark:text-slate-100 mb-4 flex items-center">
                <svg className="w-5 h-5 mr-2 text-orange-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" /><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
                Fonksiyonel Olmayan Gereksinimler
              </h3>
              <ul className="space-y-2">
                {result.nonFunctionalRequirements?.map((req: string, i: number) => (
                  <li key={i} className="flex items-start">
                    <span className="w-1.5 h-1.5 rounded-full bg-orange-500 mt-2 mr-2 flex-shrink-0"></span>
                    <span className="text-slate-700 dark:text-slate-300">{req}</span>
                  </li>
                ))}
              </ul>
            </div>
          </div>

          <div>
            <h3 className="text-xl font-bold text-slate-800 dark:text-slate-100 mb-4">Üretilen User Storyler ({result.userStories?.length || 0})</h3>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {result.userStories?.map((story: any, idx: number) => (
                <div key={idx} className="bg-white dark:bg-slate-900 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 p-6 hover:shadow-md transition-shadow">
                  <div className="flex justify-between items-start mb-3">
                    <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800 dark:bg-blue-900/40 dark:text-blue-300">
                      US-{idx + 1}
                    </span>
                    {story.priority === 'MUST' && <span className="text-xs font-bold text-red-500">YÜKSEK ÖNCELİK</span>}
                  </div>
                  <h4 className="font-bold text-slate-800 dark:text-slate-100 mb-3">{story.title}</h4>
                  
                  <div className="space-y-2 text-sm text-slate-600 dark:text-slate-400 mb-4 bg-slate-50 dark:bg-slate-800/50 p-3 rounded-lg">
                    <p><strong className="text-slate-800 dark:text-slate-300">As a</strong> {story.asA}</p>
                    <p><strong className="text-slate-800 dark:text-slate-300">I want to</strong> {story.iWant}</p>
                    <p><strong className="text-slate-800 dark:text-slate-300">So that</strong> {story.soThat}</p>
                  </div>
                  
                  <div>
                    <strong className="text-sm text-slate-800 dark:text-slate-300 block mb-2">Acceptance Criteria:</strong>
                    <ul className="text-sm space-y-1 text-slate-600 dark:text-slate-400">
                      {story.acceptanceCriteria?.map((ac: string, i: number) => (
                        <li key={i} className="flex items-start">
                          <span className="mr-1.5 text-blue-500">✓</span>
                          <span>{ac}</span>
                        </li>
                      ))}
                    </ul>
                  </div>
                </div>
              ))}
            </div>
          </div>
          
        </div>
      )}
    </div>
  );
}
