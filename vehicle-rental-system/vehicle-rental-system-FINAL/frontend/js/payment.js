/* =========================================================
   payment.js — shared simulated-payment modal
   Used by booking.html (right after booking) and my-bookings.html (Pay button).

   The checks here give instant feedback in the browser. The SAME checks run
   again on the server in CardPaymentStrategy.java (Strategy pattern), so a
   payment can't be faked by skipping this page.
   ========================================================= */

// Luhn checksum - the same algorithm real card networks use to catch typos.
// Stripe's well-known test number 4242 4242 4242 4242 passes it.
function luhnValid(digits) {
  let sum = 0;
  let alt = false;
  for (let i = digits.length - 1; i >= 0; i--) {
    let d = parseInt(digits[i], 10);
    if (alt) {
      d *= 2;
      if (d > 9) d -= 9;
    }
    sum += d;
    alt = !alt;
  }
  return sum % 10 === 0;
}

function ensurePaymentModal() {
  if (document.getElementById("payModal")) return;
  const wrap = document.createElement("div");
  wrap.innerHTML = `
    <div class="modal-backdrop" id="payModal">
      <div class="modal">
        <h3>Complete payment</h3>
        <p style="margin-bottom:18px;">This is a simulated payment for academic purposes — no real transaction occurs.</p>
        <div class="field"><label>Card number</label><input type="text" id="payCardNumber" placeholder="4242 4242 4242 4242" maxlength="19" inputmode="numeric" autocomplete="off" /></div>
        <div class="grid-2">
          <div class="field"><label>Expiry</label><input type="text" id="payExpiry" placeholder="MM/YY" maxlength="5" inputmode="numeric" autocomplete="off" /></div>
          <div class="field"><label>CVV</label><input type="text" id="payCvv" placeholder="123" maxlength="4" inputmode="numeric" autocomplete="off" /></div>
        </div>
        <div id="payMsg" class="form-msg"></div>
        <div class="modal-actions">
          <button class="btn btn-outline" id="payLaterBtn" type="button">Pay later</button>
          <button class="btn btn-primary" id="payNowBtn" type="button">Pay now</button>
        </div>
      </div>
    </div>`;
  document.body.appendChild(wrap.firstElementChild);
}

/**
 * Opens the payment modal for a booking.
 * options.onPaid()  - called after the server accepts the payment
 * options.onLater() - called when the customer clicks "Pay later"
 */
function openPaymentModal(booking, options = {}) {
  ensurePaymentModal();
  const modal = document.getElementById("payModal");
  const cardEl = document.getElementById("payCardNumber");
  const expEl = document.getElementById("payExpiry");
  const cvvEl = document.getElementById("payCvv");
  const msg = document.getElementById("payMsg");
  const payBtn = document.getElementById("payNowBtn");
  const laterBtn = document.getElementById("payLaterBtn");

  // fresh form every time it opens
  cardEl.value = ""; expEl.value = ""; cvvEl.value = "";
  msg.className = "form-msg"; msg.textContent = "";
  payBtn.disabled = false;
  payBtn.textContent = `Pay ${money(booking.totalCost)} now`; // actual total, not just the per-day rate
  modal.classList.add("open");

  // Live-format as the customer types: group card digits in 4s, auto-insert the "/" in MM/YY.
  cardEl.oninput = () => {
    cardEl.value = cardEl.value.replace(/\D/g, "").slice(0, 16).replace(/(.{4})/g, "$1 ").trim();
  };
  expEl.oninput = () => {
    let v = expEl.value.replace(/\D/g, "").slice(0, 4);
    if (v.length >= 3) v = v.slice(0, 2) + "/" + v.slice(2);
    expEl.value = v;
  };
  cvvEl.oninput = () => {
    cvvEl.value = cvvEl.value.replace(/\D/g, "").slice(0, 4);
  };

  function validatePayment() {
    const cardDigits = cardEl.value.replace(/\D/g, "");
    if (cardDigits.length !== 16 || !luhnValid(cardDigits)) {
      return "Enter a valid 16-digit card number.";
    }

    const match = /^(\d{2})\/(\d{2})$/.exec(expEl.value.trim());
    if (!match) return "Enter the expiry as MM/YY.";
    const expMonth = parseInt(match[1], 10);
    const expYear = 2000 + parseInt(match[2], 10);
    if (expMonth < 1 || expMonth > 12) return "Expiry month must be between 01 and 12.";
    const now = new Date();
    const currentYear = now.getFullYear();
    const currentMonth = now.getMonth() + 1;
    if (expYear < currentYear || (expYear === currentYear && expMonth < currentMonth)) {
      return "This card has expired.";
    }
    if (expYear > currentYear + 15) return "Enter a valid expiry year.";

    if (!/^\d{3,4}$/.test(cvvEl.value.trim())) return "CVV must be 3 or 4 digits.";

    return null;
  }

  payBtn.onclick = async () => {
    msg.className = "form-msg";
    const error = validatePayment();
    if (error) {
      msg.textContent = error;
      msg.classList.add("error");
      return;
    }

    payBtn.disabled = true;
    payBtn.textContent = "Processing…";
    try {
      await Api.payBooking(booking.id, {
        method: "CARD",
        cardNumber: cardEl.value,
        expiry: expEl.value.trim(),
        cvv: cvvEl.value.trim(),
      });
      modal.classList.remove("open");
      toast("Payment successful — booking confirmed!", "success");
      if (options.onPaid) options.onPaid();
    } catch (err) {
      msg.textContent = err.message;
      msg.classList.add("error");
      payBtn.disabled = false;
      payBtn.textContent = `Pay ${money(booking.totalCost)} now`;
    }
  };

  laterBtn.onclick = () => {
    modal.classList.remove("open");
    if (options.onLater) options.onLater();
  };
}
