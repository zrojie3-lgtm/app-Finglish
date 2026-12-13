# -*- coding: utf-8 -*-
import webview

HTML_CONTENT = r"""<!DOCTYPE html>
<html lang="fa" dir="rtl">
<head>
  <meta charset="UTF-8">
  <title>فینگلیش</title>
  <link href="https://cdn.jsdelivr.net/gh/rastikerdar/vazirmatn@v33.003/Vazirmatn-font-face.css" rel="stylesheet">
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Vazirmatn', Tahoma, sans-serif; }
    body {
      background: #0f1318;
      color: #e5e7eb;
      height: 100vh;
      display: flex;
      flex-direction: column;
      padding: 16px;
      gap: 12px;
      user-select: none;
    }
    header { font-size: 18px; font-weight: 600; color: #f3f4f6; }
    .card {
      position: relative;
      flex: 1;
      background: #151a21;
      border: 1px solid #262d38;
      border-radius: 16px;
      display: flex;
      flex-direction: column;
      overflow: hidden;
    }
    textarea {
      width: 100%;
      height: 100%;
      background: transparent;
      border: none;
      color: #f9fafb;
      font-size: 16px;
      line-height: 1.7;
      padding: 16px 16px 46px 16px;
      resize: none;
      outline: none;
      user-select: text;
    }
    #output { direction: ltr; text-align: left; color: #e2e8f0; }
    .error-text { color: #f87171 !important; }
    .card-actions {
      position: absolute;
      bottom: 10px;
      left: 12px;
      display: flex;
      gap: 8px;
    }
    .icon-btn {
      background: transparent;
      border: none;
      color: #9ca3af;
      cursor: pointer;
      padding: 6px 10px;
      border-radius: 8px;
      font-size: 13px;
    }
    .icon-btn:hover { background: #1f2630; color: #f3f4f6; }
    #convertBtn {
      background: #2dd4bf;
      color: #052e2b;
      border: none;
      border-radius: 14px;
      padding: 14px;
      font-size: 15px;
      font-weight: 700;
      cursor: pointer;
    }
    #convertBtn:hover { opacity: 0.92; }
    #convertBtn:disabled { opacity: 0.55; cursor: not-allowed; }
  </style>
</head>
<body>
  <header>فینگلیش</header>
  <div class="card">
    <textarea id="input" placeholder="متن فارسی را بنویسید... (Enter برای تبدیل)"></textarea>
    <div class="card-actions">
      <button class="icon-btn" onclick="clearAll()">✕ پاک کردن</button>
    </div>
  </div>
  <button id="convertBtn" onclick="convert()">تبدیل به فینگلیش</button>
  <div class="card">
    <textarea id="output" readonly placeholder="..."></textarea>
    <div class="card-actions">
      <button class="icon-btn" id="copyBtn" onclick="copyText()">کپی</button>
    </div>
  </div>
  <script>
    const WORKER_URL = "https://snowy-union-9903.mirzaeimmd6.workers.dev/v1beta/models/gemini-3.5-flash-lite:generateContent";
    const inputEl = document.getElementById('input');
    const outputEl = document.getElementById('output');
    const btn = document.getElementById('convertBtn');

    inputEl.addEventListener('keydown', (e) => {
      if (e.key === 'Enter' && !e.shiftKey) {
        e.preventDefault();
        convert();
      }
    });

    async function convert() {
      const text = inputEl.value.trim();
      if (!text) return;
      btn.disabled = true;
      btn.innerText = 'در حال تبدیل...';
      outputEl.classList.remove('error-text');
      try {
        const res = await fetch(WORKER_URL, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            systemInstruction: {
              parts: [{
                text: "You are a strict Persian-to-Finglish (Pinglish) transliterator. Convert Persian to natural readable Finglish (e.g. 'خسته نباشید' -> 'Khaste nabashid'). If input is another language, mentally translate to spoken Persian first, then output ONLY Finglish. Preserve line breaks and punctuation. Output ONLY the final Finglish text."
              }]
            },
            contents: [{ parts: [{ text }] }]
          })
        });
        const data = await res.json();
        if (!res.ok) {
          throw new Error(data?.error?.message || 'خطا از سمت سرور');
        }
        outputEl.value = data?.candidates?.[0]?.content?.parts?.[0]?.text?.trim() || '';
      } catch (err) {
        outputEl.classList.add('error-text');
        outputEl.value = 'خطا: ' + err.message;
      } finally {
        btn.disabled = false;
        btn.innerText = 'تبدیل به فینگلیش';
      }
    }

    function clearAll() {
      inputEl.value = '';
      outputEl.value = '';
      outputEl.classList.remove('error-text');
      inputEl.focus();
    }

    function copyText() {
      if (!outputEl.value) return;
      navigator.clipboard.writeText(outputEl.value);
      const copyBtn = document.getElementById('copyBtn');
      copyBtn.innerText = 'کپی شد';
      setTimeout(() => copyBtn.innerText = 'کپی', 1500);
    }
  </script>
</body>
</html>
"""

if __name__ == '__main__':
    webview.create_window('فینگلیش', html=HTML_CONTENT, width=460, height=700)
    webview.start()
