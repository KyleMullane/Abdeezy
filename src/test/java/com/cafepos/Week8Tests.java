package com.cafepos;

import static org.junit.jupiter.api.Assertions.*;

import com.cafepos.adapter.LegacyReceiptAdapter;
import com.cafepos.command.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cafepos.order.Order;
import com.cafepos.payment.CashPayment;
import com.cafepos.checkout.FixedRateTaxPolicy;
import com.cafepos.checkout.TaxPolicy;
import com.cafepos.printing.Printer;
import com.cafepos.legacy.LegacyReceiptPrinter;

public class Week8Tests {

    private Order order;
    private OrderService service;
    private TaxPolicy taxPolicy;
    private PosRemote remote;

    @BeforeEach
    void setUp() {
        order = new Order(1L);
        service = new OrderService(order);
        taxPolicy = new FixedRateTaxPolicy(10);
        remote = new PosRemote(5);
    }

    // Test 1 - Undo on AddItemCommand affects order's item count
    @Test
    void testAddItemCommandUndo() {
        int initialCount = order.items().size();

        AddItemCommand addCmd = new AddItemCommand(service, "ESP", 1);
        addCmd.execute();
        assertEquals(initialCount + 1, order.items().size());

        addCmd.undo();
        assertEquals(initialCount, order.items().size());
    }

    // Test 2 - MacroCommand reverses undo in order
    @Test
    void testMacroCommandUndo() {
        AddItemCommand cmd1 = new AddItemCommand(service, "ESP", 1);
        AddItemCommand cmd2 = new AddItemCommand(service, "LAT", 1);
        MacroCommand macro = new MacroCommand(cmd1, cmd2);

        macro.execute();
        assertEquals(2, order.items().size());

        macro.undo();
        assertEquals(0, order.items().size());
    }

    // Test 3 - Adapter converts "ABC" into bytes and prints them
    static class TestLegacyPrinter extends LegacyReceiptPrinter {
        int lastPayloadLength = -1;

        @Override
        public void printBytes(byte[] payload) {
            lastPayloadLength = payload.length;
        }
    }

    @Test
    void testLegacyPrinterAdapterPrintsBytes() {
        TestLegacyPrinter testLegacy = new TestLegacyPrinter();
        Printer adapter = new LegacyReceiptAdapter(testLegacy);
        adapter.print("ABC");
        assertTrue(testLegacy.lastPayloadLength >= 3);
    }

    // Test 4 - Integration: AddItemCommand, PayOrderCommand in PosRemote, subtotal check
    @Test
    void integrationTest_PosRemote() {
        TaxPolicy taxPolicy = new FixedRateTaxPolicy(10);
        PosRemote remote = new PosRemote(3);
        OrderService service = new OrderService(new Order(2L));

        AddItemCommand addEsp = new AddItemCommand(service, "ESP", 1);
        AddItemCommand addLat = new AddItemCommand(service, "LAT", 1);
        PayOrderCommand payCmd = new PayOrderCommand(service, new CashPayment(), taxPolicy);

        remote.setSlot(0, addEsp);
        remote.setSlot(1, addLat);
        remote.setSlot(2, payCmd);

        remote.press(0);
        remote.press(1);

        // Espresso $2.50 + Latte $3.20 = $5.70 subtotal no tax here
        assertEquals(2, service.order().items().size());

        // Total expected subtotal price according to your product prices
        double expectedSubtotal = 2.50 + 3.20;
        double actualSubtotal = service.order().subtotal().asBigDecimal().doubleValue();
        assertEquals(expectedSubtotal, actualSubtotal, 0.01);

        remote.press(2); // Pay, just test that no exceptions thrown
    }
}
