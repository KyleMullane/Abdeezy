package com.cafepos.demo;

import com.cafepos.checkout.*;
import com.cafepos.common.Money;
import com.cafepos.checkout.PricingService;
import com.cafepos.adapter.LegacyReceiptAdapter;
import com.cafepos.legacy.LegacyReceiptPrinter;

public final class Week8Demo_Adapter {
    public static void main(String[] args) {
        LegacyReceiptPrinter legacyPrinter = new LegacyReceiptPrinter();
        LegacyReceiptAdapter adapter = new LegacyReceiptAdapter(legacyPrinter);

        TaxPolicy taxPolicy = new FixedRateTaxPolicy(10);

        // Simulate pricing result for the print
        PricingService.PricingResult pr = new PricingService.PricingResult(
                Money.of(7.80),
                Money.of(0.00),
                Money.of(0.78),
                Money.of(8.58)
        );

        String receiptText = adapter.format("LAT+L", 2, pr, taxPolicy);

        // Expected console output:
        // [Legacy] printing bytes: 48
        // [Demo] Sent receipt via adapter
    }
}
