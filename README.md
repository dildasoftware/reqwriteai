# ReqWriteAI - Enterprise AI-Powered Requirement & Writing Intelligence Platform

![Project Status](https://img.shields.io/badge/Status-Production_Ready-success)
![Frontend](https://img.shields.io/badge/Frontend-Next.js_15-black)
![Backend](https://img.shields.io/badge/Backend-Spring_Boot_3-green)
![AI Engine](https://img.shields.io/badge/AI_Engine-Google_Gemini-blue)

ReqWriteAI, yazılım projelerindeki gereksinim analizi, risk yönetimi ve sprint planlaması süreçlerini otomatikleştiren, **Google Gemini** ve **Ollama** yapay zeka modelleriyle entegre çalışan kurumsal bir zekâ platformudur.

## 🚀 Temel Özellikler (Modüller)

*   🧠 **Gereksinim Analizi (Requirement Analysis):** Ham toplantı notlarınızı saniyeler içinde detaylı User Story'lere, fonksiyonel ve fonksiyonel olmayan gereksinimlere çevirir.
*   ✍️ **Yazı Zekâsı (Writing Intelligence):** Şirket içi e-postalarınızı, dökümanlarınızı "Profesyonel", "Akademik" veya "Samimi" tonlarda yeniden yazdırır ve düzeltir.
*   🎯 **Risk Planlama (Risk Dashboard):** Oluşturduğunuz potansiyel projelere ait riskleri, etki ve olasılık seviyelerine göre otomatik listeler ve çözüm (mitigation) önerileri sunar.
*   ⏱️ **Sprint Yönetimi:** Projeleriniz altına sprintler ekleyip süreçleri (Planning, Active, Completed) uçtan uca takip etmenizi sağlar.

---

## 🛠️ Mimari ve Teknolojiler

*   **Frontend:** Next.js 15, React 19, Tailwind CSS v4, TypeScript
*   **Backend:** Java 21, Spring Boot 3, Spring Security (JWT), PostgreSQL
*   **AI Entegrasyonu:** `ModelAbstractionLayer` mimarisiyle Google Gemini (Cloud) ve Ollama (Local) desteği

---

## ⚙️ Kurulum (Kurumsal ve Bireysel)

Projeyi kendi bilgisayarınızda çalıştırmak için aşağıdaki adımları sırayla izleyin.

### 1. Veritabanı ve Backend Kurulumu
PostgreSQL veritabanında `reqwriteai_db` adında bir veritabanı oluşturun ve `application.yml` içindeki bilgileri güncelleyin.
```bash
cd reqwriteai-backend
./mvnw clean install
./mvnw spring-boot:run
```

### 2. Frontend Kurulumu (Next.js)
```bash
cd reqwriteai-frontend
# Gerekli bağlılıkları yükleyin (pnpm önerilir)
npx pnpm install
# Sunucuyu başlatın
npx pnpm dev
```
Uygulamaya **http://localhost:3000** adresinden erişebilirsiniz. Standart bir Spring Boot Backend ise **8080** portunda çalışmaktadır.

---

## 🐳 Docker ile Tek Tıkla Kurulum
Projenin kök dizininde bulunan `docker-compose.yml` dosyası aracılığıyla hiçbir bağımlılık kurmadan sistemi ayağa kaldırabilirsiniz.
```bash
docker-compose up -d --build
```
> Bu komut ile Next.js frontend, Spring Boot backend ve PostgreSQL veritabanı otomatik olarak birbiriyle entegre şekilde ayağa kalkacaktır.
