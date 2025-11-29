package com.cafepos.adapter;

import com.cafepos.checkout.ReceiptPrinter;
import com.cafepos.checkout.PricingService;
import com.cafepos.checkout.TaxPolicy;
import com.cafepos.legacy.LegacyReceiptPrinter;
import com.cafepos.printing.Printer;

public class LegacyReceiptAdapter extends ReceiptPrinter implements Printer {
    private final LegacyReceiptPrinter legacyPrinter;

    public LegacyReceiptAdapter(LegacyReceiptPrinter legacyPrinter) {
        this.legacyPrinter = legacyPrinter;
    }

    @Override
    public String format(String recipe, int qty, PricingService.PricingResult pr, TaxPolicy taxPolicy) {
        String receiptText = super.format(recipe, qty, pr, taxPolicy);
        byte[] bytes = receiptText.getBytes();
        legacyPrinter.printBytes(bytes);
        System.out.println("[Demo] Sent receipt via adapter");
        return receiptText;
    }

    @Override
    public void print(String receiptText) {
        legacyPrinter.printBytes(receiptText.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
