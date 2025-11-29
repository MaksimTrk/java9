public class Bank {
     public void transfer(Account from, Account to, int amount) {
        // Ensure consistent lock ordering (lock the accounts in ascending order of their hash codes to avoid deadlocks)
        Account firstLock = from.hashCode() < to.hashCode() ? from : to;
        Account secondLock = firstLock == from ? to : from;

        // Lock both accounts in a consistent order
        firstLock.getLock().lock();
        secondLock.getLock().lock();
        
        try {
            // Perform the transfer operation if enough funds are available
            if (from.getBalance() >= amount) {
                System.out.println("Transferring " + amount + " from Account with balance " + from.getBalance() +
                        " to Account with balance " + to.getBalance());
                from.withdraw(amount);
                to.deposit(amount);
                System.out.println("Transfer complete. New balances:");
                from.printBalance();
                to.printBalance();
            } else {
                System.out.println("Insufficient funds for transfer of " + amount + " from Account with balance " + from.getBalance());
            }
        } finally {
            // Release the locks
            firstLock.getLock().unlock();
            secondLock.getLock().unlock();
        }
    }
}