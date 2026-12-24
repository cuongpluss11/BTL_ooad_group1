package vn.edu.vnu.uet.nckh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class NckhApplication {
    public static void main(String[] args) {
        SpringApplication.run(NckhApplication.class, args);
    }
}
