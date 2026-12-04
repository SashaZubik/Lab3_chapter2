package model;

import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Getter
@ToString(callSuper = true)
@SuperBuilder
public class CorporateRent extends Rent {
    private int orders;

    public CorporateRent(String owner, double price, String Category, int orders) {
        super(owner, price, Category);
        if (orders < 1) {
            System.out.println("Количество позиций не может быть меньше 1");
            orders = 1;
        }
        this.orders = orders;
    }

    @Override
    public double cost() {
        double Cost = getPrice() * getKoficient();
        for (SleepingBag Bag : getIsSleepingBag()) {
            Cost += Bag.getPrice();
        }
        Cost = orders * Cost;
        return applyPromoCode(Cost);
    }
}
