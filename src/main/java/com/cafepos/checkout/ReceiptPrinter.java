package com.cafepos.checkout;

public class ReceiptPrinter {

    public static String formatString(String recipe, int qty, PricingService.PricingResult pr, int taxPolicy) {
        StringBuilder receipt = new StringBuilder();

        receipt.append("Order: (").append(recipe).append(") x").append(qty).append("\n");
        receipt.append("Subtotal: ").append(pr.subtotal()).append("\n");

        if (pr.discount().asBigDecimal().signum() != 0) {
            receipt.append("Discount: -").append(pr.discount()).append("\n");
        }
        receipt.append("Tax (").append(taxPolicy).append("%): ").append(pr.tax()).append("\n");
        receipt.append("Total: ").append(pr.total()).append("\n");

        return receipt.toString();
    }

    public String format(String coffee, int i, PricingService.PricingResult pr, TaxPolicy taxPolicy) {
        return coffee;
    }
}
