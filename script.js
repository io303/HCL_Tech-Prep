/* ===== Data ===== */
const PRODUCTS = [
  { id: 1, name: "Arc Floor Lamp", cat: "Lighting", price: 8999, old: 11999, rating: 4.8, reviews: 214, emoji: "💡", bg: ["#fde9c9", "#f6c27a"], tag: "Best seller", desc: "A sweeping brass arc with a linen shade that casts a soft, golden glow. Dimmable and built to last." },
  { id: 2, name: "Glow Table Lamp", cat: "Lighting", price: 3499, old: null, rating: 4.6, reviews: 98, emoji: "🪔", bg: ["#fbe3d6", "#e9a07c"], tag: "New", desc: "A hand-blown glass base with a warm bulb for bedside or desk. Cosy by design." },
  { id: 3, name: "Rattan Pendant", cat: "Lighting", price: 4799, old: 5999, rating: 4.7, reviews: 76, emoji: "🛋️", bg: ["#efe3c8", "#cfae73"], tag: "Sale", desc: "Woven by artisans in Kerala, this airy pendant throws beautiful patterned shadows." },
  { id: 4, name: "Stoneware Vase", cat: "Ceramics", price: 2299, old: null, rating: 4.9, reviews: 312, emoji: "🏺", bg: ["#e5ebdc", "#a9bf94"], tag: "Best seller", desc: "Wheel-thrown stoneware finished in a reactive sage glaze. No two are exactly alike." },
  { id: 5, name: "Speckle Mug Set", cat: "Ceramics", price: 1799, old: 2299, rating: 4.7, reviews: 188, emoji: "☕", bg: ["#f4e7dc", "#d8b192"], tag: "Sale", desc: "Set of two 300ml mugs with a comfy handle. Microwave and dishwasher safe." },
  { id: 6, name: "Dinner Bowl Quartet", cat: "Ceramics", price: 3299, old: null, rating: 4.8, reviews: 121, emoji: "🥣", bg: ["#e6e1f0", "#b3a6d4"], tag: null, desc: "Four generous bowls in a matte lilac glaze, perfect for noodles, soups and salads." },
  { id: 7, name: "Wool Throw Blanket", cat: "Textiles", price: 4299, old: 5299, rating: 4.9, reviews: 267, emoji: "🧶", bg: ["#fadfd8", "#e69a8a"], tag: "Best seller", desc: "Heavyweight merino-blend throw with fringed edges. Warm, soft and beautifully drapey." },
  { id: 8, name: "Linen Cushion Pair", cat: "Textiles", price: 2599, old: null, rating: 4.5, reviews: 84, emoji: "🛏️", bg: ["#ece7da", "#c4b995"], tag: "New", desc: "Stonewashed European linen with hidden zips and plush feather inserts." },
  { id: 9, name: "Jute Area Rug", cat: "Textiles", price: 6999, old: 8499, rating: 4.6, reviews: 59, emoji: "🧺", bg: ["#f1e4cf", "#c9a46b"], tag: "Sale", desc: "Chunky handwoven jute that grounds any room. 5×7 ft, naturally durable." },
  { id: 10, name: "Oak Wall Shelf", cat: "Decor", price: 2999, old: null, rating: 4.7, reviews: 143, emoji: "🪵", bg: ["#f0dfc9", "#c08e5a"], tag: null, desc: "Solid oak floating shelf with a clean oiled finish and concealed brackets." },
  { id: 11, name: "Terrarium Globe", cat: "Decor", price: 1999, old: 2499, rating: 4.4, reviews: 52, emoji: "🌿", bg: ["#dcebdc", "#8fbf8f"], tag: "Sale", desc: "A hanging glass globe for air plants and succulents. A tiny garden for any corner." },
  { id: 12, name: "Soy Candle Trio", cat: "Decor", price: 1499, old: null, rating: 4.8, reviews: 401, emoji: "🕯️", bg: ["#fbe9d0", "#eab36a"], tag: "Best seller", desc: "Three hand-poured soy candles — cedar, fig and amber. 40 hours of burn each." }
];

const CATEGORIES = ["All", "Lighting", "Ceramics", "Textiles", "Decor"];
const CAT_STYLE = {
  Lighting: { emoji: "💡", bg: "linear-gradient(135deg,#fde9c9,#f6c27a)" },
  Ceramics: { emoji: "🏺", bg: "linear-gradient(135deg,#e5ebdc,#a9bf94)" },
  Textiles: { emoji: "🧶", bg: "linear-gradient(135deg,#fadfd8,#e69a8a)" },
  Decor:    { emoji: "🌿", bg: "linear-gradient(135deg,#dcebdc,#8fbf8f)" }
};
const FREE_SHIP = 2999;

/* ===== State ===== */
const store = {
  get(k, d) { try { return JSON.parse(localStorage.getItem(k)) ?? d; } catch { return d; } },
  set(k, v) { try { localStorage.setItem(k, JSON.stringify(v)); } catch {} }
};
const state = {
  cart: store.get("lo_cart", []),
  wish: store.get("lo_wish", []),
  cat: "All",
  query: "",
  sort: "featured",
  promo: store.get("lo_promo", false),
  modalId: null,
  modalQty: 1
};

/* ===== Helpers ===== */
const $ = (s, el = document) => el.querySelector(s);
const $$ = (s, el = document) => [...el.querySelectorAll(s)];
const money = n => "₹" + Math.round(n).toLocaleString("en-IN");
const byId = id => PRODUCTS.find(p => p.id === id);
const grad = p => `linear-gradient(135deg, ${p.bg[0]}, ${p.bg[1]})`;
const stars = r => "★".repeat(Math.round(r)) + "☆".repeat(5 - Math.round(r));

function toast(msg) {
  const t = $("#toast");
  t.textContent = msg;
  t.classList.add("show");
  clearTimeout(toast.t);
  toast.t = setTimeout(() => t.classList.remove("show"), 2200);
}
function bump(el) {
  el.classList.remove("bump");
  void el.offsetWidth;
  el.classList.add("bump");
}

/* ===== Render: categories + chips ===== */
function renderCats() {
  $("#cats").innerHTML = Object.entries(CAT_STYLE).map(([name, s]) => {
    const count = PRODUCTS.filter(p => p.cat === name).length;
    return `<button class="cat" data-cat="${name}" style="background:${s.bg}">
      <span class="emoji">${s.emoji}</span><h3>${name}</h3><small>${count} products</small></button>`;
  }).join("");
}
function renderChips() {
  $("#chips").innerHTML = CATEGORIES.map(c =>
    `<button class="chip ${state.cat === c ? "active" : ""}" data-chip="${c}">${c}</button>`).join("");
}

/* ===== Render: products ===== */
function getVisible() {
  let list = PRODUCTS.filter(p =>
    (state.cat === "All" || p.cat === state.cat) &&
    (p.name + p.cat + p.desc).toLowerCase().includes(state.query.toLowerCase()));
  if (state.sort === "low") list.sort((a, b) => a.price - b.price);
  if (state.sort === "high") list.sort((a, b) => b.price - a.price);
  if (state.sort === "rating") list.sort((a, b) => b.rating - a.rating);
  return list;
}
function renderGrid() {
  const list = getVisible();
  $("#grid").innerHTML = list.map((p, i) => `
    <article class="card" style="animation-delay:${i * 50}ms">
      <div class="card__media" data-view="${p.id}" style="background:${grad(p)}">
        ${p.tag ? `<span class="card__tag">${p.tag}</span>` : ""}
        <button class="wish ${state.wish.includes(p.id) ? "on" : ""}" data-wish="${p.id}" aria-label="Add to wishlist">${state.wish.includes(p.id) ? "♥" : "♡"}</button>
        <span class="card__emoji">${p.emoji}</span>
        <button class="quick" data-view="${p.id}">Quick view</button>
      </div>
      <div class="card__body">
        <span class="card__cat">${p.cat}</span>
        <h3 class="card__name">${p.name}</h3>
        <div class="stars">${stars(p.rating)}<small>${p.rating} (${p.reviews})</small></div>
        <div class="card__foot">
          <div class="price">${money(p.price)}${p.old ? `<del>${money(p.old)}</del>` : ""}</div>
          <button class="add" data-add="${p.id}">Add</button>
        </div>
      </div>
    </article>`).join("");
  $("#empty").hidden = list.length > 0;
  const label = state.cat === "All" ? "all products" : state.cat.toLowerCase();
  $("#resultText").textContent = `Showing ${list.length} ${list.length === 1 ? "item" : "items"} · ${label}`;
}

/* ===== Cart ===== */
function saveCart() { store.set("lo_cart", state.cart); }
function cartTotals() {
  const subtotal = state.cart.reduce((s, i) => s + byId(i.id).price * i.qty, 0);
  const discount = state.promo ? subtotal * 0.15 : 0;
  return { subtotal, discount, total: subtotal - discount };
}
function addToCart(id, qty = 1) {
  const found = state.cart.find(i => i.id === id);
  found ? (found.qty += qty) : state.cart.push({ id, qty });
  saveCart(); renderCart();
  bump($("#cartCount"));
  toast(`Added “${byId(id).name}” to your cart`);
}
function renderCart() {
  const count = state.cart.reduce((s, i) => s + i.qty, 0);
  $("#cartCount").textContent = count;
  const { subtotal, discount, total } = cartTotals();

  $("#cartItems").innerHTML = state.cart.length ? state.cart.map(i => {
    const p = byId(i.id);
    return `<div class="line">
      <div class="line__img" style="background:${grad(p)}">${p.emoji}</div>
      <div>
        <h4>${p.name}</h4><small>${money(p.price)} each</small>
        <div class="qty">
          <button data-dec="${p.id}" aria-label="Decrease">−</button><span>${i.qty}</span><button data-inc="${p.id}" aria-label="Increase">+</button>
        </div>
      </div>
      <div class="line__right"><strong>${money(p.price * i.qty)}</strong><button class="remove" data-rm="${p.id}">Remove</button></div>
    </div>`;
  }).join("") : `<div class="drawer__empty"><span>🛍️</span><p>Your cart is empty.</p><p>Let's find something you'll love.</p></div>`;

  $("#subtotal").textContent = money(subtotal);
  $("#discountRow").hidden = !state.promo;
  $("#discount").textContent = "−" + money(discount);
  $("#total").textContent = money(total);

  const left = FREE_SHIP - total;
  $("#shipMsg").innerHTML = state.cart.length === 0 ? "Free shipping on orders over " + money(FREE_SHIP)
    : left > 0 ? `Add <strong>${money(left)}</strong> more for free shipping 🚚` : "🎉 You've unlocked <strong>free shipping</strong>!";
  $("#shipBar").style.width = Math.min(100, (total / FREE_SHIP) * 100) + "%";
}
function changeQty(id, delta) {
  const item = state.cart.find(i => i.id === id);
  if (!item) return;
  item.qty += delta;
  if (item.qty <= 0) state.cart = state.cart.filter(i => i.id !== id);
  saveCart(); renderCart();
}
function openCart() {
  $("#drawer").classList.add("open"); $("#drawer").setAttribute("aria-hidden", "false");
  $("#overlay").classList.add("show"); document.body.classList.add("locked");
}
function closeCart() {
  $("#drawer").classList.remove("open"); $("#drawer").setAttribute("aria-hidden", "true");
  $("#overlay").classList.remove("show"); document.body.classList.remove("locked");
}

/* ===== Wishlist ===== */
function toggleWish(id) {
  const had = state.wish.includes(id);
  state.wish = had ? state.wish.filter(w => w !== id) : [...state.wish, id];
  store.set("lo_wish", state.wish);
  $("#wishCount").textContent = state.wish.length;
  bump($("#wishCount"));
  renderGrid();
  toast(had ? "Removed from wishlist" : "Saved to wishlist ♥");
}

/* ===== Modal ===== */
function openModal(id) {
  const p = byId(id);
  state.modalId = id; state.modalQty = 1;
  $("#modalArt").style.background = grad(p);
  $("#modalArt").textContent = p.emoji;
  $("#modalCat").textContent = p.cat;
  $("#modalName").textContent = p.name;
  $("#modalStars").innerHTML = `${stars(p.rating)}<small> ${p.rating} · ${p.reviews} reviews</small>`;
  $("#modalDesc").textContent = p.desc;
  $("#modalPrice").innerHTML = money(p.price) + (p.old ? `<del>${money(p.old)}</del>` : "");
  $("#qVal").textContent = 1;
  $("#modal").classList.add("show"); $("#modal").setAttribute("aria-hidden", "false");
  document.body.classList.add("locked");
}
function closeModal() {
  $("#modal").classList.remove("show"); $("#modal").setAttribute("aria-hidden", "true");
  document.body.classList.remove("locked");
}

/* ===== Filters ===== */
function setCategory(cat) {
  state.cat = cat; renderChips(); renderGrid();
}

/* ===== Countdown (to end of today) ===== */
function tickCountdown() {
  const now = new Date(), end = new Date(now);
  end.setHours(23, 59, 59, 999);
  const s = Math.max(0, Math.floor((end - now) / 1000));
  const pad = n => String(n).padStart(2, "0");
  $("#countdown").textContent = `${pad(Math.floor(s / 3600))}:${pad(Math.floor(s % 3600 / 60))}:${pad(s % 60)}`;
}

/* ===== Events ===== */
document.addEventListener("click", e => {
  const t = e.target;
  const add = t.closest("[data-add]"); if (add) return addToCart(+add.dataset.add);
  const wish = t.closest("[data-wish]"); if (wish) { e.stopPropagation(); return toggleWish(+wish.dataset.wish); }
  const view = t.closest("[data-view]"); if (view) return openModal(+view.dataset.view);
  const chip = t.closest("[data-chip]"); if (chip) return setCategory(chip.dataset.chip);
  const cat = t.closest(".cat"); if (cat) { setCategory(cat.dataset.cat); return $("#shop").scrollIntoView({ behavior: "smooth" }); }
  const navCat = t.closest(".nav [data-cat]");
  if (navCat) { setCategory(navCat.dataset.cat === "all" ? "All" : navCat.dataset.cat); }
  if (t.closest(".nav a")) $("#nav").classList.remove("open");
  const inc = t.closest("[data-inc]"); if (inc) return changeQty(+inc.dataset.inc, 1);
  const dec = t.closest("[data-dec]"); if (dec) return changeQty(+dec.dataset.dec, -1);
  const rm = t.closest("[data-rm]"); if (rm) return changeQty(+rm.dataset.rm, -99);
});

$("#cartBtn").onclick = openCart;
$("#closeCart").onclick = closeCart;
$("#overlay").onclick = closeCart;
$("#closeModal").onclick = closeModal;
$("#modal").addEventListener("click", e => { if (e.target.id === "modal") closeModal(); });
document.addEventListener("keydown", e => { if (e.key === "Escape") { closeCart(); closeModal(); } });

$("#qMinus").onclick = () => { state.modalQty = Math.max(1, state.modalQty - 1); $("#qVal").textContent = state.modalQty; };
$("#qPlus").onclick = () => { state.modalQty = Math.min(10, state.modalQty + 1); $("#qVal").textContent = state.modalQty; };
$("#modalAdd").onclick = () => { addToCart(state.modalId, state.modalQty); closeModal(); openCart(); };

$("#search").addEventListener("input", e => { state.query = e.target.value.trim(); renderGrid(); });
$("#sort").addEventListener("change", e => { state.sort = e.target.value; renderGrid(); });
$("#wishBtn").onclick = () => {
  if (!state.wish.length) return toast("Your wishlist is empty — tap ♡ on a product");
  toast(`You have ${state.wish.length} saved ${state.wish.length === 1 ? "item" : "items"}: ` + state.wish.map(id => byId(id).name).join(", "));
};

$("#applyPromo").onclick = () => {
  const code = $("#promo").value.trim().toUpperCase();
  if (code === "LUMEN15") { state.promo = true; store.set("lo_promo", true); renderCart(); toast("Promo applied — 15% off 🎉"); }
  else toast("That code isn't valid. Try LUMEN15");
};
$("#checkoutBtn").onclick = () => {
  if (!state.cart.length) return toast("Your cart is empty");
  const { total } = cartTotals();
  state.cart = []; saveCart(); renderCart(); closeCart();
  toast(`Thanks! Demo order of ${money(total)} placed 🎉`);
};

$("#newsForm").addEventListener("submit", e => {
  e.preventDefault();
  toast("You're on the list! Check your inbox for 10% off.");
  e.target.reset();
});

/* Theme */
function applyTheme(mode) {
  document.documentElement.dataset.theme = mode;
  $("#themeBtn").textContent = mode === "dark" ? "☀️" : "🌙";
  store.set("lo_theme", mode);
}
$("#themeBtn").onclick = () => applyTheme(document.documentElement.dataset.theme === "dark" ? "light" : "dark");
applyTheme(store.get("lo_theme", matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light"));

/* Header + mobile menu */
window.addEventListener("scroll", () => $("#header").classList.toggle("scrolled", scrollY > 10), { passive: true });
$("#menuBtn").onclick = () => $("#nav").classList.toggle("open");

/* ===== Init ===== */
renderCats();
renderChips();
renderGrid();
renderCart();
$("#wishCount").textContent = state.wish.length;
tickCountdown();
setInterval(tickCountdown, 1000);
