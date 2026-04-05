package com.InboxArmorr.InboxArmor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;


@EnableJpaAuditing
@SpringBootApplication
public class InboxArmorApplication implements CommandLineRunner {

	public static void main(String[] args)
	{
		SpringApplication.run(InboxArmorApplication.class, args);
	}

	@Override
	public void run(String... Args) throws  Exception
	{
		// System.out.println("Hello World!");
	}
}
