"use client";

import { usePathname } from 'next/navigation';

export default function Navbar() {
  const pathname = usePathname();

  const getPageTitle = () => {
    switch(pathname) {
      case '/': return 'Genel Bakış';
      case '/analysis': return 'Gereksinim Analizi';
      case '/writing': return 'Yazı Zekâsı';
      case '/risk': return 'Risk Planlama Paneli';
      case '/sprint': return 'Sprint Yönetimi';
      case '/settings': return 'Sistem Ayarları';
      default: return 'Genel Bakış';
    }
  };

  return (
    <header className="h-16 flex items-center justify-between px-6 border-b border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-950/50 backdrop-blur-sm sticky top-0 z-10 transition-colors">
      <div className="flex items-center space-x-4">
        <h2 className="text-xl font-semibold text-slate-800 dark:text-slate-100">{getPageTitle()}</h2>
      </div>
      <div className="flex items-center space-x-4">
        <button className="p-2 rounded-full text-slate-500 hover:bg-slate-100 dark:text-slate-400 dark:hover:bg-slate-800 transition-colors">
          <span className="sr-only">Bildirimler</span>
          <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" /></svg>
        </button>
        <div className="w-10 h-10 rounded-full bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center text-white font-bold shadow-md cursor-pointer hover:shadow-lg transition-shadow">
          HP
        </div>
      </div>
    </header>
  );
}
