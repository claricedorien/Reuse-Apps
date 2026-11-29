(function () {
  'use strict';

  const STORAGE_KEY = 'reuse_webapp_state_v1';

  const REWARDS_CATALOG = [
    // VOUCHER (6)
    {
      id: 'voucher_shopping_bag',
      title: 'Voucher Tukar Shopping Bag ReUse',
      subtitle: 'Gratis 1 Eco Canvas Shopping Bag di ReUse Hub & mitra',
      cost: 300,
      category: 'Voucher',
      badge: 'BAG',
      badgeBg: '#FFEDD5',
      discount: 25000
    },
    {
      id: 'voucher_belanja_15k',
      title: 'Voucher Belanja Rp15.000',
      subtitle: 'Potongan langsung min. belanja Rp40.000 di semua kategori',
      cost: 600,
      category: 'Voucher',
      badge: '15RB',
      badgeBg: '#DCFCE7',
      discount: 15000
    },
    {
      id: 'voucher_ongkir',
      title: 'Voucher Gratis Ongkir',
      subtitle: 'Seluruh Indonesia tanpa minimal belanja',
      cost: 750,
      category: 'Voucher',
      badge: 'FREE',
      badgeBg: '#E0F2FE',
      discount: 15000
    },
    {
      id: 'voucher_10k',
      title: 'Voucher Diskon Rp10.000',
      subtitle: 'Min. belanja Rp50.000 di semua toko ReUse',
      cost: 1000,
      category: 'Voucher',
      badge: '10RB',
      badgeBg: '#DCFCE7',
      discount: 10000
    },
    {
      id: 'voucher_belanja_50k',
      title: 'Voucher Belanja Fashion Rp50.000',
      subtitle: 'Min. belanja Rp150.000 kategori Fashion & Aksesoris',
      cost: 1800,
      category: 'Voucher',
      badge: '50RB',
      badgeBg: '#DCFCE7',
      discount: 50000
    },
    {
      id: 'voucher_25k',
      title: 'Voucher Diskon Rp25.000',
      subtitle: 'Min. belanja Rp100.000 kategori Elektronik & Gadget',
      cost: 2000,
      category: 'Voucher',
      badge: '25RB',
      badgeBg: '#DCFCE7',
      discount: 25000
    },

    // PRODUK (5)
    {
      id: 'reward_shopping_bag',
      title: 'ReUse Eco Shopping Bag Kanvas',
      subtitle: 'Tas belanja lipat bahan kanvas daur ulang, kuat hingga 15kg',
      cost: 400,
      category: 'Produk',
      badge: 'BAG',
      badgeBg: '#FFEDD5',
      discount: 0
    },
    {
      id: 'reward_cutlery_set',
      title: 'Set Alat Makan Bambu & Pouch',
      subtitle: 'Sendok, garpu, sumpit & sedotan stainless dalam pouch katun',
      cost: 650,
      category: 'Produk',
      badge: 'ECO',
      badgeBg: '#FEF3C7',
      discount: 0
    },
    {
      id: 'reward_pouch_gadget',
      title: 'Organizer Pouch Laptop & Kabel',
      subtitle: 'Bahan kain RPET daur ulang botol plastik, tahan percikan air',
      cost: 1200,
      category: 'Produk',
      badge: 'POUCH',
      badgeBg: '#FFEDD5',
      discount: 0
    },
    {
      id: 'reward_tumbler',
      title: 'Tumbler Stainless Steel 500ml',
      subtitle: 'Menjaga suhu panas/dingin hingga 12 jam',
      cost: 2500,
      category: 'Produk',
      badge: 'ECO',
      badgeBg: '#FEF3C7',
      discount: 0
    },
    {
      id: 'reward_earbuds',
      title: 'Earbuds TWS Wireless',
      subtitle: 'Audio jernih, Bluetooth 5.3, casing eco-friendly',
      cost: 5000,
      category: 'Produk',
      badge: 'TWS',
      badgeBg: '#FEF3C7',
      discount: 0
    },

    // DONASI (5)
    {
      id: 'reward_donasi_buku',
      title: 'Donasi 1 Paket Buku Anak',
      subtitle: 'Disalurkan ke taman baca & perpustakaan komunitas daerah',
      cost: 400,
      category: 'Donasi',
      badge: 'BOOK',
      badgeBg: '#FCE7F3',
      discount: 0
    },
    {
      id: 'reward_donasi_makanan',
      title: 'Donasi Paket Pangan Keluarga',
      subtitle: 'Bantu 1 keluarga prasejahtera melalui mitra pangan ReUse',
      cost: 800,
      category: 'Donasi',
      badge: 'CARE',
      badgeBg: '#FCE7F3',
      discount: 0
    },
    {
      id: 'reward_donasi_listrik',
      title: 'Donasi Lampu Tenaga Surya',
      subtitle: 'Penerangan ramah lingkungan untuk sekolah wilayah terpencil',
      cost: 1100,
      category: 'Donasi',
      badge: 'SOLAR',
      badgeBg: '#FEF3C7',
      discount: 0
    },
    {
      id: 'reward_pohon',
      title: 'Donasi Tanam 1 Pohon Mangrove',
      subtitle: 'Ditanam atas namamu di pesisir Jawa & sertifikat digital',
      cost: 1500,
      category: 'Donasi',
      badge: 'TREE',
      badgeBg: '#D1FAE5',
      discount: 0,
      isMangroveDonation: true,
      mangrovePkg: 'Pesisir Jawa (1 Bibit Mangrove)'
    },
    {
      id: 'reward_donasi_mangrove_pesisir',
      title: 'Restorasi Pesisir — Tanam Mangrove',
      subtitle: 'Program Pesisir Muara Angke & Demak (pelacakan progres tanam)',
      cost: 1800,
      category: 'Donasi',
      badge: 'COAST',
      badgeBg: '#D1FAE5',
      discount: 0,
      isMangroveDonation: true,
      mangrovePkg: 'Pesisir Muara Angke & Demak'
    }
  ];

  const MANGROVE_PACKAGES = [
    {
      id: 'mangrove_single',
      title: 'Tanam 1 Bibit Mangrove',
      region: 'Zona Konservasi Pesisir',
      cost: 500,
      desc: 'Penanaman 1 bibit Rhizophora mucronata dengan ID pelacakan unik.'
    },
    {
      id: 'mangrove_pesisir',
      title: 'Paket Pesisir Mangrove',
      region: 'Pesisir Muara Angke & Pantura',
      cost: 1800,
      desc: 'Kontribusi restorasi pesisir dengan pelindung bambu & pemantauan tumbuh.'
    }
  ];

  const GROWTH_STAGES = [
    { stage: 1, emoji: '🌰', label: 'Benih', desc: 'Tahap 1 — Benih Mangrove siap disemai di persemaian pesisir.' },
    { stage: 2, emoji: '🌱', label: 'Tunas', desc: 'Tahap 2 — Tunas hijau pertama mulai tumbuh di media lumpur.' },
    { stage: 3, emoji: '🪴', label: 'Bibit', desc: 'Tahap 3 — Bibit muda siap tanam di zona pasang surut.' },
    { stage: 4, emoji: '🌿', label: 'Pohon Muda', desc: 'Tahap 4 — Akar tunjang mulai menguat menahan ombak.' },
    { stage: 5, emoji: '🌳', label: 'Pohon Tumbuh', desc: 'Tahap 5 — Kanopi mangrove rimbun & terverifikasi mitra.' }
  ];

  const SAMPLE_PRODUCTS = [
    { id: 'p1', name: 'MacBook Air M1 2020', price: 6500000, score: '91/100', emoji: '💻', loc: 'Jakarta Selatan' },
    { id: 'p2', name: 'Sony WH-1000XM4 ANC', price: 1250000, score: '88/100', emoji: '🎧', loc: 'Jakarta Pusat' },
    { id: 'p3', name: 'Kemeja Flannel Uniqlo', price: 120000, score: '95/100', emoji: '👕', loc: 'Jakarta Selatan' },
    { id: 'p4', name: 'Logitech MX Master 3', price: 850000, score: '92/100', emoji: '🖱️', loc: 'Bandung' }
  ];

  function createInitialState() {
    return {
      points: 2450,
      pendingDonationPoints: 285,
      totalDonationEarned: 350,
      activeNav: 'points', // home | points | mangrove | cart | history
      activeCategoryTab: 'Voucher', // Voucher | Produk | Donasi
      claimedDaily: false,
      redeemedIds: [],
      selectedVoucherId: null,
      previewGrowthStage: 2,
      mangroveTrees: [
        {
          id: 'REUSE-MGR-0001',
          packageName: 'Paket Pesisir Mangrove (Contoh)',
          region: '[DEMO] Muara Angke, Jakarta Utara',
          cost: 1800,
          date: '14 Okt 2026',
          status: 'Terverifikasi Mitra',
          isVerified: true,
          isDemo: true,
          note: 'Bibit ditanam di plot pesisir B4 dengan ajir bambu pelindung.'
        }
      ],
      history: [
        {
          id: 'h1',
          icon: '📦',
          title: 'Donasi Smartwatch Fitness Tracker',
          meta: 'Lolos Verifikasi Hub Gandaria • 28 Sep 2026',
          delta: 190
        },
        {
          id: 'h2',
          icon: '🧥',
          title: 'Donasi Jaket Parka Anti-Air',
          meta: 'Lolos Verifikasi Kurir ReUse • 15 Sep 2026',
          delta: 160
        },
        {
          id: 'h3',
          icon: '🛍️',
          title: 'Transaksi Selesai: ThinkPad E14',
          meta: 'Bonus Pembelian Terverifikasi • 30 Sep 2026',
          delta: 100
        },
        {
          id: 'h4',
          icon: '⭐',
          title: 'Ulasan Produk Terverifikasi',
          meta: 'Rating 5 Bintang • 17 Sep 2026',
          delta: 10
        }
      ]
    };
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return createInitialState();
      const parsed = JSON.parse(raw);
      const base = createInitialState();
      return {
        ...base,
        ...parsed,
        redeemedIds: Array.isArray(parsed.redeemedIds) ? parsed.redeemedIds : [],
        mangroveTrees: Array.isArray(parsed.mangroveTrees) ? parsed.mangroveTrees : base.mangroveTrees,
        history: Array.isArray(parsed.history) ? parsed.history : base.history
      };
    } catch (_) {
      return createInitialState();
    }
  }

  let state = loadState();
  let pendingConfirmAction = null;
  let toastTimer = null;

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch (_) {
      // Ignore storage quota issues gracefully
    }
  }

  function formatNumber(n) {
    return Number(n || 0).toLocaleString('id-ID');
  }

  function formattedNow() {
    const now = new Date();
    return now.toLocaleDateString('id-ID', { day: '2-digit', month: 'short', year: 'numeric' }) +
      ', ' + now.toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' });
  }

  function showToast(msg) {
    const el = document.getElementById('app-toast');
    const textEl = document.getElementById('app-toast-text');
    if (!el || !textEl) return;
    textEl.textContent = msg;
    el.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
      el.classList.remove('show');
    }, 2800);
  }

  function openConfirmModal({ title, body, notice, confirmLabel, onConfirm }) {
    const backdrop = document.getElementById('confirm-modal');
    document.getElementById('modal-title').textContent = title;
    document.getElementById('modal-body').textContent = body;
    const noticeEl = document.getElementById('modal-notice');
    if (notice) {
      noticeEl.textContent = notice;
      noticeEl.style.display = 'block';
    } else {
      noticeEl.style.display = 'none';
    }
    document.getElementById('modal-confirm-btn').textContent = confirmLabel || 'Konfirmasi';
    pendingConfirmAction = onConfirm;
    backdrop.classList.add('open');
  }

  function closeConfirmModal() {
    document.getElementById('confirm-modal').classList.remove('open');
    pendingConfirmAction = null;
  }

  function addHistoryEntry(icon, title, meta, delta) {
    state.history.unshift({
      id: 'h_' + Date.now() + '_' + Math.random().toString(16).slice(2, 6),
      icon,
      title,
      meta,
      delta
    });
  }

  // --- ACTIONS ---

  function handleDailyClaim() {
    if (state.claimedDaily) {
      showToast('Bonus login harian sudah diklaim hari ini.');
      return;
    }
    state.points += 5;
    state.claimedDaily = true;
    addHistoryEntry('📅', 'Klaim Login Harian', 'Hari ini • ' + formattedNow(), 5);
    saveState();
    renderAll();
    showToast('Berhasil klaim +5 ReUse Points harian!');
  }

  function handleSimulateDonation() {
    state.points += 150;
    state.totalDonationEarned += 150;
    addHistoryEntry('📦', 'Donasi Barang Bekas Terverifikasi', 'Simulasi Drop-Off Hub • ' + formattedNow(), 150);
    saveState();
    renderAll();
    showToast('Donasi terverifikasi! +150 ReUse Points ditambahkan.');
  }

  function handleSimulateTransaction() {
    state.points += 100;
    addHistoryEntry('🛍️', 'Transaksi Marketplace Selesai', 'Escrow Terkonfirmasi • ' + formattedNow(), 100);
    saveState();
    renderAll();
    showToast('Transaksi selesai! +100 ReUse Points masuk ke saldo.');
  }

  function handleRedeemReward(rewardId) {
    const reward = REWARDS_CATALOG.find(r => r.id === rewardId);
    if (!reward) return;

    // Pencegahan penukaran ganda
    if (state.redeemedIds.includes(reward.id)) {
      showToast(reward.title + ' sudah pernah ditukar dan aktif.');
      return;
    }

    if (state.points < reward.cost) {
      const kurang = reward.cost - state.points;
      showToast('Poin kurang ' + formatNumber(kurang) + ' Poin. Terus donasi & belanja di ReUse!');
      return;
    }

    if (reward.isMangroveDonation) {
      openConfirmModal({
        title: 'Konfirmasi ' + reward.title,
        body: 'Anda akan menukar ' + formatNumber(reward.cost) + ' ReUse Points untuk kontribusi penanaman mangrove (' + reward.mangrovePkg + ').',
        notice: 'Penting: Penukaran poin mencatat permintaan tanam mangrove dan menerbitkan ID pelacakan unik. Status berubah menjadi terverifikasi setelah mitra pesisir mengunggah bukti tanam.',
        confirmLabel: 'Tukar & Tanam',
        onConfirm: () => {
          if (state.redeemedIds.includes(reward.id) || state.points < reward.cost) return;
          state.points -= reward.cost;
          state.redeemedIds.push(reward.id);
          const treeId = createMangroveRecord(reward.title, reward.mangrovePkg, reward.cost);
          addHistoryEntry('🌱', reward.title, 'ID: ' + treeId + ' • ' + formattedNow(), -reward.cost);
          saveState();
          renderAll();
          showToast('Berhasil! ID Pelacakan ' + treeId + ' tercatat di Mangrove Tracker.');
        }
      });
      return;
    }

    // Standard Voucher / Produk / Donasi redemption
    state.points -= reward.cost;
    state.redeemedIds.push(reward.id);
    if (reward.category === 'Voucher') {
      state.selectedVoucherId = reward.id;
    }
    addHistoryEntry(
      reward.category === 'Voucher' ? '🎟️' : reward.category === 'Produk' ? '🎁' : '💚',
      'Tukar ' + reward.title,
      reward.category + ' • ' + formattedNow(),
      -reward.cost
    );
    saveState();
    renderAll();

    if (reward.category === 'Voucher') {
      showToast(reward.title + ' berhasil ditukar & masuk ke Keranjang Voucher Aktif!');
    } else if (reward.category === 'Produk') {
      showToast(reward.title + ' berhasil ditukar! Cek detail di menu Keranjang.');
    } else {
      showToast('Terima kasih! ' + reward.title + ' berhasil disalurkan.');
    }
  }

  function createMangroveRecord(packageName, region, cost) {
    const realCount = state.mangroveTrees.filter(t => !t.isDemo).length + 1;
    const treeId = 'REUSE-MGR-' + String(realCount).padStart(4, '0');
    state.mangroveTrees.unshift({
      id: treeId,
      packageName,
      region,
      cost,
      date: formattedNow(),
      status: 'Menunggu Jadwal Tanam',
      isVerified: false,
      isDemo: false,
      note: 'Permintaan penanaman mangrove tercatat. Menunggu jadwal mitra pesisir.'
    });
    return treeId;
  }

  function handleRedeemMangrovePackage(pkgId) {
    const pkg = MANGROVE_PACKAGES.find(p => p.id === pkgId);
    if (!pkg) return;

    if (state.points < pkg.cost) {
      showToast('Poin tidak mencukupi (' + formatNumber(pkg.cost) + ' Poin dibutuhkan). Kumpulkan poin lewat donasi/transaksi!');
      return;
    }

    openConfirmModal({
      title: 'Konfirmasi ' + pkg.title,
      body: 'Saldo ReUse Points akan berkurang sebesar ' + formatNumber(pkg.cost) + ' Poin (tersedia ' + formatNumber(state.points) + ' Poin).',
      notice: 'Penukaran ini membuat permintaan kontribusi tanam mangrove resmi dengan status awal "Menunggu Jadwal Tanam" sebelum bukti penanaman diunggah oleh mitra pesisir.',
      confirmLabel: 'Ya, Tukar ' + formatNumber(pkg.cost) + ' Poin',
      onConfirm: () => {
        if (state.points < pkg.cost) {
          showToast('Saldo poin tidak mencukupi.');
          return;
        }
        state.points -= pkg.cost;
        const treeId = createMangroveRecord(pkg.title, pkg.region, pkg.cost);
        addHistoryEntry('🌴', pkg.title, pkg.region + ' • ' + treeId, -pkg.cost);
        state.activeNav = 'mangrove';
        saveState();
        renderAll();
        showToast('Kontribusi Mangrove berhasil dicatat! ID: ' + treeId);
      }
    });
  }

  function handleUseVoucherInCart(voucherId) {
    state.selectedVoucherId = voucherId;
    saveState();
    renderAll();
    showToast('Voucher dipilih untuk checkout simulasi!');
  }

  function handleSimulateCheckoutWithVoucher() {
    const activeVouchers = REWARDS_CATALOG.filter(r => r.category === 'Voucher' && state.redeemedIds.includes(r.id));
    if (activeVouchers.length === 0) {
      showToast('Belum ada voucher aktif di keranjang.');
      return;
    }
    const chosen = activeVouchers.find(v => v.id === state.selectedVoucherId) || activeVouchers[0];
    const subtotal = 120000;
    const finalTotal = Math.max(0, subtotal - (chosen.discount || 0));
    state.points += 50;
    addHistoryEntry('🛒', 'Checkout Pakai ' + chosen.title, 'Total bayar Rp' + formatNumber(finalTotal) + ' (+50 Poin)', 50);
    saveState();
    renderAll();
    showToast('Checkout berhasil dengan ' + chosen.title + '! Bonus +50 Poin.');
  }

  function handleVerifyDemoMangrove(treeId) {
    const idx = state.mangroveTrees.findIndex(t => t.id === treeId);
    if (idx === -1) return;
    const item = state.mangroveTrees[idx];
    if (item.isVerified) return;
    state.mangroveTrees[idx] = {
      ...item,
      status: 'Terverifikasi Mitra (Simulasi)',
      isVerified: true,
      note: 'Bibit mangrove ditanam di garis pantai & diverifikasi dokumentasinya.'
    };
    saveState();
    renderAll();
    showToast('Status ' + treeId + ' diperbarui ke Terverifikasi Mitra!');
  }

  function resetDemoState() {
    state = createInitialState();
    saveState();
    renderAll();
    showToast('Saldo & data demo berhasil direset ke kondisi awal (2.450 Poin).');
  }

  // --- RENDERING ---

  function renderTopBarAndNav() {
    document.getElementById('topbar-points-value').textContent = formatNumber(state.points);

    const activeVouchers = REWARDS_CATALOG.filter(
      r => r.category === 'Voucher' && state.redeemedIds.includes(r.id)
    );
    const cartBadge = document.getElementById('nav-cart-badge');
    if (activeVouchers.length > 0) {
      cartBadge.textContent = String(activeVouchers.length);
      cartBadge.style.display = 'flex';
    } else {
      cartBadge.style.display = 'none';
    }

    const navButtons = document.querySelectorAll('.nav-item');
    navButtons.forEach(btn => {
      btn.classList.toggle('active', btn.dataset.nav === state.activeNav);
    });

    const sections = document.querySelectorAll('.view-section');
    sections.forEach(sec => {
      sec.classList.toggle('active', sec.id === 'view-' + state.activeNav);
    });
  }

  function renderPointsView() {
    document.getElementById('points-balance-display').textContent = formatNumber(state.points);
    document.getElementById('points-pending-display').textContent = formatNumber(state.pendingDonationPoints);
    document.getElementById('points-donation-total').textContent = formatNumber(state.totalDonationEarned);

    const dailyBtn = document.getElementById('btn-claim-daily');
    const dailyPtsText = document.getElementById('btn-claim-daily-pts');
    dailyBtn.disabled = state.claimedDaily;
    dailyPtsText.textContent = state.claimedDaily ? 'Sudah Klaim' : '+5 Poin';

    // Mangrove tracker count
    document.getElementById('points-mangrove-count').textContent =
      'Tracker (' + state.mangroveTrees.length + ') >';

    // Update Mangrove quick buttons state
    const btnSingle = document.getElementById('btn-mangrove-single');
    const btnPesisir = document.getElementById('btn-mangrove-pesisir');
    btnSingle.disabled = state.points < 500;
    btnSingle.textContent = state.points >= 500 ? 'Tanam 1 (500 Poin)' : 'Kurang (' + formatNumber(500 - state.points) + ')';
    btnPesisir.disabled = state.points < 1800;
    btnPesisir.textContent = state.points >= 1800 ? 'Pesisir (1.800 Poin)' : 'Kurang (' + formatNumber(1800 - state.points) + ')';

    // Active voucher banner inside Points tab
    const activeVouchers = REWARDS_CATALOG.filter(r => r.category === 'Voucher' && state.redeemedIds.includes(r.id));
    const voucherStrip = document.getElementById('points-active-voucher-strip');
    if (activeVouchers.length > 0) {
      voucherStrip.style.display = 'flex';
      document.getElementById('points-active-voucher-label').textContent =
        activeVouchers.length + ' Voucher aktif di Keranjang siap digunakan';
    } else {
      voucherStrip.style.display = 'none';
    }

    // Category tabs with counts
    const tabsContainer = document.getElementById('reward-category-tabs');
    tabsContainer.innerHTML = '';
    ['Voucher', 'Produk', 'Donasi'].forEach(cat => {
      const count = REWARDS_CATALOG.filter(r => r.category === cat).length;
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'tab-chip' + (state.activeCategoryTab === cat ? ' active' : '');
      btn.textContent = cat + ' (' + count + ')';
      btn.setAttribute('data-testid', 'tab-' + cat.toLowerCase());
      btn.addEventListener('click', () => {
        state.activeCategoryTab = cat;
        saveState();
        renderPointsView();
      });
      tabsContainer.appendChild(btn);
    });

    // Filtered reward items
    const listContainer = document.getElementById('rewards-list-container');
    listContainer.innerHTML = '';
    const filtered = REWARDS_CATALOG.filter(r => r.category === state.activeCategoryTab);

    filtered.forEach(item => {
      const isRedeemed = state.redeemedIds.includes(item.id);
      const canAfford = state.points >= item.cost;

      const card = document.createElement('div');
      card.className = 'reward-card' + (isRedeemed ? ' redeemed' : '');

      const left = document.createElement('div');
      left.className = 'reward-left';

      const badge = document.createElement('div');
      badge.className = 'reward-badge-box';
      badge.style.background = item.badgeBg;
      badge.textContent = item.badge;

      const info = document.createElement('div');
      info.className = 'reward-info';

      const title = document.createElement('div');
      title.className = 'reward-title';
      title.textContent = item.title;

      const subtitle = document.createElement('div');
      subtitle.className = 'reward-subtitle';
      subtitle.textContent = item.subtitle;

      const costRow = document.createElement('div');
      costRow.className = 'reward-cost-row';

      const costEl = document.createElement('span');
      costEl.className = 'reward-cost';
      costEl.textContent = '🪙 ' + formatNumber(item.cost) + ' Poin';
      costRow.appendChild(costEl);

      if (isRedeemed && item.category === 'Voucher') {
        const tag = document.createElement('span');
        tag.className = 'active-cart-tag';
        tag.textContent = '• Aktif di Keranjang';
        costRow.appendChild(tag);
      }

      info.appendChild(title);
      info.appendChild(subtitle);
      info.appendChild(costRow);
      left.appendChild(badge);
      left.appendChild(info);

      const actionBtn = document.createElement('button');
      actionBtn.type = 'button';
      if (isRedeemed) {
        actionBtn.className = 'btn-redeem redeemed';
        actionBtn.textContent = 'Ditukar';
        actionBtn.disabled = true;
      } else if (canAfford) {
        actionBtn.className = 'btn-redeem available';
        actionBtn.textContent = 'Tukar';
      } else {
        actionBtn.className = 'btn-redeem insufficient';
        actionBtn.textContent = 'Kurang';
        actionBtn.title = 'Butuh ' + formatNumber(item.cost - state.points) + ' poin lagi';
      }
      actionBtn.addEventListener('click', () => handleRedeemReward(item.id));

      card.appendChild(left);
      card.appendChild(actionBtn);
      listContainer.appendChild(card);
    });
  }

  function renderMangroveView() {
    const stageInfo = GROWTH_STAGES.find(s => s.stage === state.previewGrowthStage) || GROWTH_STAGES[0];
    document.getElementById('growth-emoji').textContent = stageInfo.emoji;
    document.getElementById('growth-caption').textContent = stageInfo.desc;

    const pillsWrap = document.getElementById('growth-stage-pills');
    pillsWrap.innerHTML = '';
    GROWTH_STAGES.forEach(st => {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'stage-pill' + (st.stage === state.previewGrowthStage ? ' active' : '');
      btn.textContent = st.stage + '. ' + st.label;
      btn.addEventListener('click', () => {
        state.previewGrowthStage = st.stage;
        saveState();
        renderMangroveView();
      });
      pillsWrap.appendChild(btn);
    });

    const realTrees = state.mangroveTrees.filter(t => !t.isDemo);
    const verifiedCount = realTrees.filter(t => t.isVerified).length;
    const totalRedeemedMangrovePts = realTrees.reduce((sum, t) => sum + t.cost, 0);

    document.getElementById('stat-mgr-points').textContent = formatNumber(totalRedeemedMangrovePts);
    document.getElementById('stat-mgr-total').textContent = String(realTrees.length);
    document.getElementById('stat-mgr-verified').textContent = String(verifiedCount);
    document.getElementById('stat-mgr-pending').textContent = String(realTrees.length - verifiedCount);

    // Mangrove packages
    const pkgWrap = document.getElementById('mangrove-packages-list');
    pkgWrap.innerHTML = '';
    MANGROVE_PACKAGES.forEach(pkg => {
      const canAfford = state.points >= pkg.cost;
      const card = document.createElement('div');
      card.className = 'reward-card';

      const left = document.createElement('div');
      left.className = 'reward-left';

      const badge = document.createElement('div');
      badge.className = 'reward-badge-box';
      badge.style.background = '#D1FAE5';
      badge.textContent = pkg.cost >= 1500 ? 'PESISIR' : 'BIBIT';

      const info = document.createElement('div');
      info.className = 'reward-info';

      const t = document.createElement('div');
      t.className = 'reward-title';
      t.textContent = pkg.title;

      const d = document.createElement('div');
      d.className = 'reward-subtitle';
      d.textContent = pkg.region + ' — ' + pkg.desc;

      const c = document.createElement('div');
      c.className = 'reward-cost';
      c.textContent = '🪙 ' + formatNumber(pkg.cost) + ' Poin';

      info.appendChild(t);
      info.appendChild(d);
      info.appendChild(c);
      left.appendChild(badge);
      left.appendChild(info);

      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'btn-redeem ' + (canAfford ? 'available' : 'insufficient');
      btn.textContent = canAfford ? 'Tukar' : 'Kurang';
      btn.addEventListener('click', () => handleRedeemMangrovePackage(pkg.id));

      card.appendChild(left);
      card.appendChild(btn);
      pkgWrap.appendChild(card);
    });

    // Tracked mangrove list
    const listWrap = document.getElementById('mangrove-trees-list');
    listWrap.innerHTML = '';
    state.mangroveTrees.forEach(tree => {
      const card = document.createElement('div');
      card.className = 'tree-track-card';

      const top = document.createElement('div');
      top.style.display = 'flex';
      top.style.justifyContent = 'space-between';
      top.style.alignItems = 'center';
      top.style.gap = '8px';

      const idSpan = document.createElement('span');
      idSpan.className = 'tree-id-badge';
      idSpan.textContent = tree.id;

      const statusSpan = document.createElement('span');
      statusSpan.className = 'status-badge ' + (tree.isVerified ? 'status-verified' : 'status-pending');
      statusSpan.textContent = tree.status;

      top.appendChild(idSpan);
      top.appendChild(statusSpan);

      const title = document.createElement('div');
      title.className = 'reward-title';
      title.textContent = tree.packageName;

      const meta = document.createElement('div');
      meta.className = 'reward-subtitle';
      meta.textContent = tree.region + ' • ' + formatNumber(tree.cost) + ' Poin • ' + tree.date;

      const note = document.createElement('div');
      note.style.fontSize = '11.5px';
      note.style.color = '#334155';
      note.textContent = tree.note;

      card.appendChild(top);
      card.appendChild(title);
      card.appendChild(meta);
      card.appendChild(note);

      if (!tree.isVerified) {
        const simBtn = document.createElement('button');
        simBtn.type = 'button';
        simBtn.className = 'btn-small-green';
        simBtn.style.alignSelf = 'flex-start';
        simBtn.textContent = 'Simulasikan Verifikasi Mitra';
        simBtn.addEventListener('click', () => handleVerifyDemoMangrove(tree.id));
        card.appendChild(simBtn);
      }

      listWrap.appendChild(card);
    });
  }

  function renderCartView() {
    const redeemedItems = REWARDS_CATALOG.filter(r => state.redeemedIds.includes(r.id));
    const activeVouchers = redeemedItems.filter(r => r.category === 'Voucher');
    const otherRewards = redeemedItems.filter(r => r.category !== 'Voucher');

    const voucherWrap = document.getElementById('cart-vouchers-list');
    voucherWrap.innerHTML = '';

    const checkoutCard = document.getElementById('cart-checkout-sim');

    if (activeVouchers.length === 0) {
      checkoutCard.style.display = 'none';
      const empty = document.createElement('div');
      empty.className = 'card';
      empty.style.textAlign = 'center';
      empty.innerHTML = '<div style="font-size:28px;margin-bottom:6px;">🎟️</div>' +
        '<div class="card-title" style="margin-bottom:4px;">Belum Ada Voucher Aktif</div>' +
        '<div class="reward-subtitle">Tukar poin di menu ReUse Points untuk mengaktifkan Voucher Belanja atau Voucher Shopping Bag.</div>';
      voucherWrap.appendChild(empty);
    } else {
      checkoutCard.style.display = 'block';
      const selectedVoucher = activeVouchers.find(v => v.id === state.selectedVoucherId) || activeVouchers[0];

      activeVouchers.forEach(v => {
        const isSelected = selectedVoucher && selectedVoucher.id === v.id;
        const card = document.createElement('div');
        card.className = 'reward-card' + (isSelected ? ' redeemed' : '');

        const left = document.createElement('div');
        left.className = 'reward-left';

        const badge = document.createElement('div');
        badge.className = 'reward-badge-box';
        badge.style.background = v.badgeBg;
        badge.textContent = v.badge;

        const info = document.createElement('div');
        info.className = 'reward-info';

        const t = document.createElement('div');
        t.className = 'reward-title';
        t.textContent = v.title;

        const s = document.createElement('div');
        s.className = 'reward-subtitle';
        s.textContent = v.subtitle;

        const tag = document.createElement('span');
        tag.className = 'active-cart-tag';
        tag.textContent = isSelected ? 'Dipilih untuk Checkout' : 'Aktif • Siap Dipakai';

        info.appendChild(t);
        info.appendChild(s);
        info.appendChild(tag);
        left.appendChild(badge);
        left.appendChild(info);

        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'btn-redeem ' + (isSelected ? 'redeemed' : 'available');
        btn.textContent = isSelected ? 'Dipilih' : 'Pakai';
        btn.disabled = isSelected;
        btn.addEventListener('click', () => handleUseVoucherInCart(v.id));

        card.appendChild(left);
        card.appendChild(btn);
        voucherWrap.appendChild(card);
      });

      const subtotal = 120000;
      const discount = selectedVoucher ? (selectedVoucher.discount || 0) : 0;
      const total = Math.max(0, subtotal - discount);
      document.getElementById('sim-checkout-voucher-name').textContent = selectedVoucher.title;
      document.getElementById('sim-checkout-discount').textContent = '-Rp' + formatNumber(discount);
      document.getElementById('sim-checkout-total').textContent = 'Rp' + formatNumber(total);
    }

    const otherWrap = document.getElementById('cart-other-rewards-list');
    otherWrap.innerHTML = '';
    if (otherRewards.length === 0) {
      otherWrap.innerHTML = '<div class="reward-subtitle">Belum ada produk atau donasi poin yang ditukar.</div>';
    } else {
      otherRewards.forEach(item => {
        const row = document.createElement('div');
        row.className = 'history-row';
        const left = document.createElement('div');
        left.className = 'history-left';
        const ic = document.createElement('div');
        ic.className = 'history-icon';
        ic.textContent = item.category === 'Produk' ? '🎁' : '🌱';
        const txt = document.createElement('div');
        const tt = document.createElement('div');
        tt.className = 'history-title';
        tt.textContent = item.title;
        const mt = document.createElement('div');
        mt.className = 'history-meta';
        mt.textContent = item.category + ' • Status: Ditukar (' + formatNumber(item.cost) + ' Poin)';
        txt.appendChild(tt);
        txt.appendChild(mt);
        left.appendChild(ic);
        left.appendChild(txt);
        row.appendChild(left);
        otherWrap.appendChild(row);
      });
    }
  }

  function renderHistoryView() {
    document.getElementById('history-balance-summary').textContent = formatNumber(state.points) + ' Poin';
    const wrap = document.getElementById('points-history-list');
    wrap.innerHTML = '';
    state.history.forEach(entry => {
      const row = document.createElement('div');
      row.className = 'history-row';

      const left = document.createElement('div');
      left.className = 'history-left';

      const icon = document.createElement('div');
      icon.className = 'history-icon';
      icon.textContent = entry.icon;

      const textCol = document.createElement('div');
      const title = document.createElement('div');
      title.className = 'history-title';
      title.textContent = entry.title;

      const meta = document.createElement('div');
      meta.className = 'history-meta';
      meta.textContent = entry.meta;

      textCol.appendChild(title);
      textCol.appendChild(meta);
      left.appendChild(icon);
      left.appendChild(textCol);

      const delta = document.createElement('div');
      delta.className = entry.delta >= 0 ? 'history-delta-plus' : 'history-delta-minus';
      delta.textContent = (entry.delta >= 0 ? '+' : '') + formatNumber(entry.delta) + ' Poin';

      row.appendChild(left);
      row.appendChild(delta);
      wrap.appendChild(row);
    });
  }

  function renderHomeView() {
    document.getElementById('home-points-display').textContent = formatNumber(state.points) + ' Poin';
    const grid = document.getElementById('home-products-grid');
    grid.innerHTML = '';
    SAMPLE_PRODUCTS.forEach(prod => {
      const card = document.createElement('div');
      card.className = 'mini-product-card';

      const img = document.createElement('div');
      img.className = 'mini-product-emoji';
      img.textContent = prod.emoji;

      const name = document.createElement('div');
      name.className = 'reward-title';
      name.textContent = prod.name;

      const price = document.createElement('div');
      price.style.fontSize = '12.5px';
      price.style.fontWeight = '800';
      price.style.color = '#166534';
      price.textContent = 'Rp' + formatNumber(prod.price);

      const meta = document.createElement('div');
      meta.className = 'reward-subtitle';
      meta.textContent = 'AI Score ' + prod.score + ' • ' + prod.loc;

      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'btn-small-green';
      btn.textContent = 'Beli (+100 Poin)';
      btn.addEventListener('click', () => {
        state.points += 100;
        addHistoryEntry('🛍️', 'Beli ' + prod.name, 'Transaksi Terverifikasi • ' + formattedNow(), 100);
        saveState();
        renderAll();
        showToast('Pembelian ' + prod.name + ' berhasil! +100 ReUse Points.');
      });

      card.appendChild(img);
      card.appendChild(name);
      card.appendChild(price);
      card.appendChild(meta);
      card.appendChild(btn);
      grid.appendChild(card);
    });
  }

  function renderAll() {
    renderTopBarAndNav();
    renderPointsView();
    renderMangroveView();
    renderCartView();
    renderHistoryView();
    renderHomeView();
  }

  function bindEvents() {
    document.querySelectorAll('.nav-item').forEach(btn => {
      btn.addEventListener('click', () => {
        state.activeNav = btn.dataset.nav;
        saveState();
        renderTopBarAndNav();
      });
    });

    document.getElementById('btn-topbar-points').addEventListener('click', () => {
      state.activeNav = 'points';
      saveState();
      renderTopBarAndNav();
    });

    document.getElementById('btn-claim-daily').addEventListener('click', handleDailyClaim);
    document.getElementById('btn-sim-donate').addEventListener('click', handleSimulateDonation);
    document.getElementById('btn-sim-tx').addEventListener('click', handleSimulateTransaction);

    document.getElementById('btn-mangrove-single').addEventListener('click', () => handleRedeemMangrovePackage('mangrove_single'));
    document.getElementById('btn-mangrove-pesisir').addEventListener('click', () => handleRedeemMangrovePackage('mangrove_pesisir'));

    document.getElementById('btn-open-mangrove-tab').addEventListener('click', () => {
      state.activeNav = 'mangrove';
      saveState();
      renderTopBarAndNav();
    });

    document.getElementById('btn-open-history-from-points').addEventListener('click', () => {
      state.activeNav = 'history';
      saveState();
      renderTopBarAndNav();
    });

    document.getElementById('btn-open-cart-from-strip').addEventListener('click', () => {
      state.activeNav = 'cart';
      saveState();
      renderTopBarAndNav();
    });

    document.getElementById('btn-sim-checkout').addEventListener('click', handleSimulateCheckoutWithVoucher);

    document.getElementById('btn-home-to-points').addEventListener('click', () => {
      state.activeNav = 'points';
      saveState();
      renderTopBarAndNav();
    });

    document.getElementById('btn-home-sim-donate').addEventListener('click', handleSimulateDonation);

    document.getElementById('btn-reset-demo-desktop').addEventListener('click', resetDemoState);
    document.getElementById('btn-reset-demo-history').addEventListener('click', resetDemoState);

    document.getElementById('modal-cancel-btn').addEventListener('click', closeConfirmModal);
    document.getElementById('modal-confirm-btn').addEventListener('click', () => {
      const action = pendingConfirmAction;
      closeConfirmModal();
      if (typeof action === 'function') action();
    });
  }

  document.addEventListener('DOMContentLoaded', () => {
    bindEvents();
    renderAll();
  });
})();
