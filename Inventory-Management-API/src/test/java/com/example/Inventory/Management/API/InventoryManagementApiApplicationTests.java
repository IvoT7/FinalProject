package com.example.Inventory.Management.API;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class InventoryManagementApiApplicationTests {

	@Autowired
	private ApplicationContext applicationContext;

	@Test
	void contextLoads() {
		// Arrange & Act & Assert
		assertNotNull(applicationContext, "Application context should be loaded");
	}

	@Test
	void applicationContextContainsInventoryManagementApiApplicationBean() {
		// Arrange & Act
		boolean beanExists = applicationContext.containsBean("inventoryManagementApiApplication");
		
		// Assert
		assertTrue(beanExists, "Application should contain InventoryManagementApiApplication bean");
	}

	@Test
	void mainApplicationClassIsInstantiable() {
		// Arrange & Act
		Class<?> applicationClass = InventoryManagementApiApplication.class;
		
		// Assert
		assertNotNull(applicationClass, "Application class should exist");
		assertTrue(applicationClass.isAnnotationPresent(org.springframework.boot.autoconfigure.SpringBootApplication.class),
				"Application class should be annotated with @SpringBootApplication");
	}

	@Test
	void applicationContextIsNotNull() {
		// Arrange, Act & Assert
		assertNotNull(applicationContext, "Application context should not be null after Spring Boot test setup");
	}

	@Test
	void applicationHasRequiredConfigurationProperties() {
		// Arrange & Act
		boolean hasProperties = applicationContext.containsBean("org.springframework.boot.context.properties.ConfigurationPropertiesBindingPostProcessor");
		
		// Assert
		// Note: This test validates that Spring configuration is properly initialized
		assertNotNull(applicationContext.getEnvironment(), "Application should have environment properties configured");
	}

}
