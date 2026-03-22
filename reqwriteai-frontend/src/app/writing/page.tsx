"use client";

import { useState, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { apiRequest } from '@/lib/api';

export default function WritingPage() {
  const router = useRouter();
  const [text, setText] = useState('');
  const [instruction, setInstruction] = useState('Profesyonel ve resmi bir dil kullan.');
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<any>(null);
  const [error, setError] = useState('');

  // Check auth
  useEffect(() => {
    if (typeof window !== 'undefined' && !localStorage.getItem('access_token')) {
      router.push('/login');
    }
  }, [router]);

  const handleImprove = async () => {
    if (!text.trim()) return;
    
    setLoading(true);
    setError('');
    
    try {
      const data = await apiRequest('/writing/improve', {
        method: 'POST',
        body: JSON.stringify({ text, instruction }),
      });
      setResult(data);
    } catch (err: any) {
      setError(err.message || 'Metin iyileştirme sırasında hata oluştu.');
    } finally {
      setLoading(false);
    }
  };

  const handleSummarize = async () => {
    if (!text.trim()) return;
    
    setLoading(true);
    setError('');
    
    try {
      const data = await apiRequest('/writing/summarize', {
        method: 'POST',
        body: JSON.stringify({ text }),
      });
      setResult(data);
    } catch (err: any) {
      setError(err.message || 'Özetleme sırasında hata oluştu.');
    } finally {
      setLoading(false);
    }
  };

  const copyToClipboard = () => {
    if (result && result.improvedText) {
      navigator.clipboard.writeText(result.improvedText);
      alert('Metin kopyalandı!');
    }
  };

  return (
    <div className="space-y-6 max-w-6xl mx-auto flex flex-col h-full">
      <div>
        <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 flex items-center">
          <svg className="w-8 h-8 mr-3 text-purple-500" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" /></svg>
          Yazı Zekâsı & Asistan
        </h1>
        <p className="mt-2 text-slate-500 dark:text-slate-400">
          Kurumsal yazışmalarınızı mükemmelleştirin. Yazım hatalarını düzeltin, tonu ayarlayın veya uzun metinleri özetleyin.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 flex-1">
        
        {/* Input Section */}
        <div className="flex flex-col space-y-4">
          <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 flex-1 flex flex-col overflow-hidden">
            <div className="bg-slate-50 dark:bg-slate-800/50 px-4 py-3 border-b border-slate-200 dark:border-slate-800 flex justify-between items-center">
              <span className="font-semibold text-slate-700 dark:text-slate-300">Orijinal Metin</span>
              <span className="text-xs text-slate-500">{text.length} karakter</span>
            </div>
            <textarea
              className="flex-1 w-full p-5 bg-transparent border-none focus:ring-0 resize-none outline-none text-slate-700 dark:text-slate-300 placeholder-slate-400 min-h-[300px]"
              placeholder="Geliştirmek veya özetlemek istediğiniz metni buraya yazın..."
              value={text}
              onChange={(e) => setText(e.target.value)}
            ></textarea>
          </div>

          <div className="bg-white dark:bg-slate-900 rounded-2xl shadow-sm border border-slate-200 dark:border-slate-800 p-4">
            <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">
              Yapay Zeka Talimatı (Ton & Stil)
            </label>
            <input
              type="text"
              className="w-full px-4 py-2 rounded-lg border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-900 text-slate-900 dark:text-white focus:ring-2 focus:ring-purple-500 outline-none transition-shadow mb-4"
              value={instruction}
              onChange={(e) => setInstruction(e.target.value)}
              placeholder="Örn: Daha samimi ve ikna edici bir dil kullan."
            />
            <div className="flex gap-3">
              <button
                onClick={handleImprove}
                disabled={loading || text.length < 5}
                className="flex-1 py-2.5 bg-purple-600 hover:bg-purple-700 text-white rounded-xl font-medium shadow-md transition-all disabled:opacity-50 disabled:cursor-not-allowed flex justify-center items-center"
              >
                {loading ? 'İşleniyor...' : 'Ayarla ve Düzelt'}
              </button>
              <button
                onClick={handleSummarize}
                disabled={loading || text.length < 5}
                className="flex-1 py-2.5 bg-slate-800 hover:bg-slate-900 dark:bg-slate-700 dark:hover:bg-slate-600 text-white rounded-xl font-medium shadow-md transition-all disabled:opacity-50 disabled:cursor-not-allowed flex justify-center items-center"
              >
                Metni Özetle
              </button>
            </div>
          </div>
          
          {error && (
            <div className="p-4 rounded-xl bg-red-50 dark:bg-red-900/40 text-red-600 dark:text-red-400 border border-red-200 dark:border-red-800 text-sm">
              {error}
            </div>
          )}
        </div>

        {/* Output Section */}
        <div className="flex flex-col">
          <div className={`bg-white dark:bg-slate-900 rounded-2xl shadow-sm border ${result ? 'border-purple-300 dark:border-purple-700 border-2' : 'border-slate-200 dark:border-slate-800'} flex-1 flex flex-col overflow-hidden transition-all duration-300`}>
            <div className="bg-slate-50 dark:bg-slate-800/50 px-4 py-3 border-b border-slate-200 dark:border-slate-800 flex justify-between items-center">
              <span className="font-semibold text-purple-700 dark:text-purple-400 flex items-center">
                <svg className="w-4 h-4 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" /></svg>
                AI Çıktısı
              </span>
              {result && (
                <button onClick={copyToClipboard} className="text-xs flex items-center text-slate-500 hover:text-purple-600 dark:hover:text-purple-400 transition-colors">
                  <svg className="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" /></svg>
                  Kopyala
                </button>
              )}
            </div>
            
            <div className="p-5 flex-1 text-slate-800 dark:text-slate-200 leading-relaxed whitespace-pre-wrap overflow-auto min-h-[300px]">
              {result ? (
                result.improvedText
              ) : (
                <div className="h-full flex flex-col items-center justify-center text-slate-400 dark:text-slate-500">
                  <svg className="w-16 h-16 mb-4 opacity-50" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.343-5.657l-.707-.707m2.828 9.9a5 5 0 117.072 0l-.548.547A3.374 3.374 0 0014 18.469V19a2 2 0 11-4 0v-.531c0-.895-.356-1.754-.988-2.386l-.548-.547z" /></svg>
                  <p>Yapay zeka çıktısı burada görüntülenecek.</p>
                </div>
              )}
            </div>

            {result?.changesMade && result.changesMade.length > 0 && (
              <div className="bg-purple-50 dark:bg-purple-900/20 p-4 border-t border-purple-100 dark:border-purple-800/50">
                <h4 className="text-sm font-bold text-purple-800 dark:text-purple-300 mb-2">Yapılan Değişiklikler:</h4>
                <ul className="text-xs text-purple-700 dark:text-purple-400 space-y-1">
                  {result.changesMade.map((change: string, idx: number) => (
                    <li key={idx} className="flex">
                      <span className="mr-2">•</span>
                      <span>{change}</span>
                    </li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        </div>

      </div>
    </div>
  );
}
