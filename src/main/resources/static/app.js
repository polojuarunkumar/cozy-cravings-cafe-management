const $ = id => document.getElementById(id);
const money = n => '₹' + Number(n).toFixed(2);
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => `&#${c.charCodeAt(0)};`);
const HOME = { CUSTOMER: 'menu.html', KITCHEN: 'kitchen.html', CASHIER: 'admin.html', ADMIN: 'admin.html' };
const cart = () => JSON.parse(localStorage.getItem('cart') || '{}');
const saveCart = c => localStorage.setItem('cart', JSON.stringify(c));

const table = new URLSearchParams(location.search).get('table');
if (table) sessionStorage.setItem('table', table);

async function api(path, method = 'GET', body) {
    const res = await fetch('/api' + path, {
        method,
        headers: body ? { 'Content-Type': 'application/json' } : {},
        body: body && JSON.stringify(body)
    });
    const text = await res.text();
    const data = text ? JSON.parse(text) : null;
    if (res.ok) return data;
    if (res.status === 401 && !path.startsWith('/auth/')) location.href = 'login.html';
    throw new Error(data?.message || 'Something went wrong');
}

addEventListener('unhandledrejection', e => alert(e.reason.message));

async function nav(...roles) {
    const user = await api('/auth/me').catch(() => null);
    if (roles.length && !roles.includes(user?.role)) {
        location.href = user ? HOME[user.role] : 'login.html';
        return new Promise(() => {});
    }
    const dash = document.body.classList.contains('dash');
    let links = [['index.html', 'Home']];
    if (!user || user.role === 'CUSTOMER') links.push(['menu.html', 'Menu']);
    if (user?.role === 'CUSTOMER') links.push(['cart.html', 'Cart'], ['orders.html', 'My Orders']);
    if (['KITCHEN', 'ADMIN'].includes(user?.role)) links.push(['kitchen.html', 'Kitchen Dashboard']);
    if (['CASHIER', 'ADMIN'].includes(user?.role)) links.push(['admin.html', user.role === 'ADMIN' ? 'Admin Dashboard' : 'Billing']);
    if (!user) links.push(['login.html', 'Login'], ['register.html', 'Register']);
    if (dash) links = links.slice(1);
    if (dash && user.role === 'ADMIN' && location.pathname.endsWith('admin.html')) {
        links.push(['#billing', 'Billing'], ['#inventory', 'Menu & Inventory'], ['#employees', 'Employees'], ['#reports', 'Reports'], ['#tables', 'Table QR Codes']);
    }
    const current = location.pathname.split('/').pop() || 'index.html';
    document.querySelector('nav').innerHTML = '<a class="brand" href="index.html">☕ Cozy Cravings</a>'
        + links.map(([href, label]) => `<a href="${href}" class="${href === current ? 'active' : ''}">${label}</a>`).join('')
        + (user ? '<a href="#" id="logout" class="pill">Logout</a>' : '');
    if (user) $('logout').onclick = async e => {
        e.preventDefault();
        await api('/auth/logout', 'POST');
        localStorage.removeItem('cart');
        sessionStorage.clear();
        location.href = 'index.html';
    };
    return user;
}

const lines = o => o.lines.map(l => `${l.quantity} × ${esc(l.name)}`).join('<br>');
const place = o => ({ DINE_IN: 'Table ' + o.tableNumber, TAKEAWAY: 'Takeaway', PICKUP: 'Pickup' })[o.type];
const label = s => ({ NEW: 'New', PREPARING: 'Preparing', COMPLETED: 'Completed' })[s];
const badge = s => `<span class="badge ${s}">${label(s)}</span>`;
const when = o => new Date(o.createdAt).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' });
const stat = (name, value, color = '') => `<div class="card stat ${color}">${name}<b>${value}</b></div>`;
