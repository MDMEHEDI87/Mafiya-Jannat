(() => {
  'use strict';

  const STORAGE_KEY = 'mafiya_possibility_choice';
  const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  // =========================================================================
  // 1. EXACT 10-SCENE STORY DATA
  // =========================================================================
  const SCENES = [
    {
      number: 1,
      eyebrow: null,
      headline: 'Some Beginnings Are Unexpected.',
      body: ['Sometimes, a simple conversation can make you curious about what might come next.'],
      revealName: 'Mafiya Jannat',
      revealSubtitle: 'A Little Something From My Heart',
      button: 'Begin This Little Journey',
      spacer: 'tall',
      halo: { top: '22%', left: '50%', opacity: 0.9 },
    },
    {
      number: 2,
      eyebrow: 'Chapter II · A New Beginning',
      headline: 'Every Story Starts Somewhere.',
      body: [
        'We only started talking recently.',
        'Yet, I found myself wanting to know a little more about you.',
        'Sometimes, an unexpected beginning is worth exploring.',
      ],
      button: 'Continue',
      wisps: true,
      spacer: 'normal',
      halo: { top: '16%', left: '76%', opacity: 0.78 },
    },
    {
      number: 3,
      eyebrow: 'Chapter III · A Little Curiosity',
      headline: 'Curiosity Can Be Beautiful.',
      body: [
        "I don't know everything about you, and I won't pretend that I do.",
        'But I would genuinely like to discover the person behind the conversations.',
        'Your thoughts, your dreams, your interests, and the little things that make you unique.',
      ],
      button: "There's More",
      spacer: 'normal',
      halo: { top: '18%', left: '26%', opacity: 0.8 },
    },
    {
      number: 4,
      eyebrow: 'Chapter IV · Getting To Know You',
      headline: 'Not Rushing. Just Discovering.',
      body: [
        'I believe meaningful connections take time.',
        'There is so much more to learn about someone than what a few conversations can reveal.',
        'I would rather take the time to know you genuinely than rush into something without understanding it.',
      ],
      button: 'Keep Going',
      spacer: 'tall',
      halo: { top: '15%', left: '72%', opacity: 0.85 },
    },
    {
      number: 5,
      eyebrow: 'Chapter V · A Thought',
      headline: 'Something About This Beginning Caught My Attention.',
      body: [
        'I know we have only recently started talking.',
        'But I felt like being honest about my interest rather than keeping it to myself.',
        'I would like the opportunity to know you better.',
      ],
      button: 'Continue',
      spacer: 'tall',
      halo: { top: '21%', left: '50%', opacity: 0.96 },
    },
    {
      number: 6,
      eyebrow: 'Chapter VI · Beyond Today',
      headline: 'What If Something Meaningful Begins Here?',
      body: [
        'I am not talking about rushing into promises.',
        'I am talking about two people getting to know each other, understanding each other, and discovering whether they could build something genuine.',
        'Something that could grow naturally with time.',
      ],
      button: 'One More Thought',
      spacer: 'normal',
      halo: { top: '52%', left: '50%', opacity: 0.82 },
    },
    {
      number: 7,
      eyebrow: 'Chapter VII · A Possibility',
      headline: 'Somewhere Beyond Ordinary Conversations...',
      body: [
        'I sometimes wonder whether a connection that starts so simply could eventually become something truly meaningful.',
        'Perhaps something deeper than friendship.',
        'Perhaps, one day, a partnership built on trust, respect, understanding, and mutual care.',
        'But that possibility should belong to both of us, not just me.',
      ],
      button: 'Continue',
      spacer: 'tall',
      halo: { top: '18%', left: '50%', opacity: 0.86 },
    },
    {
      number: 8,
      eyebrow: 'Chapter VIII · Just Honesty',
      headline: 'Your Feelings Matter.',
      body: [
        "Mafiya, I don't expect you to feel the same way just because I am sharing mine.",
        'I respect your comfort, your boundaries, and your choices.',
        'You are free to say yes, no, or that you would rather take your time.',
        'I would prefer an honest answer over an answer given out of pressure.',
      ],
      button: 'One Question Remains',
      spacer: 'normal',
      halo: { top: '20%', left: '34%', opacity: 0.68 },
    },
    {
      number: 9,
      eyebrow: 'MAFIYA JANNAT',
      headline: 'Can I Ask You Something?',
      body: [
        "I don't want to rush into labels or promises.",
        'But I would love to explore the possibility of building something meaningful with you.',
        'Something based on trust, respect, friendship, understanding, and genuine care.',
        "And if life allows us to grow together, perhaps one day we could become each other's lifelong partner.",
      ],
      question: 'Would You Like to Explore That Possibility With Me?',
      choices: [
        { key: 'yes', label: "YES, LET'S EXPLORE IT", prominent: true },
        { key: 'no', label: "I DON'T FEEL THE SAME", prominent: false },
        { key: 'more_time', label: "I'D LIKE MORE TIME", prominent: false },
      ],
      spacer: 'compact',
      halo: { top: '18%', left: '50%', opacity: 1.0 },
    },
  ];

  const ENDINGS = {
    yes: {
      title: 'A BEAUTIFUL BEGINNING',
      body: [
        'Thank you for being open to this possibility, Mafiya.',
        "Let's take our time, understand each other, and let something meaningful grow naturally.",
        'No rushing. No unrealistic promises.',
        'Just two people discovering what they could become together.',
      ],
      signature: 'With warmth,\nMehedi Hasan',
      shareText:
        "Hi Mehedi, I went through your little journey. I'd like to explore this possibility with you, slowly and thoughtfully.",
      prominentShare: true,
      halo: { top: '20%', left: '50%', opacity: 1.0 },
    },
    no: {
      title: 'THANK YOU FOR YOUR HONESTY',
      body: [
        'I respect how you feel, Mafiya.',
        'Thank you for taking the time to read what I wanted to share.',
        'I genuinely wish you happiness and good things ahead.',
        'Take care.',
      ],
      signature: 'Mehedi Hasan',
      shareText:
        "Hi Mehedi, thank you for sharing your thoughts so respectfully. I don't feel the same way, and I appreciate your honesty.",
      prominentShare: false,
      halo: { top: '20%', left: '50%', opacity: 0.56 },
    },
    more_time: {
      title: "THERE'S NO RUSH",
      body: [
        'Take the time you need, Mafiya.',
        'I appreciate your honesty.',
        'Getting to know each other should never feel like a deadline or an obligation.',
        "Let's allow things to unfold naturally.",
      ],
      signature: 'Mehedi Hasan',
      shareText:
        "Hi Mehedi, thank you for something so thoughtful. I'd like a little more time to get to know each other naturally, with no rush.",
      prominentShare: false,
      halo: { top: '20%', left: '50%', opacity: 0.78 },
    },
  };

  // =========================================================================
  // 2. INLINE SVG JASMINE FLOWER SYSTEM
  // =========================================================================
  function jasmineBlossomMarkup(cx, cy, radius, rotation = 0, opacity = 0.95, withLeaves = true, animClass = 'jasmine-sway') {
    const uid = `jb_${Math.round(cx)}_${Math.round(cy)}_${Math.round(radius)}`;
    const leaves = withLeaves
      ? `
        <g opacity="${(opacity * 0.78).toFixed(2)}">
          ${leafMarkup(cx, cy, radius * 1.12, radius * 0.34, -140 + rotation * 0.35)}
          ${leafMarkup(cx, cy, radius * 1.12, radius * 0.34, -38 + rotation * 0.35)}
          ${leafMarkup(cx, cy, radius * 0.95, radius * 0.30, 92 + rotation * 0.35)}
        </g>`
      : '';

    let petals = '';
    const pw = radius * 0.42;
    const pl = radius;
    for (let i = 0; i < 5; i += 1) {
      const ang = rotation + i * 72;
      petals += `
        <g transform="rotate(${ang} ${cx} ${cy})">
          <path
            d="M ${cx} ${cy} C ${cx - pw * 0.78} ${cy - pl * 0.32}, ${cx - pw * 0.68} ${cy - pl * 0.78}, ${cx} ${cy - pl} C ${cx + pw * 0.68} ${cy - pl * 0.78}, ${cx + pw * 0.78} ${cy - pl * 0.32}, ${cx} ${cy} Z"
            fill="url(#${uid}_petal)"
            stroke="rgba(117,175,255,0.22)"
            stroke-width="0.9"
          />
          <line
            x1="${cx}" y1="${cy - pl * 0.18}"
            x2="${cx}" y2="${cy - pl * 0.66}"
            stroke="rgba(117,175,255,0.24)"
            stroke-width="0.9"
            stroke-linecap="round"
          />
        </g>`;
    }

    const cr = radius * 0.21;
    return `
      <g class="${animClass}" opacity="${opacity}">
        <defs>
          <radialGradient id="${uid}_aura" cx="50%" cy="50%" r="50%">
            <stop offset="0%" stop-color="#75AFFF" stop-opacity="0.34" />
            <stop offset="55%" stop-color="#E8EDF5" stop-opacity="0.12" />
            <stop offset="100%" stop-color="#75AFFF" stop-opacity="0" />
          </radialGradient>
          <linearGradient id="${uid}_petal" x1="0%" y1="0%" x2="0%" y2="100%">
            <stop offset="0%" stop-color="#F8F7F0" />
            <stop offset="65%" stop-color="#E8EDF5" />
            <stop offset="100%" stop-color="#C7CEDB" stop-opacity="0.72" />
          </linearGradient>
          <radialGradient id="${uid}_pearl" cx="38%" cy="35%" r="65%">
            <stop offset="0%" stop-color="#F8F7F0" />
            <stop offset="55%" stop-color="#F4EBD9" />
            <stop offset="85%" stop-color="#E8EDF5" />
            <stop offset="100%" stop-color="#75AFFF" stop-opacity="0.45" />
          </radialGradient>
        </defs>
        <circle cx="${cx}" cy="${cy}" r="${radius * 1.8}" fill="url(#${uid}_aura)" />
        ${leaves}
        ${petals}
        <circle cx="${cx}" cy="${cy}" r="${cr * 1.2}" fill="url(#${uid}_pearl)" />
        <circle cx="${cx - cr * 0.28}" cy="${cy - cr * 0.28}" r="${cr * 0.34}" fill="#F8F7F0" opacity="0.9" />
      </g>`;
  }

  function leafMarkup(cx, cy, len, width, angle) {
    return `
      <g transform="rotate(${angle} ${cx} ${cy})">
        <path
          d="M ${cx} ${cy} C ${cx + len * 0.28} ${cy - width}, ${cx + len * 0.72} ${cy - width * 0.78}, ${cx + len} ${cy} C ${cx + len * 0.72} ${cy + width * 0.78}, ${cx + len * 0.28} ${cy + width}, ${cx} ${cy} Z"
          fill="#18383E"
          stroke="#2D595C"
          stroke-width="0.7"
        />
        <line x1="${cx}" y1="${cy}" x2="${cx + len * 0.85}" y2="${cy}" stroke="#2D595C" stroke-width="0.9" stroke-linecap="round" opacity="0.7" />
      </g>`;
  }

  function jasmineBudMarkup(cx, cy, size, angle) {
    return `
      <g transform="rotate(${angle} ${cx} ${cy})" opacity="0.9">
        ${leafMarkup(cx, cy, size * 0.88, size * 0.24, -26)}
        <path
          d="M ${cx} ${cy} C ${cx - size * 0.26} ${cy - size * 0.38}, ${cx - size * 0.15} ${cy - size * 0.85}, ${cx} ${cy - size} C ${cx + size * 0.15} ${cy - size * 0.85}, ${cx + size * 0.26} ${cy - size * 0.38}, ${cx} ${cy} Z"
          fill="#F8F7F0"
          stroke="rgba(117,175,255,0.25)"
          stroke-width="0.8"
        />
      </g>`;
  }

  let petalSvgCounter = 0;

  function singlePetalSvgMarkup(width = 14, height = 22, opacity = 0.8) {
    petalSvgCounter += 1;
    const gradId = `spGrad_${petalSvgCounter}`;
    return `
      <svg width="${width}" height="${height}" viewBox="0 0 20 32" aria-hidden="true">
        <defs>
          <linearGradient id="${gradId}" x1="0%" y1="0%" x2="0%" y2="100%">
            <stop offset="0%" stop-color="#F8F7F0" stop-opacity="${opacity}" />
            <stop offset="65%" stop-color="#E8EDF5" stop-opacity="${(opacity * 0.92).toFixed(2)}" />
            <stop offset="100%" stop-color="#C7CEDB" stop-opacity="${(opacity * 0.55).toFixed(2)}" />
          </linearGradient>
        </defs>
        <path d="M10,30 C2,20 3,9 10,2 C17,9 18,20 10,30 Z" fill="url(#${gradId})" />
      </svg>`;
  }

  function renderSceneBotanicalStage(sceneNum, choice) {
    const stage = document.getElementById('scene-botanical-stage');
    if (!stage) return;

    let inner = '';
    if (sceneNum === 1) {
      inner = jasmineBlossomMarkup(215, 168, 54, 0, 0.96, true, 'jasmine-bloom-enter');
    } else if (sceneNum === 2) {
      inner = `
        <path d="M55,155 C140,85 280,220 375,145" fill="none" stroke="rgba(117,175,255,0.28)" stroke-width="1.6" stroke-linecap="round" />
        ${jasmineBlossomMarkup(78, 138, 28, -14, 0.86, true)}
        ${jasmineBlossomMarkup(354, 174, 24, 22, 0.82, true)}
      `;
    } else if (sceneNum === 3) {
      inner = `
        <path d="M-15,210 C125,115 275,235 445,105" fill="none" stroke="rgba(169,169,203,0.28)" stroke-width="2" stroke-linecap="round" />
        ${jasmineBlossomMarkup(334, 148, 34, 18, 0.9, true)}
      `;
    } else if (sceneNum === 4) {
      inner = `
        <path d="M-12,34 C105,92 62,195 162,238" fill="none" stroke="#1C3C42" stroke-width="2.4" stroke-linecap="round" />
        <path d="M442,56 C322,108 362,196 274,230" fill="none" stroke="#1C3C42" stroke-width="2.4" stroke-linecap="round" />
        ${jasmineBlossomMarkup(56, 86, 22, -10, 0.9, true)}
        ${jasmineBlossomMarkup(106, 168, 24, 16, 0.92, true)}
        ${jasmineBudMarkup(152, 228, 24, 34)}
        ${jasmineBlossomMarkup(366, 102, 22, 20, 0.9, true)}
        ${jasmineBlossomMarkup(314, 186, 20, -18, 0.88, true)}
      `;
    } else if (sceneNum === 5) {
      inner = `
        <circle cx="215" cy="162" r="120" fill="rgba(232,237,245,0.06)" />
        ${jasmineBlossomMarkup(215, 162, 50, 4, 0.98, true)}
      `;
    } else if (sceneNum === 6) {
      inner = `
        <line x1="0" y1="620" x2="430" y2="620" stroke="rgba(117,175,255,0.34)" stroke-width="1.6" />
        ${jasmineBlossomMarkup(215, 142, 34, -12, 0.88, true)}
      `;
    } else if (sceneNum === 7) {
      inner = `
        <path d="M0,196 C70,44 155,44 215,82 C275,44 360,44 430,196" fill="none" stroke="#1C3C42" stroke-width="2.6" stroke-linecap="round" />
        ${jasmineBlossomMarkup(62, 120, 22, -18, 0.9, true)}
        ${jasmineBlossomMarkup(142, 76, 24, 10, 0.92, true)}
        ${jasmineBlossomMarkup(215, 84, 28, 0, 0.96, true)}
        ${jasmineBlossomMarkup(288, 76, 24, -10, 0.92, true)}
        ${jasmineBlossomMarkup(368, 120, 22, 18, 0.9, true)}
      `;
    } else if (sceneNum === 8) {
      inner = `
        ${jasmineBlossomMarkup(110, 148, 30, -16, 0.8, true)}
        ${jasmineBudMarkup(318, 134, 28, 22)}
      `;
    } else if (sceneNum === 9) {
      inner = `
        <path d="M-10,64 C95,28 152,96 215,86 C278,96 335,28 440,64" fill="none" stroke="#1C3C42" stroke-width="2.8" stroke-linecap="round" />
        ${jasmineBlossomMarkup(64, 62, 24, -20, 0.9, true)}
        ${jasmineBlossomMarkup(138, 80, 26, 14, 0.92, true)}
        ${jasmineBlossomMarkup(215, 96, 40, 0, 0.98, true)}
        ${jasmineBlossomMarkup(292, 80, 26, -14, 0.92, true)}
        ${jasmineBlossomMarkup(366, 62, 24, 20, 0.9, true)}
      `;
    } else if (sceneNum === 10) {
      if (choice === 'yes') {
        inner = `
          ${jasmineBlossomMarkup(215, 148, 46, 0, 0.98, true)}
          ${jasmineBlossomMarkup(116, 174, 24, -26, 0.88, true)}
          ${jasmineBlossomMarkup(314, 174, 24, 26, 0.88, true)}
        `;
      } else if (choice === 'no') {
        inner = jasmineBlossomMarkup(215, 150, 30, -8, 0.76, true);
      } else {
        inner = `
          ${jasmineBlossomMarkup(215, 148, 36, 0, 0.92, true)}
          ${jasmineBlossomMarkup(122, 176, 22, -20, 0.82, true)}
          ${jasmineBlossomMarkup(308, 176, 22, 20, 0.82, true)}
        `;
      }
    }

    stage.innerHTML = `<svg class="botanical-svg" viewBox="0 0 430 820" preserveAspectRatio="xMidYMin slice">${inner}</svg>`;
  }

  // =========================================================================
  // 3. THREE-LAYER JASMINE PETAL ENGINE
  // =========================================================================
  function initJasminePetalEngine() {
    if (prefersReducedMotion) return;

    const layers = [
      { id: 'petal-layer-distant', count: 8, wRange: [7, 10], opRange: [0.16, 0.30], durRange: [16, 23] },
      { id: 'petal-layer-mid', count: 9, wRange: [11, 15], opRange: [0.40, 0.62], durRange: [11, 16] },
      { id: 'petal-layer-fore', count: 6, wRange: [16, 21], opRange: [0.65, 0.86], durRange: [8, 12] },
    ];

    layers.forEach((layer) => {
      const container = document.getElementById(layer.id);
      if (!container) return;
      container.innerHTML = '';

      for (let i = 0; i < layer.count; i += 1) {
        const el = document.createElement('div');
        el.className = 'falling-petal';
        const w = rand(layer.wRange[0], layer.wRange[1]);
        const h = w * 1.58;
        const opacity = rand(layer.opRange[0], layer.opRange[1]);
        const duration = rand(layer.durRange[0], layer.durRange[1]);
        const delay = -rand(0, duration);
        const startX = rand(-4, 102);
        const sway = (Math.random() > 0.5 ? 1 : -1) * rand(16, 48);
        const rotStart = rand(0, 360);
        const rotEnd = rotStart + (Math.random() > 0.5 ? 1 : -1) * rand(120, 280);

        el.style.setProperty('--x-start', `${startX.toFixed(1)}%`);
        el.style.setProperty('--sway', `${sway.toFixed(1)}px`);
        el.style.setProperty('--rot-start', `${rotStart.toFixed(0)}deg`);
        el.style.setProperty('--rot-end', `${rotEnd.toFixed(0)}deg`);
        el.style.setProperty('--duration', `${duration.toFixed(2)}s`);
        el.style.setProperty('--delay', `${delay.toFixed(2)}s`);
        el.style.setProperty('--petal-opacity', opacity.toFixed(2));
        el.innerHTML = singlePetalSvgMarkup(w, h, 1);

        container.appendChild(el);
      }
    });
  }

  // =========================================================================
  // 4. ATMOSPHERIC PARTICLE & LIGHT ENGINE
  // =========================================================================
  class ParticleEngine {
    constructor(canvas) {
      this.canvas = canvas;
      this.ctx = canvas.getContext('2d');
      this.particles = [];
      this.rafId = null;
      this.isRunning = false;
      this.lastTime = 0;
      this.resize();
      this.seedParticles();
    }

    resize() {
      const rect = this.canvas.getBoundingClientRect();
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      this.width = Math.max(rect.width, 320);
      this.height = Math.max(rect.height, 480);
      this.canvas.width = Math.floor(this.width * dpr);
      this.canvas.height = Math.floor(this.height * dpr);
      this.ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    }

    seedParticles() {
      const cores = navigator.hardwareConcurrency || 4;
      const total = cores <= 2 ? 28 : 44;
      this.particles = [];
      for (let i = 0; i < total; i += 1) {
        const kind = i < total * 0.32 ? 'silver' : i < total * 0.60 ? 'blue' : i < total * 0.84 ? 'star' : 'bokeh';
        this.particles.push({
          kind,
          x: Math.random() * this.width,
          y: Math.random() * this.height,
          r: kind === 'bokeh' ? rand(14, 34) : kind === 'blue' ? rand(2.2, 4.4) : rand(1.1, 2.5),
          vy: kind === 'star' ? 0 : -rand(6, 18),
          vxPhase: rand(0, Math.PI * 2),
          vxAmp: rand(5, 16),
          alpha: kind === 'bokeh' ? rand(0.05, 0.11) : rand(0.28, 0.72),
          twinkleSpeed: rand(0.9, 2.2),
        });
      }
    }

    start() {
      if (prefersReducedMotion || this.isRunning) return;
      this.isRunning = true;
      this.lastTime = performance.now();
      const tick = (now) => {
        if (!this.isRunning) return;
        const dt = Math.min((now - this.lastTime) / 1000, 0.06);
        this.lastTime = now;
        this.draw(dt, now / 1000);
        this.rafId = requestAnimationFrame(tick);
      };
      this.rafId = requestAnimationFrame(tick);
    }

    pause() {
      this.isRunning = false;
      if (this.rafId !== null) {
        cancelAnimationFrame(this.rafId);
        this.rafId = null;
      }
    }

    drawStaticFrame() {
      this.draw(0, 0);
    }

    draw(dt, tSec) {
      const ctx = this.ctx;
      ctx.clearRect(0, 0, this.width, this.height);

      for (let i = 0; i < this.particles.length; i += 1) {
        const p = this.particles[i];
        p.y += p.vy * dt;
        if (p.y < -40) p.y = this.height + 40;
        const x = p.x + Math.sin(tSec * 0.65 + p.vxPhase) * p.vxAmp;
        const twinkle = 0.65 + 0.35 * Math.sin(tSec * p.twinkleSpeed + p.vxPhase);

        if (p.kind === 'silver') {
          ctx.fillStyle = `rgba(199, 206, 219, ${(p.alpha * twinkle).toFixed(3)})`;
          ctx.beginPath();
          ctx.arc(x, p.y, p.r, 0, Math.PI * 2);
          ctx.fill();
        } else if (p.kind === 'star') {
          ctx.fillStyle = `rgba(248, 247, 240, ${(p.alpha * twinkle).toFixed(3)})`;
          ctx.beginPath();
          ctx.arc(x, p.y, p.r, 0, Math.PI * 2);
          ctx.fill();
        } else if (p.kind === 'blue') {
          const grad = ctx.createRadialGradient(x, p.y, 0, x, p.y, p.r * 3.2);
          grad.addColorStop(0, `rgba(232, 237, 245, ${(p.alpha * twinkle).toFixed(3)})`);
          grad.addColorStop(0.45, `rgba(117, 175, 255, ${(p.alpha * 0.55 * twinkle).toFixed(3)})`);
          grad.addColorStop(1, 'rgba(117, 175, 255, 0)');
          ctx.fillStyle = grad;
          ctx.beginPath();
          ctx.arc(x, p.y, p.r * 3.2, 0, Math.PI * 2);
          ctx.fill();
        } else {
          const grad = ctx.createRadialGradient(x, p.y, 0, x, p.y, p.r);
          grad.addColorStop(0, `rgba(117, 175, 255, ${p.alpha.toFixed(3)})`);
          grad.addColorStop(0.6, `rgba(169, 169, 203, ${(p.alpha * 0.4).toFixed(3)})`);
          grad.addColorStop(1, 'rgba(117, 175, 255, 0)');
          ctx.fillStyle = grad;
          ctx.beginPath();
          ctx.arc(x, p.y, p.r, 0, Math.PI * 2);
          ctx.fill();
        }
      }
    }
  }

  // =========================================================================
  // 5. WEB AUDIO API SOUND MANAGER (OFF BY DEFAULT)
  // =========================================================================
  class SoundManager {
    constructor() {
      this.ctx = null;
      this.enabled = false;
      this.ambientNodes = null;
    }

    ensureContext() {
      if (!this.ctx) {
        const AudioCtx = window.AudioContext || window.webkitAudioContext;
        if (!AudioCtx) return null;
        this.ctx = new AudioCtx();
      }
      if (this.ctx.state === 'suspended') {
        this.ctx.resume().catch(() => {});
      }
      return this.ctx;
    }

    toggle() {
      this.enabled = !this.enabled;
      if (this.enabled) {
        this.ensureContext();
        this.startAmbient();
        this.playTap();
      } else {
        this.stopAmbient();
      }
      return this.enabled;
    }

    onVisibilityChange(hidden) {
      if (!this.ctx) return;
      if (hidden) {
        this.ctx.suspend().catch(() => {});
      } else if (this.enabled) {
        this.ctx.resume().catch(() => {});
      }
    }

    startAmbient() {
      if (!this.enabled || this.ambientNodes) return;
      const ctx = this.ensureContext();
      if (!ctx) return;

      const masterGain = ctx.createGain();
      masterGain.gain.setValueAtTime(0.0001, ctx.currentTime);
      masterGain.gain.exponentialRampToValueAtTime(0.032, ctx.currentTime + 2.2);

      const filter = ctx.createBiquadFilter();
      filter.type = 'lowpass';
      filter.frequency.value = 520;

      masterGain.connect(ctx.destination);
      filter.connect(masterGain);

      // Soft midnight D-major9 chord pad
      const oscs = [146.83, 220.0, 329.63, 369.99].map((freq) => {
        const osc = ctx.createOscillator();
        osc.type = 'sine';
        osc.frequency.value = freq;
        const g = ctx.createGain();
        g.gain.value = 0.25;
        osc.connect(g);
        g.connect(filter);
        osc.start();
        return osc;
      });

      this.ambientNodes = { oscs, masterGain };
    }

    stopAmbient() {
      if (!this.ambientNodes || !this.ctx) return;
      const { oscs, masterGain } = this.ambientNodes;
      const now = this.ctx.currentTime;
      masterGain.gain.cancelScheduledValues(now);
      masterGain.gain.setValueAtTime(Math.max(masterGain.gain.value, 0.0001), now);
      masterGain.gain.exponentialRampToValueAtTime(0.0001, now + 0.25);
      setTimeout(() => {
        oscs.forEach((o) => {
          try { o.stop(); o.disconnect(); } catch (_) {}
        });
      }, 280);
      this.ambientNodes = null;
    }

    playSequence(notes, volume = 0.08, decay = 0.7) {
      if (!this.enabled || document.hidden) return;
      const ctx = this.ensureContext();
      if (!ctx) return;
      const now = ctx.currentTime;

      notes.forEach(([freq, offset]) => {
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();
        osc.type = 'sine';
        osc.frequency.setValueAtTime(freq, now + offset);
        gain.gain.setValueAtTime(0.0001, now + offset);
        gain.gain.exponentialRampToValueAtTime(volume, now + offset + 0.018);
        gain.gain.exponentialRampToValueAtTime(0.0001, now + offset + decay);
        osc.connect(gain);
        gain.connect(ctx.destination);
        osc.start(now + offset);
        osc.stop(now + offset + decay + 0.05);
      });
    }

    playTap() {
      this.playSequence([[587.33, 0]], 0.06, 0.18);
    }

    playSparkle() {
      this.playSequence([[1046.5, 0], [1318.51, 0.05]], 0.04, 0.25);
    }

    playTransitionChime() {
      this.playSequence([[523.25, 0], [659.25, 0.09], [783.99, 0.18]], 0.065, 0.6);
    }

    playQuestionReveal() {
      this.playSequence(
        [[440.0, 0], [554.37, 0.14], [659.25, 0.28], [880.0, 0.44]],
        0.075,
        1.1,
      );
    }

    playEndingChime(choice) {
      if (choice === 'yes') {
        this.playSequence(
          [[523.25, 0], [659.25, 0.14], [783.99, 0.28], [987.77, 0.44], [1046.5, 0.62]],
          0.08,
          1.35,
        );
      } else if (choice === 'no') {
        this.playSequence([[392.0, 0], [440.0, 0.20], [493.88, 0.42]], 0.065, 1.1);
      } else {
        this.playSequence([[440.0, 0], [523.25, 0.18], [659.25, 0.36]], 0.07, 1.15);
      }
    }
  }

  // =========================================================================
  // 6. TOUCH INTERACTION SYSTEM
  // =========================================================================
  function spawnTouchBurst(clientX, clientY, soundManager) {
    const layer = document.getElementById('touch-effects-layer');
    if (!layer) return;

    const rect = layer.getBoundingClientRect();
    const x = clientX - rect.left;
    const y = clientY - rect.top;

    if (navigator.vibrate) {
      navigator.vibrate(8);
    }
    soundManager.playSparkle();

    const fragment = document.createDocumentFragment();

    const ring = document.createElement('div');
    ring.className = 'touch-ripple-ring';
    ring.style.left = `${x}px`;
    ring.style.top = `${y}px`;
    fragment.appendChild(ring);

    const nodesToClean = [ring];

    for (let i = 0; i < 6; i += 1) {
      const petal = document.createElement('div');
      petal.className = 'touch-burst-petal';
      const angle = (i * 60 + rand(-12, 12)) * (Math.PI / 180);
      const dist = rand(36, 68);
      petal.style.left = `${x}px`;
      petal.style.top = `${y}px`;
      petal.style.setProperty('--dx', `${(Math.cos(angle) * dist).toFixed(1)}px`);
      petal.style.setProperty('--dy', `${(Math.sin(angle) * dist + 10).toFixed(1)}px`);
      petal.style.setProperty('--rot', `${Math.round((angle * 180) / Math.PI + 90)}deg`);
      petal.innerHTML = singlePetalSvgMarkup(10, 15, 0.88);
      fragment.appendChild(petal);
      nodesToClean.push(petal);
    }

    for (let s = 0; s < 7; s += 1) {
      const spark = document.createElement('div');
      spark.className = 'touch-burst-spark';
      const angle = (s * 51 + rand(-15, 15)) * (Math.PI / 180);
      const dist = rand(28, 76);
      spark.style.left = `${x}px`;
      spark.style.top = `${y}px`;
      spark.style.setProperty('--dx', `${(Math.cos(angle) * dist).toFixed(1)}px`);
      spark.style.setProperty('--dy', `${(Math.sin(angle) * dist).toFixed(1)}px`);
      fragment.appendChild(spark);
      nodesToClean.push(spark);
    }

    layer.appendChild(fragment);
    setTimeout(() => {
      nodesToClean.forEach((n) => n.remove());
    }, 1100);
  }

  // =========================================================================
  // 7. SCENE MANAGER & UI RENDERER
  // =========================================================================
  const arrowIconSvg = `
    <svg class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      <line x1="5" y1="12" x2="19" y2="12" />
      <polyline points="12 5 19 12 12 19" />
    </svg>`;

  const shareIconSvg = `
    <svg class="btn-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      <circle cx="18" cy="5" r="3" />
      <circle cx="6" cy="12" r="3" />
      <circle cx="18" cy="19" r="3" />
      <line x1="8.59" y1="13.51" x2="15.42" y2="17.49" />
      <line x1="15.41" y1="6.51" x2="8.59" y2="10.49" />
    </svg>`;

  const sparkleSvg = `
    <svg class="divider-sparkle" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
      <path d="M12 2L14.2 9.8L22 12L14.2 14.2L12 22L9.8 14.2L2 12L9.8 9.8L12 2Z" />
    </svg>`;

  function readSavedChoice() {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      return saved && ENDINGS[saved] ? saved : null;
    } catch (_) {
      return null;
    }
  }

  function persistChoice(choice) {
    try {
      localStorage.setItem(STORAGE_KEY, choice);
    } catch (_) {}
  }

  function updateAtmosphere(haloConfig, sceneNumber) {
    const halo = document.getElementById('moonlight-halo');
    const rays = document.getElementById('light-rays');
    if (halo && haloConfig) {
      halo.style.top = haloConfig.top;
      halo.style.left = haloConfig.left;
      halo.style.opacity = String(haloConfig.opacity);
    }
    if (rays) {
      rays.style.opacity = sceneNumber === 9 ? '0.72' : sceneNumber === 10 ? '0.52' : '0.45';
    }
  }

  function renderProgress(sceneNumber) {
    const container = document.getElementById('progress-indicator');
    if (!container) return;

    if (sceneNumber >= 10) {
      container.classList.add('is-hidden');
      return;
    }
    container.classList.remove('is-hidden');
    container.setAttribute('aria-label', `Chapter ${sceneNumber} of 9`);

    let dots = '';
    for (let i = 1; i <= 9; i += 1) {
      const cls = i === sceneNumber ? 'is-active' : i < sceneNumber ? 'is-passed' : '';
      dots += `<span class="progress-dot ${cls}"></span>`;
    }
    container.innerHTML = dots;
  }

  function renderScene(sceneNumber, choice, soundManager, onNavigate, onSelectChoice) {
    const container = document.getElementById('scene-container');
    if (!container) return;

    window.scrollTo({ top: 0, behavior: 'smooth' });
    renderProgress(sceneNumber);
    renderSceneBotanicalStage(sceneNumber, choice);

    if (sceneNumber === 10) {
      const ending = ENDINGS[choice || 'more_time'];
      updateAtmosphere(ending.halo, 10);

      const bodyHtml = ending.body
        .map((line) => `<p class="body-line centered">${escapeHtml(line)}</p>`)
        .join('');

      container.innerHTML = `
        <div class="scene-stage">
          <div class="scene-top-spacer tall"></div>
          <div class="glass-panel ${choice === 'yes' ? 'emphasized' : ''} stagger-item" style="--stagger-delay: 0.14s">
            <h1 class="headline ending-title">${escapeHtml(ending.title)}</h1>
            <div class="body-stack">${bodyHtml}</div>
            <div class="reveal-divider stagger-item" style="--stagger-delay: 0.44s">
              <span class="divider-line"></span>
              ${sparkleSvg}
              <span class="divider-line"></span>
            </div>
            <p class="signature stagger-item" style="--stagger-delay: 0.56s">${escapeHtml(ending.signature)}</p>
          </div>
          <div class="actions-stack stagger-item" style="--stagger-delay: 0.78s">
            <button id="share-reply-btn" class="glass-btn ${ending.prominentShare ? 'prominent' : 'subtle'}" type="button">
              ${shareIconSvg}
              <span>Share Reply</span>
            </button>
            <p id="saved-note" class="saved-note">Your response has been saved</p>
          </div>
        </div>`;

      const shareBtn = document.getElementById('share-reply-btn');
      if (shareBtn) {
        shareBtn.addEventListener('click', async () => {
          soundManager.playTap();
          if (navigator.share) {
            try {
              await navigator.share({ title: 'A Possibility', text: ending.shareText });
              return;
            } catch (_) {}
          }
          if (navigator.clipboard && navigator.clipboard.writeText) {
            try {
              await navigator.clipboard.writeText(ending.shareText);
              const note = document.getElementById('saved-note');
              if (note) note.textContent = 'Reply message copied to clipboard';
            } catch (_) {}
          }
        });
      }
      return;
    }

    const scene = SCENES[sceneNumber - 1];
    updateAtmosphere(scene.halo, scene.number);

    if (scene.number === 1) {
      container.innerHTML = `
        <div class="scene-stage">
          <div class="scene-top-spacer tall"></div>
          <div class="glass-panel emphasized stagger-item" style="--stagger-delay: 0.16s">
            <h1 class="headline display">${escapeHtml(scene.headline)}</h1>
            <div class="body-stack">
              <p class="body-line centered">${escapeHtml(scene.body[0])}</p>
            </div>
            <div class="stagger-item" style="--stagger-delay: 0.52s">
              <div class="reveal-divider">
                <span class="divider-line"></span>
                ${sparkleSvg}
                <span class="divider-line"></span>
              </div>
              <p class="recipient-name">${escapeHtml(scene.revealName)}</p>
              <p class="recipient-subtitle">${escapeHtml(scene.revealSubtitle)}</p>
            </div>
          </div>
          <div class="actions-stack stagger-item" style="--stagger-delay: 0.85s">
            <button id="scene-next-btn" class="glass-btn prominent" type="button">
              <span>${escapeHtml(scene.button)}</span>
              ${arrowIconSvg}
            </button>
          </div>
        </div>`;
    } else if (scene.number === 9) {
      const bodyHtml = scene.body
        .map((line) => `<p class="body-line centered">${escapeHtml(line)}</p>`)
        .join('');

      const choicesHtml = scene.choices
        .map(
          (c) => `
          <button class="glass-btn ${c.prominent ? 'prominent' : 'subtle'}" data-choice="${c.key}" type="button">
            <span>${escapeHtml(c.label)}</span>
          </button>`,
        )
        .join('');

      container.innerHTML = `
        <div class="scene-stage">
          <div class="scene-top-spacer compact"></div>
          <div class="glass-panel emphasized stagger-item" style="--stagger-delay: 0.14s">
            <p class="eyebrow centered">${escapeHtml(scene.eyebrow)}</p>
            <h1 class="headline display">${escapeHtml(scene.headline)}</h1>
            <div class="body-stack">${bodyHtml}</div>
            <div class="stagger-item" style="--stagger-delay: 0.5s">
              <div class="reveal-divider">
                <span class="divider-line"></span>
                ${sparkleSvg}
                <span class="divider-line"></span>
              </div>
              <p class="main-question">${escapeHtml(scene.question)}</p>
            </div>
          </div>
          <div class="actions-stack stagger-item" style="--stagger-delay: 0.82s">
            ${choicesHtml}
          </div>
        </div>`;

      container.querySelectorAll('[data-choice]').forEach((btn) => {
        btn.addEventListener('click', () => {
          const chosen = btn.getAttribute('data-choice');
          onSelectChoice(chosen);
        });
      });
      return;
    } else {
      const wispsHtml = scene.wisps
        ? `<div class="message-wisps stagger-item" style="--stagger-delay: 0.1s"><div class="wisp-chip short"></div><div class="wisp-chip long"></div></div>`
        : '';
      const bodyHtml = scene.body
        .map((line, idx) => {
          const cls = idx === scene.body.length - 1 ? 'body-line highlight' : 'body-line';
          return `<p class="${cls}">${escapeHtml(line)}</p>`;
        })
        .join('');

      container.innerHTML = `
        <div class="scene-stage">
          <div class="scene-top-spacer ${scene.spacer === 'tall' ? 'tall' : ''}"></div>
          ${wispsHtml}
          <div class="glass-panel stagger-item" style="--stagger-delay: 0.12s">
            <p class="eyebrow">${escapeHtml(scene.eyebrow)}</p>
            <h1 class="headline">${escapeHtml(scene.headline)}</h1>
            <div class="body-stack stagger-item" style="--stagger-delay: 0.34s">${bodyHtml}</div>
          </div>
          <div class="actions-stack stagger-item" style="--stagger-delay: 0.58s">
            <button id="scene-next-btn" class="glass-btn prominent" type="button">
              <span>${escapeHtml(scene.button)}</span>
              ${arrowIconSvg}
            </button>
          </div>
        </div>`;
    }

    const nextBtn = document.getElementById('scene-next-btn');
    if (nextBtn) {
      nextBtn.addEventListener('click', () => {
        onNavigate(scene.number + 1);
      });
    }
  }

  function escapeHtml(text) {
    return String(text)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  function rand(min, max) {
    return min + Math.random() * (max - min);
  }

  // =========================================================================
  // 8. BOOTSTRAP APPLICATION
  // =========================================================================
  function init() {
    const soundManager = new SoundManager();
    const particleCanvas = document.getElementById('particle-canvas');
    const particleEngine = new ParticleEngine(particleCanvas);
    const viewport = document.getElementById('mobile-viewport');
    const soundBtn = document.getElementById('sound-toggle');
    const iconOff = document.getElementById('icon-sound-off');
    const iconOn = document.getElementById('icon-sound-on');

    initJasminePetalEngine();
    if (prefersReducedMotion) {
      particleEngine.drawStaticFrame();
    } else {
      particleEngine.start();
    }

    const savedChoice = readSavedChoice();
    let currentScene = savedChoice ? 10 : 1;
    let currentChoice = savedChoice;
    let isTransitioning = false;

    const transitionTo = (nextScene, nextChoice = currentChoice) => {
      if (isTransitioning) return;
      isTransitioning = true;
      const stage = document.querySelector('.scene-stage');
      if (stage && !prefersReducedMotion) {
        stage.classList.add('is-leaving');
      }
      setTimeout(() => {
        currentScene = nextScene;
        currentChoice = nextChoice;
        renderScene(currentScene, currentChoice, soundManager, navigateToScene, handleSelectChoice);
        isTransitioning = false;
      }, prefersReducedMotion ? 40 : 340);
    };

    const navigateToScene = (targetScene) => {
      if (targetScene === 9) {
        soundManager.playQuestionReveal();
      } else {
        soundManager.playTransitionChime();
      }
      transitionTo(targetScene);
    };

    const handleSelectChoice = (choiceKey) => {
      persistChoice(choiceKey);
      soundManager.playEndingChime(choiceKey);
      transitionTo(10, choiceKey);
    };

    renderScene(currentScene, currentChoice, soundManager, navigateToScene, handleSelectChoice);

    if (soundBtn) {
      soundBtn.addEventListener('click', (e) => {
        e.stopPropagation();
        const enabled = soundManager.toggle();
        soundBtn.classList.toggle('is-active', enabled);
        soundBtn.setAttribute('aria-pressed', String(enabled));
        soundBtn.setAttribute('aria-label', enabled ? 'Mute ambient sound' : 'Enable ambient sound');
        iconOff.classList.toggle('hidden', enabled);
        iconOn.classList.toggle('hidden', !enabled);
      });
    }

    if (viewport) {
      viewport.addEventListener('pointerdown', (e) => {
        spawnTouchBurst(e.clientX, e.clientY, soundManager);
      }, { passive: true });
    }

    window.addEventListener('resize', () => {
      particleEngine.resize();
      if (prefersReducedMotion) particleEngine.drawStaticFrame();
    }, { passive: true });

    document.addEventListener('visibilitychange', () => {
      const hidden = document.hidden;
      viewport.classList.toggle('animations-paused', hidden);
      soundManager.onVisibilityChange(hidden);
      if (hidden) {
        particleEngine.pause();
      } else if (!prefersReducedMotion) {
        particleEngine.start();
      }
    });
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
