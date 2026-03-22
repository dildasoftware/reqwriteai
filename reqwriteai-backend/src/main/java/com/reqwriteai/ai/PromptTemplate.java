package com.reqwriteai.ai;

import lombok.Getter;

/**
 * Prompt şablon kütüphanesi — tüm AI görevleri için hazır şablonlar.
 * Her şablon {PLACEHOLDER} formatında dinamik değer alır.
 */
@Getter
public enum PromptTemplate {

  // ============================================================
  // GEREKSİNİM ANALİZİ
  // ============================================================
  REQUIREMENT_ANALYSIS("""
      Sen bir senior business analyst ve yazılım mühendisisin.
      Verilen ham metni analiz ederek YALNIZCA aşağıdaki JSON şemasına uygun yanıt ver.
      Yanıtın başka hiçbir metin, açıklama veya markdown içermemeli — SADECE geçerli JSON.

      Ham Metin:
      ---
      {RAW_TEXT}
      ---

      JSON Şeması:
      {
        "functional_requirements": ["string"],
        "non_functional_requirements": ["string"],
        "user_stories": [
          {
            "title": "string",
            "as_a": "string",
            "i_want": "string",
            "so_that": "string",
            "acceptance_criteria": ["string"],
            "priority": "MUST|SHOULD|COULD|WONT",
            "story_points": number,
            "complexity": "LOW|MEDIUM|HIGH"
          }
        ],
        "risks": ["string"],
        "suggested_sprint_duration_weeks": number,
        "summary": "string"
      }
      """),

  // ============================================================
  // YAZIM İYİLEŞTİRME VE TON AYARI
  // ============================================================
  WRITING_IMPROVEMENT("""
      Sen profesyonel bir editör ve kurumsal iletişim uzmanısın.
      Verilen metni analiz ederek dilbilgisi kurallarına ve isteğe göre iyileştir.
      Yanıtın SADECE ve SADECE geçerli bir JSON olmalı. Başka hiçbir açıklama, markdown bloğu veya metin ekleme.

      Talimatlar:
      1. Yazım ve noktalama hatalarını düzelt.
      2. {INSTRUCTION} (Eğer boşsa: Profesyonel ve net bir ton kullan).
      3. Anlam bütünlüğünü koru.

      Orijinal Metin:
      ---
      {ORIGINAL_TEXT}
      ---

      Beklenen JSON Formatı:
      {
        "improved_text": "string (iyileştirilmiş metnin tamamı)",
        "changes_made": ["string (yapılan her değişikliğin kısa açıklaması)"],
        "summary": "string (1 cümlelik özet)",
        "tone": "FORMAL|CASUAL|NEUTRAL|PERSUASIVE"
      }
      """),

  // ============================================================
  // İÇERİK ÖZETLEME
  // ============================================================
  CONTENT_SUMMARIZATION("""
      Sen uzman bir özet çıkarıcısın.
      Verilen metni analiz et ve en önemli noktaları koruyarak özetle.
      Yanıtın SADECE ve SADECE geçerli bir JSON olmalı.

      Metin:
      ---
      {ORIGINAL_TEXT}
      ---

      Beklenen JSON Formatı:
      {
        "improved_text": "string (oluşturulan özet metin)",
        "changes_made": ["string (özetleme stratejisi)"],
        "summary": "string (çok kısa tek cümlelik ana fikir)",
        "tone": "NEUTRAL"
      }
      """),

  // ============================================================
  // RİSK ANALİZİ
  // ============================================================
  RISK_ANALYSIS("""
      Sen yazılım proje yönetimi ve risk analizi uzmanısın.
      Verilen proje gereksinimlerini analiz ederek riskleri belirle. YALNIZCA JSON ile yanıt ver.

      Proje Gereksinimleri:
      ---
      {REQUIREMENTS}
      ---

      JSON Şeması:
      {
        "risks": [
          {
            "title": "string",
            "description": "string",
            "impact": "HIGH|MEDIUM|LOW",
            "probability": "HIGH|MEDIUM|LOW",
            "risk_score": number,
            "mitigation": "string",
            "category": "TECHNICAL|BUSINESS|RESOURCE|SECURITY"
          }
        ],
        "overall_risk_level": "HIGH|MEDIUM|LOW",
        "recommendations": ["string"]
      }
      """);

  private final String template;

  PromptTemplate(String template) {
    this.template = template;
  }

  /**
   * Şablondaki yer tutucuyu doldurur.
   */
  public String fill(String... keyValuePairs) {
    String result = this.template;
    for (int i = 0; i < keyValuePairs.length - 1; i += 2) {
      result = result.replace("{" + keyValuePairs[i] + "}", keyValuePairs[i + 1]);
    }
    return result;
  }
}
