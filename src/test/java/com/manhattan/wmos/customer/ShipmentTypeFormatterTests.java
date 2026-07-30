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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Test class for {@link ShipmentTypeFormatter}
 *
 * @author Colin But
 */
@ExtendWith(MockitoExtension.class)
@DisabledInNativeImage
class ShipmentTypeFormatterTests {

	@Mock
	private ShipmentTypeRepository types;

	private ShipmentTypeFormatter shipmentTypeFormatter;

	@BeforeEach
	void setup() {
		this.shipmentTypeFormatter = new ShipmentTypeFormatter(types);
	}

	@Test
	void testPrint() {
		ShipmentType shipmentType = new ShipmentType();
		shipmentType.setName("Crossdock");
		String shipmentTypeName = this.shipmentTypeFormatter.print(shipmentType, Locale.ENGLISH);
		assertThat(shipmentTypeName).isEqualTo("Crossdock");
	}

	@Test
	void shouldParse() throws ParseException {
		given(types.findShipmentTypes()).willReturn(makeShipmentTypes());
		ShipmentType shipmentType = shipmentTypeFormatter.parse("Replenishment", Locale.ENGLISH);
		assertThat(shipmentType.getName()).isEqualTo("Replenishment");
	}

	@Test
	void shouldThrowParseException() {
		given(types.findShipmentTypes()).willReturn(makeShipmentTypes());
		Assertions.assertThrows(ParseException.class, () -> {
			shipmentTypeFormatter.parse("Fish", Locale.ENGLISH);
		});
	}

	/**
	 * Helper method to produce some sample shipment types just for test purpose
	 * @return {@link Collection} of {@link ShipmentType}
	 */
	private List<ShipmentType> makeShipmentTypes() {
		List<ShipmentType> shipmentTypes = new ArrayList<>();
		shipmentTypes.add(new ShipmentType() {
			{
				setName("Inbound");
			}
		});
		shipmentTypes.add(new ShipmentType() {
			{
				setName("Replenishment");
			}
		});
		return shipmentTypes;
	}

}
