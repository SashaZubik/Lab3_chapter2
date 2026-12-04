package billing;

import exception.RentNotFoundException;
import exception.InvalidEmailException;
import exception.DuplicateRentException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import model.Rent;
import servise.NotificationService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

@RequiredArgsConstructor
public class CampingStore {
    private final NotificationService notificationService;

    @Getter
    private final Map<String, Rent> database = new HashMap<>();

    public void registerRent(String email, Rent rent) throws InvalidEmailException, DuplicateRentException {
        if (email == null) {
            throw new InvalidEmailException("Email не может быть пустым");
        }

        String EMAIL_REGEX = "^(?=.{1,254}$)(?=.{1,64}@)[A-Za-zА-Яа-я0-9._%+-]+(?:\\.[A-Za-zА-Яа-я0-9._%+-]+)*@[A-Za-zА-Яа-я0-9.-]+\\.[A-Za-zА-Яа-я]{2,63}$";
        Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

        if (!EMAIL_PATTERN.matcher(email.strip()).matches()) {
            throw new InvalidEmailException("Некорректный Email");
        }

        // ДОБАВЛЕНО: Проверка на дубликат
        if (database.containsKey(email)) {
            throw new DuplicateRentException("Пользователь с email " + email + " уже зарегистрирован!");
        }

        database.put(email, rent);
    }

    public void processPaymentByEmail(String email) throws RentNotFoundException {
        Rent sub = database.get(email);
        if (sub == null) {
            throw new RentNotFoundException("Пользователь с email " + email + " не найден!");
        }
        double finalPrice = sub.cost();
        String message = String.format("Счет оплачен. Тариф [%s]. Списано: %.2f руб.",
                sub.getCategory(), finalPrice);
        notificationService.sendNotification(message, email);
    }

    // 1. Поиск VIP-клиентов с чеком выше заданной суммы (Stream API)
    public List<Rent> findVipClients(double minAmount) {
        return database.values().stream()
                .filter(sub -> sub.cost() > minAmount)
                .toList();
    }

    // 2. Агрегация общей выручки по всей базе (Stream API + ссылка на метод)
    public double calculateTotalRevenue() {
        double total = database.values().stream()
                .mapToDouble(Rent::cost)
                .sum();
        return Math.round(total * 100.0) / 100.0;
    }

    // 3. Подсчет количества подписок определенного тарифа (Stream API)
    public long countByPlan(String planName) {
        return database.values().stream()
                .filter(sub -> sub.getCategory().equalsIgnoreCase(planName))
                .count();
    }

    // 4. Группировка клиентов по тарифам (Collectors.groupingBy)
    public Map<String, List<Rent>> groupSubscriptionsByPlan() {
        return database.values().stream()
                .collect(Collectors.groupingBy(Rent::getCategory));
    }
}
