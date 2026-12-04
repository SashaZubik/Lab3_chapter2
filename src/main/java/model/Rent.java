package model;

import exception.InvalidRentException;
import exception.SleepingBagisTakenException;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Getter
@ToString
@SuperBuilder
public abstract class Rent {
    private final String owner;
    private final double price;
    private final String Category; // Оставил как было у тебя

    // ДОБАВЛЕНО: Поле для промокода (может быть null)
    private final PromoCode promoCode;

    @Builder.Default
    private final List<SleepingBag> isSleepingBag = new ArrayList<>();

    public Rent(String name, double price, String category) {
        this.owner = name;
        if (price <= 0.0) {
            throw new InvalidRentException("Цена не может быть равна 0 или быть меньше 0");
        }
        this.price = price;
        this.Category = category;
        this.promoCode = null; // По умолчанию промокода нет
        this.isSleepingBag = new ArrayList<>();
    }

    public void addBag(SleepingBag b) {
        if (b == null) throw new IllegalArgumentException("Нельзя добавить пустую опцию (null)!");
        if (b.isTaken()) throw new SleepingBagisTakenException("Нельзя добавить спальный мешок, который уже занят");
        this.isSleepingBag.add(b);
        b.setTaken(true);
    }

    public void addBag(SleepingBag b, boolean warm) {
        if (b == null) throw new IllegalArgumentException("Нельзя добавить пустую опцию (null)!");
        if (b.isTaken()) throw new SleepingBagisTakenException("Нельзя добавить спальный мешок, который уже занят");
        this.isSleepingBag.add(b);
        b.setPrice(b.getPrice() * 1.5);
        b.setTaken(true);
    }

    protected double calculateOptionsTotal() {
        return isSleepingBag.stream()
                .mapToDouble(SleepingBag::getPrice)
                .sum();
    }

    // ДОБАВЛЕНО: Метод для применения скидки
    protected double applyPromoCode(double cost) {
        if (promoCode == null) return cost;
        return cost - (cost * promoCode.getDiscountPercent() / 100.0);
    }

    public abstract double cost();

    public double getKoficient() { // Оставил твое название
        return switch (getCategory()) {
            case "Medium" -> 1.6;
            case "Large" -> 2.30;
            default -> 1.0;
        };
    }
}