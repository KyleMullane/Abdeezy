package com.cafepos.command;

public interface Command {
    void print(String receiptText);
    void execute();
    default void undo() {}
}
