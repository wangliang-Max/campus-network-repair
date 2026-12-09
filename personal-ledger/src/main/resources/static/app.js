const state = {
  token: localStorage.getItem('ledger_token') || '',
  user: JSON.parse(localStorage.getItem('ledger_user') || 'null'),
  categories: [],
  bills: [],
  editingId: null,
};

const $ = (id) => document.getElementById(id);
const money = (value) => Number(value || 0).toFixed(2);
const currentMonth = () => {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
};

async function api(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (state.token) headers.Authorization = `Bearer ${state.token}`;
  const response = await fetch(`/api${path}`, { ...options, headers });
  const body = await response.json().catch(() => ({}));
  if (response.status === 401) {
    logout();
    throw new Error('登录已过期');
  }
  if (!response.ok || body.code !== 200) {
    throw new Error(body.message || '请求失败');
  }
  return body.data;
}

function showAuth(message = '') {
  $('authView').classList.remove('hidden');
  $('appView').classList.add('hidden');
  $('authMessage').textContent = message;
}

function showApp() {
  $('authView').classList.add('hidden');
  $('appView').classList.remove('hidden');
  $('hello').textContent = `你好，${state.user?.nickname || state.user?.username || '用户'}`;
}

function logout() {
  state.token = '';
  state.user = null;
  localStorage.removeItem('ledger_token');
  localStorage.removeItem('ledger_user');
  showAuth();
}

async function login(username, password) {
  const data = await api('/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  });
  state.token = data.token;
  state.user = data;
  localStorage.setItem('ledger_token', data.token);
  localStorage.setItem('ledger_user', JSON.stringify(data));
  await enterApp();
}

async function register() {
  const data = await api('/auth/register', {
    method: 'POST',
    body: JSON.stringify({
      username: $('regUsername').value.trim(),
      nickname: $('regNickname').value.trim(),
      password: $('regPassword').value,
    }),
  });
  state.token = data.token;
  state.user = data;
  localStorage.setItem('ledger_token', data.token);
  localStorage.setItem('ledger_user', JSON.stringify(data));
  await enterApp();
}

async function enterApp() {
  showApp();
  $('monthInput').value = currentMonth();
  state.categories = await api('/categories');
  await loadMonth();
}

async function loadMonth() {
  const month = $('monthInput').value || currentMonth();
  const [bills, stats] = await Promise.all([
    api(`/bills?month=${encodeURIComponent(month)}`),
    api(`/stats?month=${encodeURIComponent(month)}`),
  ]);
  state.bills = bills;
  renderStats(stats);
  renderBills();
}

function renderStats(stats) {
  $('incomeValue').textContent = money(stats.income);
  $('expenseValue').textContent = money(stats.expense);
  $('balanceValue').textContent = money(stats.balance);
  const categories = stats.categories || [];
  const max = Math.max(1, ...categories.map((item) => Number(item.amount)));
  $('categoryHint').textContent = categories.length ? `${categories.length} 个分类` : '';
  $('categoryBars').innerHTML = categories.length
    ? categories.map((item) => `
      <div class="bar-row">
        <span class="bar-label" title="${escapeHtml(item.name)}">${escapeHtml(item.name)}</span>
        <div class="bar-track"><div class="bar-fill" style="width:${(Number(item.amount) / max) * 100}%"></div></div>
        <span class="bar-value">${money(item.amount)}</span>
      </div>`).join('')
    : '<div class="empty">本月还没有支出</div>';
}

function renderBills() {
  $('billCount').textContent = `共 ${state.bills.length} 笔`;
  if (!state.bills.length) {
    $('billRows').innerHTML = '<tr><td colspan="6"><div class="empty">本月还没有记录，点击“记一笔”开始</div></td></tr>';
    return;
  }
  $('billRows').innerHTML = state.bills.map((bill) => `
    <tr>
      <td>${bill.billDate}</td>
      <td><span class="tag ${bill.type === 'INCOME' ? 'income' : 'expense'}">${bill.type === 'INCOME' ? '收入' : '支出'}</span></td>
      <td>${escapeHtml(bill.categoryName)}</td>
      <td class="${bill.type === 'INCOME' ? 'amount-income' : 'amount-expense'}">${bill.type === 'INCOME' ? '+' : '-'}${money(bill.amount)}</td>
      <td>${escapeHtml(bill.remark || '')}</td>
      <td>
        <button class="link-btn" onclick="editBill(${bill.id})">编辑</button>
        <button class="link-btn danger" onclick="removeBill(${bill.id})">删除</button>
      </td>
    </tr>`).join('');
}

function escapeHtml(text) {
  return String(text).replace(/[&<>"']/g, (char) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;',
  }[char]));
}

function fillCategories(type, selectedId) {
  const options = state.categories.filter((category) => category.type === type);
  $('billCategory').innerHTML = options.map((category) =>
    `<option value="${category.id}" ${String(category.id) === String(selectedId) ? 'selected' : ''}>${escapeHtml(category.name)}</option>`
  ).join('');
}

function openModal(bill = null) {
  state.editingId = bill?.id || null;
  $('modalTitle').textContent = bill ? '编辑记录' : '记一笔';
  $('billType').value = bill?.type || 'EXPENSE';
  fillCategories($('billType').value, bill?.categoryId);
  $('billAmount').value = bill?.amount || '';
  $('billDate').value = bill?.billDate || new Date().toISOString().slice(0, 10);
  $('billRemark').value = bill?.remark || '';
  $('billMessage').textContent = '';
  $('billModal').classList.remove('hidden');
}

function closeModal() {
  $('billModal').classList.add('hidden');
  state.editingId = null;
}

window.editBill = (id) => {
  const bill = state.bills.find((item) => item.id === id);
  if (bill) openModal(bill);
};

window.removeBill = async (id) => {
  if (!confirm('确定删除这条记录吗？')) return;
  try {
    await api(`/bills/${id}`, { method: 'DELETE' });
    await loadMonth();
  } catch (error) {
    alert(error.message);
  }
};

async function saveBill(event) {
  event.preventDefault();
  const payload = {
    type: $('billType').value,
    categoryId: Number($('billCategory').value),
    amount: Number($('billAmount').value),
    billDate: $('billDate').value,
    remark: $('billRemark').value.trim(),
  };
  try {
    if (state.editingId) {
      await api(`/bills/${state.editingId}`, { method: 'PUT', body: JSON.stringify(payload) });
    } else {
      await api('/bills', { method: 'POST', body: JSON.stringify(payload) });
    }
    closeModal();
    await loadMonth();
  } catch (error) {
    $('billMessage').textContent = error.message;
  }
}

$('loginTab').addEventListener('click', () => {
  $('loginTab').classList.add('active');
  $('registerTab').classList.remove('active');
  $('loginForm').classList.remove('hidden');
  $('registerForm').classList.add('hidden');
});

$('registerTab').addEventListener('click', () => {
  $('registerTab').classList.add('active');
  $('loginTab').classList.remove('active');
  $('registerForm').classList.remove('hidden');
  $('loginForm').classList.add('hidden');
});

$('loginForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  $('authMessage').textContent = '';
  try {
    await login($('loginUsername').value.trim(), $('loginPassword').value);
  } catch (error) {
    $('authMessage').textContent = error.message;
  }
});

$('registerForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  $('authMessage').textContent = '';
  try {
    await register();
  } catch (error) {
    $('authMessage').textContent = error.message;
  }
});

$('logoutBtn').addEventListener('click', logout);
$('monthInput').addEventListener('change', loadMonth);
$('addBtn').addEventListener('click', () => openModal());
$('closeModal').addEventListener('click', closeModal);
$('billForm').addEventListener('submit', saveBill);
$('billType').addEventListener('change', () => fillCategories($('billType').value));

(async function init() {
  if (!state.token) {
    showAuth();
    return;
  }
  try {
    state.user = await api('/auth/me');
    await enterApp();
  } catch {
    logout();
  }
})();
