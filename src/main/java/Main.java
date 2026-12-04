import billing.CampingStore;
import exception.InvalidRentException;
import exception.RentNotFoundException;
import model.CorporateRent;
import model.SleepingBag;
import model.PromoCode;
import model.Rent;
import model.UserRent;
import net.datafaker.Faker;
import servise.NotificationService;
import servise.impl.EmailNotification;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        NotificationService emailService = new EmailNotification();
        CampingStore billing = new CampingStore(emailService);

        // 1. Генерация 50 пользователей через Datafaker (со случайными Option и PromoCode)
        generateTestUsers(billing, 50);

        // 2. Демонстрация аналитики через Stream API
        System.out.println("=== АНАЛИТИКА STREAM API ===");
        System.out.println("Всего записей в базе: " + billing.getDatabase().size());
        System.out.println("Общая прогнозируемая выручка: " + billing.calculateTotalRevenue() + " руб.");
        System.out.println("Количество палаток размера Large: " + billing.countByPlan("Large"));

        // Поиск VIP-клиентов (чек > 1000 руб.)
        List<Rent> vipClients = billing.findVipClients(1000.0);
        System.out.println("VIP-клиентов (чек > 1000 руб.): " + vipClients.size());
        vipClients.stream()
                .limit(5) // Выводим первых 5 для наглядности
                .forEach(sub -> System.out.printf("  * %s [%s] - %.2f руб. (опций: %d)%n",
                        sub.getOwner(), sub.getCategory(), sub.cost(), sub.getIsSleepingBag().size()));

        // Группировка по тарифам
        System.out.println("\nРаспределение по тарифам:");
        Map<String, List<Rent>> grouped = billing.groupSubscriptionsByPlan();
        grouped.forEach((plan, subs) -> System.out.printf("  - Тариф %s: %d чел.%n", plan, subs.size()));

        // 3. Демонстрация оплаты и обработки исключений (из ЛР №3 ч.1)
        System.out.println("\n=== ПРОВЕРКА ОБРАБОТКИ ИСКЛЮЧЕНИЙ ===");
        try {
            // Берем первый попавшийся реальный email из сгенерированной базы и проводим оплату
            String existingEmail = billing.getDatabase().keySet().iterator().next();
            billing.processPaymentByEmail(existingEmail);

            // Пытаемся оплатить несуществующий email (вызовет SubscriptionNotFoundException)
            billing.processPaymentByEmail("non_exist_user@Camp.ru");
        } catch (RentNotFoundException e) {
            System.out.println("[Перехвачено проверяемое исключение]: " + e.getMessage());
        }

        try {
            // Пытаемся создать подписку с отрицательной ценой (вызовет InvalidSubscriptionException)
            new UserRent("Тест Ошибки", -500.0, "Small");
        } catch (InvalidRentException e) {
            System.out.println("[Перехвачено непроверяемое исключение]: " + e.getMessage());
        }
    }

    /**
     * Метод-генератор тестовых пользователей с помощью библиотеки Datafaker.
     */
    private static void generateTestUsers(CampingStore billing, int count) {
        Faker faker = new Faker(new Locale("ru"));
        String[] plans = {"Small", "Medium", "Large"};
        String[] availableOptions = {"Утеплённая", "Без рекламы","Водонепроницаемая", "Москитная сетка"};

        for (int i = 0; i < count; i++) {
            // Добавляем индекс i в начало, чтобы гарантировать 100% уникальность ключей в HashMap
            String email = i + "_" + faker.internet().emailAddress();
            String name = faker.name().fullName();
            String plan = plans[faker.random().nextInt(plans.length)];
            double basePrice = faker.number().randomDouble(2, 200, 600);

            Rent sub;
            // Каждый 5-й клиент — корпоративный (демонстрация @SuperBuilder)
            if (i % 5 == 0) {
                sub = CorporateRent.builder()
                        .owner(faker.company().name())
                        .price(basePrice)
                        .Category(plan)
                        .orders(faker.number().numberBetween(2, 15))
                        .build();
            } else {
                sub = UserRent.builder()
                        .owner(name)
                        .price(basePrice)
                        .Category(plan)
                        .build();

                // Добавляем от 1 до 3 случайных опций (Option)
                int optionsCount = faker.number().numberBetween(1, 4);
                for (int j = 0; j < optionsCount; j++) {
                    String optName = availableOptions[faker.random().nextInt(availableOptions.length)];
                    double optPrice = faker.number().numberBetween(50, 150);
                    if (faker.bool().bool()) {
                        sub.addBag(SleepingBag.builder()
                                .name(optName)
                                .price(optPrice)
                                .build());
                    }
                    else{
                        sub.addBag(SleepingBag.builder()
                                .name(optName)
                                .price(optPrice)
                                .build(),true);
                    }
                }

                // С вероятностью 50% применяем один промокод (PromoCode)

            }
            try {
                billing.registerRent(email, sub);
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }
}
