package com.financeai;

import com.financeai.config.EnvConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class FinanceAiApplication {
        
	public static void main(String[] args) {

            SpringApplication app = new SpringApplication(FinanceAiApplication.class);

            String port = EnvConfig.get("PORT", "3000");

            app.setDefaultProperties(
                java.util.Map.of("server.port", port)
            );

            app.run(args);
        }
        
        @GetMapping("/")
        public String status(){
            return "Servidor funcionando correctamente";
        }

}
