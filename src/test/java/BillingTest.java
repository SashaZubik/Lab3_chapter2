import billing.CampingStore;
import exception.DuplicateRentException;
import exception.InvalidRentException;
import exception.RentNotFoundException;
import model.CorporateRent;
import model.PromoCode;
import model.Rent;
import model.SleepingBag;
import model.UserRent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import servise.impl.EmailNotification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BillingTest {

    private CampingStore billing;

    @BeforeEach
    void setUp() {
        billing = new CampingStore(new EmailNotification());
    }

    @Test
    @DisplayName("1. Расчет цены: с учетом опций и промокода")
    void shouldCalculatePriceWithOptionsAndPromoCode() {
        // Arrange
        PromoCode promo = PromoCode.builder().code("SALE10").discountPercent(10.0).build();
        UserRent sub = UserRent.builder()
                .owner("Иван")
                .price(500.0)
                .Category("Medium")
                .promoCode(promo)
                .build();

        sub.addBag(SleepingBag.builder().name("Спальник").price(100.0).build());
        sub.addBag(SleepingBag.builder().name("Тёплый").price(200.0).build(), true);

        // Act
        double actualPrice = sub.cost();
        // 500 * 1.6 (Medium) = 800. Опция 1 = 100. Опция 2 = 200 * 1.5 = 300. Сумма = 1200.
        // Скидка 10% = 1080.

        // Assert
        assertEquals(1080.0, actualPrice, 0.01);
    }

    @Test
    @DisplayName("2. Исключение: отрицательная цена при создании подписки")
    void shouldThrowExceptionWhenPriceIsNegative() {
        // Arrange
        double invalidPrice = -150.0;

        // Act & Assert
        assertThrows(InvalidRentException.class, () -> {
            new UserRent("Анна Смирнова", invalidPrice, "Small");
        }, "Создание подписки с отрицательной ценой должно вызывать InvalidRentException");
    }

    @Test
    @DisplayName("3. Исключение: попытка оплаты несуществующего Email")
    void shouldThrowExceptionWhenEmailNotFound() {
        // Arrange
        String nonExistentEmail = "ghost@sky.ru";

        // Act & Assert
        assertThrows(RentNotFoundException.class, () -> {
            billing.processPaymentByEmail(nonExistentEmail);
        }, "Оплата по отсутствующему в базе email должна выбрасывать RentNotFoundException");
    }

    @Test
    @DisplayName("4. Stream API: фильтрация клиентов, арендовавших палатки размера Large")
    void shouldFindClientsWithLargeTents() throws Exception {
        // Arrange
        Rent smallClient = new UserRent("Мелкий клиент", 300.0, "Small");
        Rent largeClient = new UserRent("Крупный клиент", 800.0, "Large");
        Rent mediumClient = new UserRent("Средний клиент", 500.0, "Medium");
        Rent largeCorp = new CorporateRent("ООО Гигант", 400.0, "Large", 5);

        billing.registerRent("small@test.ru", smallClient);
        billing.registerRent("large@test.ru", largeClient);
        billing.registerRent("medium@test.ru", mediumClient);
        billing.registerRent("corp@test.ru", largeCorp);

        // Act
        List<Rent> largeTentClients = billing.getDatabase().values().stream()
                .filter(rent -> "Large".equals(rent.getCategory()))
                .toList();

        // Assert
        assertEquals(2, largeTentClients.size(), "Должно быть найдено ровно 2 клиента с тарифом Large");
        assertTrue(largeTentClients.contains(largeClient), "Обычный клиент с Large должен быть в списке");
        assertTrue(largeTentClients.contains(largeCorp), "Корпоративный клиент с Large должен быть в списке");
        assertFalse(largeTentClients.contains(smallClient), "Клиент с Small не должен попасть в список");
        assertFalse(largeTentClients.contains(mediumClient), "Клиент с Medium не должен попасть в список");
    }

    @Test
    @DisplayName("5. Stream API: подсчет общей прогнозируемой выручки")
    void shouldCalculateTotalRevenueCorrectly() throws Exception {
        // Arrange
        Rent sub1 = new UserRent("Клиент 1", 400.0, "Small");
        Rent sub2 = new UserRent("Клиент 2", 500.0, "Small");
        sub2.addBag(new SleepingBag(100.0, "Спальный мешок", false));

        billing.registerRent("a@test.ru", sub1);
        billing.registerRent("b@test.ru", sub2);

        // Act
        double totalRevenue = billing.calculateTotalRevenue();

        // Assert
        assertEquals(1000.0, totalRevenue, 0.01, "Общая выручка должна быть равна сумме чеков всех подписок");
    }

    @Test
    @DisplayName("6. Исключение: дубликат Email при регистрации")
    void shouldThrowExceptionWhenEmailIsDuplicate() throws Exception {
        // Arrange
        billing.registerRent("dup@test.ru", new UserRent("Первый", 500.0, "Small"));

        // Act & Assert
        assertThrows(DuplicateRentException.class, () -> {
            billing.registerRent("dup@test.ru", new UserRent("Второй", 300.0, "Small"));
        }, "Повторная регистрация с тем же email должна вызывать DuplicateRentException");
    }
}