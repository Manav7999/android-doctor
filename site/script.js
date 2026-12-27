// Auto-rotating real screenshot carousel inside phone frame (Home page)
const shotCarousel = document.getElementById('shotCarousel');
const shotDotsWrap = document.getElementById('shotDots');
const shotLabel = document.getElementById('shotLabel');
if (shotCarousel && shotDotsWrap) {
  const slides = Array.from(shotCarousel.querySelectorAll('.shot-slide'));
  let currentIdx = 0;
  let slideTimer = null;

  slides.forEach((slide, i) => {
    const dot = document.createElement('button');
    dot.type = 'button';
    dot.className = 'shot-dot' + (i === 0 ? ' active' : '');
    dot.setAttribute('aria-label', slide.dataset.label || `Slide ${i + 1}`);
    dot.addEventListener('click', () => {
      showSlide(i);
      restartTimer();
    });
    shotDotsWrap.appendChild(dot);
  });

  const dots = Array.from(shotDotsWrap.querySelectorAll('.shot-dot'));

  function showSlide(idx) {
    currentIdx = (idx + slides.length) % slides.length;
    slides.forEach((s, i) => s.classList.toggle('active', i === currentIdx));
    dots.forEach((d, i) => d.classList.toggle('active', i === currentIdx));
    if (shotLabel) {
      shotLabel.textContent = `${slides[currentIdx].dataset.label} • Android Doctor v7.6`;
    }
  }

  function startTimer() {
    if (slideTimer) clearInterval(slideTimer);
    slideTimer = setInterval(() => showSlide(currentIdx + 1), 2800);
  }

  function restartTimer() {
    startTimer();
  }

  shotCarousel.addEventListener('mouseenter', () => {
    if (slideTimer) { clearInterval(slideTimer); slideTimer = null; }
  });
  shotCarousel.addEventListener('mouseleave', startTimer);

  startTimer();
}

// Mobile Hamburger Menu
const menuToggle = document.getElementById('menuToggle');
const navMenu = document.getElementById('navMenu');
if (menuToggle && navMenu) {
  menuToggle.addEventListener('click', () => {
    const isOpen = navMenu.classList.toggle('open');
    menuToggle.classList.toggle('open', isOpen);
    menuToggle.setAttribute('aria-expanded', isOpen ? 'true' : 'false');
  });
  navMenu.querySelectorAll('a').forEach(link => {
    link.addEventListener('click', () => {
      navMenu.classList.remove('open');
      menuToggle.classList.remove('open');
      menuToggle.setAttribute('aria-expanded', 'false');
    });
  });
}

// Interactive Phone Mockup (Home page only)
const tabButtons = document.querySelectorAll('.nav-tab');
const mockScan = document.getElementById('mockScan');
if (mockScan && tabButtons.length) {
  const bodies = {
    scan: mockScan,
    apps: document.getElementById('mockApps'),
    apks: document.getElementById('mockApks'),
    tests: document.getElementById('mockTests')
  };
  const subs = {
    scan: 'Device Diagnostics',
    apps: 'Manage Apps & Bloatware',
    apks: 'APK Compatibility & Cleanup',
    tests: 'Hardware Tests & Shield'
  };
  const actions = { scan: 'Scan', apps: 'Refresh', apks: 'Rescan', tests: 'Reload' };
  const mockSub = document.getElementById('mockSub');
  const mockActionBtn = document.getElementById('mockActionBtn');
  let currentMockTab = 'scan';

  function openMockTab(tab) {
    currentMockTab = tab;
    Object.keys(bodies).forEach(k => {
      if (bodies[k]) bodies[k].classList.toggle('active', k === tab);
    });
    tabButtons.forEach(b => b.classList.toggle('active', b.dataset.tab === tab));
    if (mockSub) mockSub.textContent = subs[tab];
    if (mockActionBtn) mockActionBtn.textContent = actions[tab];
  }

  tabButtons.forEach(btn => btn.addEventListener('click', () => openMockTab(btn.dataset.tab)));
  document.querySelectorAll('[data-jump]').forEach(btn => {
    btn.addEventListener('click', () => openMockTab(btn.dataset.jump));
  });

  if (mockActionBtn) {
    mockActionBtn.addEventListener('click', () => {
      if (currentMockTab !== 'scan') return;
      const scoreEl = document.getElementById('mockScore');
      const ringEl = document.getElementById('mockRing');
      const noteEl = document.getElementById('mockNote');
      const ramEl = document.getElementById('mockRam');
      let val = 48;
      const target = Math.floor(82 + Math.random() * 14);
      noteEl.textContent = 'Scanning RAM, storage, APKs...';
      const timer = setInterval(() => {
        val += 4;
        if (val >= target) {
          val = target;
          clearInterval(timer);
          noteEl.textContent = 'Scan complete! ' + (target > 90 ? '1 minor tip' : '2 issues found');
          ramEl.textContent = Math.floor(380 + Math.random() * 180) + ' MB / 3G';
        }
        scoreEl.textContent = val;
        const c = val >= 80 ? '#4caf50' : '#ffa726';
        scoreEl.style.color = c;
        ringEl.style.borderColor = c;
      }, 35);
    });
  }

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
  const renderApps = (filter) => {
    const list = document.getElementById('mockAppsList');
    if (!list) return;
    list.innerHTML = appsData[filter].map(a => `
      <div class="mock-card">
        <div class="apk-title">${a.name}</div>
        <div class="apk-meta">${a.pkg}</div>
        <div class="apk-badge ${a.cls}">${a.badge}</div>
      </div>
    `).join('');
  };
  renderApps('user');
  document.querySelectorAll('[data-appfilter]').forEach(chip => {
    chip.addEventListener('click', () => {
      document.querySelectorAll('[data-appfilter]').forEach(c => c.classList.remove('active'));
      chip.classList.add('active');
      renderApps(chip.dataset.appfilter);
    });
  });

  const mockApkDetail = document.getElementById('mockApkDetail');
  if (mockApkDetail) {
    mockApkDetail.addEventListener('click', () => {
      alert('ColorOS / Old Installer Bug: Is APK ka icon LayerDrawable hai, isliye older Oppo F1s installers bina error dikhaye band ho jate hain.');
    });
  }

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

  const vibBtn = document.getElementById('mockVibBtn');
  if (vibBtn) vibBtn.addEventListener('click', () => {
    if (navigator.vibrate) navigator.vibrate(250);
    if (mockToast) mockToast.textContent = 'Vibration test triggered!';
  });
  const beepBtn = document.getElementById('mockBeepBtn');
  if (beepBtn) beepBtn.addEventListener('click', () => {
    playTone(880, 220, 0.08);
    if (mockToast) mockToast.textContent = 'Playing speaker test beep...';
  });
  const cleanBtn = document.getElementById('mockCleanBtn');
  if (cleanBtn) cleanBtn.addEventListener('click', function () {
    if (cleanerOsc) {
      cleanerOsc.stop();
      cleanerOsc = null;
      clearInterval(cleanerTimer);
      this.textContent = 'Speaker Cleaner (165Hz)';
      if (mockToast) mockToast.textContent = 'Stopped.';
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
      if (mockToast) mockToast.textContent = 'Playing 165Hz acoustic preview!';
      cleanerTimer = setInterval(() => {
        left--;
        if (left <= 0) {
          clearInterval(cleanerTimer);
          if (cleanerOsc) { cleanerOsc.stop(); cleanerOsc = null; }
          this.textContent = 'Speaker Cleaner (165Hz)';
          if (mockToast) mockToast.textContent = 'Preview finished! Full 10s cleaner in the APK.';
        } else {
          this.textContent = `Cleaning... ${left}s (Tap to stop)`;
        }
      }, 1000);
    } catch (e) {
      if (mockToast) mockToast.textContent = 'Audio preview blocked by browser.';
    }
  });
}

// Interactive Fix Finder (Fix Finder page)
window.activeProblemKey = 'speaker';
window.updateProblemView = function (key) {
  window.activeProblemKey = key;
  const titleEl = document.getElementById('probTitle');
  const descEl = document.getElementById('probDesc');
  const stepsEl = document.getElementById('probSteps');
  if (!titleEl || !descEl || !stepsEl) return;
  const probs = window.getActiveProblems ? window.getActiveProblems() : null;
  if (!probs || !probs[key]) return;
  const p = probs[key];
  titleEl.textContent = p.title;
  descEl.textContent = p.desc;
  stepsEl.innerHTML = p.steps.map(s => `<span>${s}</span>`).join('');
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
  langSelect.addEventListener('change', () => {
    window.applyLanguage(langSelect.value);
    if (navMenu && menuToggle) {
      navMenu.classList.remove('open');
      menuToggle.classList.remove('open');
      menuToggle.setAttribute('aria-expanded', 'false');
    }
  });
}

// Auto-hide navbar on scroll down + Back-to-Top button
const navbar = document.getElementById('navbar');
const backToTop = document.getElementById('backToTop');
let lastScrollY = window.scrollY;

if (navbar && backToTop) {
  window.addEventListener('scroll', () => {
    const y = window.scrollY;
    if (navMenu && navMenu.classList.contains('open')) return;
    if (y > 80 && y > lastScrollY) {
      navbar.classList.add('nav-hidden');
    } else {
      navbar.classList.remove('nav-hidden');
    }
    backToTop.classList.toggle('show', y > 240);
    lastScrollY = y;
  }, { passive: true });

  backToTop.addEventListener('click', () => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  });
}

// Heartbeat page loader dismiss (Home page)
const pageLoader = document.getElementById('pageLoader');
if (pageLoader) {
  const hideLoader = () => pageLoader.classList.add('done');
  const start = Date.now();
  window.addEventListener('load', () => {
    const elapsed = Date.now() - start;
    const wait = Math.max(0, 1250 - elapsed);
    setTimeout(hideLoader, wait);
  });
  setTimeout(hideLoader, 3000);
}

// Latest Version Pill & Release Popup (Home page)
const versionPill = document.getElementById('versionPill');
const verModal = document.getElementById('verModal');
const verClose = document.getElementById('verClose');
if (versionPill && verModal) {
  const openModal = () => {
    verModal.classList.add('open');
    verModal.setAttribute('aria-hidden', 'false');
  };
  const closeModal = () => {
    verModal.classList.remove('open');
    verModal.setAttribute('aria-hidden', 'true');
  };
  versionPill.addEventListener('click', openModal);
  if (verClose) verClose.addEventListener('click', closeModal);
  verModal.addEventListener('click', (e) => {
    if (e.target === verModal) closeModal();
  });
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && verModal.classList.contains('open')) closeModal();
  });
}
