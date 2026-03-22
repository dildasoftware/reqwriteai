import Link from 'next/link';

export default function Home() {
  return (
    <div className="space-y-6">
      {/* Welcome Section */}
      <section className="bg-gradient-to-br from-blue-600 to-indigo-700 rounded-3xl p-8 text-white shadow-xl relative overflow-hidden">
        <div className="relative z-10 max-w-2xl">
          <h1 className="text-4xl font-extrabold mb-4 tracking-tight">Hoş Geldiniz, <span className="text-blue-200">Kullanıcı</span></h1>
          <p className="text-lg text-blue-100 mb-8 max-w-xl leading-relaxed">
            ReqWriteAI ile projelerinizin gereksinimlerini saniyeler içinde analiz edin, kurumsal dökümanlarınızı yapay zeka ile mükemmelleştirin.
          </p>
          <div className="flex gap-4">
            <Link href="/analysis" className="bg-white text-blue-700 hover:bg-blue-50 px-6 py-3 rounded-xl font-bold transition-all shadow-md hover:shadow-lg flex items-center">
              Yeni Analiz Başlat
              <svg className="w-5 h-5 ml-2" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M14 5l7 7m0 0l-7 7m7-7H3" /></svg>
            </Link>
          </div>
        </div>
        
        {/* Decorative elements */}
        <div className="absolute top-0 right-0 -mt-16 -mr-16 w-80 h-80 bg-white opacity-10 rounded-full blur-3xl"></div>
        <div className="absolute bottom-0 right-32 -mb-20 w-64 h-64 bg-indigo-400 opacity-20 rounded-full blur-2xl"></div>
      </section>

      {/* Stats Section */}
      <section className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-6 shadow-sm hover:shadow-md transition-shadow">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-slate-500 dark:text-slate-400 font-medium tracking-wide text-sm uppercase">Toplam Analiz</h3>
            <span className="p-2 bg-blue-100 dark:bg-blue-900/40 text-blue-600 dark:text-blue-400 rounded-lg">
              <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" /></svg>
            </span>
          </div>
          <div className="text-3xl font-bold text-slate-800 dark:text-slate-100">24</div>
          <p className="text-sm text-emerald-500 mt-2 font-medium flex items-center">
            <svg className="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 7h8m0 0v8m0-8l-8 8-4-4-6 6" /></svg>
            Son 7 günde +3
          </p>
        </div>

        <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-6 shadow-sm hover:shadow-md transition-shadow">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-slate-500 dark:text-slate-400 font-medium tracking-wide text-sm uppercase">Üretilen User Story</h3>
            <span className="p-2 bg-purple-100 dark:bg-purple-900/40 text-purple-600 dark:text-purple-400 rounded-lg">
              <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10" /></svg>
            </span>
          </div>
          <div className="text-3xl font-bold text-slate-800 dark:text-slate-100">186</div>
          <p className="text-sm text-slate-500 dark:text-slate-400 mt-2 font-medium">12 farklı proje için</p>
        </div>

        <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-6 shadow-sm hover:shadow-md transition-shadow">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-slate-500 dark:text-slate-400 font-medium tracking-wide text-sm uppercase">Aktif Model</h3>
            <span className="p-2 bg-emerald-100 dark:bg-emerald-900/40 text-emerald-600 dark:text-emerald-400 rounded-lg">
              <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" /></svg>
            </span>
          </div>
          <div className="text-xl font-bold text-slate-800 dark:text-slate-100 mt-1">Gemini 1.5 Flash</div>
          <p className="text-sm text-emerald-500 mt-2 font-medium flex items-center">
            <span className="w-2 h-2 rounded-full bg-emerald-500 mr-2 animate-pulse"></span>
            Bağlantı Başarılı
          </p>
        </div>
      </section>
      
      {/* Quick Actions / Info */}
      <section className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div className="bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-800 rounded-2xl p-6">
          <h3 className="text-lg font-bold text-slate-800 dark:text-slate-100 mb-4">Son İşlemler</h3>
          <div className="space-y-4">
            <div className="flex items-start space-x-3 pb-3 border-b border-slate-100 dark:border-slate-800">
              <div className="mt-1 w-2 h-2 rounded-full bg-blue-500"></div>
              <div>
                <p className="text-sm font-medium text-slate-700 dark:text-slate-200">E-Ticaret Sepet Modülü Analizi</p>
                <p className="text-xs text-slate-500 mt-1">2 saat önce</p>
              </div>
            </div>
            <div className="flex items-start space-x-3 pb-3 border-b border-slate-100 dark:border-slate-800">
              <div className="mt-1 w-2 h-2 rounded-full bg-purple-500"></div>
              <div>
                <p className="text-sm font-medium text-slate-700 dark:text-slate-200">Yönetim Raporu Yazım Düzenlemesi</p>
                <p className="text-xs text-slate-500 mt-1">Dün</p>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
