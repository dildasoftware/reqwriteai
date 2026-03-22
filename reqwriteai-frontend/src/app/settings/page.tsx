"use client";

import { useState } from "react";

export default function SettingsPage() {
  const [engine, setEngine] = useState("gemini");
  const [tone, setTone] = useState("professional");
  const [theme, setTheme] = useState("system");
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);

  const handleSave = () => {
    setSaving(true);
    // Simulate save delay
    setTimeout(() => {
      setSaving(false);
      setSaved(true);
      setTimeout(() => setSaved(false), 3000);
    }, 800);
  };

  return (
    <div className="max-w-4xl mx-auto pb-10">
      <div className="mb-8">
        <h1 className="text-3xl font-extrabold text-slate-900 dark:text-white flex items-center">
          <svg className="w-8 h-8 mr-3 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z" /><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
          Sistem Ayarları
        </h1>
        <p className="text-slate-500 mt-2">Platform tercihlerini, yapay zeka entegrasyonlarını ve görünüm ayarlarını yönetin.</p>
      </div>

      <div className="space-y-6">
        {/* AI Engine Settings */}
        <section className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-800/50">
            <h2 className="text-lg font-bold text-slate-800 dark:text-white">Yapay Zeka Motoru Tercihleri</h2>
          </div>
          <div className="p-6 space-y-5">
            <div>
              <label className="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
                Aktif Yapay Zeka Servisi
              </label>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <button
                  onClick={() => setEngine("gemini")}
                  className={`flex flex-col p-4 rounded-xl border-2 text-left transition-all ${
                    engine === "gemini" 
                      ? "border-blue-600 bg-blue-50 dark:bg-blue-900/20" 
                      : "border-slate-200 dark:border-slate-700 hover:border-blue-300"
                  }`}
                >
                  <div className="flex justify-between items-center w-full mb-2">
                    <span className="font-bold text-slate-800 dark:text-white">Google Gemini</span>
                    {engine === "gemini" && <span className="w-4 h-4 rounded-full bg-blue-600 flex items-center justify-center shrink-0"><span className="w-1.5 h-1.5 rounded-full bg-white"></span></span>}
                  </div>
                  <span className="text-sm text-slate-500">Bulut tabanlı, yüksek hız ve doğruluk. Standart projeler için önerilir.</span>
                </button>
                <button
                  onClick={() => setEngine("ollama")}
                  className={`flex flex-col p-4 rounded-xl border-2 text-left transition-all ${
                    engine === "ollama" 
                      ? "border-emerald-600 bg-emerald-50 dark:bg-emerald-900/20" 
                      : "border-slate-200 dark:border-slate-700 hover:border-emerald-300"
                  }`}
                >
                  <div className="flex justify-between items-center w-full mb-2">
                    <span className="font-bold text-slate-800 dark:text-white">Ollama (Local LLM)</span>
                    {engine === "ollama" && <span className="w-4 h-4 rounded-full bg-emerald-600 flex items-center justify-center shrink-0"><span className="w-1.5 h-1.5 rounded-full bg-white"></span></span>}
                  </div>
                  <span className="text-sm text-slate-500">Tamamen çevrimdışı ve gizlilik odaklı kullanım. Yüksek RAM gerektirir.</span>
                </button>
              </div>
            </div>

            {engine === "gemini" && (
              <div className="animate-fade-in-up">
                <label className="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-1">
                  Gemini API Key
                </label>
                <input
                  type="password"
                  placeholder="AIzaSyA-XXXXXXXXXXXXXXXXXXXX"
                  className="w-full px-4 py-3 bg-slate-50 dark:bg-slate-800 border-slate-200 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-blue-500 transition-shadow outline-none border"
                />
                <p className="text-xs text-slate-500 mt-2">API key backend tarafında güvenle saklanır, istemci tarafında gösterilmez.</p>
              </div>
            )}
          </div>
        </section>

        {/* Writing Intelligence Defaults */}
        <section className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-800/50">
            <h2 className="text-lg font-bold text-slate-800 dark:text-white">Kişiselleştirme: Yazı Zekâsı</h2>
          </div>
          <div className="p-6">
            <label className="block text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
              Varsayılan Çıktı Tonu
            </label>
            <select
              value={tone}
              onChange={(e) => setTone(e.target.value)}
              className="w-full px-4 py-3 bg-slate-50 dark:bg-slate-800 border-slate-200 dark:border-slate-700 rounded-xl focus:ring-2 focus:ring-blue-500 transition-shadow outline-none border appearance-none"
            >
              <option value="professional">Kurumsal & Profesyonel (Önerilen)</option>
              <option value="friendly">Samimi & İkna Edici</option>
              <option value="academic">Akademik & Objektif</option>
              <option value="concise">Kısa ve Yalnızca Özet</option>
            </select>
          </div>
        </section>

        {/* Global Settings */}
        <section className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-200 dark:border-slate-800 bg-slate-50 dark:bg-slate-800/50">
            <h2 className="text-lg font-bold text-slate-800 dark:text-white">Arayüz Tercihleri</h2>
          </div>
          <div className="p-6 space-y-4">
            <div className="flex items-center justify-between">
              <div>
                <p className="font-semibold text-slate-800 dark:text-slate-200">Koyu Tema (Dark Mode)</p>
                <p className="text-sm text-slate-500">Gözünüzü yormayan arayüz.</p>
              </div>
              <select
                value={theme}
                onChange={(e) => setTheme(e.target.value)}
                className="bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 rounded-lg px-3 py-2 text-sm ml-4"
              >
                <option value="system">Sistem Varsayılanı</option>
                <option value="light">Açık Tema</option>
                <option value="dark">Koyu Tema</option>
              </select>
            </div>
          </div>
        </section>

        {/* Save Controls */}
        <div className="flex justify-end pt-4">
          <div className="flex items-center gap-4">
            {saved && (
              <span className="text-emerald-500 font-medium flex items-center animate-fade-in-up">
                <svg className="w-5 h-5 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" /></svg>
                Ayarlar kaydedildi!
              </span>
            )}
            <button
              onClick={handleSave}
              disabled={saving}
              className={`px-8 py-3 rounded-xl font-bold flex items-center transition-all shadow-md ${
                saving 
                  ? 'bg-slate-300 text-slate-500 cursor-not-allowed' 
                  : 'bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 text-white hover:shadow-lg'
              }`}
            >
              {saving ? (
                <>
                  <svg className="animate-spin -ml-1 mr-3 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle><path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
                  Kaydediliyor...
                </>
              ) : (
                'Değişiklikleri Kaydet'
              )}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
