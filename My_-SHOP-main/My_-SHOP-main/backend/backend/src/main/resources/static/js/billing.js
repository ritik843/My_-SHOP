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
            option.dataset.stock = entry.stock ?? "";

            selectElement.appendChild(option);
        });
    } catch (err) {
        console.error("Error loading options:", err);
    }
}

document.addEventListener("DOMContentLoaded", () => {
    const schoolSelect = document.getElementById("schoolId");
    const container = document.getElementById("itemsContainer");
    const form = document.getElementById("billingForm");
    const mobileInput = document.getElementById("customerMobile");
    const customPaymentFields = document.getElementById("customPaymentFields");
    const paymentRadios = document.querySelectorAll("input[name='paymentMode']");
    const cashAmountInput = document.querySelector("input[name='cashAmount']");
    const onlineAmountInput = document.querySelector("input[name='onlineAmount']");

    if (!schoolSelect || !container) return;

    let cart = [];

    if (mobileInput) {
        mobileInput.addEventListener("input", () => {
            mobileInput.value = mobileInput.value.replace(/\D/g, "").slice(0, 10);
            const isValid = /^\d{10}$/.test(mobileInput.value);
            mobileInput.setCustomValidity(isValid ? "" : "Invalid number");
        });
    }

    function updateCartInput() {
        const input = document.getElementById("cartData");
        if (input) {
            input.value = JSON.stringify(cart);
        }
    }

    function resetItemRow(row) {
        if (!row) return;

        const itemSelect = row.querySelector(".item-select");
        const sizeSelect = row.querySelector(".size-select");
        const qtyInput = row.querySelector("input[name='quantity']");
        const priceLabel = row.querySelector(".price-label");
        const warning = row.querySelector(".stock-warning");

        if (itemSelect) itemSelect.value = "";
        if (sizeSelect) sizeSelect.innerHTML = '<option value="">Select Size</option>';
        if (qtyInput) {
            qtyInput.value = "";
            qtyInput.setCustomValidity("");
        }
        if (priceLabel) priceLabel.textContent = "-";
        if (warning) warning.classList.add("d-none");
    }

    function updatePaymentModeFields() {
        const selectedMode = document.querySelector("input[name='paymentMode']:checked")?.value;
        const showCustom = selectedMode === "CUSTOM";

        if (customPaymentFields) {
            customPaymentFields.classList.toggle("d-none", !showCustom);
        }
        if (cashAmountInput) {
            cashAmountInput.required = showCustom;
            if (!showCustom) cashAmountInput.value = "";
        }
        if (onlineAmountInput) {
            onlineAmountInput.required = showCustom;
            if (!showCustom) onlineAmountInput.value = "";
        }
    }

    paymentRadios.forEach((radio) => {
        radio.addEventListener("change", updatePaymentModeFields);
    });

    updatePaymentModeFields();

    function resetSelectionRow(row) {
        if (!row) return;

        const sizeSelect = row.querySelector(".size-select");
        const qtyInput = row.querySelector("input[name='quantity']");
        const priceLabel = row.querySelector(".price-label");
        const warning = row.querySelector(".stock-warning");

        if (sizeSelect) sizeSelect.innerHTML = '<option value="">Select Size</option>';
        if (qtyInput) {
            qtyInput.value = "";
            qtyInput.setCustomValidity("");
        }
        if (priceLabel) priceLabel.textContent = "-";
        if (warning) warning.classList.add("d-none");
    }

    function getCartQuantity(itemId, sizeId) {
        return cart.reduce((total, cartItem) => {
            if (cartItem.itemId === Number(itemId) && cartItem.sizeId === Number(sizeId)) {
                return total + Number(cartItem.qty || 0);
            }
            return total;
        }, 0);
    }

    function validateQuantityRow(row) {
        if (!row) return true;

        const itemSelect = row.querySelector(".item-select");
        const qtyInput = row.querySelector("input[name='quantity']");
        const sizeSelect = row.querySelector(".size-select");
        const selected = sizeSelect?.options?.[sizeSelect.selectedIndex];
        const warning = row.querySelector(".stock-warning");

        if (!itemSelect || !qtyInput || !sizeSelect || !selected || !selected.value || !itemSelect.value) {
            if (warning) warning.classList.add("d-none");
            if (qtyInput) qtyInput.setCustomValidity("");
            return true;
        }

        const availableStock = Number(selected.dataset.stock || 0);
        const qty = Number(qtyInput.value || 0);
        const cartQty = getCartQuantity(itemSelect.value, sizeSelect.value);
        const isInvalid = qtyInput.value !== "" && (qty > availableStock || qty + cartQty > availableStock);

        qtyInput.setCustomValidity(isInvalid ? "Out of stock" : "");
        if (warning) {
            warning.classList.toggle("d-none", !isInvalid);
        }

        return !isInvalid;
    }

    schoolSelect.addEventListener("change", async () => {
        const row = document.querySelector(".item-row");
        resetItemRow(row);

        if (!schoolSelect.value) return;

        const itemSelect = document.querySelector(".item-select");

        await loadOptions(
            `/api/schools/${schoolSelect.value}/items`,
            itemSelect,
            "name"
        );
    });

    container.addEventListener("change", async (e) => {
        if (e.target.classList.contains("item-select")) {
            const itemId = e.target.value;
            const row = e.target.closest(".item-row");

            resetSelectionRow(row);

            if (!itemId) return;

            const sizeSelect = row.querySelector(".size-select");

            await loadOptions(
                `/api/items/${itemId}/sizes`,
                sizeSelect,
                "sizeValue"
            );
        }
    });

    container.addEventListener("change", (e) => {
        if (e.target.classList.contains("size-select")) {
            const row = e.target.closest(".item-row");
            const priceLabel = row.querySelector(".price-label");
            const selected = e.target.options[e.target.selectedIndex];

            if (priceLabel) {
                priceLabel.textContent = selected?.dataset?.price ? `Rs. ${selected.dataset.price}` : "-";
            }

            validateQuantityRow(row);
        }
    });

    container.addEventListener("input", (e) => {
        if (e.target.name === "quantity") {
            validateQuantityRow(e.target.closest(".item-row"));
        }
    });

    container.addEventListener("click", (e) => {
        if (e.target.classList.contains("remove-btn")) {
            resetItemRow(e.target.closest(".item-row"));
        }
    });

    window.addToCart = function () {
        const rows = document.querySelectorAll(".item-row");

        rows.forEach((row) => {
            const itemSelect = row.querySelector(".item-select");
            const sizeSelect = row.querySelector(".size-select");
            const qtyInput = row.querySelector("input[name='quantity']");

            if (!itemSelect.value || !sizeSelect.value) return;

            const itemText = itemSelect.options[itemSelect.selectedIndex]?.text;
            const sizeText = sizeSelect.options[sizeSelect.selectedIndex]?.text;
            const price = sizeSelect.options[sizeSelect.selectedIndex]?.dataset?.price;
            const qty = qtyInput?.value || 1;

            if (!validateQuantityRow(row)) {
                qtyInput.focus();
                return;
            }

            cart.push({
                itemId: Number(itemSelect.value),
                sizeId: Number(sizeSelect.value),
                item: itemText,
                size: sizeText || "-",
                price: Number(price) || 0,
                qty: Number(qty),
                total: (Number(price) || 0) * Number(qty)
            });

            resetItemRow(row);
        });

        renderCart();
    };

    window.toggleCustomBox = function () {
        const box = document.getElementById("customItemBox");
        const isHidden = window.getComputedStyle(box).display === "none";
        box.style.display = isHidden ? "block" : "none";
    };

    window.addCustomItemToCart = function () {
        const name = document.getElementById("customItemName").value.trim();
        const size = document.getElementById("customItemSize").value.trim();
        const price = document.getElementById("customItemPrice").value;
        const qty = document.getElementById("customItemQty").value || 1;

        if (!name || !price) {
            alert("Enter item name and price");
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

        document.getElementById("customItemName").value = "";
        document.getElementById("customItemSize").value = "";
        document.getElementById("customItemPrice").value = "";
        document.getElementById("customItemQty").value = 1;
    };

    function renderCart() {
        const cartContainer = document.getElementById("cartContainer");
        const totalEl = document.getElementById("grandTotal");

        cartContainer.innerHTML = "";

        let total = 0;

        cart.forEach((item, index) => {
            total += item.total;

            cartContainer.innerHTML += `
                <div class="cart-item">
                    <div>
                        <div class="cart-item-name">${item.item}</div>
                        <div class="cart-item-meta">${item.size} x ${item.qty}</div>
                    </div>
                    <div class="cart-item-total">
                        <span>Rs. ${item.total}</span>
                        <button type="button" onclick="removeItem(${index})" class="btn btn-sm btn-danger">Remove</button>
                    </div>
                </div>
            `;
        });

        totalEl.textContent = total;
        updateCartInput();
    }

    window.removeItem = function (index) {
        cart.splice(index, 1);
        renderCart();
    };

    if (form) {
        form.addEventListener("submit", (event) => {
            if (mobileInput) {
                const isValid = /^\d{10}$/.test(mobileInput.value);
                mobileInput.setCustomValidity(isValid ? "" : "Invalid number");
                if (!isValid) {
                    event.preventDefault();
                    mobileInput.reportValidity();
                    return;
                }
            }

            const rows = document.querySelectorAll(".item-row");
            const firstInvalidRow = Array.from(rows).find((row) => !validateQuantityRow(row));
            if (firstInvalidRow) {
                event.preventDefault();
                const qtyInput = firstInvalidRow.querySelector("input[name='quantity']");
                if (qtyInput) {
                    qtyInput.focus();
                }
                return;
            }

            const selectedMode = document.querySelector("input[name='paymentMode']:checked")?.value;
            if (selectedMode === "CUSTOM") {
                const cashVal = Number(cashAmountInput?.value || 0);
                const onlineVal = Number(onlineAmountInput?.value || 0);
                const total = Number(document.getElementById("grandTotal")?.textContent || 0);

                if (cashVal < 0 || onlineVal < 0 || (cashVal + onlineVal) !== total) {
                    event.preventDefault();
                    alert("For custom payments, cash and online amounts must be valid and equal the bill total.");
                    if (cashAmountInput) cashAmountInput.focus();
                    return;
                }
            }

            updateCartInput();
        });
    }
});
