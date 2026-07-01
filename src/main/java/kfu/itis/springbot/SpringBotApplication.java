package kfu.itis.springbot;

import kfu.itis.springbot.bot.config.DotenvConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringBotApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(SpringBotApplication.class);
		app.addInitializers(new DotenvConfig());
		app.run(args);
	}
}