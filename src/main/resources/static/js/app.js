/* ==========================================================================
   vm_vendorMart — Fluid Interactions, Shop Gate Animation & QR Card Export
   ========================================================================== */

document.addEventListener('DOMContentLoaded', () => {
    initScrollProgress();
    initMobileNav();
    initScrollReveal();
    initShopGate();
    initSignupRoleTabs();
    initPledgeGate();
    initOtherDropdowns();
    initBannerPicker();
    initCustomBannerPreview();
    initPriceCalculators();
});

/* ---- 1. Scroll Progress Bar ---- */
function initScrollProgress() {
    const bar = document.getElementById('scrollProgress');
    if (!bar) return;
    const update = () => {
        const scrollTop = window.scrollY;
        const maxScroll = document.documentElement.scrollHeight - window.innerHeight;
        const pct = maxScroll > 0 ? Math.min(100, (scrollTop / maxScroll) * 100) : 0;
        bar.style.width = pct + '%';
    };
    window.addEventListener('scroll', update, { passive: true });
    update();
}

/* ---- 2. Mobile Nav ---- */
function initMobileNav() {
    const toggle = document.getElementById('navToggle');
    const links = document.getElementById('navLinks');
    if (!toggle || !links) return;
    toggle.addEventListener('click', () => {
        links.classList.toggle('open');
    });
}

/* ---- 3. Fluid Scroll-Reveal Animations ---- */
function initScrollReveal() {
    const elements = document.querySelectorAll('.reveal');
    if (!elements.length) return;

    if (!('IntersectionObserver' in window)) {
        elements.forEach(el => el.classList.add('is-visible'));
        return;
    }

    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('is-visible');
                observer.unobserve(entry.target);
            }
        });
    }, { threshold: 0.12, rootMargin: '0px 0px -36px 0px' });

    elements.forEach(el => observer.observe(el));
}

/* ---- 4. Grand Indian Shop Gate Opening Animation ---- */
function spawnMarigoldPetals() {
    const layer = document.createElement('div');
    layer.className = 'petal-layer';
    document.body.appendChild(layer);

    const colors = [
        'linear-gradient(135deg, #FFE07D, #E07B20)',
        'linear-gradient(135deg, #FFB833, #D95E18)',
        'linear-gradient(135deg, #FFF3B0, #F2A93B)',
        'linear-gradient(135deg, #FF9E64, #B84A27)'
    ];

    for (let i = 0; i < 34; i++) {
        const p = document.createElement('span');
        p.className = 'marigold-petal';
        p.style.left = (Math.random() * 100) + 'vw';
        p.style.background = colors[i % colors.length];
        p.style.setProperty('--drift', ((Math.random() - 0.5) * 180) + 'px');
        p.style.animationDuration = (2.6 + Math.random() * 2.2) + 's';
        p.style.animationDelay = (Math.random() * 0.7) + 's';
        p.style.width = (10 + Math.random() * 10) + 'px';
        p.style.height = (7 + Math.random() * 7) + 'px';
        layer.appendChild(p);
    }

    setTimeout(() => layer.remove(), 5500);
}

function initShopGate() {
    const overlay = document.getElementById('shopGateOverlay');
    const replayBtn = document.getElementById('replayGateBtn');

    if (!overlay) {
        document.body.classList.remove('gate-locked');
        document.body.classList.add('gate-revealed');
        return;
    }

    const params = new URLSearchParams(window.location.search);
    const forceReplay = params.get('replay') === '1';
    const alreadySeen = sessionStorage.getItem('vm_gate_seen') === 'true';

    let openingTimer = null;
    let hideTimer = null;

    const triggerOpen = () => {
        if (overlay.classList.contains('is-opening')) return;
        clearTimeout(openingTimer);
        overlay.classList.add('is-opening');
        document.body.classList.remove('gate-locked');
        document.body.classList.add('gate-revealed');
        spawnMarigoldPetals();
        sessionStorage.setItem('vm_gate_seen', 'true');

        hideTimer = setTimeout(() => {
            overlay.classList.add('is-hidden');
        }, 1450);
    };

    const startGateSequence = () => {
        clearTimeout(openingTimer);
        clearTimeout(hideTimer);
        overlay.classList.remove('is-hidden', 'is-opening');
        document.body.classList.remove('gate-revealed');
        document.body.classList.add('gate-locked');

        // Auto-open gracefully after a brief regal pause
        openingTimer = setTimeout(triggerOpen, 950);
    };

    const sealBtn = document.getElementById('gateSealBtn');
    const skipBtn = document.getElementById('gateSkipBtn');
    if (sealBtn) sealBtn.addEventListener('click', triggerOpen);
    if (skipBtn) skipBtn.addEventListener('click', triggerOpen);

    if (replayBtn) {
        replayBtn.addEventListener('click', (e) => {
            e.preventDefault();
            window.scrollTo({ top: 0, behavior: 'smooth' });
            startGateSequence();
        });
    }

    if (!alreadySeen || forceReplay) {
        startGateSequence();
    } else {
        overlay.classList.add('is-hidden');
        document.body.classList.remove('gate-locked');
        document.body.classList.add('gate-revealed');
    }
}

/* ---- 5. Signup Role Tab Switcher ---- */
function initSignupRoleTabs() {
    const tabs = document.querySelectorAll('.role-tab[data-role]');
    const roleInput = document.getElementById('roleInput');
    if (!tabs.length || !roleInput) return;

    const applyRole = (role) => {
        roleInput.value = role;
        tabs.forEach(t => t.classList.toggle('active', t.dataset.role === role));
        document.querySelectorAll('.role-fields').forEach(section => {
            const match = section.dataset.role === role;
            section.classList.toggle('active', match);
            section.querySelectorAll('input, select, textarea').forEach(inp => {
                inp.disabled = !match;
                if (match && inp.dataset.requiredFor === role) {
                    inp.setAttribute('required', 'required');
                } else {
                    inp.removeAttribute('required');
                }
            });
            section.querySelectorAll('select[data-other-target]').forEach(sel => {
                sel.dispatchEvent(new Event('change'));
            });
        });
    };

    tabs.forEach(tab => {
        tab.addEventListener('click', () => applyRole(tab.dataset.role));
    });

    applyRole(roleInput.value || 'CUSTOMER');
}

/* ---- 6. Pledge Checkbox Gate (Disable Signup Until Checked) ---- */
function initPledgeGate() {
    const checkbox = document.getElementById('makeInIndiaPledge');
    const submitBtn = document.getElementById('signupSubmitBtn');
    const hint = document.getElementById('pledgeHint');
    if (!checkbox || !submitBtn) return;

    const sync = () => {
        const ok = checkbox.checked;
        submitBtn.disabled = !ok;
        if (hint) {
            hint.style.display = ok ? 'none' : 'block';
        }
    };

    checkbox.addEventListener('change', sync);
    sync();
}

/* ---- 7. Conditional "Other" Text Input for Dropdowns ---- */
function initOtherDropdowns() {
    const selects = document.querySelectorAll('select[data-other-target]');
    if (!selects.length) return;

    selects.forEach(sel => {
        const wrap = document.getElementById(sel.dataset.otherTarget);
        if (!wrap) return;
        const input = wrap.querySelector('input[type="text"]');

        const sync = () => {
            const isOther = sel.value === 'Other';
            wrap.style.display = isOther ? 'block' : 'none';
            if (input) {
                if (isOther && !sel.disabled) {
                    input.setAttribute('required', 'required');
                } else {
                    input.removeAttribute('required');
                }
            }
        };

        sel.addEventListener('change', sync);
        sync();
    });
}

/* ---- 8. Live Preview for Custom Banner Upload ---- */
function initCustomBannerPreview() {
    const fileInput = document.getElementById('customBannerFile');
    const wrap = document.getElementById('customBannerPreviewWrap');
    const preview = document.getElementById('customBannerPreview');
    if (!fileInput || !wrap || !preview) return;

    fileInput.addEventListener('change', () => {
        const file = fileInput.files && fileInput.files[0];
        if (!file) {
            wrap.style.display = 'none';
            preview.src = '';
            return;
        }
        const reader = new FileReader();
        reader.onload = e => {
            preview.src = e.target.result;
            wrap.style.display = 'block';
            document.querySelectorAll('.banner-option').forEach(o => o.classList.remove('selected'));
        };
        reader.readAsDataURL(file);
    });
}

/* ---- 9. Banner Picker on Organizer Event Form ---- */
function initBannerPicker() {
    const options = document.querySelectorAll('.banner-option');
    if (!options.length) return;
    options.forEach(opt => {
        const input = opt.querySelector('input[type="radio"]');
        if (input && input.checked) opt.classList.add('selected');
        opt.addEventListener('click', () => {
            options.forEach(o => o.classList.remove('selected'));
            opt.classList.add('selected');
            if (input) input.checked = true;
        });
    });
}

/* ---- 7. Dynamic Stall Fee & Pass Price Preview ---- */
function initPriceCalculators() {
    const stallSizeSelect = document.getElementById('stallSize');
    const stallFeeDisplay = document.getElementById('calculatedStallFee');
    if (stallSizeSelect && stallFeeDisplay) {
        const base = parseFloat(stallFeeDisplay.dataset.base || '0');
        const multMap = { STANDARD_10x10: 1.0, CORNER_12x12: 1.4, PAVILION_15x15: 2.0 };
        const updateStall = () => {
            const total = base * (multMap[stallSizeSelect.value] || 1);
            stallFeeDisplay.textContent = '₹' + total.toLocaleString('en-IN', { maximumFractionDigits: 2 });
        };
        stallSizeSelect.addEventListener('change', updateStall);
        updateStall();
    }

    const passTypeSelect = document.getElementById('passType');
    const passPriceDisplay = document.getElementById('calculatedPassPrice');
    const passGateDisplay = document.getElementById('calculatedEntryGate');
    if (passTypeSelect && passPriceDisplay) {
        const base = parseFloat(passPriceDisplay.dataset.base || '0');
        const multMap = { GENERAL: 1.0, FAMILY: 3.0, VIP_ARTISAN: 4.5 };
        const gateMap = {
            GENERAL: 'Gate A — Main Heritage Arch',
            FAMILY: 'Gate B — Swadeshi Family Lane',
            VIP_ARTISAN: 'Gate C — Royal Mehrab Priority'
        };
        const updatePass = () => {
            const total = base * (multMap[passTypeSelect.value] || 1);
            passPriceDisplay.textContent = '₹' + total.toLocaleString('en-IN', { maximumFractionDigits: 2 });
            if (passGateDisplay) passGateDisplay.textContent = gateMap[passTypeSelect.value] || '';
        };
        passTypeSelect.addEventListener('change', updatePass);
        updatePass();
    }
}

/* ---- 8. Demo Login Autofill Helper ---- */
window.fillDemoLogin = function (email, password) {
    const emailEl = document.getElementById('email');
    const passEl = document.getElementById('password');
    if (emailEl && passEl) {
        emailEl.value = email;
        passEl.value = password;
        emailEl.focus();
    }
};

/* ---- 9. Offline High-Res PNG Download for Official QR ID Card ---- */
window.downloadIdCardPng = function () {
    const card = document.getElementById('printableIdCard');
    if (!card) return;

    const d = card.dataset;
    const qrImg = document.getElementById('passQrImg');

    const canvas = document.createElement('canvas');
    const W = 1200;
    const H = 680;
    canvas.width = W;
    canvas.height = H;
    const ctx = canvas.getContext('2d');

    // Cream heritage background
    const bg = ctx.createLinearGradient(0, 0, W, H);
    bg.addColorStop(0, '#FFFDF8');
    bg.addColorStop(0.65, '#FBF3E2');
    bg.addColorStop(1, '#F1DEBA');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    // Brass border
    ctx.strokeStyle = '#C99A3B';
    ctx.lineWidth = 10;
    ctx.strokeRect(5, 5, W - 10, H - 10);

    // Tiranga strip
    ctx.fillStyle = '#E07B20';
    ctx.fillRect(10, 10, (W - 20) / 3, 14);
    ctx.fillStyle = '#FFFFFF';
    ctx.fillRect(10 + (W - 20) / 3, 10, (W - 20) / 3, 14);
    ctx.fillStyle = '#146B5C';
    ctx.fillRect(10 + ((W - 20) * 2) / 3, 10, (W - 20) / 3, 14);

    // Header band
    const hdr = ctx.createLinearGradient(0, 24, W, 155);
    hdr.addColorStop(0, '#0E1728');
    hdr.addColorStop(0.6, '#152238');
    hdr.addColorStop(1, '#58121D');
    ctx.fillStyle = hdr;
    ctx.fillRect(10, 24, W - 20, 128);

    ctx.fillStyle = '#C99A3B';
    ctx.fillRect(10, 152, W - 20, 5);

    // Header Text
    ctx.fillStyle = '#E8CA7A';
    ctx.font = 'bold 34px Georgia, serif';
    ctx.fillText('VENDORMART • BHARAT HAAT', 50, 82);

    ctx.fillStyle = '#FBF6EC';
    ctx.font = '600 18px sans-serif';
    ctx.fillText('OFFICIAL FESTIVAL ENTRY ID PASS  |  MAKE IN INDIA • VOCAL FOR LOCAL', 50, 118);

    ctx.fillStyle = '#146B5C';
    ctx.fillRect(W - 270, 58, 215, 48);
    ctx.fillStyle = '#FFFFFF';
    ctx.font = 'bold 18px sans-serif';
    ctx.fillText(d.passTier || 'OFFICIAL PASS', W - 250, 89);

    // Holder Info
    ctx.fillStyle = '#7A1E2C';
    ctx.font = 'bold 17px sans-serif';
    ctx.fillText('PASS HOLDER NAME', 50, 222);

    ctx.fillStyle = '#152238';
    ctx.font = 'bold 46px Georgia, serif';
    ctx.fillText(d.holderName || '', 50, 275);

    // Unique ID badge
    ctx.fillStyle = '#152238';
    ctx.fillRect(50, 298, 355, 46);
    ctx.fillStyle = '#E8CA7A';
    ctx.font = 'bold 23px monospace';
    ctx.fillText(d.uniqueId || '', 68, 329);

    // Divider
    ctx.strokeStyle = 'rgba(201, 154, 59, 0.7)';
    ctx.lineWidth = 2;
    ctx.setLineDash([8, 6]);
    ctx.beginPath();
    ctx.moveTo(50, 372);
    ctx.lineTo(790, 372);
    ctx.stroke();
    ctx.setLineDash([]);

    // Event details grid
    const drawField = (label, value, x, y) => {
        ctx.fillStyle = '#7A1E2C';
        ctx.font = 'bold 15px sans-serif';
        ctx.fillText(label, x, y);
        ctx.fillStyle = '#152238';
        ctx.font = 'bold 21px sans-serif';
        ctx.fillText((value || '').slice(0, 36), x, y + 28);
    };

    drawField('FESTIVAL EVENT', d.eventTitle, 50, 412);
    drawField('EVENT DATES', d.eventDates, 450, 412);
    drawField('VENUE & CITY', d.venue, 50, 492);
    drawField('ENTRY GATE', d.entryGate, 450, 492);
    drawField('TIMINGS', d.timings, 50, 566);
    drawField('EVENT CODE', d.eventCode, 450, 566);

    // QR Code white card
    ctx.fillStyle = '#FFFFFF';
    ctx.fillRect(838, 180, 310, 290);
    ctx.strokeStyle = '#C99A3B';
    ctx.lineWidth = 3;
    ctx.strokeRect(838, 180, 310, 290);

    if (qrImg && qrImg.complete && qrImg.naturalWidth > 0) {
        ctx.drawImage(qrImg, 885, 198, 216, 216);
    }
    ctx.fillStyle = '#146B5C';
    ctx.font = 'bold 16px sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('SCAN TO VERIFY PASS', 993, 442);
    ctx.fillStyle = '#655045';
    ctx.font = '13px sans-serif';
    ctx.fillText('STATUS: ' + (d.status || 'ACTIVE'), 993, 461);
    ctx.textAlign = 'left';

    // Mini India State Location Map box below QR
    ctx.fillStyle = '#F6E9CE';
    ctx.fillRect(838, 484, 310, 114);
    ctx.strokeStyle = '#C99A3B';
    ctx.lineWidth = 2.5;
    ctx.strokeRect(838, 484, 310, 114);

    if (d.mapPath && typeof Path2D !== 'undefined') {
        ctx.save();
        ctx.translate(850, 491);
        ctx.scale(0.45, 0.45);
        const mapPath = new Path2D(d.mapPath);
        ctx.fillStyle = '#FFFDF8';
        ctx.fill(mapPath);
        ctx.strokeStyle = '#8E651A';
        ctx.lineWidth = 4;
        ctx.stroke(mapPath);

        const px = parseFloat(d.pinX || '100');
        const py = parseFloat(d.pinY || '110');
        ctx.beginPath();
        ctx.arc(px, py, 20, 0, Math.PI * 2);
        ctx.fillStyle = 'rgba(224,123,32,0.32)';
        ctx.fill();
        ctx.beginPath();
        ctx.arc(px, py, 10, 0, Math.PI * 2);
        ctx.fillStyle = '#7A1E2C';
        ctx.fill();
        ctx.strokeStyle = '#FFFDF8';
        ctx.lineWidth = 3;
        ctx.stroke();
        ctx.restore();
    }

    ctx.fillStyle = '#7A1E2C';
    ctx.font = 'bold 13px sans-serif';
    ctx.fillText('EVENT STATE', 955, 526);
    ctx.fillStyle = '#152238';
    ctx.font = 'bold 20px Georgia, serif';
    ctx.fillText((d.eventState || '').slice(0, 18), 955, 554);
    ctx.fillStyle = '#655045';
    ctx.font = '600 14px sans-serif';
    ctx.fillText((d.venue || '').split(',').pop().trim().slice(0, 20), 955, 578);

    // Footer band
    ctx.fillStyle = 'rgba(21, 34, 56, 0.08)';
    ctx.fillRect(10, H - 64, W - 20, 54);
    ctx.fillStyle = '#655045';
    ctx.font = '600 15px sans-serif';
    ctx.fillText('Present this digital ID pass at the festival entry gate. Issued via vm_vendorMart • Proudly Supporting Make in India.', 50, H - 31);

    const link = document.createElement('a');
    link.download = (d.uniqueId || 'vendormart-pass') + '.png';
    link.href = canvas.toDataURL('image/png');
    link.click();
};
