package org.example.sessione2e0_baitap03.service;

import lombok.RequiredArgsConstructor;
import org.example.sessione2e0_baitap03.dto.OrderSummaryDTO;
import org.example.sessione2e0_baitap03.entity.AppUser;
import org.example.sessione2e0_baitap03.entity.OrderItem;
import org.example.sessione2e0_baitap03.entity.OrderStatus;
import org.example.sessione2e0_baitap03.repository.AppUserRepository;
import org.example.sessione2e0_baitap03.repository.PurchaseOrderRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final AppUserRepository appUserRepository;

    public OrderSummaryDTO getMySummary() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser user = appUserRepository.findByUsername(username).orElseThrow();

        List<OrderItem> completedOrderItems = purchaseOrderRepository.findByUserId(user.getId())
                .stream()
                .filter(purchaseOrder -> purchaseOrder.getStatus() == OrderStatus.COMPLETED)
                .flatMap(purchaseOrder -> purchaseOrder.getOrderItems().stream())
                .toList();

        double totalSpent = completedOrderItems.stream()
                .mapToDouble(orderItem -> orderItem.getQuantity() * orderItem.getUnitPrice())
                .sum();

        List<String> purchasedItems = completedOrderItems.stream()
                .map(orderItem -> orderItem.getProduct().getName())
                .distinct()
                .toList();

        return new OrderSummaryDTO(totalSpent, purchasedItems);
    }
}