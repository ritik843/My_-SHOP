package com.example.backend.controller;
import com.example.backend.repository.SchoolRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.example.backend.model.Bill;
import com.example.backend.model.Stock;
import com.example.backend.model.UniformSize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.backend.exception.AppException;
import com.example.backend.service.BillingService;
import com.example.backend.service.ItemService;
import com.example.backend.service.SchoolService;
import com.example.backend.service.StockService;
import com.example.backend.service.UniformSizeService;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import com.example.backend.model.School;
import com.example.backend.model.School;
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final SchoolService schoolService;
    private final ItemService itemService;
    private final UniformSizeService uniformSizeService;
    private final StockService stockService;
    private final BillingService billingService;

    public AdminController(SchoolService schoolService, ItemService itemService, UniformSizeService uniformSizeService,
                           StockService stockService, BillingService billingService) {
        this.schoolService = schoolService;
        this.itemService = itemService;
        this.uniformSizeService = uniformSizeService;
        this.stockService = stockService;
        this.billingService = billingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) Long editSchoolId, Model model) {
        model.addAttribute("schoolCount", schoolService.findAll().size());
        model.addAttribute("itemCount", itemService.findAll().size());
        model.addAttribute("sizeCount", uniformSizeService.findAll().size());
        model.addAttribute("lowStockCount", stockService.findLowStock(10).size());

        model.addAttribute("schools", schoolService.findAll());
        if (editSchoolId != null) {
            model.addAttribute("editingSchool", schoolService.findById(editSchoolId));
        }

        return "admin/dashboard";
    }

    @GetMapping("/schools")
    public String schools(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("schools", schoolService.findAll());
        if (editId != null) {
            model.addAttribute("editingSchool", schoolService.findById(editId));
        }
        return "admin/schools";
    }

    @PostMapping("/schools/save")
    public String saveSchool(@RequestParam(required = false) Long id, @RequestParam String schoolName,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            schoolService.create(schoolName);
            redirectAttributes.addFlashAttribute("success", "School created successfully.");
        } else {
            schoolService.update(id, schoolName);
            redirectAttributes.addFlashAttribute("success", "School updated successfully.");
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/schools/{id}/delete")
    public String deleteSchool(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        schoolService.delete(id);
        redirectAttributes.addFlashAttribute("success", "School deleted.");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/items")
    public String items(@RequestParam(required = false) Long editId, Model model) {

        model.addAttribute("schools", schoolService.findAll());
        model.addAttribute("items", itemService.findAll());

        if (editId != null) {
            try {
                model.addAttribute("editingItem", itemService.findById(editId));
            } catch (Exception e) {
                // ignore error to prevent 500 crash
            }
        }

        return "admin/items";
    }

    @PostMapping("/items/save")
    public String saveItem(@RequestParam(required = false) Long id, @RequestParam Long schoolId, @RequestParam String itemName,
                           RedirectAttributes redirectAttributes) {
        if (id == null) {
            itemService.create(schoolId, itemName);
            redirectAttributes.addFlashAttribute("success", "Item created successfully.");
        } else {
            itemService.update(id, schoolId, itemName);
            redirectAttributes.addFlashAttribute("success", "Item updated successfully.");
        }
        return "redirect:/admin/items";
    }

    @PostMapping("/items/{id}/delete")
    public String deleteItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {

        try {
            itemService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Item deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete item. It is linked with other data.");
        }

        return "redirect:/admin/items";
    }

    @GetMapping("/sizes")
    public String sizes(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("items", itemService.findAll());
        List<UniformSize> sizes = uniformSizeService.findAll();
        model.addAttribute("sizes", sizes);

        Map<Long, Integer> stockMap = new HashMap<>();
        for (UniformSize size : sizes) {
            Stock stock = stockService.findBySchoolItemSize(size.getItem().getSchool().getId(), size.getItem().getId(), size.getId());
            stockMap.put(size.getId(), stock != null ? stock.getQuantity() : 0);
        }
        model.addAttribute("stockMap", stockMap);

        if (editId != null) {
            UniformSize editingSize = uniformSizeService.findById(editId);
            model.addAttribute("editingSize", editingSize);
            Stock stock = stockService.findBySchoolItemSize(editingSize.getItem().getSchool().getId(), editingSize.getItem().getId(), editingSize.getId());
            model.addAttribute("editingStockQuantity", stock != null ? stock.getQuantity() : 0);
        }
        return "admin/sizes";
    }

    @PostMapping("/sizes/save")
    public String saveSize(@RequestParam(required = false) Long id, @RequestParam Long itemId,
                           @RequestParam String sizeValue, @RequestParam java.math.BigDecimal price,
                           @RequestParam(required = false, defaultValue = "0") Integer stockQuantity,
                           RedirectAttributes redirectAttributes) {
        UniformSize size;
        if (id == null) {
            size = uniformSizeService.create(itemId, sizeValue, price);
            redirectAttributes.addFlashAttribute("success", "Size and Stock added successfully.");
        } else {
            size = uniformSizeService.update(id, itemId, sizeValue, price);
            redirectAttributes.addFlashAttribute("success", "Size and Stock updated successfully.");
        }

        stockService.upsert(size.getItem().getSchool().getId(), size.getItem().getId(), size.getId(), stockQuantity);

        return "redirect:/admin/sizes";
    }

    @PostMapping("/sizes/{id}/delete")
    public String deleteSize(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        uniformSizeService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Size deleted.");
        return "redirect:/admin/sizes";
    }

    @GetMapping("/stock")
    public String stock(Model model) {
        model.addAttribute("schools", schoolService.findAll());
        model.addAttribute("items", itemService.findAll());
        model.addAttribute("sizes", uniformSizeService.findAll());
        model.addAttribute("stocks", stockService.findAll());
        return "admin/stock";
    }

    @PostMapping("/stock/save")
    public String saveStock(@RequestParam Long schoolId, @RequestParam Long itemId, @RequestParam Long sizeId,
                            @RequestParam Integer quantity, RedirectAttributes redirectAttributes) {
        stockService.upsert(schoolId, itemId, sizeId, quantity);
        redirectAttributes.addFlashAttribute("success", "Stock saved successfully.");
        return "redirect:/admin/stock";
    }

    @GetMapping("/reports")
    public String reports(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Model model) {

        List<Bill> bills;
        if (startDate != null && endDate != null) {
            bills = billingService.findBillsByDateRange(startDate.atStartOfDay(), endDate.atTime(23, 59, 59));
        } else if (startDate != null) {
            bills = billingService.findBillsByDateRange(startDate.atStartOfDay(), startDate.atTime(23, 59, 59));
            endDate = startDate; // for view consistency
        } else {
            bills = billingService.findAllBills();
        }

        List<Bill> summaryBills;
        if (startDate != null && endDate != null) {
            summaryBills = bills;
        } else if (startDate != null) {
            summaryBills = bills;
        } else {
            LocalDate today = LocalDate.now();
            summaryBills = billingService.findBillsByDateRange(
                    today.atStartOfDay(),
                    today.atTime(23, 59, 59)
            );
        }

        BigDecimal totalCash = BigDecimal.ZERO;
        BigDecimal totalOnline = BigDecimal.ZERO;

        for (Bill b : summaryBills) {
            if ("CASH".equalsIgnoreCase(b.getPaymentMode())) {
                totalCash = totalCash.add(b.getTotalAmount() != null ? b.getTotalAmount() : BigDecimal.ZERO);
            } else if ("ONLINE".equalsIgnoreCase(b.getPaymentMode())) {
                totalOnline = totalOnline.add(b.getTotalAmount() != null ? b.getTotalAmount() : BigDecimal.ZERO);
            } else if ("CUSTOM".equalsIgnoreCase(b.getPaymentMode())) {
                totalCash = totalCash.add(b.getCashAmount() != null ? b.getCashAmount() : BigDecimal.ZERO);
                totalOnline = totalOnline.add(b.getOnlineAmount() != null ? b.getOnlineAmount() : BigDecimal.ZERO);
            }
        }

        model.addAttribute("bills", bills);
        model.addAttribute("totalCash", totalCash);
        model.addAttribute("totalOnline", totalOnline);
        model.addAttribute("grandTotal", totalCash.add(totalOnline));
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        model.addAttribute("stocks", stockService.findAll());
        model.addAttribute("lowStocks", stockService.findLowStock(10));
        return "admin/reports";
    }

    // Removed duplicate school section

    @org.springframework.web.bind.annotation.ExceptionHandler(AppException.class)
    public String handleAppException(AppException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/admin/dashboard";
    }
}
