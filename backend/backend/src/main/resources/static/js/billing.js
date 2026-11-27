async function loadOptions(url, selectElement, labelField, valueField = "id") {
    if (!selectElement) return;

    selectElement.innerHTML = '<option value="">Select</option>';
    if (!url) return;

    try {
        const response = await fetch(url);
        if (!response.ok) throw new Error("API failed");

        const data = await response.json();

        data.forEach((entry) => {
            const option = document.createElement("option");

            option.value = entry[valueField];

            option.textContent =
                entry[labelField] ??
                entry.size ??
                entry.name ??
                "N/A";

            option.dataset.price = entry.price ?? "";

            selectElement.appendChild(option);
        });

    } catch (err) {
        console.error("Error loading options:", err);
    }
}

document.addEventListener("DOMContentLoaded", () => {

    const schoolSelect = document.getElementById("schoolId");
    const container = document.getElementById("itemsContainer");
    const form = document.querySelector("form");

    if (!schoolSelect || !container) return;

    let cart = [];

    // =========================
    // UPDATE CART INPUT
    // =========================
    function updateCartInput() {
        const input = document.getElementById("cartData");
        if (input) {
            input.value = JSON.stringify(cart);
        }
    }

    // =========================
    // SCHOOL CHANGE
    // =========================
    schoolSelect.addEventListener("change", async () => {

        if (!schoolSelect.value) return;

        let itemSelect = document.querySelector(".item-select");

        await loadOptions(
            `/api/schools/${schoolSelect.value}/items`,
            itemSelect,
            "name"
        );
    });

    // =========================
    // ITEM → SIZE
    // =========================
    container.addEventListener("change", async function (e) {

        if (e.target.classList.contains("item-select")) {

            let itemId = e.target.value;
            if (!itemId) return;

            let row = e.target.closest(".item-row");
            let sizeSelect = row.querySelector(".size-select");

            await loadOptions(
                `/api/items/${itemId}/sizes`,
                sizeSelect,
                "sizeValue"
            );
        }
    });

    // =========================
    // SIZE → PRICE
    // =========================
    container.addEventListener("change", function (e) {

        if (e.target.classList.contains("size-select")) {

            let row = e.target.closest(".item-row");
            let priceLabel = row.querySelector(".price-label");

            const selected = e.target.options[e.target.selectedIndex];

            if (priceLabel) {
                priceLabel.textContent = selected?.dataset?.price || "-";
            }
        }
    });

    // =========================
    // ADD TO CART (NORMAL)
    // =========================
    window.addToCart = function () {

        const rows = document.querySelectorAll(".item-row");

        rows.forEach(row => {

            const itemSelect = row.querySelector(".item-select");
            const sizeSelect = row.querySelector(".size-select");
            const qtyInput = row.querySelector("input[name='quantity']");

            if (!itemSelect.value || !sizeSelect.value) return;

            const itemText = itemSelect.options[itemSelect.selectedIndex]?.text;
            const sizeText = sizeSelect.options[sizeSelect.selectedIndex]?.text;
            const price = sizeSelect.options[sizeSelect.selectedIndex]?.dataset?.price;
            const qty = qtyInput?.value || 1;

            cart.push({
                item: itemText,
                size: sizeText || "-",
                price: Number(price) || 0,
                qty: Number(qty),
                total: (Number(price) || 0) * Number(qty)
            });

        });

        renderCart();
    };

    // =========================
    // 🔥 TOGGLE CUSTOM BOX (FIXED NAME)
    // =========================
    window.toggleCustomBox = function () {
        const box = document.getElementById("customItemBox");
        box.style.display = box.style.display === "none" ? "block" : "none";
    };

    // =========================
    // 🔥 ADD CUSTOM ITEM (FINAL FIX)
    // =========================
    window.addCustomItemToCart = function () {

        const name = document.getElementById("customItemName").value.trim();
        const size = document.getElementById("customItemSize").value.trim();
        const price = document.getElementById("customItemPrice").value;
        const qty = document.getElementById("customItemQty").value || 1;

        if (!name || !price) {
            alert("Enter item name & price");
            return;
        }

        cart.push({
            item: name,
            size: size || "-",
            price: Number(price),
            qty: Number(qty),
            total: Number(price) * Number(qty),
            custom: true
        });

        renderCart();

        // reset fields
        document.getElementById("customItemName").value = "";
        document.getElementById("customItemSize").value = "";
        document.getElementById("customItemPrice").value = "";
        document.getElementById("customItemQty").value = 1;
    };

    // =========================
    // RENDER CART
    // =========================
    function renderCart() {

        const container = document.getElementById("cartContainer");
        const totalEl = document.getElementById("grandTotal");

        container.innerHTML = "";

        let total = 0;

        cart.forEach((item, index) => {

            total += item.total;

            container.innerHTML += `
                <div class="d-flex justify-content-between border p-2 mb-1">
                    <div>
                        ${item.item} (${item.size}) × ${item.qty}
                    </div>
                    <div>
                        ₹ ${item.total}
                        <button type="button" onclick="removeItem(${index})" class="btn btn-sm btn-danger ms-2">X</button>
                    </div>
                </div>
            `;
        });

        totalEl.textContent = total;

        updateCartInput();
    }

    // =========================
    // REMOVE ITEM
    // =========================
    window.removeItem = function (index) {
        cart.splice(index, 1);
        renderCart();
    };

document.getElementById("billingForm").addEventListener("submit", function () {
    document.getElementById("cartData").value = JSON.stringify(cart);
});
    // =========================
    // FORM SUBMIT
    // =========================
    if (form) {
        form.addEventListener("submit", function () {
            updateCartInput();
        });
    }

});