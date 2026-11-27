package com.example.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.backend.dto.BillingRequest;
import com.example.backend.dto.CartItem;
import com.example.backend.exception.AppException;
import com.example.backend.model.Bill;
import com.example.backend.model.BillItem;
import com.example.backend.model.Item;
import com.example.backend.model.School;
import com.example.backend.model.Stock;
import com.example.backend.model.UniformSize;
import com.example.backend.model.User;
import com.example.backend.repository.BillItemRepository;
import com.example.backend.repository.BillRepository;
import com.example.backend.repository.UserRepository;

@Service
public class BillingService {

    private final BillRepository billRepository;
    private final BillItemRepository billItemRepository;
    private final UserRepository userRepository;
    private final SchoolService schoolService;
    private final ItemService itemService;
    private final UniformSizeService uniformSizeService;
    private final StockService stockService;

    public BillingService(BillRepository billRepository,
                          BillItemRepository billItemRepository,
                          UserRepository userRepository,
                          SchoolService schoolService,
                          ItemService itemService,
                          UniformSizeService uniformSizeService,
                          StockService stockService) {
        this.billRepository = billRepository;
        this.billItemRepository = billItemRepository;
        this.userRepository = userRepository;
        this.schoolService = schoolService;
        this.itemService = itemService;
        this.uniformSizeService = uniformSizeService;
        this.stockService = stockService;
    }

    // 🔥 MAIN BILL GENERATION METHOD
    @Transactional
    public Bill generateBill(Long employeeId, BillingRequest request) {

        // =========================
        // FETCH DATA
        // =========================
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new AppException("Employee not found."));

        School school = schoolService.findById(request.getSchoolId());

        BigDecimal grandTotal = BigDecimal.ZERO;

        // =========================
        // CREATE BILL
        // =========================
        Bill bill = new Bill();
        bill.setEmployee(employee);
        bill.setSchool(school);
        bill.setBillDate(LocalDateTime.now());

        bill.setPaymentMode(request.getPaymentMode());
        bill.setCustomerName(request.getCustomerName());
        bill.setCustomerMobile(request.getCustomerMobile());

        // ✅ CRITICAL FIX → NULL avoid
        bill.setTotalAmount(BigDecimal.ZERO);
        bill.setCashAmount(BigDecimal.ZERO);
        bill.setOnlineAmount(BigDecimal.ZERO);

        // ✅ SAVE FIRST (ID generate)
        bill = billRepository.save(bill);

        // =========================
        // 🔥 CART LOGIC (MULTIPLE ITEMS)
        // =========================
        if (request.getCartItems() != null && !request.getCartItems().isEmpty()) {

            for (CartItem cartItem : request.getCartItems()) {

                BigDecimal price = BigDecimal.valueOf(cartItem.getPrice());
                int qty = cartItem.getQty();

                BigDecimal subtotal = price.multiply(BigDecimal.valueOf(qty));

                BillItem billItem = new BillItem();
                billItem.setBill(bill);

                if (cartItem.getItemId() != null && cartItem.getSizeId() != null) {
                    Item item = itemService.findById(cartItem.getItemId());
                    UniformSize size = uniformSizeService.findById(cartItem.getSizeId());

                    Stock stock = stockService.findBySchoolItemSize(
                            request.getSchoolId(),
                            cartItem.getItemId(),
                            cartItem.getSizeId()
                    );

                    if (stock == null || stock.getQuantity() < qty) {
                        throw new AppException("Out of stock");
                    }

                    billItem.setItem(item);
                    billItem.setSize(size);

                    // deduct stock
                    stock.setQuantity(stock.getQuantity() - qty);
                } else {
                    // Custom item → record custom name for receipt
                    billItem.setItem(null);
                    billItem.setSize(null);
                    billItem.setCustomItem(cartItem.getItem());
                }

                billItem.setQuantity(qty);
                billItem.setUnitPrice(price);
                billItem.setSubtotal(subtotal);

                billItemRepository.save(billItem);

                grandTotal = grandTotal.add(subtotal);
            }
        }

        // =========================
        // 🔥 OLD FLOW (SINGLE ITEM)
        // =========================
        else {
            if (request.getItemId() == null || request.getSizeId() == null || request.getQuantity() == null || request.getQuantity() < 1) {
                throw new AppException("Invalid input");
            }

            Item item = itemService.findById(request.getItemId());
            UniformSize size = uniformSizeService.findById(request.getSizeId());

            Stock stock = stockService.findBySchoolItemSize(
                    request.getSchoolId(),
                    request.getItemId(),
                    request.getSizeId()
            );

            if (stock == null || stock.getQuantity() < request.getQuantity()) {
                throw new AppException("Out of stock");
            }

            BigDecimal unitPrice = size.getPrice();
            BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(request.getQuantity()));

            BillItem billItem = new BillItem();
            billItem.setBill(bill);
            billItem.setItem(item);
            billItem.setSize(size);
            billItem.setQuantity(request.getQuantity());
            billItem.setUnitPrice(unitPrice);
            billItem.setSubtotal(totalAmount);

            billItemRepository.save(billItem);

            // update stock
            stock.setQuantity(stock.getQuantity() - request.getQuantity());

            grandTotal = totalAmount;
        }

        // =========================
        // PAYMENT SPLIT VALIDATION
        // =========================
        if ("CUSTOM".equalsIgnoreCase(request.getPaymentMode())) {
            if (request.getCashAmount() == null || request.getOnlineAmount() == null) {
                throw new AppException("Custom payment requires both cash and online amounts.");
            }
            BigDecimal cashAmount = request.getCashAmount();
            BigDecimal onlineAmount = request.getOnlineAmount();
            if (cashAmount.compareTo(BigDecimal.ZERO) < 0 || onlineAmount.compareTo(BigDecimal.ZERO) < 0) {
                throw new AppException("Payment amounts cannot be negative.");
            }
            if (cashAmount.add(onlineAmount).compareTo(grandTotal) != 0) {
                throw new AppException("Custom split total must equal bill amount.");
            }
            bill.setCashAmount(cashAmount);
            bill.setOnlineAmount(onlineAmount);
        } else if ("CASH".equalsIgnoreCase(request.getPaymentMode())) {
            bill.setCashAmount(grandTotal);
            bill.setOnlineAmount(BigDecimal.ZERO);
        } else if ("ONLINE".equalsIgnoreCase(request.getPaymentMode())) {
            bill.setOnlineAmount(grandTotal);
            bill.setCashAmount(BigDecimal.ZERO);
        } else {
            bill.setCashAmount(BigDecimal.ZERO);
            bill.setOnlineAmount(BigDecimal.ZERO);
        }

        // =========================
        // FINAL TOTAL UPDATE
        // =========================
        bill.setTotalAmount(grandTotal);

        return billRepository.save(bill);
    }

    // =========================
    // FIND BILL
    // =========================
    public Bill findBill(Long billId) {
        return billRepository.findById(billId)
                .orElseThrow(() -> new AppException("Bill not found."));
    }

    // =========================
    // GET ALL BILLS
    // =========================
    public List<Bill> findAllBills() {
        return billRepository.findAll();
    }

    // =========================
    // GET BILL ITEMS
    // =========================
    public List<BillItem> findBillItems(Long billId) {
        return billItemRepository.findByBillId(billId);
    }

    // =========================
    // GET BILLS BY DATE RANGE
    // =========================
    public List<Bill> findBillsByDateRange(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            return billRepository.findAll();
        }
        return billRepository.findByBillDateBetween(start, end);
    }
}
