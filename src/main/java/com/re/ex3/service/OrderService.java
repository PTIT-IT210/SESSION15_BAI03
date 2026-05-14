package com.re.ex3.service;

import com.re.ex3.model.entity.Order;
import com.re.ex3.repository.OrderRepository;
import com.re.ex3.type.StatusType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class OrderService {
    private static final String DEFAULT_SORT_FIELD = "createdAt";
    private static final String DEFAULT_SORT_DIRECTION = "desc";
    private static final int DEFAULT_PAGE_SIZE = 10;

    @Autowired
    private OrderRepository orderRepository;

    public Page<Order> getOrders(Long userId, String status, Integer pageIdx, Integer pageSize, String sortBy, String sortDir) {
        int safePageIdx = pageIdx == null || pageIdx < 0 ? 0 : pageIdx;
        int safePageSize = pageSize == null || pageSize <= 0 ? DEFAULT_PAGE_SIZE : pageSize;

        String safeSortField = normalizeSortField(sortBy);
        String safeSortDirection = normalizeSortDirection(sortDir);
        Sort sort = Sort.by(Sort.Direction.fromString(safeSortDirection), safeSortField);
        Pageable pageable = PageRequest.of(safePageIdx, safePageSize, sort);

        String normalizedStatus = normalizeStatus(status);
        Page<Order> result = queryOrders(userId, normalizedStatus, pageable);

        if (safePageIdx > 0 && result.getTotalPages() > 0 && safePageIdx >= result.getTotalPages()) {
            int lastPage = result.getTotalPages() - 1;
            pageable = PageRequest.of(lastPage, safePageSize, sort);
            result = queryOrders(userId, normalizedStatus, pageable);
        }

        return result;
    }

    private Page<Order> queryOrders(Long userId, String status, Pageable pageable) {
        if (status == null) {
            return orderRepository.findByUserId(userId, pageable);
        }
        return orderRepository.findByUserIdAndStatus(userId, status, pageable);
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return null;
        }

        String candidate = status.trim().toUpperCase(Locale.ROOT);
        try {
            StatusType.valueOf(candidate);
            return candidate;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private String normalizeSortField(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return DEFAULT_SORT_FIELD;
        }

        String candidate = sortBy.trim();
        if ("createdAt".equals(candidate) || "totalAmount".equals(candidate)) {
            return candidate;
        }

        return DEFAULT_SORT_FIELD;
    }

    private String normalizeSortDirection(String sortDir) {
        if (sortDir == null || sortDir.isBlank()) {
            return DEFAULT_SORT_DIRECTION;
        }

        String candidate = sortDir.trim().toLowerCase(Locale.ROOT);
        if ("asc".equals(candidate) || "desc".equals(candidate)) {
            return candidate;
        }

        return DEFAULT_SORT_DIRECTION;
    }
}
