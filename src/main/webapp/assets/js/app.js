
const _pathParts = window.location.pathname.split('/');
const CTX = (_pathParts.length > 1 && _pathParts[1] !== '') ? '/' + _pathParts[1] : '';
const API = CTX + '/api';


function showToast(message, type = 'success') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    const icon = type === 'success' ? '✅' : type === 'error' ? '❌' : 'ℹ️';
    toast.className = `toast ${type}`;
    toast.innerHTML = `<span>${icon}</span><span>${message}</span>`;
    container.appendChild(toast);
    setTimeout(() => { toast.style.opacity = '0'; toast.style.transform = 'translateX(100%)'; setTimeout(() => toast.remove(), 300); }, 3500);
}

// ---- API HELPERS ----
async function apiGet(url) {
    const res = await fetch(API + url, { credentials: 'include' });
    return res.json();
}

async function apiPost(url, data) {
    const res = await fetch(API + url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(data)
    });
    return res.json();
}

async function apiDelete(url) {
    const res = await fetch(API + url, { method: 'DELETE', credentials: 'include' });
    return res.json();
}

// ---- HEADER HTML ----
function renderHeader(activePage = '') {
    return `
    <div class="toast-container" id="toast-container"></div>
    <header class="site-header">
        <div class="header-top">
            🚚 Free delivery on orders over LKR 5,000 | Use code <strong>FASHION10</strong> for 10% off!
        </div>
        <div class="header-main">
            <a href="${CTX}/index.html" class="logo">
                <div class="logo-icon">👗</div>
                <div class="logo-text">
                    <div class="brand">SL Smart Fashion</div>
                    <div class="tagline">Sri Lanka's Premier Fashion</div>
                </div>
            </a>
            <div class="header-search">
                <input type="text" id="searchInput" placeholder="Search for clothing, accessories..." onkeydown="if(event.key==='Enter') doSearch()">
                <button onclick="doSearch()"><i>🔍</i></button>
            </div>
            <div class="header-actions">
                <a href="${CTX}/index.html" class="header-btn" title="Home">
                    <i>🏠</i><span>Home</span>
                </a>
                <a href="${CTX}/cart.html" class="header-btn" title="Cart" id="cartBtn">
                    <i>🛒</i><span>Cart</span>
                    <span class="cart-badge" id="cartCount" style="display:none">0</span>
                </a>
                <div id="authButtons"></div>
            </div>
        </div>
        <nav class="header-nav">
            <div class="nav-container">
                <a href="${CTX}/index.html" class="nav-link ${activePage==='home'?'active':''}">🏠 Home</a>
                <a href="${CTX}/search.html" class="nav-link ${activePage==='search'?'active':''}">🔍 All Products</a>
                <a href="${CTX}/search.html?cat=Men" class="nav-link">👔 Men</a>
                <a href="${CTX}/search.html?cat=Women" class="nav-link">👗 Women</a>
                <a href="${CTX}/search.html?cat=Kids" class="nav-link">🧒 Kids</a>
                <a href="${CTX}/search.html?cat=Accessories" class="nav-link">👜 Accessories</a>
                <a href="${CTX}/cart.html" class="nav-link ${activePage==='cart'?'active':''}">🛒 Cart</a>
            </div>
        </nav>
    </header>`;
}

// ---- FOOTER HTML ----
function renderFooter() {
    return `
    <footer class="site-footer">
        <div class="footer-grid">
            <div class="footer-brand">
                <div class="logo-text"><div class="brand">👗 SL Smart Fashion</div></div>
                <p>Sri Lanka's premier online fashion destination. Discover the latest trends in clothing and accessories.</p>
                <div class="footer-social">
                    <a href="#" class="social-btn" title="Facebook">f</a>
                    <a href="#" class="social-btn" title="Instagram">📸</a>
                    <a href="#" class="social-btn" title="Twitter">🐦</a>
                    <a href="#" class="social-btn" title="WhatsApp">💬</a>
                </div>
            </div>
            <div class="footer-col">
                <h4>Quick Links</h4>
                <ul class="footer-links">
                    <li><a href="${CTX}/index.html">🏠 Home</a></li>
                    <li><a href="${CTX}/search.html">🛍️ Shop All</a></li>
                    <li><a href="${CTX}/cart.html">🛒 Cart</a></li>
                    <li><a href="${CTX}/my-account.html">👤 My Account</a></li>
                </ul>
            </div>
            <div class="footer-col">
                <h4>Categories</h4>
                <ul class="footer-links">
                    <li><a href="${CTX}/search.html?cat=Men">👔 Men</a></li>
                    <li><a href="${CTX}/search.html?cat=Women">👗 Women</a></li>
                    <li><a href="${CTX}/search.html?cat=Kids">🧒 Kids</a></li>
                    <li><a href="${CTX}/search.html?cat=Accessories">👜 Accessories</a></li>
                </ul>
            </div>
            <div class="footer-col">
                <h4>Newsletter</h4>
                <p style="color:#aaa;font-size:13px;margin-bottom:14px;">Subscribe for the latest fashion trends & exclusive offers.</p>
                <div class="footer-newsletter">
                    <input type="email" placeholder="Enter your email">
                    <button class="btn btn-primary btn-sm btn-block">Subscribe 📨</button>
                </div>
            </div>
        </div>
        <div class="footer-bottom">
            <p>© 2024 SL Smart Fashion. All rights reserved.</p>
            <p>Powered by ❤️ Made in Sri Lanka 🇱🇰</p>
        </div>
    </footer>`;
}

// ---- INJECT HEADER & FOOTER ----
function initPage(activePage = '') {
    const headerEl = document.getElementById('header-placeholder');
    const footerEl = document.getElementById('footer-placeholder');
    if (headerEl) headerEl.innerHTML = renderHeader(activePage);
    if (footerEl) footerEl.innerHTML = renderFooter();
    loadUserState();
    loadCartCount();
}

// ---- USER STATE ----
let currentUser = null;

async function loadUserState() {
    try {
        const data = await apiGet('/users/profile');
        if (data.status) {
            currentUser = data.user;
            renderAuthButtons(true, data.user);
        } else {
            renderAuthButtons(false);
        }
    } catch (e) {
        renderAuthButtons(false);
    }
}

function renderAuthButtons(loggedIn, user = null) {
    const el = document.getElementById('authButtons');
    if (!el) return;
    if (loggedIn && user) {
        el.innerHTML = `
        <div style="position:relative" id="userMenuWrap">
            <button class="header-btn" onclick="toggleUserMenu()" style="flex-direction:row;gap:8px">
                ${user.profileImage
                    ? `<img src="${user.profileImage}" style="width:30px;height:30px;border-radius:50%;object-fit:cover">`
                    : `<span style="font-size:22px">👤</span>`}
                <span style="font-size:13px;max-width:80px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${user.firstName}</span>
                <span>▾</span>
            </button>
            <div id="userMenu" style="display:none;position:absolute;right:0;top:calc(100% + 8px);background:white;border-radius:10px;box-shadow:0 8px 30px rgba(0,0,0,0.15);min-width:200px;z-index:999;overflow:hidden;border:1px solid #eee">
                <a href="${CTX}/my-account.html" style="display:flex;align-items:center;gap:10px;padding:14px 18px;color:#1A1A2E;text-decoration:none;font-size:14px;font-weight:600;border-bottom:1px solid #eee">👤 My Account</a>
                ${user.isAdmin ? `<a href="${CTX}/admin/dashboard.html" style="display:flex;align-items:center;gap:10px;padding:14px 18px;color:#1A1A2E;text-decoration:none;font-size:14px;font-weight:600;border-bottom:1px solid #eee">⚙️ Admin Panel</a>` : ''}
                <button onclick="logout()" style="display:flex;align-items:center;gap:10px;padding:14px 18px;color:#E63946;background:none;border:none;width:100%;text-align:left;font-size:14px;font-weight:600;cursor:pointer">🚪 Logout</button>
            </div>
        </div>`;
        document.addEventListener('click', (e) => {
            if (!document.getElementById('userMenuWrap')?.contains(e.target)) {
                const menu = document.getElementById('userMenu');
                if (menu) menu.style.display = 'none';
            }
        });
    } else {
        el.innerHTML = `
        <a href="${CTX}/sign-in.html" class="header-btn"><i>🔑</i><span>Login</span></a>
        <a href="${CTX}/sign-up.html" class="header-btn"><i>📝</i><span>Register</span></a>`;
    }
}

function toggleUserMenu() {
    const menu = document.getElementById('userMenu');
    menu.style.display = menu.style.display === 'none' ? 'block' : 'none';
}

async function logout() {
    await apiGet('/users/logout');
    currentUser = null;
    showToast('Logged out successfully!', 'success');
    setTimeout(() => window.location.href = `${CTX}/index.html`, 1000);
}

// ---- CART COUNT ----
async function loadCartCount() {
    try {
        const data = await apiGet('/cart');
        const count = data.itemCount || 0;
        const badge = document.getElementById('cartCount');
        if (badge) {
            if (count > 0) { badge.style.display = 'flex'; badge.textContent = count; }
            else { badge.style.display = 'none'; }
        }
    } catch (e) {}
}

// ---- SEARCH ----
function doSearch() {
    const kw = document.getElementById('searchInput')?.value?.trim();
    if (kw) window.location.href = `${CTX}/search.html?q=${encodeURIComponent(kw)}`;
    else window.location.href = `${CTX}/search.html`;
}

// ---- PRODUCT CARD ----
function productCard(p) {
    const img = p.images && p.images.length > 0
        ? p.images[0]
        : CTX + '/assets/img/no-image.svg';
    const hasDiscount = p.discount > 0;
    return `
    <div class="product-card" onclick="window.location.href='${CTX}/product.html?id=${p.id}'">
        <div class="product-card-img">
            <img src="${img}" alt="${p.name}" loading="lazy" onerror="this.onerror=null;this.src='${CTX}/assets/img/no-image.svg'">
            ${hasDiscount ? `<div class="product-badge">-${p.discount}% OFF</div>` : ''}
            <div class="product-actions">
                <button class="btn-icon" title="Add to Cart" onclick="event.stopPropagation();addToCart(${p.id})">🛒</button>
                <button class="btn-icon" title="View" onclick="event.stopPropagation();window.location.href='${CTX}/product.html?id=${p.id}'">👁️</button>
            </div>
        </div>
        <div class="product-card-body">
            ${p.categoryName ? `<div class="product-category">${p.categoryName}</div>` : ''}
            <div class="product-name">${p.name}</div>
            <div class="product-meta">
                ${p.sizeValue ? `<span>📏 ${p.sizeValue}</span>` : ''}
                ${p.colorValue ? `<span>🎨 ${p.colorValue}</span>` : ''}
                ${p.qty ? `<span>📦 ${p.qty} left</span>` : ''}
            </div>
            <div class="product-footer">
                <div class="price-group">
                    ${hasDiscount ? `<div class="price-original"><small>LKR</small> ${p.price.toLocaleString()}</div>` : ''}
                    <div class="price-final"><small>LKR</small> ${(p.finalPrice||p.price).toLocaleString()}</div>
                </div>
                <button class="btn-add-cart" onclick="event.stopPropagation();addToCart(${p.id})">
                    <span>🛒</span> Add
                </button>
            </div>
        </div>
    </div>`;
}

// ---- ADD TO CART ----
async function addToCart(productId, qty = 1) {
    const data = await apiGet(`/cart/add?productId=${productId}&qty=${qty}`);
    if (data.status) {
        showToast('Added to cart! 🛒', 'success');
        loadCartCount();
    } else {
        showToast(data.message || 'Failed to add to cart!', 'error');
    }
}

// ---- FORMAT CURRENCY ----
function formatLKR(amount) {
    return 'LKR ' + parseFloat(amount).toLocaleString('en-LK', { minimumFractionDigits: 2 });
}
