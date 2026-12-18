package com.teamchallenge.easybuy.order.repository;

import com.teamchallenge.easybuy.openapi.dto.OrderStatus;
import com.teamchallenge.easybuy.order.entity.Order;
import com.teamchallenge.easybuy.order.entity.OrderItem;
import com.teamchallenge.easybuy.user.entity.Address;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@ActiveProfiles("test")
class OrderStatementCountTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private OrderRepository orderRepository;

    private Statistics statistics;
    private UUID oneOrderUserId;
    private UUID fiveOrdersUserId;
    private OrderStatus status;

    @BeforeEach
    void setUp() {
        statistics = entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
        statistics.setStatisticsEnabled(true);
        status = OrderStatus.values()[0];

        oneOrderUserId = UUID.randomUUID();
        fiveOrdersUserId = UUID.randomUUID();
        persistOrders(oneOrderUserId, 1, 0);
        persistOrders(fiveOrdersUserId, 5, 1);
        entityManager.flush();
    }

    @Test
    void orderFetchStatementsStayConstantForOneAndFiveOrders() {
        long oneByUser = countOrders(() -> orderRepository.findAllByUserId(oneOrderUserId), 1);
        long fiveByUser = countOrders(() -> orderRepository.findAllByUserId(fiveOrdersUserId), 5);
        assertEquals(oneByUser, fiveByUser);

        long oneByStatus = countOrders(
                () -> orderRepository.findAllByUserIdAndStatusIn(oneOrderUserId, List.of(status)), 1);
        long fiveByStatus = countOrders(() -> orderRepository.findAllByUserIdAndStatusIn(
                fiveOrdersUserId, List.of(status)), 5);
        assertEquals(oneByStatus, fiveByStatus);
    }

    private long countOrders(Supplier<List<Order>> loadOrders, int expectedRows) {
        entityManager.flush();
        entityManager.clear();
        statistics.clear();

        List<Order> orders = loadOrders.get();
        assertEquals(expectedRows, orders.size());
        orders.forEach(order -> {
            assertEquals(1, order.getItems().size());
            order.getDeliveryAddress().getCity();
        });

        return statistics.getPrepareStatementCount();
    }

    private void persistOrders(UUID userId, int count, int orderOffset) {
        for (int index = 0; index < count; index++) {
            Order order = new Order();
            order.setUserId(userId);
            order.setSessionId("order-session-" + orderOffset + "-" + index);
            order.setStatus(status);
            order.setItems(new ArrayList<>());
            order.setDeliveryAddress(Address.builder().city("Test City").street("Test Street").build());
            order.setRecipientName("Test");
            order.setRecipientSurname("Customer");
            order.setItemsQuantity(1);
            order.setItemsTotalPrice(BigDecimal.ONE);
            entityManager.persist(order);
            entityManager.flush();

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductsQuantity(1);
            entityManager.persist(item);
        }
    }
}
