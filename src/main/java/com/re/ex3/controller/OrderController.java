package com.re.ex3.controller;

import com.re.ex3.common.context.UserContext;
import com.re.ex3.model.entity.Order;
import com.re.ex3.service.OrderService;
import com.re.ex3.type.StatusType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private static final int DEFAULT_PAGE_SIZE = 10;

    @Autowired
    private OrderService orderService;

    @GetMapping("")
    public String orderHistoryPage(@RequestParam(value = "page", defaultValue = "0") Integer page,
                                   @RequestParam(value = "status", defaultValue = "ALL") String status,
                                   @RequestParam(value = "sortBy", defaultValue = "createdAt") String sortBy,
                                   @RequestParam(value = "sortDir", defaultValue = "desc") String sortDir,
                                   Model model) {
        Page<Order> orderPage = orderService.getOrders(UserContext.userId, status, page, DEFAULT_PAGE_SIZE, sortBy, sortDir);

        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", orderPage.getNumber());
        model.addAttribute("totalPages", orderPage.getTotalPages());
        model.addAttribute("totalElements", orderPage.getTotalElements());
        model.addAttribute("status", normalizeStatusForView(status));
        model.addAttribute("sortBy", normalizeSortByForView(sortBy));
        model.addAttribute("sortDir", normalizeSortDirForView(sortDir));
        model.addAttribute("pageSize", DEFAULT_PAGE_SIZE);

        return "index";
    }

    private String normalizeStatusForView(String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return "ALL";
        }

        String candidate = status.trim().toUpperCase();
        try {
            StatusType.valueOf(candidate);
            return candidate;
        } catch (IllegalArgumentException ex) {
            return "ALL";
        }
    }

    private String normalizeSortByForView(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return "createdAt";
        }
        String candidate = sortBy.trim();
        if ("createdAt".equals(candidate) || "totalAmount".equals(candidate)) {
            return candidate;
        }
        return "createdAt";
    }

    private String normalizeSortDirForView(String sortDir) {
        if (sortDir == null || sortDir.isBlank()) {
            return "desc";
        }
        String candidate = sortDir.trim().toLowerCase();
        if ("asc".equals(candidate) || "desc".equals(candidate)) {
            return candidate;
        }
        return "desc";
    }
}
