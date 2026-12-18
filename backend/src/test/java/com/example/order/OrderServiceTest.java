
package com.example.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    PaymentGateway gateway;

    @InjectMocks
    OrderService service;

    // Test 1: Successful payment
    @Test
    void testSuccessfulCheckout() {

        when(gateway.charge("C-1", 60.0))
            .thenReturn(true);

        Order result = service.checkout("C-1", 2, 30);

        assertEquals("PAID", result.getStatus());
        assertEquals(60.0, result.getTotal(), 0.001);

        verify(gateway).charge("C-1", 60.0);
    }

    // Test 2: Failed payment
    @Test
    void testFailedPayment() {

        when(gateway.charge("C-1", 60.0))
            .thenReturn(false);

        Order result = service.checkout("C-1", 2, 30);

        assertEquals("FAILED", result.getStatus());
        assertEquals(60.0, result.getTotal(), 0.001);

        verify(gateway).charge("C-1", 60.0);
    }

    // Test 3: Null customer ID
    @Test
    void testNullCustomerId() {

        assertThrows(IllegalArgumentException.class,
            () -> service.checkout(null, 2, 30));

        verifyNoInteractions(gateway);
    }

    // Test 4: Empty customer ID
    @Test
    void testEmptyCustomerId() {

        assertThrows(IllegalArgumentException.class,
            () -> service.checkout("", 2, 30));

        verifyNoInteractions(gateway);
    }

    // Test 5: Zero quantity
    @Test
    void testZeroQuantity() {

        assertThrows(IllegalArgumentException.class,
            () -> service.checkout("C-1", 0, 30));

        verifyNoInteractions(gateway);
    }

    // Test 6: Negative quantity
    @Test
    void testNegativeQuantity() {

        assertThrows(IllegalArgumentException.class,
            () -> service.checkout("C-1", -1, 30));

        verifyNoInteractions(gateway);
    }

    // Test 7: Zero unit price
    @Test
    void testZeroUnitPrice() {

        assertThrows(IllegalArgumentException.class,
            () -> service.checkout("C-1", 2, 0));

        verifyNoInteractions(gateway);
    }

    // Test 8: Negative unit price
    @Test
    void testNegativeUnitPrice() {

        assertThrows(IllegalArgumentException.class,
            () -> service.checkout("C-1", 2, -10));

        verifyNoInteractions(gateway);
    }

    // Test 9: Subtotal exactly 100
    @Test
    void testSubtotalExactly100() {

        when(gateway.charge(eq("C-1"), anyDouble()))
            .thenReturn(true);

        Order result = service.checkout("C-1", 2, 50);

        assertEquals(100.0, result.getTotal(), 0.001);

        verify(gateway).charge("C-1", 100.0);
    }

    // Test 10: Subtotal just above 100
    @Test
    void testSubtotalAbove100() {

        when(gateway.charge(eq("C-1"), anyDouble()))
            .thenReturn(true);

        Order result = service.checkout("C-1", 1, 100.01);

        assertEquals(90.009, result.getTotal(), 0.001);

        verify(gateway).charge(
            eq("C-1"),
            doubleThat(amount ->
                Math.abs(amount - 90.009) < 0.001)
        );
    }
}
