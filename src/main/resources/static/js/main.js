document.addEventListener('DOMContentLoaded', function () {
  if (window.AOS) {
    AOS.init({ duration: 800, once: true, offset: 60 });
  }

  // Auto-dismiss alerts after 5 seconds
  document.querySelectorAll('.alert-auto-dismiss').forEach(function (alertEl) {
    setTimeout(function () {
      alertEl.classList.remove('show');
      alertEl.classList.add('fade');
      setTimeout(() => alertEl.remove(), 300);
    }, 5000);
  });

  // Highlight active nav link based on current path
  var path = window.location.pathname;
  document.querySelectorAll('.nav-link-custom').forEach(function (link) {
    var href = link.getAttribute('href');
    if (href && href !== '/' && path.startsWith(href)) {
      link.classList.add('active');
    } else if (href === '/' && (path === '/' || path === '/home')) {
      link.classList.add('active');
    }
  });
});

// Ticket quantity stepper used on the booking page
function adjustQuantity(delta, max) {
  var input = document.getElementById('quantityInput');
  if (!input) return;
  var current = parseInt(input.value || '1', 10);
  var next = current + delta;
  if (next < 1) next = 1;
  if (max && next > max) next = max;
  input.value = next;
  updateTotal();
}

function updateTotal() {
  var input = document.getElementById('quantityInput');
  var priceEl = document.getElementById('unitPrice');
  var totalEl = document.getElementById('totalAmount');
  if (!input || !priceEl || !totalEl) return;
  var qty = parseInt(input.value || '1', 10);
  var price = parseFloat(priceEl.dataset.price || '0');
  totalEl.textContent = (qty * price).toFixed(2);
}
