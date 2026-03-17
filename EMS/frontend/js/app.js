// ─── CONFIG ───────────────────────────────────────────────────────────────────
const API = 'http://localhost:8080/api';

// ─── STATE ────────────────────────────────────────────────────────────────────
let state = {
  user: null,
  token: null,
  events: [],
  myRegistrations: [],
  myEvents: [],
  currentPage: 'home'
};

// ─── INIT ─────────────────────────────────────────────────────────────────────
window.addEventListener('DOMContentLoaded', () => {
  loadSession();
  renderNav();
  navigate('home');
  loadHomeEvents();
});

// ─── SESSION ──────────────────────────────────────────────────────────────────
function loadSession() {
  const saved = sessionStorage.getItem('ems_auth');
  if (saved) {
    const parsed = JSON.parse(saved);
    state.user = parsed;
    state.token = parsed.token;
  }
}

function saveSession(data) {
  state.user = data;
  state.token = data.token;
  sessionStorage.setItem('ems_auth', JSON.stringify(data));
}

function clearSession() {
  state.user = null;
  state.token = null;
  sessionStorage.removeItem('ems_auth');
}

// ─── API HELPER ───────────────────────────────────────────────────────────────
async function api(path, method = 'GET', body = null) {
  const opts = {
    method,
    headers: { 'Content-Type': 'application/json' }
  };
  if (state.token) opts.headers['Authorization'] = 'Bearer ' + state.token;
  if (body) opts.body = JSON.stringify(body);
  const res = await fetch(API + path, opts);
  const json = await res.json().catch(() => null);
  if (!res.ok) throw new Error(json?.message || 'Request failed');
  return json;
}

// ─── NAVIGATION ───────────────────────────────────────────────────────────────
function navigate(page) {
  state.currentPage = page;
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  const el = document.getElementById('page-' + page);
  if (el) el.classList.add('active');
  document.querySelectorAll('.nav-link').forEach(l => {
    l.classList.toggle('active', l.dataset.page === page);
  });
  window.scrollTo({ top: 0, behavior: 'smooth' });

  if (page === 'events') loadEventsPage();
  if (page === 'dashboard') loadDashboard();
  if (page === 'auth') renderAuthPage();
}

// ─── NAV RENDER ───────────────────────────────────────────────────────────────
function renderNav() {
  const navUser = document.getElementById('nav-user');
  const navAuth = document.getElementById('nav-auth');
  if (state.user) {
    navUser.classList.add('show');
    navUser.querySelector('.nav-avatar').textContent = state.user.name.charAt(0).toUpperCase();
    navUser.querySelector('.nav-name').textContent = state.user.name;
    navUser.querySelector('.nav-role').textContent = state.user.role;
    navAuth.innerHTML = `<button class="btn btn-ghost btn-sm" onclick="logout()">Sign out</button>`;
    document.querySelectorAll('.auth-required').forEach(el => el.style.display = '');
    document.querySelectorAll('.guest-only').forEach(el => el.style.display = 'none');
  } else {
    navUser.classList.remove('show');
    navAuth.innerHTML = `<button class="btn btn-outline btn-sm" onclick="navigate('auth')">Sign in</button>
      <button class="btn btn-primary btn-sm" onclick="navigate('auth')">Get started</button>`;
    document.querySelectorAll('.auth-required').forEach(el => el.style.display = 'none');
    document.querySelectorAll('.guest-only').forEach(el => el.style.display = '');
  }
}

function logout() {
  clearSession();
  renderNav();
  navigate('home');
  toast('Signed out', 'success');
}

// ─── HOME PAGE ────────────────────────────────────────────────────────────────
async function loadHomeEvents() {
  const grid = document.getElementById('home-events-grid');
  if (!grid) return;
  grid.innerHTML = `<div class="loading"><div class="spinner"></div> Loading events…</div>`;
  try {
    const res = await api('/events/available');
    const events = (res.data || []).slice(0, 6);
    state.events = res.data || [];
    if (events.length === 0) {
      grid.innerHTML = emptyState('No events yet', 'Check back soon for upcoming events.');
      return;
    }
    grid.innerHTML = events.map(eventCard).join('');
  } catch (e) {
    grid.innerHTML = emptyState('Could not load events', 'Make sure the backend is running on port 8080.');
  }
}

// ─── EVENTS PAGE ──────────────────────────────────────────────────────────────
let eventsFilter = 'ALL';
let eventsSearch = '';

async function loadEventsPage() {
  const grid = document.getElementById('events-grid');
  if (!grid) return;
  grid.innerHTML = `<div class="loading"><div class="spinner"></div> Loading…</div>`;
  try {
    const res = await api('/events');
    state.events = res.data || [];
    renderEventsGrid();
  } catch (e) {
    grid.innerHTML = emptyState('Could not load events', e.message);
  }
}

function renderEventsGrid() {
  const grid = document.getElementById('events-grid');
  let filtered = state.events;
  if (eventsFilter !== 'ALL') filtered = filtered.filter(e => e.category === eventsFilter);
  if (eventsSearch) {
    const s = eventsSearch.toLowerCase();
    filtered = filtered.filter(e => e.title.toLowerCase().includes(s) || (e.location || '').toLowerCase().includes(s));
  }
  if (filtered.length === 0) {
    grid.innerHTML = emptyState('No events found', 'Try adjusting your filters.');
    return;
  }
  grid.innerHTML = filtered.map(eventCard).join('');
}

function setFilter(cat) {
  eventsFilter = cat;
  document.querySelectorAll('.filter-btn').forEach(b => {
    b.classList.toggle('active', b.dataset.cat === cat);
  });
  renderEventsGrid();
}

function onSearch(val) {
  eventsSearch = val;
  renderEventsGrid();
}

// ─── EVENT CARD ───────────────────────────────────────────────────────────────
function eventCard(e) {
  const cat = (e.category || 'OTHER').toLowerCase();
  const pct = Math.round((e.availableSeats / e.capacity) * 100);
  const fillClass = pct < 20 ? 'full' : pct < 50 ? 'warn' : '';
  const priceStr = e.ticketPrice === 0 ? '<span class="event-price free">Free</span>'
    : `<span class="event-price">₹${e.ticketPrice.toLocaleString()}</span>`;
  const date = formatDate(e.startDateTime);
  return `
    <div class="event-card" onclick="openEventModal(${e.id})">
      <div class="event-card-top">
        <span class="event-category cat-${cat}">${e.category || 'OTHER'}</span>
        ${priceStr}
      </div>
      <div class="event-title">${esc(e.title)}</div>
      <div class="event-meta">
        <div class="event-meta-row">
          ${iconCal()} ${date}
        </div>
        <div class="event-meta-row">
          ${iconPin()} ${esc(e.location)}
        </div>
        <div class="event-meta-row">
          ${iconUser()} ${esc(e.organizerName)}
        </div>
      </div>
      <div class="event-card-footer">
        <div class="event-seats">
          <strong>${e.availableSeats}</strong> / ${e.capacity} seats left
          <div class="seats-bar"><div class="seats-bar-fill ${fillClass}" style="width:${pct}%"></div></div>
        </div>
        <span class="status-badge status-${(e.status || 'upcoming').toLowerCase()}">${e.status}</span>
      </div>
    </div>`;
}

// ─── EVENT MODAL ──────────────────────────────────────────────────────────────
async function openEventModal(id) {
  try {
    const res = await api('/events/' + id);
    const e = res.data;
    const modal = document.getElementById('event-modal');
    const cat = (e.category || 'OTHER').toLowerCase();
    const isRegistered = state.myRegistrations.some(r => r.eventTitle === e.title && r.status === 'CONFIRMED');
    const canRegister = state.user && e.status === 'UPCOMING' && e.availableSeats > 0 && !isRegistered;
    const isFull = e.availableSeats <= 0;

    document.getElementById('modal-body').innerHTML = `
      <div class="event-detail-top">
        <span class="event-category cat-${cat}">${e.category || 'OTHER'}</span>
        <span class="status-badge status-${(e.status || '').toLowerCase()}">${e.status}</span>
      </div>
      <div class="event-detail-title">${esc(e.title)}</div>
      <p class="event-desc">${esc(e.description || 'No description provided.')}</p>
      <div class="event-detail-grid">
        <div class="event-detail-item"><label>Date</label><span>${formatDate(e.startDateTime)}</span></div>
        <div class="event-detail-item"><label>End time</label><span>${formatDate(e.endDateTime)}</span></div>
        <div class="event-detail-item"><label>Venue</label><span>${esc(e.location)}</span></div>
        <div class="event-detail-item"><label>Capacity</label><span>${e.availableSeats} / ${e.capacity} available</span></div>
        <div class="event-detail-item"><label>Organizer</label><span>${esc(e.organizerName)}</span></div>
        <div class="event-detail-item"><label>Category</label><span>${e.category || 'N/A'}</span></div>
      </div>
      <div class="event-detail-footer">
        <div>
          <div class="${e.ticketPrice === 0 ? 'price-display free-price' : 'price-display'}">
            ${e.ticketPrice === 0 ? 'Free' : '₹' + e.ticketPrice.toLocaleString()}
          </div>
          <div style="font-size:0.75rem;color:var(--text3);margin-top:2px">per ticket</div>
        </div>
        <div style="display:flex;gap:8px;flex-wrap:wrap">
          ${isRegistered ? `<span class="btn btn-outline btn-sm" style="cursor:default">✓ Registered</span>` : ''}
          ${isFull && !isRegistered ? `<span class="btn btn-ghost btn-sm" style="cursor:default">Sold out</span>` : ''}
          ${canRegister ? `<button class="btn btn-primary" onclick="registerForEvent(${e.id})">Register now</button>` : ''}
          ${!state.user ? `<button class="btn btn-primary" onclick="closeModal('event-modal');navigate('auth')">Sign in to register</button>` : ''}
        </div>
      </div>`;
    modal.classList.add('open');
  } catch (err) {
    toast('Failed to load event details', 'error');
  }
}

function closeModal(id) {
  document.getElementById(id).classList.remove('open');
}

// ─── REGISTER FOR EVENT ───────────────────────────────────────────────────────
async function registerForEvent(eventId) {
  try {
    const res = await api('/registrations/event/' + eventId, 'POST');
    toast('Registered! Confirmation: ' + res.data.confirmationCode, 'success');
    closeModal('event-modal');
    if (state.currentPage === 'dashboard') loadDashboard();
    loadMyRegistrations();
  } catch (e) {
    toast(e.message, 'error');
  }
}

async function loadMyRegistrations() {
  if (!state.token) return;
  try {
    const res = await api('/registrations/my');
    state.myRegistrations = res.data || [];
  } catch (e) {}
}

// ─── DASHBOARD ────────────────────────────────────────────────────────────────
async function loadDashboard() {
  if (!state.user) { navigate('auth'); return; }
  const isOrg = state.user.role === 'ORGANIZER' || state.user.role === 'ADMIN';

  // Load data in parallel
  const [regRes, evRes] = await Promise.all([
    api('/registrations/my').catch(() => ({ data: [] })),
    isOrg ? api('/events/my-events').catch(() => ({ data: [] })) : Promise.resolve({ data: [] })
  ]);
  state.myRegistrations = regRes.data || [];
  state.myEvents = evRes.data || [];

  // Stats
  document.getElementById('dash-total-reg').textContent = state.myRegistrations.length;
  document.getElementById('dash-confirmed').textContent = state.myRegistrations.filter(r => r.status === 'CONFIRMED').length;
  if (isOrg) {
    document.getElementById('dash-my-events').textContent = state.myEvents.length;
    document.getElementById('dash-total-attendees').textContent = state.myEvents.reduce((a, e) => a + (e.attendeeCount || 0), 0);
    document.getElementById('org-stats').style.display = '';
    document.getElementById('my-events-section').style.display = '';
    renderMyEventsTable();
  } else {
    document.getElementById('org-stats').style.display = 'none';
    document.getElementById('my-events-section').style.display = 'none';
  }

  renderMyRegistrationsTable();
  document.getElementById('dash-user-name').textContent = state.user.name;
  document.getElementById('dash-user-email').textContent = state.user.email;
  document.getElementById('dash-user-role').className = 'role-badge role-' + state.user.role.toLowerCase();
  document.getElementById('dash-user-role').textContent = state.user.role;
}

function renderMyRegistrationsTable() {
  const tbody = document.getElementById('registrations-tbody');
  if (state.myRegistrations.length === 0) {
    tbody.innerHTML = `<tr><td colspan="5" style="text-align:center;padding:2rem;color:var(--text3)">No registrations yet</td></tr>`;
    return;
  }
  tbody.innerHTML = state.myRegistrations.map(r => `
    <tr>
      <td><strong>${esc(r.eventTitle)}</strong></td>
      <td>${formatDate(r.eventStartDateTime)}</td>
      <td><code style="font-size:0.8rem;background:var(--surface);padding:2px 7px;border-radius:5px">${r.confirmationCode}</code></td>
      <td><span class="status-badge status-${r.status.toLowerCase()}">${r.status}</span></td>
      <td>${r.status === 'CONFIRMED'
        ? `<button class="btn btn-danger btn-sm" onclick="cancelRegistration(${r.id})">Cancel</button>`
        : '—'}</td>
    </tr>`).join('');
}

async function cancelRegistration(id) {
  if (!confirm('Cancel this registration?')) return;
  try {
    await api('/registrations/' + id, 'DELETE');
    toast('Registration cancelled', 'success');
    loadDashboard();
  } catch (e) {
    toast(e.message, 'error');
  }
}

function renderMyEventsTable() {
  const tbody = document.getElementById('myevents-tbody');
  if (state.myEvents.length === 0) {
    tbody.innerHTML = `<tr><td colspan="5" style="text-align:center;padding:2rem;color:var(--text3)">No events created yet</td></tr>`;
    return;
  }
  tbody.innerHTML = state.myEvents.map(e => `
    <tr>
      <td><strong>${esc(e.title)}</strong></td>
      <td>${formatDate(e.startDateTime)}</td>
      <td>${e.attendeeCount} / ${e.capacity}</td>
      <td><span class="status-badge status-${(e.status || '').toLowerCase()}">${e.status}</span></td>
      <td>
        <button class="btn btn-danger btn-sm" onclick="cancelEvent(${e.id})">Cancel</button>
      </td>
    </tr>`).join('');
}

async function cancelEvent(id) {
  if (!confirm('Cancel this event? All registrations will be affected.')) return;
  try {
    await api('/events/' + id, 'DELETE');
    toast('Event cancelled', 'success');
    loadDashboard();
  } catch (e) {
    toast(e.message, 'error');
  }
}

// ─── CREATE EVENT MODAL ───────────────────────────────────────────────────────
function openCreateEvent() {
  if (!state.user) { navigate('auth'); return; }
  if (state.user.role === 'USER') { toast('Only Organizers can create events', 'error'); return; }
  document.getElementById('create-event-modal').classList.add('open');
}

async function submitCreateEvent(ev) {
  ev.preventDefault();
  const form = ev.target;
  const btn = form.querySelector('[type=submit]');
  btn.disabled = true;
  btn.textContent = 'Creating…';
  try {
    const payload = {
      title: form.title.value,
      description: form.description.value,
      startDateTime: form.startDateTime.value,
      endDateTime: form.endDateTime.value,
      location: form.location.value,
      capacity: parseInt(form.capacity.value),
      ticketPrice: parseFloat(form.ticketPrice.value) || 0,
      category: form.category.value,
      status: 'UPCOMING'
    };
    await api('/events', 'POST', payload);
    toast('Event created successfully!', 'success');
    closeModal('create-event-modal');
    form.reset();
    if (state.currentPage === 'events') loadEventsPage();
    if (state.currentPage === 'dashboard') loadDashboard();
    if (state.currentPage === 'home') loadHomeEvents();
  } catch (e) {
    toast(e.message, 'error');
  } finally {
    btn.disabled = false;
    btn.textContent = 'Create event';
  }
}

// ─── AUTH PAGE ────────────────────────────────────────────────────────────────
let authMode = 'login';

function renderAuthPage() {
  if (state.user) { navigate('dashboard'); return; }
  setAuthMode('login');
}

function setAuthMode(mode) {
  authMode = mode;
  document.querySelectorAll('.auth-tab').forEach(t => {
    t.classList.toggle('active', t.dataset.mode === mode);
  });
  document.getElementById('auth-login-form').style.display = mode === 'login' ? '' : 'none';
  document.getElementById('auth-register-form').style.display = mode === 'register' ? '' : 'none';
}

async function submitLogin(ev) {
  ev.preventDefault();
  const form = ev.target;
  const btn = form.querySelector('[type=submit]');
  btn.disabled = true; btn.textContent = 'Signing in…';
  try {
    const res = await api('/auth/login', 'POST', {
      email: form.email.value,
      password: form.password.value
    });
    saveSession(res.data);
    renderNav();
    toast('Welcome back, ' + res.data.name + '!', 'success');
    navigate('dashboard');
    loadMyRegistrations();
  } catch (e) {
    toast(e.message, 'error');
  } finally {
    btn.disabled = false; btn.textContent = 'Sign in';
  }
}

async function submitRegister(ev) {
  ev.preventDefault();
  const form = ev.target;
  const btn = form.querySelector('[type=submit]');
  btn.disabled = true; btn.textContent = 'Creating account…';
  try {
    const res = await api('/auth/register', 'POST', {
      name: form.name.value,
      email: form.email.value,
      password: form.password.value,
      role: form.role.value
    });
    saveSession(res.data);
    renderNav();
    toast('Account created! Welcome, ' + res.data.name + '!', 'success');
    navigate('dashboard');
  } catch (e) {
    toast(e.message, 'error');
  } finally {
    btn.disabled = false; btn.textContent = 'Create account';
  }
}

// ─── TOAST ────────────────────────────────────────────────────────────────────
function toast(msg, type = 'success') {
  const container = document.getElementById('toasts');
  const t = document.createElement('div');
  t.className = `toast ${type}`;
  t.innerHTML = `<span class="toast-icon">${type === 'success' ? '✓' : '✕'}</span> ${esc(msg)}`;
  container.appendChild(t);
  setTimeout(() => t.remove(), 4000);
}

// ─── HELPERS ──────────────────────────────────────────────────────────────────
function esc(str) {
  if (!str) return '';
  return str.toString().replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}

function formatDate(dt) {
  if (!dt) return '—';
  return new Date(dt).toLocaleString('en-IN', { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
}

function iconCal() {
  return `<svg width="13" height="13" viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5">
    <rect x="1" y="2" width="14" height="13" rx="2"/><path d="M5 1v2M11 1v2M1 6h14"/>
  </svg>`;
}
function iconPin() {
  return `<svg width="13" height="13" viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5">
    <path d="M8 1C5.8 1 4 2.8 4 5c0 3 4 9 4 9s4-6 4-9c0-2.2-1.8-4-4-4z"/>
    <circle cx="8" cy="5" r="1.5"/>
  </svg>`;
}
function iconUser() {
  return `<svg width="13" height="13" viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5">
    <circle cx="8" cy="5" r="3"/>
    <path d="M2 14c0-3.3 2.7-6 6-6s6 2.7 6 6"/>
  </svg>`;
}

function emptyState(title, sub) {
  return `<div class="empty" style="grid-column:1/-1">
    <div class="empty-icon">◎</div>
    <div class="empty-title">${title}</div>
    <div class="empty-sub">${sub}</div>
  </div>`;
}
