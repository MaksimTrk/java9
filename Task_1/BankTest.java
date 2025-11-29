import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class BankTest {
    public static void main(String[] args) {
        Bank bank = new Bank();
        int numAccounts = 100;
        Account[] accounts = new Account[numAccounts];
        Random random = new Random();

        for (int i = 0; i < numAccounts; i++) {
            accounts[i] = new Account(random.nextInt(1000));  
        }

        int totalBefore = 0;
        for (Account account : accounts) {
            totalBefore += account.getBalance();
        }

        ExecutorService executor = Executors.newFixedThreadPool(100);

        for (int i = 0; i < 10000; i++) {
            int fromIndex = random.nextInt(numAccounts);
            int toIndex = random.nextInt(numAccounts);
            int amount = random.nextInt(100);  
            if (fromIndex != toIndex && accounts[fromIndex].getBalance() >= amount) {
                executor.submit(() -> bank.transfer(accounts[fromIndex], accounts[toIndex], amount));
            }
        }

        executor.shutdown();
        while (!executor.isTerminated()) {
        }

        int totalAfter = 0;
        for (Account account : accounts) {
            totalAfter += account.getBalance();
        }

        System.out.println("Total balance before transfers: " + totalBefore);
        System.out.println("Total balance after transfers: " + totalAfter);

        if (totalBefore == totalAfter) {
            System.out.println("Test passed! The total balance before and after transfers is the same.");
        } else {
            System.out.println("Test failed! The total balance before and after transfers is different.");
        }
    }
}
