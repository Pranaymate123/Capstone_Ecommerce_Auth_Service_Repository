package com.example.Spring_Security.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Project_Config {

	   @Bean
	     ModelMapper mapper(){
	        return new ModelMapper();
	    }

}
