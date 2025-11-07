import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

import model.Account;
import model.Balance;
import model.Cards;
import model.Loans;
import services.IAccountService;
import services.IBalanceService;
import services.ICardsService;
import services.ILoansService;
import services.AccountService;

public class App {

    private static final IAccountService accountService = new AccountService();

    // --- Servicio de Balances ---
    private static final IBalanceService balanceService = new IBalanceService() {
        private final Map<String, List<Balance>> balancesPorCuenta = new HashMap<>();

        public Balance save(Balance b) {
            balancesPorCuenta.computeIfAbsent(b.getAccountNumber(), k -> new ArrayList<>()).add(b);
            return b;
        }

        public Optional<Balance> findById(String id) {
            return balancesPorCuenta.values().stream()
                    .flatMap(List::stream)
                    .filter(x -> x.getDate().toString().equals(id))
                    .findFirst();
        }

        public List<Balance> findAll() {
            List<Balance> all = new ArrayList<>();
            balancesPorCuenta.values().forEach(all::addAll);
            return all;
        }

        public List<Balance> findByAccount(String accountNumber) {
            return balancesPorCuenta.getOrDefault(accountNumber, new ArrayList<>());
        }

        public boolean deleteById(String id) {
            boolean removed = false;
            for (List<Balance> list : balancesPorCuenta.values()) {
                removed |= list.removeIf(x -> x.getDate().toString().equals(id));
            }
            return removed;
        }

        public BigDecimal getSaldoActual(String cuenta) {
            List<Balance> lista = balancesPorCuenta.get(cuenta);
            if (lista == null || lista.isEmpty()) return BigDecimal.ZERO;
            return lista.get(lista.size() - 1).getBalance();
        }
    };

    // --- Servicio de Tarjetas ---
    private static final ICardsService cardsService = new ICardsService() {
        private final List<Cards> cards = new ArrayList<>();

        public Cards save(Cards c) { cards.add(c); return c; }
        public Optional<Cards> findById(String id) { return cards.stream().filter(x -> x.getCardNumber().equals(id)).findFirst(); }
        public List<Cards> findAll() { return cards; }
        public boolean deleteById(String id) { return cards.removeIf(x -> x.getCardNumber().equals(id)); }
    };

    // --- Servicio de Préstamos ---
    private static final ILoansService loansService = new ILoansService() {
        private final List<Loans> loans = new ArrayList<>();

        public Loans save(Loans l) { loans.add(l); return l; }
        public Optional<Loans> findById(String id) { return loans.stream().filter(x -> x.getDate().toString().equals(id)).findFirst(); }
        public List<Loans> findAll() { return loans; }
        public boolean deleteById(String id) { return loans.removeIf(x -> x.getDate().toString().equals(id)); }
    };

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n==========================================");
            System.out.println("             SISTEMA BANK                ");
            System.out.println("==========================================");
            System.out.println("1. Cuentas");
            System.out.println("2. Balance");
            System.out.println("3. Préstamos");
            System.out.println("4. Tarjetas");
            System.out.println("0. Salir");
            System.out.print("\nSeleccione una opción: ");
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1 -> menuCuentas(sc);
                case 2 -> menuBalance(sc);
                case 3 -> menuPrestamos(sc);
                case 4 -> menuTarjetas(sc);
                case 0 -> System.out.println("\nGracias por usar BANK. ¡Hasta pronto!");
                default -> System.out.println("Opción inválida. Intente de nuevo.");
            }

        } while (opcion != 0);
        sc.close();
    }

    // -------------------- SUBMENÚ DE CUENTAS --------------------
    private static void menuCuentas(Scanner sc) {
        int op;
        do {
            System.out.println("\n------ MENÚ DE CUENTAS ------");
            System.out.println("1. Crear cuenta");
            System.out.println("2. Buscar cuenta");
            System.out.println("3. Mostrar todas las cuentas");
            System.out.println("4. Actualizar cuenta");
            System.out.println("5. Eliminar cuenta");
            System.out.println("0. Atrás");
            System.out.print("Seleccione una opción: ");
            op = sc.nextInt();
            sc.nextLine();

            switch (op) {
                case 1 -> crearCuenta(sc);
                case 2 -> buscarCuenta(sc);
                case 3 -> mostrarCuentas();
                case 4 -> actualizarCuenta(sc);
                case 5 -> eliminarCuenta(sc);
                case 0 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("Opción inválida.");
            }

        } while (op != 0);
    }

    private static void crearCuenta(Scanner sc) {
        System.out.println("\n--- CREAR CUENTA ---");
        System.out.print("Número de cuenta: ");
        String num = sc.nextLine();
        System.out.print("Nombre del titular: ");
        String nombre = sc.nextLine();
        System.out.print("Correo electrónico: ");
        String correo = sc.nextLine();
        System.out.print("Teléfono: ");
        String tel = sc.nextLine();
        System.out.print("Tipo de cuenta: ");
        String tipo = sc.nextLine();
        System.out.print("Dirección: ");
        String dir = sc.nextLine();

        accountService.save(new Account(num, nombre, correo, tel, tipo, dir));
        System.out.println("Cuenta creada exitosamente.");
    }

    private static void buscarCuenta(Scanner sc) {
        System.out.print("\nIngrese el número de cuenta: ");
        String id = sc.nextLine();
        accountService.findById(id).ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Cuenta no encontrada.")
        );
    }

    private static void mostrarCuentas() {
        System.out.println("\n--- LISTA DE CUENTAS ---");
        accountService.findAll().forEach(System.out::println);
    }

    private static void actualizarCuenta(Scanner sc) {
        System.out.print("\nNúmero de cuenta a actualizar: ");
        String id = sc.nextLine();
        Optional<Account> accOpt = accountService.findById(id);
        if (accOpt.isEmpty()) {
            System.out.println("Cuenta no encontrada.");
            return;
        }

        Account acc = accOpt.get();
        System.out.println("Deje el campo vacío si no desea modificarlo.");

        System.out.print("Nuevo nombre (" + acc.getName() + "): ");
        String nombre = sc.nextLine();
        if (!nombre.isEmpty()) acc.setName(nombre);

        System.out.print("Nuevo correo (" + acc.getEmail() + "): ");
        String correo = sc.nextLine();
        if (!correo.isEmpty()) acc.setEmail(correo);

        System.out.print("Nuevo teléfono (" + acc.getMobileNumber() + "): ");
        String tel = sc.nextLine();
        if (!tel.isEmpty()) acc.setMobileNumber(tel);

        System.out.print("Nuevo tipo de cuenta (" + acc.getAccountType() + "): ");
        String tipo = sc.nextLine();
        if (!tipo.isEmpty()) acc.setAccountType(tipo);

        System.out.print("Nueva dirección (" + acc.getAddress() + "): ");
        String dir = sc.nextLine();
        if (!dir.isEmpty()) acc.setAddress(dir);

        accountService.save(acc);
        System.out.println("Datos actualizados correctamente.");
    }

    private static void eliminarCuenta(Scanner sc) {
        System.out.print("\nNúmero de cuenta a eliminar: ");
        String id = sc.nextLine();
        if (accountService.deleteById(id)) {
            System.out.println("Cuenta eliminada correctamente.");
        } else {
            System.out.println("No se encontró la cuenta.");
        }
    }

    // -------------------- SUBMENÚ DE BALANCE --------------------
    private static void menuBalance(Scanner sc) {
        System.out.print("\nIngrese el número de cuenta: ");
        String cuenta = sc.nextLine();
        if (accountService.findById(cuenta).isEmpty()) {
            System.out.println("Cuenta no encontrada.");
            return;
        }

        int op;
        do {
            System.out.println("\n------ BALANCE DE CUENTA [" + cuenta + "] ------");
            System.out.println("1. Ver movimientos");
            System.out.println("2. Agregar depósito");
            System.out.println("3. Agregar retiro");
            System.out.println("4. Ver todas las cuentas con sus movimientos");
            System.out.println("0. Atrás");
            System.out.print("Seleccione una opción: ");
            op = sc.nextInt();
            sc.nextLine();

            switch (op) {
                case 1 -> verMovimientos(cuenta);
                case 2 -> agregarDeposito(sc, cuenta);
                case 3 -> agregarRetiro(sc, cuenta);
                case 4 -> verTodasCuentasConMovimientos();
                case 0 -> System.out.println("Volviendo...");
                default -> System.out.println("Opción inválida.");
            }
        } while (op != 0);
    }

    private static void verMovimientos(String cuenta) {
        System.out.println("\n---- MOVIMIENTOS DE LA CUENTA ----");
        List<Balance> movimientos = balanceService.findByAccount(cuenta);
        if (movimientos.isEmpty()) {
            System.out.println("No hay movimientos registrados.");
        } else {
            movimientos.forEach(System.out::println);
            System.out.println("Saldo actual: $" + balanceService.getSaldoActual(cuenta));
        }
    }

    private static void agregarDeposito(Scanner sc, String cuenta) {
        System.out.print("Descripción del depósito: ");
        String desc = sc.nextLine();
        System.out.print("Monto a depositar: ");
        BigDecimal monto = sc.nextBigDecimal();
        sc.nextLine();

        BigDecimal saldoAnt = balanceService.getSaldoActual(cuenta);
        BigDecimal saldoNuevo = saldoAnt.add(monto);
        balanceService.save(new Balance(LocalDate.now(), desc, monto, BigDecimal.ZERO, saldoNuevo, cuenta));
        System.out.println("Depósito registrado correctamente.");
    }

    private static void agregarRetiro(Scanner sc, String cuenta) {
        System.out.print("Descripción del retiro: ");
        String desc = sc.nextLine();
        System.out.print("Monto a retirar: ");
        BigDecimal monto = sc.nextBigDecimal();
        sc.nextLine();

        BigDecimal saldoAnt = balanceService.getSaldoActual(cuenta);
        if (monto.compareTo(saldoAnt) > 0) {
            System.out.println("Fondos insuficientes.");
            return;
        }
        BigDecimal saldoNuevo = saldoAnt.subtract(monto);
        balanceService.save(new Balance(LocalDate.now(), desc, BigDecimal.ZERO, monto, saldoNuevo, cuenta));
        System.out.println("Retiro registrado correctamente.");
    }

    private static void verTodasCuentasConMovimientos() {
        System.out.println("\n---- TODAS LAS CUENTAS CON MOVIMIENTOS ----");
        accountService.findAll().forEach(acc -> {
            System.out.println("\nCuenta: " + acc.getAccountNumber() + " | Titular: " + acc.getName());
            List<Balance> movs = balanceService.findByAccount(acc.getAccountNumber());
            if (movs.isEmpty()) {
                System.out.println("  Sin movimientos.");
            } else {
                movs.forEach(m -> System.out.println("  " + m));
            }
        });
    }

    // -------------------- SUBMENÚ DE TARJETAS --------------------
    private static void menuTarjetas(Scanner sc) {
        int op;
        do {
            System.out.println("\n------ TARJETAS ------");
            System.out.println("1. Crear nueva tarjeta");
            System.out.println("2. Ver todas las tarjetas");
            System.out.println("0. Atrás");
            System.out.print("Seleccione una opción: ");
            op = sc.nextInt();
            sc.nextLine();

            switch (op) {
                case 1 -> crearTarjeta(sc);
                case 2 -> verTarjetas();
                case 0 -> System.out.println("Volviendo...");
                default -> System.out.println("Opción inválida.");
            }
        } while (op != 0);
    }

    private static void crearTarjeta(Scanner sc) {
        System.out.print("Ingrese el número de cuenta asociada: ");
        String cuenta = sc.nextLine();
        if (accountService.findById(cuenta).isEmpty()) {
            System.out.println("Cuenta no encontrada.");
            return;
        }

        String numTarjeta = String.valueOf(ThreadLocalRandom.current().nextLong(1000_0000_0000_0000L, 9999_9999_9999_9999L));
        Cards card = new Cards(numTarjeta, "Crédito", new BigDecimal("5000.00"), BigDecimal.ZERO, new BigDecimal("5000.00"));
        card.setAccountNumber(cuenta);
        cardsService.save(card);
        System.out.println("Tarjeta creada con éxito para la cuenta " + cuenta + ".");
    }

    private static void verTarjetas() {
        System.out.println("\n--- LISTA DE TARJETAS ---");
        List<Cards> cards = cardsService.findAll();
        if (cards.isEmpty()) {
            System.out.println("No hay tarjetas registradas.");
        } else {
            cards.forEach(c -> {
                System.out.println("Cuenta: " + c.getAccountNumber() +
                                   " | Tarjeta: " + c.getCardNumber() +
                                   " | Tipo: " + c.getCardType() +
                                   " | Saldo disponible: $" + c.getAvailableBalance());
            });
        }
    }

    // -------------------- PRÉSTAMOS --------------------
    private static void menuPrestamos(Scanner sc) {
        System.out.print("\nIngrese el número de cuenta: ");
        String cuenta = sc.nextLine();
        if (accountService.findById(cuenta).isEmpty()) {
            System.out.println("Cuenta no encontrada.");
            return;
        }

        System.out.print("Monto del préstamo solicitado: ");
        BigDecimal monto = sc.nextBigDecimal();
        sc.nextLine();

        // Registrar préstamo
        Loans loan = new Loans(LocalDate.now(), "Préstamo personal", monto, BigDecimal.ZERO, monto);
        loan.setAccountNumber(cuenta);
        loansService.save(loan);

        // Registrar movimiento en balance
        BigDecimal saldoActual = balanceService.getSaldoActual(cuenta);
        BigDecimal nuevoSaldo = saldoActual.add(monto);
        balanceService.save(new Balance(LocalDate.now(), "Depósito por préstamo aprobado", monto, BigDecimal.ZERO, nuevoSaldo, cuenta));

        System.out.println("Préstamo registrado correctamente. Monto acreditado a la cuenta.");
    }
}