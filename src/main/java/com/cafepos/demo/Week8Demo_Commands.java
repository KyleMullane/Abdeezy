package com.cafepos.demo;

import com.cafepos.order.*;
import com.cafepos.payment.*;
import com.cafepos.command.*;
import com.cafepos.checkout.FixedRateTaxPolicy;
import com.cafepos.checkout.TaxPolicy;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class Week8Demo_Commands {

    private static final List<String> bases = List.of("ESP", "LAT", "CAP");
    private static final List<String> decorators = List.of("SHOT", "OAT", "L");
    private static final List<String> decoratorNames = List.of("Extra Shot", "Oat Milk", "Large");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Order order = new Order(OrderIds.next());
        OrderService service = new OrderService(order);
        TaxPolicy taxPolicy = new FixedRateTaxPolicy(10);
        PosRemote remote = new PosRemote(5);

        remote.setSlot(4, new RemoveLastItem(service));

        while (true) {
            System.out.println("\nMenu:");
            System.out.println("0: Add Decorated Coffee");
            System.out.println("1: Remove Last Item");
            System.out.println("2: Pay for Order");
            System.out.println("3: Undo Last Action");
            System.out.println("4: Exit");
            System.out.print("Enter choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 4) {
                System.out.println("Goodbye!");
                break;
            }

            switch (choice) {
                case 0 -> {
                    String base = chooseBaseCoffee(scanner);
                    if (base == null) break;

                    List<String> chosenDecors = chooseDecorators(scanner);
                    String recipe = buildRecipe(base, chosenDecors);

                    AddItemCommand addCmd = new AddItemCommand(service, recipe, 1);
                    remote.setSlot(0, addCmd);
                    addCmd.execute();

                    System.out.println("[Service] Added " + getFullName(base, chosenDecors) + " x1");
                }
                case 1 -> remote.press(4);
                case 2 -> {
                    PaymentStrategy paymentStrategy = selectPaymentMethod(scanner);
                    if (paymentStrategy == null) {
                        System.out.println("Invalid payment method. Cancelling.");
                        break;
                    }
                    PayOrderCommand payCmd = new PayOrderCommand(service, paymentStrategy, taxPolicy);
                    remote.setSlot(3, payCmd);
                    remote.press(3);
                }
                case 3 -> remote.undo();
                default -> System.out.println("Invalid option.");
            }
        }

        scanner.close();
    }

    private static String chooseBaseCoffee(Scanner scanner) {
        // same as before ...
        System.out.println("Choose base coffee:");
        for (int i = 0; i < bases.size(); i++) {
            System.out.println(i + ": " + fullBaseName(bases.get(i)));
        }
        System.out.print("Base choice: ");
        int baseChoice = scanner.nextInt();
        scanner.nextLine();

        if (baseChoice < 0 || baseChoice >= bases.size()) {
            System.out.println("Invalid base choice.");
            return null;
        }
        return bases.get(baseChoice);
    }

    private static List<String> chooseDecorators(Scanner scanner) {
        // same as before ...
        List<String> chosenDecors = new ArrayList<>();
        while (true) {
            System.out.println("Choose a decorator to add (or -1 to finish):");
            for (int i = 0; i < decorators.size(); i++) {
                System.out.println(i + ": " + decoratorNames.get(i));
            }
            System.out.print("Decorator choice: ");
            int decChoice = scanner.nextInt();
            scanner.nextLine();
            if (decChoice == -1) break;
            if (decChoice < 0 || decChoice >= decorators.size()) {
                System.out.println("Invalid decorator choice, try again.");
                continue;
            }
            chosenDecors.add(decorators.get(decChoice));
            System.out.println(decoratorNames.get(decChoice) + " added.");
        }
        return chosenDecors;
    }

    private static String buildRecipe(String base, List<String> decorators) {
        StringBuilder sb = new StringBuilder(base);
        for (String d : decorators) {
            sb.append("+").append(d);
        }
        return sb.toString();
    }

    private static String fullBaseName(String base) {
        return switch (base) {
            case "ESP" -> "Espresso";
            case "LAT" -> "Latte";
            case "CAP" -> "Cappuccino";
            default -> base;
        };
    }

    private static String getFullName(String base, List<String> decorators) {
        String baseName = fullBaseName(base);
        if (decorators.isEmpty()) return baseName;
        StringBuilder sb = new StringBuilder(baseName);
        for (String d : decorators) {
            String decName = switch (d) {
                case "SHOT" -> "Extra Shot";
                case "OAT" -> "Oat Milk";
                case "L" -> "Large";
                default -> d;
            };
            sb.append(" + ").append(decName);
        }
        return sb.toString();
    }

    private static PaymentStrategy selectPaymentMethod(Scanner scanner) {
        System.out.println("Select payment method:");
        System.out.println("0: Cash");
        System.out.println("1: Card");
        System.out.println("2: Wallet");
        System.out.print("Choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 0:
                return new CashPayment();
            case 1:
                System.out.print("Enter card number: ");
                String cardNum = scanner.nextLine();
                return new CardPayment(cardNum);
            case 2:
                return new WalletPayment();
            default:
                return null;
        }
    }
}
