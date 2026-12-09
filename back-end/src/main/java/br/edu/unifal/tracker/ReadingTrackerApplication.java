package br.edu.unifal.tracker;

import br.edu.unifal.tracker.service.TrackerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ReadingTrackerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ReadingTrackerApplication.class, args);
    }

    @Bean
    CommandLineRunner loadSeed(TrackerService tracker) {
        return args -> tracker.seedIfEmpty();
    }
}
