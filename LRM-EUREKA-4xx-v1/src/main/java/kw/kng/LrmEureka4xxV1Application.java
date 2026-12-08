package kw.kng;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class LrmEureka4xxV1Application {

	public static void main(String[] args) {
		SpringApplication.run(LrmEureka4xxV1Application.class, args);
	}

}
