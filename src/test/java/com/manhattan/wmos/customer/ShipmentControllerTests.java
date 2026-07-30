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
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Test class for the {@link ShipmentController}
 *
 * @author Colin But
 * @author Wick Dynex
 */
@WebMvcTest(value = ShipmentController.class,
		includeFilters = @ComponentScan.Filter(value = ShipmentTypeFormatter.class, type = FilterType.ASSIGNABLE_TYPE))
@DisabledInNativeImage
@DisabledInAotMode
class ShipmentControllerTests {

	private static final int TEST_CUSTOMER_ID = 1;

	private static final int TEST_SHIPMENT_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CustomerRepository customers;

	@MockitoBean
	private ShipmentTypeRepository types;

	@BeforeEach
	void setup() {
		ShipmentType outbound = new ShipmentType();
		outbound.setId(3);
		outbound.setName("crossdock");
		given(this.types.findShipmentTypes()).willReturn(List.of(outbound));

		Customer customer = new Customer();
		Shipment shipment = new Shipment();
		Shipment inbound = new Shipment();
		customer.addShipment(shipment);
		customer.addShipment(inbound);
		shipment.setId(TEST_SHIPMENT_ID);
		inbound.setId(TEST_SHIPMENT_ID + 1);
		shipment.setName("so-7001");
		inbound.setName("so-8002");
		given(this.customers.findById(TEST_CUSTOMER_ID)).willReturn(Optional.of(customer));
	}

	@Test
	void initCreationForm() throws Exception {
		mockMvc.perform(get("/customers/{customerId}/shipments/new", TEST_CUSTOMER_ID))
			.andExpect(status().isOk())
			.andExpect(view().name("shipments/createOrUpdateShipmentForm"))
			.andExpect(model().attributeExists("shipment"));
	}

	@Test
	void processCreationFormSuccess() throws Exception {
		mockMvc
			.perform(post("/customers/{customerId}/shipments/new", TEST_CUSTOMER_ID).param("name", "SO-7002")
				.param("type", "crossdock")
				.param("shipDate", "2015-02-12"))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/customers/{customerId}"));
	}

	@Nested
	class ProcessCreationFormHasErrors {

		@Test
		void processCreationFormWithBlankName() throws Exception {
			mockMvc
				.perform(post("/customers/{customerId}/shipments/new", TEST_CUSTOMER_ID).param("name", "\t \n")
					.param("shipDate", "2015-02-12"))
				.andExpect(model().attributeHasNoErrors("customer"))
				.andExpect(model().attributeHasErrors("shipment"))
				.andExpect(model().attributeHasFieldErrors("shipment", "name"))
				.andExpect(model().attributeHasFieldErrorCode("shipment", "name", "required"))
				.andExpect(status().isOk())
				.andExpect(view().name("shipments/createOrUpdateShipmentForm"));
		}

		@Test
		void processCreationFormWithDuplicateName() throws Exception {
			mockMvc
				.perform(post("/customers/{customerId}/shipments/new", TEST_CUSTOMER_ID).param("name", "so-7001")
					.param("shipDate", "2015-02-12"))
				.andExpect(model().attributeHasNoErrors("customer"))
				.andExpect(model().attributeHasErrors("shipment"))
				.andExpect(model().attributeHasFieldErrors("shipment", "name"))
				.andExpect(model().attributeHasFieldErrorCode("shipment", "name", "duplicate"))
				.andExpect(status().isOk())
				.andExpect(view().name("shipments/createOrUpdateShipmentForm"));
		}

		@Test
		void processCreationFormWithMissingShipmentType() throws Exception {
			mockMvc
				.perform(post("/customers/{customerId}/shipments/new", TEST_CUSTOMER_ID).param("name", "SO-7002")
					.param("shipDate", "2015-02-12"))
				.andExpect(model().attributeHasNoErrors("customer"))
				.andExpect(model().attributeHasErrors("shipment"))
				.andExpect(model().attributeHasFieldErrors("shipment", "type"))
				.andExpect(model().attributeHasFieldErrorCode("shipment", "type", "required"))
				.andExpect(status().isOk())
				.andExpect(view().name("shipments/createOrUpdateShipmentForm"));
		}

		@Test
		void processCreationFormWithInvalidShipDate() throws Exception {
			LocalDate currentDate = LocalDate.now();
			String futureShipDate = currentDate.plusMonths(1).toString();

			mockMvc
				.perform(post("/customers/{customerId}/shipments/new", TEST_CUSTOMER_ID).param("name", "SO-7002")
					.param("shipDate", futureShipDate))
				.andExpect(model().attributeHasNoErrors("customer"))
				.andExpect(model().attributeHasErrors("shipment"))
				.andExpect(model().attributeHasFieldErrors("shipment", "shipDate"))
				.andExpect(model().attributeHasFieldErrorCode("shipment", "shipDate", "typeMismatch.shipDate"))
				.andExpect(status().isOk())
				.andExpect(view().name("shipments/createOrUpdateShipmentForm"));
		}

		@Test
		void processCreationFormWithDataIntegrityViolation() throws Exception {
			given(customers.saveAndFlush(any(Customer.class)))
				.willThrow(new DataIntegrityViolationException("Duplicate key: unique_customer_shipment_name"));
			mockMvc
				.perform(post("/customers/{customerId}/shipments/new", TEST_CUSTOMER_ID).param("name", "SO-7002")
					.param("type", "crossdock")
					.param("shipDate", "2015-02-12"))
				.andExpect(model().attributeHasNoErrors("customer"))
				.andExpect(model().attributeHasErrors("shipment"))
				.andExpect(model().attributeHasFieldErrors("shipment", "name"))
				.andExpect(model().attributeHasFieldErrorCode("shipment", "name", "duplicate"))
				.andExpect(status().isOk())
				.andExpect(view().name("shipments/createOrUpdateShipmentForm"));
		}

		@Test
		void initUpdateForm() throws Exception {
			mockMvc
				.perform(get("/customers/{customerId}/shipments/{shipmentId}/edit", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("shipment"))
				.andExpect(view().name("shipments/createOrUpdateShipmentForm"));
		}

	}

	@Test
	void processUpdateFormSuccess() throws Exception {
		mockMvc
			.perform(post("/customers/{customerId}/shipments/{shipmentId}/edit", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID)
				.param("name", "SO-7002")
				.param("type", "crossdock")
				.param("shipDate", "2015-02-12"))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/customers/{customerId}"));
	}

	@Test
	void processUpdateFormWithSameName() throws Exception {
		mockMvc
			.perform(post("/customers/{customerId}/shipments/{shipmentId}/edit", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID)
				.param("name", "so-7001") // same
				// name
				// as
				// existing
				// shipment
				.param("type", "crossdock")
				.param("shipDate", "2015-02-12"))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/customers/{customerId}"));
	}

	@Nested
	class ProcessUpdateFormHasErrors {

		@Test
		void processUpdateFormWithDuplicateName() throws Exception {
			mockMvc.perform(
					post("/customers/{customerId}/shipments/{shipmentId}/edit", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID + 1)
						.param("name", "so-7001")
						.param("type", "crossdock")
						.param("shipDate", "2015-02-12"))
				.andExpect(model().attributeHasNoErrors("customer"))
				.andExpect(model().attributeHasErrors("shipment"))
				.andExpect(model().attributeHasFieldErrors("shipment", "name"))
				.andExpect(model().attributeHasFieldErrorCode("shipment", "name", "duplicate"))
				.andExpect(status().isOk())
				.andExpect(view().name("shipments/createOrUpdateShipmentForm"));
		}

		@Test
		void processUpdateFormWithInvalidShipDate() throws Exception {
			mockMvc
				.perform(post("/customers/{customerId}/shipments/{shipmentId}/edit", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID)
					.param("name", " ")
					.param("shipDate", "2015/02/12"))
				.andExpect(model().attributeHasNoErrors("customer"))
				.andExpect(model().attributeHasErrors("shipment"))
				.andExpect(model().attributeHasFieldErrors("shipment", "shipDate"))
				.andExpect(model().attributeHasFieldErrorCode("shipment", "shipDate", "typeMismatch"))
				.andExpect(view().name("shipments/createOrUpdateShipmentForm"));
		}

		@Test
		void processUpdateFormWithBlankName() throws Exception {
			mockMvc
				.perform(post("/customers/{customerId}/shipments/{shipmentId}/edit", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID)
					.param("name", "  ")
					.param("shipDate", "2015-02-12"))
				.andExpect(model().attributeHasNoErrors("customer"))
				.andExpect(model().attributeHasErrors("shipment"))
				.andExpect(model().attributeHasFieldErrors("shipment", "name"))
				.andExpect(model().attributeHasFieldErrorCode("shipment", "name", "required"))
				.andExpect(view().name("shipments/createOrUpdateShipmentForm"));
		}

		@Test
		void processUpdateFormWithDataIntegrityViolation() throws Exception {
			given(customers.saveAndFlush(any(Customer.class)))
				.willThrow(new DataIntegrityViolationException("Duplicate key: unique_customer_shipment_name"));
			mockMvc
				.perform(post("/customers/{customerId}/shipments/{shipmentId}/edit", TEST_CUSTOMER_ID, TEST_SHIPMENT_ID)
					.param("name", "SO-7002")
					.param("type", "crossdock")
					.param("shipDate", "2015-02-12"))
				.andExpect(model().attributeHasNoErrors("customer"))
				.andExpect(model().attributeHasErrors("shipment"))
				.andExpect(model().attributeHasFieldErrors("shipment", "name"))
				.andExpect(model().attributeHasFieldErrorCode("shipment", "name", "duplicate"))
				.andExpect(status().isOk())
				.andExpect(view().name("shipments/createOrUpdateShipmentForm"));
		}

	}

}
