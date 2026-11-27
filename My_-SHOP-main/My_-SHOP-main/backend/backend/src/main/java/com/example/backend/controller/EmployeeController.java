package com.example.backend.controller;

import com.example.backend.config.SessionKeys;
import com.example.backend.dto.BillingRequest;
import com.example.backend.dto.CartItem;
import com.example.backend.exception.AppException;
import com.example.backend.model.Bill;
import com.example.backend.model.BillItem;
import com.example.backend.service.BillingService;
import com.example.backend.service.SchoolService;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/employee")
public class EmployeeController {

    private final SchoolService schoolService;
    private final BillingService billingService;

    public EmployeeController(SchoolService schoolService, BillingService billingService) {
        this.schoolService = schoolService;
        this.billingService = billingService;
    }

    @GetMapping("/billing")
    public String billingForm(Model model) {
        model.addAttribute("schools", schoolService.findAll());
        model.addAttribute("billingRequest", new BillingRequest());
        return "employee/billing";
    }

    @PostMapping("/billing/generate")
    public String generateBill(
            @Valid @ModelAttribute BillingRequest request,
            BindingResult result,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            @RequestParam(value = "cartData", required = false) String cartData
    ) {

        System.out.println("CART DATA RAW = " + cartData);

        if (result.hasErrors()) {
            String errorMessage = result.getFieldErrors().stream()
                    .map(fieldError -> fieldError.getDefaultMessage())
                    .findFirst()
                    .orElse("Invalid input");
            redirectAttributes.addFlashAttribute("error", errorMessage);
            return "redirect:/employee/billing";
        }

        try {
            Long employeeId = (Long) session.getAttribute(SessionKeys.USER_ID);

            if (cartData != null && !cartData.isEmpty()) {
                ObjectMapper mapper = new ObjectMapper();
                List<CartItem> items = Arrays.asList(
                        mapper.readValue(cartData, CartItem[].class)
                );
                request.setCartItems(items);
            }

            Bill bill = billingService.generateBill(employeeId, request);

            return "redirect:/employee/receipt/" + bill.getId();

        } catch (AppException e) {
            redirectAttributes.addFlashAttribute("error", "Out of stock");
            return "redirect:/employee/billing";
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Something went wrong");
            return "redirect:/employee/billing";
        }
    }

    @GetMapping("/receipt/{id}")
    public String viewReceipt(@PathVariable Long id, Model model) {

        Bill bill = billingService.findBill(id);
        List<BillItem> items = billingService.findBillItems(id);

        model.addAttribute("bill", bill);
        model.addAttribute("billItems", items);

        return "employee/receipt";
    }

    @ExceptionHandler(AppException.class)
    public String handleAppException(AppException exception, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", exception.getMessage());
        return "redirect:/employee/billing";
    }
}
