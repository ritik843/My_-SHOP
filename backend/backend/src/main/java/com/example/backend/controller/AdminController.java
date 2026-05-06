package com.example.backend.controller;
import com.example.backend.repository.SchoolRepository;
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
    public String dashboard(Model model) {
        model.addAttribute("schoolCount", schoolService.findAll().size());
        model.addAttribute("itemCount", itemService.findAll().size());
        model.addAttribute("sizeCount", uniformSizeService.findAll().size());
        model.addAttribute("lowStockCount", stockService.findLowStock(10).size());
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
        return "redirect:/admin/schools";
    }

    @PostMapping("/schools/{id}/delete")
    public String deleteSchool(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        schoolService.delete(id);
        redirectAttributes.addFlashAttribute("success", "School deleted.");
        return "redirect:/admin/schools";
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
        model.addAttribute("sizes", uniformSizeService.findAll());
        if (editId != null) {
            model.addAttribute("editingSize", uniformSizeService.findById(editId));
        }
        return "admin/sizes";
    }

    @PostMapping("/sizes/save")
    public String saveSize(@RequestParam(required = false) Long id, @RequestParam Long itemId,
                           @RequestParam String sizeValue, @RequestParam java.math.BigDecimal price,
                           RedirectAttributes redirectAttributes) {
        if (id == null) {
            uniformSizeService.create(itemId, sizeValue, price);
            redirectAttributes.addFlashAttribute("success", "Size added successfully.");
        } else {
            uniformSizeService.update(id, itemId, sizeValue, price);
            redirectAttributes.addFlashAttribute("success", "Size updated successfully.");
        }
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
    public String reports(Model model) {
        model.addAttribute("bills", billingService.findAllBills());
        model.addAttribute("stocks", stockService.findAll());
        model.addAttribute("lowStocks", stockService.findLowStock(10));
        return "admin/reports";
    }

    // for school section
    @Autowired
    private SchoolRepository schoolRepository;
    @GetMapping("/admin/schools")
    public String schoolsPage(Model model) {

        List<School> schools = schoolRepository.findAll();

        model.addAttribute("schools", schools);
        model.addAttribute("schoolCount", schools.size());
        return "admin/schools";
    }
    @PostMapping("/admin/schools/save")
    public String saveSchool(@RequestParam String schoolName, RedirectAttributes ra) {

        School school = new School();
        school.setSchoolName(schoolName);

        schoolRepository.save(school);

        ra.addFlashAttribute("success", "School added successfully");

        return "redirect:/admin/schools";
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(AppException.class)
    public String handleAppException(AppException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/admin/dashboard";
    }
}
