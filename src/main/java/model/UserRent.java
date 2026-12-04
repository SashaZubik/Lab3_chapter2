package model;

import lombok.ToString;
import lombok.experimental.SuperBuilder;

@ToString(callSuper = true)
@SuperBuilder
public class UserRent extends Rent {

    public UserRent(String owner, double price, String Category) {
        super(owner, price, Category);
    }

    @Override
    public double cost() {
        double Cost = getPrice() * getKoficient();

        // Обращаемся к геттеру GetBags() вместо приватной переменной isSleepingBag
        if (!getIsSleepingBag().isEmpty()) {
            for (SleepingBag Bag : getIsSleepingBag()) {
                Cost += Bag.getPrice();
            }

        }
        return applyPromoCode(Cost);
    }
}
