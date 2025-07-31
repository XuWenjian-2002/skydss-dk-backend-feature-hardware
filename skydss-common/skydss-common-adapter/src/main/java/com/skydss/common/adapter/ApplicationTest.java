package com.skydss.common.adapter;


import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApplicationTest implements CommandLineRunner {

    private final DataAdapter dataAdapter;

    public ApplicationTest(DataAdapter dataAdapter) {
        this.dataAdapter = dataAdapter;
    }

    public static void main(String[] args) {
        SpringApplication.run(ApplicationTest.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        String jsonStr = """
                {
                    "activation_time": 1706039834,
                    "attitude_head": 35.2,
                    "attitude_pitch": -2.1,
                    "attitude_roll": 1.8,
                    "latitude": 32.123456,
                    "longitude": 120.654321,
                    "height": 150.5,
                    "battery": {
                        "batteries": [{"sn": "6Q7PLAXDA0019B"}]
                    }
                }
                """;
        String templateName = "tdengine-mapping"; // 对应templates/tdengine-mapping.xml

        dataAdapter.process(jsonStr, templateName);
    }
}