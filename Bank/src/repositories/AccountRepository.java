package repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.Account;

public class AccountRepository {

    private final List<Account> storage = new ArrayList<>();

    public AccountRepository() {
        initData();
    }

    private void initData() {
        // Datos ejemplo distintos del original (nombres y números ficticios)
        storage.add(new Account("ACC100", "Ana Gómez", "ana.gomez@example.com", "3105550001", "Savings", "Calle 1 #10-20"));
        storage.add(new Account("ACC101", "Carlos Pérez", "carlos.perez@example.com", "3105550002", "Checking", "Carrera 5 #22-11"));
        storage.add(new Account("ACC102", "María Rodríguez", "maria.rodriguez@example.com", "3105550003", "Savings", "Calle 7 #45-30"));
        storage.add(new Account("ACC103", "Juan López", "juan.lopez@example.com", "3105550004", "Checking", "Av. Libertador 120"));
    }

    public Account save(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null");
        }
        if (account.getAccountNumber() == null || account.getAccountNumber().isBlank()) {
            throw new IllegalArgumentException("Account number is required");
        }
        // If exists, update
        Optional<Account> existing = findById(account.getAccountNumber());
        if (existing.isPresent()) {
            // update fields
            Account e = existing.get();
            e.setName(account.getName());
            e.setEmail(account.getEmail());
            e.setMobileNumber(account.getMobileNumber());
            e.setAccountType(account.getAccountType());
            e.setAddress(account.getAddress());
            return e;
        } else {
            // add new
            storage.add(account);
            return account;
        }
    }

    public Optional<Account> findById(String accountNumber) {
        return storage.stream().filter(a -> accountNumber != null && accountNumber.equals(a.getAccountNumber())).findFirst();
    }

    public List<Account> findAll() {
        return new ArrayList<>(storage);
    }

    public boolean deleteById(String accountNumber) {
        return findById(accountNumber).map(a-> storage.remove(a)).orElse(false);
        //return findById(accountNumber).map(storage::remove).orElse(false);
    }

    public boolean existsById(String accountNumber) {
        return storage.stream().anyMatch(a -> accountNumber != null && accountNumber.equals(a.getAccountNumber()));
    }

}
