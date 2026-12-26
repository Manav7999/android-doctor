// Interactive Phone Mockup
const tabButtons = document.querySelectorAll('.nav-tab');
const bodies = {
  scan: document.getElementById('mockScan'),
  apps: document.getElementById('mockApps'),
  apks: document.getElementById('mockApks'),
  tests: document.getElementById('mockTests')
};
const subs = {
  scan: 'Real-time Device Diagnostics',
  apps: 'Manage Apps & Known Bloatware',
  apks: 'APK Compatibility & Cleanup',
  tests: 'Hardware Tests & Sensors'
};
const actions = { scan: 'Scan', apps: 'Refresh', apks: 'Rescan', tests: 'Reload' };
const mockSub = document.getElementById('mockSub');
const mockActionBtn = document.getElementById('mockActionBtn');
let currentMockTab = 'scan';

function openMockTab(tab) {
  currentMockTab = tab;
  Object.keys(bodies).forEach(k => bodies[k].classList.toggle('active', k === tab));
  tabButtons.forEach(b => b.classList.toggle('active', b.dataset.tab === tab));
  mockSub.textContent = subs[tab];
  mockActionBtn.textContent = actions[tab];
}

tabButtons.forEach(btn => btn.addEventListener('click', () => openMockTab(btn.dataset.tab)));
document.querySelectorAll('[data-jump]').forEach(btn => {
  btn.addEventListener('click', () => openMockTab(btn.dataset.jump));
});

// Animated Scan demo
mockActionBtn.addEventListener('click', () => {
  if (currentMockTab !== 'scan') return;
  const scoreEl = document.getElementById('mockScore');
  const ringEl = document.getElementById('mockRing');
  const noteEl = document.getElementById('mockNote');
  const ramEl = document.getElementById('mockRam');
  let val = 42;
  const target = Math.floor(78 + Math.random() * 14);
  noteEl.textContent = 'Scanning RAM, storage, APKs...';
  const timer = setInterval(() => {
    val += 4;
    if (val >= target) {
      val = target;
      clearInterval(timer);
      noteEl.textContent = 'Scan complete! ' + (target > 86 ? '1 minor tip' : '2 issues found');
      ramEl.textContent = Math.floor(380 + Math.random() * 180) + ' MB / 3G';
    }
    scoreEl.textContent = val;
    const c = val >= 80 ? '#e8e8e8' : '#ffa726';
    scoreEl.style.color = c;
    ringEl.style.borderColor = c;
  }, 35);
});

// Mock Apps filter
const appsData = {
  user: [
    { name: 'WhatsApp', pkg: 'com.whatsapp', badge: 'USER APP', cls: 'ok-txt' },
    { name: 'Brave Browser', pkg: 'com.brave.browser', badge: 'USER APP', cls: 'ok-txt' },
    { name: 'Android Doctor', pkg: 'com.androiddoctor.app', badge: 'USER APP', cls: 'ok-txt' }
  ],
  bloat: [
    { name: 'Avast Offerwall', pkg: 'com.coloros.avastofferwall', badge: 'KNOWN BLOATWARE', cls: 'warn-txt' },
    { name: 'CleanMaster SDK', pkg: 'com.cleanmaster.sdk', badge: 'KNOWN BLOATWARE', cls: 'warn-txt' },
    { name: 'MTK Logger', pkg: 'com.mediatek.mtklogger', badge: 'TELEMETRY / LOG', cls: 'warn-txt' }
  ]
};
function renderApps(filter) {
  const list = document.getElementById('mockAppsList');
  list.innerHTML = appsData[filter].map(a => `
    <div class="mock-card">
      <div class="apk-title">${a.name}</div>
      <div class="apk-meta">${a.pkg}</div>
      <div class="apk-badge ${a.cls}">${a.badge}</div>
    </div>
  `).join('');
}
renderApps('user');
document.querySelectorAll('[data-appfilter]').forEach(chip => {
  chip.addEventListener('click', () => {
    document.querySelectorAll('[data-appfilter]').forEach(c => c.classList.remove('active'));
    chip.classList.add('active');
    renderApps(chip.dataset.appfilter);
  });
});

// Mock APK Details
const mockApkDetail = document.getElementById('mockApkDetail');
if (mockApkDetail) {
  mockApkDetail.addEventListener('click', () => {
    alert('ColorOS / Old Installer Bug: Is APK ka icon LayerDrawable hai, isliye older Oppo F1s installers bina error dikhaye band ho jate hain.');
  });
}

// Mock Hardware & real 165Hz Web Audio tone preview
const mockToast = document.getElementById('mockToast');
let audioCtx = null;
let cleanerOsc = null;
let cleanerTimer = null;

function playTone(freq, ms, vol = 0.08) {
  try {
    audioCtx = audioCtx || new (window.AudioContext || window.webkitAudioContext)();
    const osc = audioCtx.createOscillator();
    const gain = audioCtx.createGain();
    osc.type = 'sine';
    osc.frequency.value = freq;
    gain.gain.value = vol;
    osc.connect(gain);
    gain.connect(audioCtx.destination);
    osc.start();
    setTimeout(() => { osc.stop(); }, ms);
  } catch (e) {}
}

document.getElementById('mockVibBtn').addEventListener('click', () => {
  if (navigator.vibrate) navigator.vibrate(250);
  mockToast.textContent = 'Vibration test triggered!';
});
document.getElementById('mockBeepBtn').addEventListener('click', () => {
  playTone(880, 220, 0.08);
  mockToast.textContent = 'Playing speaker test beep...';
});
document.getElementById('mockCleanBtn').addEventListener('click', function () {
  if (cleanerOsc) {
    cleanerOsc.stop();
    cleanerOsc = null;
    clearInterval(cleanerTimer);
    this.textContent = 'Speaker Dust / Water Cleaner (165Hz)';
    mockToast.textContent = 'Stopped.';
    return;
  }
  try {
    audioCtx = audioCtx || new (window.AudioContext || window.webkitAudioContext)();
    cleanerOsc = audioCtx.createOscillator();
    const gain = audioCtx.createGain();
    cleanerOsc.type = 'sine';
    cleanerOsc.frequency.value = 165;
    gain.gain.value = 0.14;
    cleanerOsc.connect(gain);
    gain.connect(audioCtx.destination);
    cleanerOsc.start();
    let left = 5;
    this.textContent = `Cleaning... ${left}s (Tap to stop)`;
    mockToast.textContent = 'Playing 165Hz acoustic preview!';
    cleanerTimer = setInterval(() => {
      left--;
      if (left <= 0) {
        clearInterval(cleanerTimer);
        if (cleanerOsc) { cleanerOsc.stop(); cleanerOsc = null; }
        this.textContent = 'Speaker Dust / Water Cleaner (165Hz)';
        mockToast.textContent = 'Preview finished! Full 10s cleaner in the APK.';
      } else {
        this.textContent = `Cleaning... ${left}s (Tap to stop)`;
      }
    }, 1000);
  } catch (e) {
    mockToast.textContent = 'Audio preview blocked by browser.';
  }
});

// Interactive Fix Finder (i18n-aware)
window.activeProblemKey = 'speaker';

window.updateProblemView = function (key) {
  window.activeProblemKey = key;
  const probs = window.getActiveProblems ? window.getActiveProblems() : null;
  if (!probs || !probs[key]) return;
  const p = probs[key];
  document.getElementById('probTitle').textContent = p.title;
  document.getElementById('probDesc').textContent = p.desc;
  document.getElementById('probSteps').innerHTML = p.steps.map(s => `<span>${s}</span>`).join('');
};

document.querySelectorAll('.prob-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.prob-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    window.updateProblemView(btn.dataset.prob);
  });
});

// Language Switcher init
const langSelect = document.getElementById('langSelect');
if (langSelect && window.applyLanguage) {
  let saved = 'hinglish';
  try { saved = localStorage.getItem('ad_lang') || 'hinglish'; } catch (e) {}
  window.applyLanguage(saved);
  langSelect.addEventListener('change', () => window.applyLanguage(langSelect.value));
}

// Auto-hide navbar on scroll down + Back-to-Top button
const navbar = document.getElementById('navbar');
const backToTop = document.getElementById('backToTop');
let lastScrollY = window.scrollY;

window.addEventListener('scroll', () => {
  const y = window.scrollY;
  if (y > 80 && y > lastScrollY) {
    navbar.classList.add('nav-hidden');
  } else {
    navbar.classList.remove('nav-hidden');
  }
  backToTop.classList.toggle('show', y > 260);
  lastScrollY = y;
}, { passive: true });

backToTop.addEventListener('click', () => {
  window.scrollTo({ top: 0, behavior: 'smooth' });
});

// Heartbeat page loader dismiss
const pageLoader = document.getElementById('pageLoader');
if (pageLoader) {
  const hideLoader = () => pageLoader.classList.add('done');
  const start = Date.now();
  window.addEventListener('load', () => {
    const elapsed = Date.now() - start;
    const wait = Math.max(0, 1250 - elapsed);
    setTimeout(hideLoader, wait);
  });
  // Safety fallback so loader never stays stuck
  setTimeout(hideLoader, 3000);
}
