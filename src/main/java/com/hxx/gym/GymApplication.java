package com.hxx.gym;

import com.hxx.gym.util.ExerciseDataGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication(scanBasePackages = "com.hxx.gym")
public class GymApplication implements ApplicationRunner {

    @Autowired
    private ExerciseDataGenerator exerciseDataGenerator;

    public static void main(String[] args) {
        SpringApplication.run(GymApplication.class, args);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 在应用启动时生成健身动作数据
        exerciseDataGenerator.generateExerciseData();
    }

}
