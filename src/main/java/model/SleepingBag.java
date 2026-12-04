package model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@Builder
@ToString
public class SleepingBag {
    private double price;
    private String name;
    private boolean isTaken=false;

    public void setPrice(double price){
        if (price<0){
            throw new IllegalArgumentException("Цена не может быть меньше 0 рублей");
        }
        this.price=price;
    }
}



//public class Option {
//    private final String name;
//    private final double price;
//
//    public Option(String name, double price) {
//        this.name = name;
//        this.price = price;
//    }
//
//    public String getName() {
//        return name;
//    }
//
//    public double getPrice() {
//        return price;
//    }
//}

