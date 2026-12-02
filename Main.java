import java.util.*;

final class Menu {
    private Menu() {}

    public static int price(String item) throws ItemUnavailableException {
        return switch (item) {
            case "Pizza" -> 300;
            case "Pasta" -> 250;
            case "Soup" -> 150;
            default -> throw new ItemUnavailableException(item);
        };
    }
}

class ItemUnavailableException extends Exception {
    public ItemUnavailableException(String item) {
        super(item + " is unavailable on menu");
    }
}

class DaySales {
    private int billC = 0;
    private int total = 0;

    public synchronized int issueBill(int amount) {
        billC++;
        total += amount;
        return billC;
    }

    public synchronized int getBillCount() {
        return billC;
    }

    public synchronized int getTotal() {
        return total;
    }
}

abstract class Counter implements Runnable {
    private String name;
    private String[] items;
    private DaySales sale;
    private int bills = 0;
    private int reject = 0;
    private int amount = 0;

    public Counter(String name, String[] items, DaySales sales) {
        this.name = name;
        this.items = items;
        this.sale = sales;
    }

    public abstract int extraCharge();

    public void run() {
        for (String item : items) {
            try {
                int price = Menu.price(item) + extraCharge();
                Thread.sleep(50);

                int billNo = sale.issueBill(price);
                bills++;
                amount += price;

                System.out.println(String.format("B%02d", billNo) + " "
                        + name + " " + item + " Rs " + price);

            } catch (ItemUnavailableException e) {
                reject++;
                System.out.println(name + " rejected: " + e.getMessage());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public String getName() {
        return name;
    }

    public int getBills() {
        return bills;
    }

    public int getRejected() {
        return reject;
    }

    public int getAmount() {
        return amount;
    }
}

class DineInCounter extends Counter {
    public DineInCounter(String[] items, DaySales sales) {
        super("Dine in", items, sales);
    }

    public int extraCharge() {
        return 20;
    }
}

class OnlineCounter extends Counter {
    public OnlineCounter(String[] items, DaySales sales) {
        super("Online", items, sales);
    }

    public int extraCharge() {
        return 40;
    }
}
public class Main {
    public static void main(String[] args) throws InterruptedException {
        DaySales sale= new DaySales();

        Counter[] counters = {
            new DineInCounter(
                new String[]{"Pizza", "Soup", "Sushi", "Pasta"}, sale),
            new OnlineCounter(
                new String[]{"Soup", "Pasta", "Burger", "Pizza"}, sale)
        };

        Thread[] threads = new Thread[counters.length];

        for (int i = 0; i < counters.length; i++) {
            threads[i] = new Thread(counters[i], counters[i].getName());
            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }

        int reject = 0;

        System.out.println("\n \n Day summary:--");

        for (Counter c : counters) {
            System.out.println(c.getName() + ": " + c.getBills() + " bill " + c.getRejected() + " rejected, Rs " + c.getAmount());

            reject+= c.getRejected();
        }
        System.out.println("Total bills: " + sale.getBillCount());
        System.out.println("Rejected: " + reject);
        System.out.println("Day total: Rs " + sale.getTotal());
    }
}
//Here add packages such that no error is generated in this code and it should be appropriate in what pdf says