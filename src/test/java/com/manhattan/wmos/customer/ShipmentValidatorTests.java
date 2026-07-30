/*
 * Copyright 2012-2024 the original author or authors.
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.Errors;
import org.springframework.validation.MapBindingResult;

import java.time.LocalDate;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test class for {@link ShipmentValidator}
 *
 * @author Wick Dynex
 */
@ExtendWith(MockitoExtension.class)
@DisabledInNativeImage
class ShipmentValidatorTests {

	private ShipmentValidator shipmentValidator;

	private Shipment shipment;

	private ShipmentType shipmentType;

	private Errors errors;

	private static final String shipmentName = "Buddy";

	private static final String shipmentTypeName = "Inbound";

	private static final LocalDate shipmentShipDate = LocalDate.of(1990, 1, 1);

	@BeforeEach
	void setUp() {
		shipmentValidator = new ShipmentValidator();
		shipment = new Shipment();
		shipmentType = new ShipmentType();
		errors = new MapBindingResult(new HashMap<>(), "shipment");
	}

	@Test
	void supportsShipmentClass() {
		assertTrue(shipmentValidator.supports(Shipment.class));
	}

	@Test
	void doesNotSupportNonShipmentClass() {
		assertFalse(shipmentValidator.supports(String.class));
	}

	@Test
	void validate() {
		shipmentType.setName(shipmentTypeName);
		shipment.setName(shipmentName);
		shipment.setType(shipmentType);
		shipment.setShipDate(shipmentShipDate);

		shipmentValidator.validate(shipment, errors);

		assertFalse(errors.hasErrors());
	}

	@Nested
	class ValidateHasErrors {

		@Test
		void validateWithInvalidShipmentName() {
			shipmentType.setName(shipmentTypeName);
			shipment.setName("");
			shipment.setType(shipmentType);
			shipment.setShipDate(shipmentShipDate);

			shipmentValidator.validate(shipment, errors);

			assertTrue(errors.hasFieldErrors("name"));
		}

		@Test
		void validateWithInvalidShipmentType() {
			shipment.setName(shipmentName);
			shipment.setType(null);
			shipment.setShipDate(shipmentShipDate);

			shipmentValidator.validate(shipment, errors);

			assertTrue(errors.hasFieldErrors("type"));
		}

		@Test
		void validateWithInvalidShipDate() {
			shipmentType.setName(shipmentTypeName);
			shipment.setName(shipmentName);
			shipment.setType(shipmentType);
			shipment.setShipDate(null);

			shipmentValidator.validate(shipment, errors);

			assertTrue(errors.hasFieldErrors("shipDate"));
		}

	}

}
