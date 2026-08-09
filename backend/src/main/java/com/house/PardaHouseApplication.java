package com.house;


import com.common_lib.utils.config.JwtFilter;
import com.common_lib.utils.exception.GlobalExceptionHandler;
import com.common_lib.utils.security_utils.JwtUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableCaching
@ImportAutoConfiguration({GlobalExceptionHandler.class, JwtFilter.class, JwtUtils.class})
public class PardaHouseApplication {

	public static void main(String[] args) {
		SpringApplication.run(PardaHouseApplication.class, args);
	}




}
