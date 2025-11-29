package com.cafepos.payment;

import com.cafepos.order.Order;
import com.cafepos.checkout.TaxPolicy;

public class CardPayment implements PaymentStrategy {
    private final String cardNumber;
    private final String obscuredCardNumber;

    public CardPayment(String cardNumber) {
        this.cardNumber = cardNumber;
        this.obscuredCardNumber = obscureCardNumber(cardNumber);
    }

    public CardPayment() {
        this("0000000000000000");
    }

    private String obscureCardNumber(String card) {
        if (card == null || card.length() < 4) return card;
        int length = card.length();
        String last4 = card.substring(length - 4);
        return "*".repeat(length - 4) + last4;
    }

    @Override
    public void process(Order order, TaxPolicy taxPolicy) {
        // Simulate processing payment and print obscured card number
        System.out.println("[CardPayment] Payment made with card: " + obscuredCardNumber);
    }

    @Override
    public void process(com.cafepos.common.Money money) {
        // Implement as needed
    }

    @Override
    public String process(String s, int i, String card, String loyal5, boolean b) {
        // Implement as needed
        return null;
    }
}
