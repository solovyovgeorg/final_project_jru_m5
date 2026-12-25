const API = '';
const TOKEN_KEYS = { access: 'taskapp.accessToken', refresh: 'taskapp.refreshToken' };
const state = { accessToken: localStorage.getItem(TOKEN_KEYS.access), refreshToken: localStorage.getItem(TOKEN_KEYS.refresh), user: null, tasks: [], users: [], currentUserId: null, toastTimer: null };

const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];

function saveTokens(access, refresh) {
  state.accessToken = access;
  state.refreshToken = refresh;
  if (access) localStorage.setItem(TOKEN_KEYS.access, access); else localStorage.removeItem(TOKEN_KEYS.access);
  if (refresh) localStorage.setItem(TOKEN_KEYS.refresh, refresh); else localStorage.removeItem(TOKEN_KEYS.refresh);
}
function clearSession() { saveTokens(null, null); state.user = null; state.tasks = []; state.users = []; }
function parseJwt(token) {
  try {
    const part = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(decodeURIComponent(atob(part).split('').map(c => '%' + c.charCodeAt(0).toString(16).padStart(2, '0')).join('')));
  } catch { return {}; }
}
function getRoles() {
  const claims = parseJwt(state.accessToken || '');
  const roles = claims.roles ?? claims.authorities ?? claims.authority ?? [];
  return (Array.isArray(roles) ? roles : [roles]).map(role => typeof role === 'string' ? role : role?.authority).filter(Boolean).map(role => role.replace(/^ROLE_/, '').toUpperCase());
}
function currentUserId() {
  const claims = parseJwt(state.accessToken || '');
  const subject = claims.sub ?? claims.userId ?? claims.user_id;
  return subject == null ? null : String(subject);
}
function isAdmin() { return getRoles().includes('ADMIN'); }
function showToast(message) {
  const toast = $('#toast'); toast.textContent = message; toast.classList.add('show');
  clearTimeout(state.toastTimer); state.toastTimer = setTimeout(() => toast.classList.remove('show'), 3200);
}
function setMessage(element, message, success = false) {
  element.textContent = message || ''; element.classList.toggle('success', success);
}
function escapeHtml(value = '') {
  return String(value).replace(/[&<>"']/g, char => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[char]));
}
function formatDate(value) {
  if (!value) return '—';
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? String(value) : new Intl.DateTimeFormat('ru-RU', { dateStyle: 'medium', timeStyle: 'short' }).format(date);
}
function statusLabel(status) {
  return ({ NEW: 'Новая', ACTIVE: 'Активная', EXPIRED: 'Просрочена', ARCHIVED: 'Архив' })[status] || status || 'Неизвестно';
}
function statusClass(status) { return `status-${String(status || '').toLowerCase()}`; }

async function api(path, options = {}, retry = true) {
  const headers = new Headers(options.headers || {});
  if (options.body && !(options.body instanceof FormData) && !headers.has('Content-Type')) headers.set('Content-Type', 'application/json');
  if (state.accessToken && !options.noAuth) headers.set('Authorization', `Bearer ${state.accessToken}`);
  const response = await fetch(`${API}${path}`, { ...options, headers });
  if ((response.status === 401 || response.status === 403) && retry && state.refreshToken && !options.noRefresh) {
    const refreshed = await refreshTokens();
    if (refreshed) return api(path, options, false);
  }
  if (!response.ok) {
    let message = `HTTP ${response.status}`;
    const contentType = response.headers.get('content-type') || '';
    try {
      if (contentType.includes('application/json')) {
        const data = await response.json(); message = data.message || data.error || message;
      } else {
        const text = await response.text(); if (text) message = text;
      }
    } catch { /* keep HTTP status */ }
    const error = new Error(message); error.status = response.status; throw error;
  }
  if (response.status === 204) return null;
  const type = response.headers.get('content-type') || '';
  if (type.includes('application/json')) return response.json();
  return response.text();
}
async function refreshTokens() {
  if (!state.refreshToken) return false;
  try {
    const response = await fetch('/auth/refresh', { method: 'POST', headers: { Authorization: `Bearer ${state.refreshToken}` } });
    if (!response.ok) { clearSession(); showAuth(); return false; }
    const data = await response.json(); saveTokens(data.accessToken, data.refreshToken); return true;
  } catch { clearSession(); showAuth(); return false; }
}
function showAuth() {
  $('#auth-view').classList.remove('hidden'); $('#app-view').classList.add('hidden');
  $('#session-area').innerHTML = '';
}
function showApp() {
  $('#auth-view').classList.add('hidden'); $('#app-view').classList.remove('hidden');
  const claims = parseJwt(state.accessToken || '');
  const username = claims.username || claims.name || claims.preferred_username || 'Пользователь';
  $('#welcome-title').textContent = `Здравствуйте, ${username}`;
  $('#session-area').innerHTML = `<span class="session-name">${escapeHtml(username)}</span><button id="logout-button" class="button secondary small-button" type="button">Выйти</button>`;
  $('#logout-button').addEventListener('click', () => { clearSession(); showAuth(); setMessage($('#auth-message'), ''); });
  $('#admin-view').classList.add('hidden'); $('#tasks-view').classList.remove('hidden');
  $$('.main-tab').forEach(tab => tab.classList.toggle('active', tab.dataset.view === 'tasks'));
  loadTasks();
}
async function loadTasks() {
  const list = $('#tasks-list'); list.innerHTML = '<p class="muted">Загружаем задачи…</p>'; $('#tasks-empty').classList.add('hidden');
  try {
    const sortBy = $('#sort-select').value;
    const data = await api(`/tasks/?sortBy=${encodeURIComponent(sortBy)}`);
    state.tasks = Array.isArray(data) ? data : [];
    renderTasks();
  } catch (error) {
    list.innerHTML = `<p class="muted">Не удалось загрузить задачи: ${escapeHtml(error.message)}</p>`;
    if (error.status === 403) showToast('Доступ запрещён. Проверьте токен и роль USER.');
  }
}
function renderTasks() {
  const list = $('#tasks-list'); list.innerHTML = '';
  $('#tasks-empty').classList.toggle('hidden', state.tasks.length !== 0);
  if (!state.tasks.length) return;
  for (const task of state.tasks) {
    const card = document.createElement('article'); card.className = 'task-card';
    card.innerHTML = `<div class="task-main"><button class="task-title" type="button" data-task-id="${escapeHtml(task.id)}">${escapeHtml(task.title)}</button><div class="task-meta"><span>Создана: ${escapeHtml(formatDate(task.createdAt))}</span><span>Дедлайн: ${escapeHtml(formatDate(task.deadline))}</span></div></div><span class="status ${statusClass(task.taskStatus)}">${escapeHtml(statusLabel(task.taskStatus))}</span><div class="task-actions"><button class="button secondary small-button" type="button" data-open-task="${escapeHtml(task.id)}">Подробнее</button><button class="button secondary small-button" type="button" data-delete-task="${escapeHtml(task.id)}">Удалить</button></div>`;
    list.append(card);
  }
  $$('[data-open-task], [data-task-id]', list).forEach(button => button.addEventListener('click', () => openTask(button.dataset.openTask || button.dataset.taskId)));
  $$('[data-delete-task]', list).forEach(button => button.addEventListener('click', () => deleteTask(button.dataset.deleteTask)));
}
async function openTask(id) {
  try {
    const task = await api(`/tasks/${encodeURIComponent(id)}`);
    $('#detail-title').textContent = task.title || 'Детали задачи';
    $('#task-detail-content').innerHTML = `<div class="detail-grid">${detailItem('ID', task.id)}${detailItem('Статус', statusLabel(task.taskStatus))}${detailItem('Создана', formatDate(task.createdAt))}${detailItem('Дедлайн', formatDate(task.deadline))}${detailItem('Автор', task.authorId)}${detailItem('Описание', task.description)}</div>`;
    $('#task-detail-dialog').showModal();
  } catch (error) { showToast(error.message); }
}
function detailItem(label, value) { return `<div class="detail-item"><div class="detail-label">${escapeHtml(label)}</div><div class="detail-value">${escapeHtml(value ?? '—')}</div></div>`; }
async function deleteTask(id) {
  if (!confirm(`Удалить задачу №${id}?`)) return;
  try { await api(`/tasks/${encodeURIComponent(id)}`, { method: 'DELETE' }); showToast('Задача удалена'); await loadTasks(); }
  catch (error) { showToast(`Не удалось удалить задачу: ${error.message}`); }
}
async function createTask(form) {
  const data = new FormData(form); const localDate = data.get('deadline');
  const deadline = new Date(localDate);
  if (Number.isNaN(deadline.getTime())) throw new Error('Укажите корректный дедлайн.');
  const body = { title: data.get('title').trim(), description: data.get('description').trim(), deadline: deadline.toISOString() };
  await api('/tasks/', { method: 'POST', body: JSON.stringify(body) });
  $('#task-dialog').close(); form.reset(); setMessage($('#task-form-message'), ''); showToast('Задача создана'); await loadTasks();
}

async function loadUsers() {
  const container = $('#users-list'); container.innerHTML = '<p class="muted">Загружаем пользователей…</p>';
  try { const data = await api('/auth/admin/users'); state.users = Array.isArray(data) ? data : []; renderUsers(); }
  catch (error) { 
    if (error.status === 403) { container.innerHTML = '<p class="muted">Доступ запрещён.</p>'; return; } 
    container.innerHTML = `<p class="muted">Не удалось загрузить пользователей: ${escapeHtml(error.message)}</p>`; }
}
function renderUsers() {
  const container = $('#users-list'); container.innerHTML = '';
  if (!state.users.length) { container.innerHTML = '<p class="muted">Пользователи не найдены.</p>'; return; }
  for (const user of state.users) {
    const roles = (user.roles || []).map(role => role.authority || role).filter(Boolean);
    const card = document.createElement('article'); card.className = 'user-card';
    card.innerHTML = `<div class="task-main"><div class="user-name">${escapeHtml(user.name || `Пользователь ${user.id}`)}</div><div class="user-sub">ID: ${escapeHtml(user.id)} · ${escapeHtml(user.email || 'Email не указан')}</div><div class="role-list">${roles.map(role => `<span class="role-chip">${escapeHtml(role)}</span>`).join('')}</div></div><div class="user-actions"><button class="button secondary small-button" data-user-details="${escapeHtml(user.id)}" type="button">Управление</button></div>`;
    container.append(card);
  }
  $$('[data-user-details]', container).forEach(button => button.addEventListener('click', () => openUser(button.dataset.userDetails)));
}
async function openUser(id) {
  try {
    const user = await api(`/auth/admin/users/${encodeURIComponent(id)}`);
    const roles = (user.roles || []).map(role => role.authority || role).filter(Boolean);
    $('#user-dialog-title').textContent = user.name || `Пользователь ${user.id}`;
    $('#user-detail-content').innerHTML = `<div class="detail-grid">${detailItem('ID', user.id)}${detailItem('Имя', user.name)}${detailItem('Email', user.email)}${detailItem('Роли', roles.join(', ') || 'Нет ролей')}</div><div class="admin-controls"><select id="role-select"><option value="user">USER</option><option value="admin">ADMIN</option></select><button id="add-role-button" class="button secondary small-button" type="button">Добавить роль</button><button id="remove-role-button" class="button secondary small-button" type="button">Удалить роль</button></div><div class="admin-controls"><button id="delete-user-button" class="button secondary small-button" type="button">Удалить пользователя</button></div>`;
    $('#user-dialog').showModal();
    $('#add-role-button').addEventListener('click', () => changeRole(id, 'add'));
    $('#remove-role-button').addEventListener('click', () => changeRole(id, 'remove'));
    $('#delete-user-button').addEventListener('click', () => deleteUser(id));
  } catch (error) { showToast(error.message); }
}
async function changeRole(id, action) {
  const role = $('#role-select').value;
  try {
    await api(`/auth/admin/users/${encodeURIComponent(id)}/roles`, { method: action === 'add' ? 'PATCH' : 'DELETE', headers: { 'Content-Type': 'text/plain' }, body: role });
    showToast(action === 'add' ? 'Роль добавлена' : 'Роль удалена');
    await loadUsers(); await openUser(id);
  } catch (error) { showToast(error.message); }
}
async function deleteUser(id) {
  if (!confirm(`Удалить пользователя №${id}?`)) return;
  try { await api(`/auth/admin/users/${encodeURIComponent(id)}`, { method: 'DELETE' }); $('#user-dialog').close(); showToast('Пользователь удалён'); await loadUsers(); }
  catch (error) { showToast(error.message); }
}

function switchAuthTab(tabName) {
  $$('.tab').forEach(tab => tab.classList.toggle('active', tab.dataset.authTab === tabName));
  $('#login-form').classList.toggle('hidden', tabName !== 'login'); $('#register-form').classList.toggle('hidden', tabName !== 'register');
  setMessage($('#auth-message'), '');
}
$('#login-form').addEventListener('submit', async event => {
  event.preventDefault(); const button = $('button[type="submit"]', event.currentTarget); button.disabled = true;
  try {
    const form = new FormData(event.currentTarget);
    const result = await api('/auth/login', { method: 'POST', noAuth: true, noRefresh: true, body: JSON.stringify({ name: form.get('name').trim(), password: form.get('password') }) });
    saveTokens(result.accessToken, result.refreshToken); showApp();
  } catch (error) { setMessage($('#auth-message'), error.message); }
  finally { button.disabled = false; }
});
$('#register-form').addEventListener('submit', async event => {
  event.preventDefault(); const button = $('button[type="submit"]', event.currentTarget); button.disabled = true;
  try {
    const form = new FormData(event.currentTarget);
    await api('/auth/register', { method: 'POST', noAuth: true, noRefresh: true, body: JSON.stringify({ name: form.get('name').trim(), password: form.get('password'), email: form.get('email').trim() }) });
    switchAuthTab('login'); $('#login-form [name="name"]').value = form.get('name').trim(); setMessage($('#auth-message'), 'Аккаунт создан. Теперь войдите.', true); event.currentTarget.reset();
  } catch (error) { setMessage($('#auth-message'), error.message); }
  finally { button.disabled = false; }
});
$$('[data-auth-tab]').forEach(tab => tab.addEventListener('click', () => switchAuthTab(tab.dataset.authTab)));
$('#new-task-button').addEventListener('click', () => $('#task-dialog').showModal());
$('#empty-create-button').addEventListener('click', () => $('#task-dialog').showModal());
$('#task-form').addEventListener('submit', async event => {
  event.preventDefault(); const button = $('button[type="submit"]', event.currentTarget); button.disabled = true;
  try { await createTask(event.currentTarget); }
  catch (error) { setMessage($('#task-form-message'), error.message); }
  finally { button.disabled = false; }
});
$('#sort-select').addEventListener('change', loadTasks);
$('#load-users-button').addEventListener('click', loadUsers);
$$('[data-view]').forEach(tab => tab.addEventListener('click', () => {
  const view = tab.dataset.view;
  $$('.main-tab').forEach(item => item.classList.toggle('active', item === tab));
  $('#tasks-view').classList.toggle('hidden', view !== 'tasks'); $('#admin-view').classList.toggle('hidden', view !== 'admin');
  if (view === 'admin') loadUsers();
}));
$$('[data-close]').forEach(button => button.addEventListener('click', () => $(`#${button.dataset.close}`).close()));
$$('dialog').forEach(dialog => dialog.addEventListener('click', event => { if (event.target === dialog) dialog.close(); }));

(async function init() {
  if (state.accessToken) {
    const claims = parseJwt(state.accessToken);
    if (claims.exp && claims.exp * 1000 < Date.now() && state.refreshToken) await refreshTokens();
    if (state.accessToken) showApp(); else showAuth();
  } else showAuth();
})();
