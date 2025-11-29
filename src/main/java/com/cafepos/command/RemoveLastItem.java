package com.cafepos.command;

public final class RemoveLastItem implements Command {
    private final OrderService service;

    public RemoveLastItem(OrderService service) {
        this.service = service;
    }

    @Override
    public void print(String receiptText) {

    }

    @Override
    public void execute() {
        service.removeLastItem();
    }

    @Override
    public void undo() {
        // Optionally implement redo logic or leave empty
    }
}
