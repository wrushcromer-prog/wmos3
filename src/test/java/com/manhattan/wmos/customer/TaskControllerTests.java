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

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Test class for {@link TaskController}
 *
 * @author Colin But
 * @author Wick Dynex
 */
@WebMvcTest(TaskController.class)
@DisabledInNativeImage
@DisabledInAotMode
class TaskControllerTests {

	private static final int TEST_CUSTOMER_ID = 1;

	private static final int TEST_SHIPMENT_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CustomerRepository customers;

	@BeforeEach
	void init() {
		Customer customer = new Customer();
		Shipment shipment = new Shipment();
		customer.addShipment(shipment);
		shipment.setId(TEST_SHIPMENT_ID);
		given(this.customers.findById(TEST_CUSTOMER_ID)).willReturn(Optional.of(customer));
	}

	@Test
	void initNewTaskForm() throws Exception {
		mockMvc
			.perform(
					get("/customers/{customerId}/shipments/{shipmentId}/tasks/new", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID))
			.andExpect(status().isOk())
			.andExpect(view().name("shipments/createOrUpdateTaskForm"));
	}

	@Test
	void processNewTaskFormSuccess() throws Exception {
		mockMvc
			.perform(
					post("/customers/{customerId}/shipments/{shipmentId}/tasks/new", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID)
						.param("name", "George")
						.param("date", LocalDate.now().plusDays(1).toString())
						.param("description", "Task Description"))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/customers/{customerId}"));
	}

	@Test
	void processNewTaskFormHasErrors() throws Exception {
		mockMvc
			.perform(
					post("/customers/{customerId}/shipments/{shipmentId}/tasks/new", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID)
						.param("name", "George"))
			.andExpect(model().attributeHasErrors("task"))
			.andExpect(status().isOk())
			.andExpect(view().name("shipments/createOrUpdateTaskForm"));
	}

	@Test
	void processNewTaskFormHasErrorsWhenTaskDateIsNotInFuture() throws Exception {
		mockMvc
			.perform(
					post("/customers/{customerId}/shipments/{shipmentId}/tasks/new", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID)
						.param("name", "George")
						.param("date", LocalDate.now().toString())
						.param("description", "Task Description"))
			.andExpect(model().attributeHasFieldErrors("task", "date"))
			.andExpect(model().attributeHasFieldErrorCode("task", "date", "typeMismatch.taskDate"))
			.andExpect(status().isOk())
			.andExpect(view().name("shipments/createOrUpdateTaskForm"));
	}

}
