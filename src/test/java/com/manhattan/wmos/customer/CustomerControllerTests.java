/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.manhattan.wmos.customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for {@link CustomerController}
 *
 * @author Colin But
 * @author Wick Dynex
 */
@WebMvcTest(CustomerController.class)
@DisabledInNativeImage
@DisabledInAotMode
class CustomerControllerTests {

	private static final int TEST_CUSTOMER_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CustomerRepository customers;

	private Customer george() {
		Customer george = new Customer();
		george.setId(TEST_CUSTOMER_ID);
		george.setFirstName("George");
		george.setLastName("Franklin");
		george.setAddress("110 W. Liberty St.");
		george.setCity("Madison");
		george.setTelephone("6085551023");
		Shipment max = new Shipment();
		ShipmentType inbound = new ShipmentType();
		inbound.setName("inbound");
		max.setType(inbound);
		max.setName("Max");
		max.setShipDate(LocalDate.now());
		george.addShipment(max);
		max.setId(1);
		return george;
	}

	@BeforeEach
	void setup() {

		Customer george = george();
		given(this.customers.findByLastNameStartingWith(eq("Franklin"), any(Pageable.class)))
			.willReturn(new PageImpl<>(List.of(george)));

		given(this.customers.findById(TEST_CUSTOMER_ID)).willReturn(Optional.of(george));
		Task task = new Task();
		task.setDate(LocalDate.now());
		george.getShipment("Max").getTasks().add(task);

	}

	@Test
	void initCreationForm() throws Exception {
		mockMvc.perform(get("/customers/new"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("customer"))
			.andExpect(view().name("customers/createOrUpdateCustomerForm"));
	}

	@Test
	void processCreationFormSuccess() throws Exception {
		mockMvc
			.perform(post("/customers/new").param("firstName", "Joe")
				.param("lastName", "Bloggs")
				.param("address", "123 Caramel Street")
				.param("city", "London")
				.param("telephone", "1316761638"))
			.andExpect(status().is3xxRedirection());
	}

	@Test
	void processCreationFormHasErrors() throws Exception {
		mockMvc.perform(
				post("/customers/new").param("firstName", "Joe").param("lastName", "Bloggs").param("city", "London"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasErrors("customer"))
			.andExpect(model().attributeHasFieldErrors("customer", "address"))
			.andExpect(model().attributeHasFieldErrors("customer", "telephone"))
			.andExpect(view().name("customers/createOrUpdateCustomerForm"));
	}

	@Test
	void initFindForm() throws Exception {
		mockMvc.perform(get("/customers/find"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("customer"))
			.andExpect(view().name("customers/findCustomers"));
	}

	@Test
	void processFindFormSuccess() throws Exception {
		Page<Customer> tasks = new PageImpl<>(List.of(george(), new Customer()));
		when(this.customers.findByLastNameStartingWith(anyString(), any(Pageable.class))).thenReturn(tasks);
		mockMvc.perform(get("/customers?page=1"))
			.andExpect(status().isOk())
			.andExpect(view().name("customers/customersList"));
	}

	@Test
	void processFindFormByLastName() throws Exception {
		Page<Customer> tasks = new PageImpl<>(List.of(george()));
		when(this.customers.findByLastNameStartingWith(eq("Franklin"), any(Pageable.class))).thenReturn(tasks);
		mockMvc.perform(get("/customers?page=1").param("lastName", "Franklin"))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/customers/" + TEST_CUSTOMER_ID));
	}

	@Test
	void processFindFormIgnoresSurroundingWhitespace() throws Exception {
		Page<Customer> tasks = new PageImpl<>(List.of(george()));
		when(this.customers.findByLastNameStartingWith(eq("Franklin"), any(Pageable.class))).thenReturn(tasks);

		for (String lastName : List.of(" Franklin", "Franklin ", " Franklin ")) {
			mockMvc.perform(get("/customers?page=1").param("lastName", lastName))
				.andExpect(status().is3xxRedirection())
				.andExpect(view().name("redirect:/customers/" + TEST_CUSTOMER_ID));
		}

		verify(this.customers, times(3)).findByLastNameStartingWith(eq("Franklin"), any(Pageable.class));
	}

	@Test
	void processFindFormWithWhitespaceOnlyLastNameReturnsAllCustomers() throws Exception {
		Page<Customer> tasks = new PageImpl<>(List.of(george(), new Customer()));
		when(this.customers.findByLastNameStartingWith(eq(""), any(Pageable.class))).thenReturn(tasks);

		mockMvc.perform(get("/customers?page=1").param("lastName", "   "))
			.andExpect(status().isOk())
			.andExpect(view().name("customers/customersList"));

		verify(this.customers).findByLastNameStartingWith(eq(""), any(Pageable.class));
	}

	@Test
	void processFindFormNoCustomersFound() throws Exception {
		Page<Customer> tasks = new PageImpl<>(List.of());
		when(this.customers.findByLastNameStartingWith(eq("Unknown Surname"), any(Pageable.class))).thenReturn(tasks);
		mockMvc.perform(get("/customers?page=1").param("lastName", "Unknown Surname"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrors("customer", "lastName"))
			.andExpect(model().attributeHasFieldErrorCode("customer", "lastName", "notFound"))
			.andExpect(view().name("customers/findCustomers"));

	}

	@Test
	void initUpdateCustomerForm() throws Exception {
		mockMvc.perform(get("/customers/{customerId}/edit", TEST_CUSTOMER_ID))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("customer"))
			.andExpect(model().attribute("customer", hasProperty("lastName", is("Franklin"))))
			.andExpect(model().attribute("customer", hasProperty("firstName", is("George"))))
			.andExpect(model().attribute("customer", hasProperty("address", is("110 W. Liberty St."))))
			.andExpect(model().attribute("customer", hasProperty("city", is("Madison"))))
			.andExpect(model().attribute("customer", hasProperty("telephone", is("6085551023"))))
			.andExpect(view().name("customers/createOrUpdateCustomerForm"));
	}

	@Test
	void processUpdateCustomerFormSuccess() throws Exception {
		mockMvc
			.perform(post("/customers/{customerId}/edit", TEST_CUSTOMER_ID).param("firstName", "Joe")
				.param("lastName", "Bloggs")
				.param("address", "123 Caramel Street")
				.param("city", "London")
				.param("telephone", "1616291589"))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/customers/{customerId}"));
	}

	@Test
	void processUpdateCustomerFormUnchangedSuccess() throws Exception {
		mockMvc.perform(post("/customers/{customerId}/edit", TEST_CUSTOMER_ID))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/customers/{customerId}"));
	}

	@Test
	void processUpdateCustomerFormHasErrors() throws Exception {
		mockMvc
			.perform(post("/customers/{customerId}/edit", TEST_CUSTOMER_ID).param("firstName", "Joe")
				.param("lastName", "Bloggs")
				.param("address", "")
				.param("telephone", ""))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasErrors("customer"))
			.andExpect(model().attributeHasFieldErrors("customer", "address"))
			.andExpect(model().attributeHasFieldErrors("customer", "telephone"))
			.andExpect(view().name("customers/createOrUpdateCustomerForm"));
	}

	@Test
	void showCustomer() throws Exception {
		mockMvc.perform(get("/customers/{customerId}", TEST_CUSTOMER_ID))
			.andExpect(status().isOk())
			.andExpect(model().attribute("customer", hasProperty("lastName", is("Franklin"))))
			.andExpect(model().attribute("customer", hasProperty("firstName", is("George"))))
			.andExpect(model().attribute("customer", hasProperty("address", is("110 W. Liberty St."))))
			.andExpect(model().attribute("customer", hasProperty("city", is("Madison"))))
			.andExpect(model().attribute("customer", hasProperty("telephone", is("6085551023"))))
			.andExpect(model().attribute("customer", hasProperty("shipments", not(empty()))))
			.andExpect(model().attribute("customer",
					hasProperty("shipments", hasItem(hasProperty("tasks", hasSize(greaterThan(0)))))))
			.andExpect(view().name("customers/customerDetails"));
	}

	@Test
	void processUpdateCustomerFormWithIdMismatch() throws Exception {
		int pathCustomerId = 1;

		Customer customer = new Customer();
		customer.setId(2);
		customer.setFirstName("John");
		customer.setLastName("Doe");
		customer.setAddress("Center Street");
		customer.setCity("New York");
		customer.setTelephone("0123456789");

		when(customers.findById(pathCustomerId)).thenReturn(Optional.of(customer));

		mockMvc
			.perform(MockMvcRequestBuilders.post("/customers/{customerId}/edit", pathCustomerId)
				.flashAttr("customer", customer))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/customers/" + pathCustomerId + "/edit"))
			.andExpect(flash().attributeExists("error"));
	}

}
