package vn.edu.qnu.flowerpos;

import org.salespointframework.EnableSalespoint;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableSalespoint
@SpringBootApplication
public class FlowerPosApplication {
    public static void main(String[] args) {
        SpringApplication.run(FlowerPosApplication.class, args);
    }
}
