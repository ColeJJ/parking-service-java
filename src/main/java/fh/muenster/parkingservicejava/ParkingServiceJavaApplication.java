package fh.muenster.parkingservicejava;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication
public class ParkingServiceJavaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParkingServiceJavaApplication.class, args);
    }

}
