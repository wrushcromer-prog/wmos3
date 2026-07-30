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

package com.manhattan.wmos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.springframework.dao.DataIntegrityViolationException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.manhattan.wmos.customer.Customer;
import com.manhattan.wmos.customer.CustomerRepository;
import com.manhattan.wmos.customer.Shipment;
import com.manhattan.wmos.customer.ShipmentType;
import com.manhattan.wmos.customer.ShipmentTypeRepository;
import com.manhattan.wmos.customer.Task;
import com.manhattan.wmos.operator.Operator;
import com.manhattan.wmos.operator.OperatorRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration test of the Service and the Repository layer.
 * <p>
 * WarehouseServiceSpringDataJpaTests subclasses benefit from the following services
 * provided by the Spring TestContext Framework:
 * </p>
 * <ul>
 * <li><strong>Spring IoC container caching</strong> which spares us unnecessary set up
 * time between test execution.</li>
 * <li><strong>Dependency Injection</strong> of test fixture instances, meaning that we
 * don't need to perform application context lookups. See the use of
 * {@link Autowired @Autowired} on the <code> </code> instance variable, which uses
 * autowiring <em>by type</em>.
 * <li><strong>Transaction management</strong>, meaning each test method is executed in
 * its own transaction, which is automatically rolled back by default. Thus, even if tests
 * insert or otherwise change database state, there is no need for a teardown or cleanup
 * script.
 * <li>An {@link org.springframework.context.ApplicationContext ApplicationContext} is
 * also inherited and can be used for explicit bean lookup if necessary.</li>
 * </ul>
 *
 * @author Ken Krebs
 * @author Rod Johnson
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 * @author Dave Syer
 */
@DataJpaTest
// Ensure that if the mysql profile is active we connect to the real database:
@AutoConfigureTestDatabase(replace = Replace.NONE)
// @TestPropertySource("/application-postgres.properties")
class WarehouseServiceTests {

	@Autowired
	protected CustomerRepository customers;

	@Autowired
	protected ShipmentTypeRepository types;

	@Autowired
	protected OperatorRepository operators;

	private final Pageable pageable = Pageable.unpaged();

	@Test
	void shouldFindCustomersByLastName() {
		Page<Customer> customers = this.customers.findByLastNameStartingWith("Davis", pageable);
		assertThat(customers).hasSize(2);

		customers = this.customers.findByLastNameStartingWith("Daviss", pageable);
		assertThat(customers).isEmpty();
	}

	@Test
	void shouldFindSingleCustomerWithShipment() {
		Optional<Customer> optionalCustomer = this.customers.findById(1);
		assertThat(optionalCustomer).isPresent();
		Customer customer = optionalCustomer.get();
		assertThat(customer.getLastName()).startsWith("Franklin");
		assertThat(customer.getShipments()).hasSize(1);
		assertThat(customer.getShipments().get(0).getType()).isNotNull();
		assertThat(customer.getShipments().get(0).getType().getName()).isEqualTo("outbound");
	}

	@Test
	@Transactional
	void shouldInsertCustomer() {
		Page<Customer> customers = this.customers.findByLastNameStartingWith("Schultz", pageable);
		int found = (int) customers.getTotalElements();

		Customer customer = new Customer();
		customer.setFirstName("Sam");
		customer.setLastName("Schultz");
		customer.setAddress("4, Evans Street");
		customer.setCity("Wollongong");
		customer.setTelephone("4444444444");
		this.customers.save(customer);
		assertThat(customer.getId()).isNotZero();

		customers = this.customers.findByLastNameStartingWith("Schultz", pageable);
		assertThat(customers.getTotalElements()).isEqualTo(found + 1);
	}

	@Test
	@Transactional
	void shouldUpdateCustomer() {
		Optional<Customer> optionalCustomer = this.customers.findById(1);
		assertThat(optionalCustomer).isPresent();
		Customer customer = optionalCustomer.get();
		String oldLastName = customer.getLastName();
		String newLastName = oldLastName + "X";

		customer.setLastName(newLastName);
		this.customers.save(customer);

		// retrieving new name from database
		optionalCustomer = this.customers.findById(1);
		assertThat(optionalCustomer).isPresent();
		customer = optionalCustomer.get();
		assertThat(customer.getLastName()).isEqualTo(newLastName);
	}

	@Test
	void shouldFindAllShipmentTypes() {
		Collection<ShipmentType> shipmentTypes = this.types.findShipmentTypes();

		ShipmentType shipmentType1 = EntityUtils.getById(shipmentTypes, ShipmentType.class, 1);
		assertThat(shipmentType1.getName()).isEqualTo("outbound");
		ShipmentType shipmentType4 = EntityUtils.getById(shipmentTypes, ShipmentType.class, 4);
		assertThat(shipmentType4.getName()).isEqualTo("transfer");
	}

	@Test
	@Transactional
	void shouldInsertShipmentIntoDatabaseAndGenerateId() {
		Optional<Customer> optionalCustomer = this.customers.findById(6);
		assertThat(optionalCustomer).isPresent();
		Customer customer6 = optionalCustomer.get();

		int found = customer6.getShipments().size();

		Shipment shipment = new Shipment();
		shipment.setName("so-8001");
		Collection<ShipmentType> types = this.types.findShipmentTypes();
		shipment.setType(EntityUtils.getById(types, ShipmentType.class, 2));
		shipment.setShipDate(LocalDate.now());
		customer6.addShipment(shipment);
		assertThat(customer6.getShipments()).hasSize(found + 1);

		this.customers.save(customer6);

		optionalCustomer = this.customers.findById(6);
		assertThat(optionalCustomer).isPresent();
		customer6 = optionalCustomer.get();
		assertThat(customer6.getShipments()).hasSize(found + 1);
		// checks that id has been generated
		shipment = customer6.getShipment("so-8001");
		assertThat(shipment.getId()).isNotNull();
	}

	@Test
	@Transactional
	void shouldUpdateShipmentName() {
		Optional<Customer> optionalCustomer = this.customers.findById(6);
		assertThat(optionalCustomer).isPresent();
		Customer customer6 = optionalCustomer.get();

		Shipment shipment7 = customer6.getShipment(7);
		String oldName = shipment7.getName();

		String newName = oldName + "X";
		shipment7.setName(newName);
		this.customers.save(customer6);

		optionalCustomer = this.customers.findById(6);
		assertThat(optionalCustomer).isPresent();
		customer6 = optionalCustomer.get();
		shipment7 = customer6.getShipment(7);
		assertThat(shipment7.getName()).isEqualTo(newName);
	}

	@Test
	void shouldFindOperators() {
		Collection<Operator> operators = this.operators.findAll();

		Operator operator = EntityUtils.getById(operators, Operator.class, 3);
		assertThat(operator.getLastName()).isEqualTo("Douglas");
		assertThat(operator.getNrOfSkills()).isEqualTo(2);
		assertThat(operator.getSkills().get(0).getName()).isEqualTo("cycle count");
		assertThat(operator.getSkills().get(1).getName()).isEqualTo("hazmat");
	}

	@Test
	@Transactional
	void shouldAddNewTaskForShipment() {
		Optional<Customer> optionalCustomer = this.customers.findById(6);
		assertThat(optionalCustomer).isPresent();
		Customer customer6 = optionalCustomer.get();

		Shipment shipment7 = customer6.getShipment(7);
		int found = shipment7.getTasks().size();
		Task task = new Task();
		task.setDescription("test");

		customer6.addTask(shipment7.getId(), task);
		this.customers.save(customer6);

		assertThat(shipment7.getTasks()) //
			.hasSize(found + 1) //
			.allMatch(value -> value.getId() != null);
	}

	@Test
	void shouldFindTasksByShipmentId() {
		Optional<Customer> optionalCustomer = this.customers.findById(6);
		assertThat(optionalCustomer).isPresent();
		Customer customer6 = optionalCustomer.get();

		Shipment shipment7 = customer6.getShipment(7);
		Collection<Task> tasks = shipment7.getTasks();

		assertThat(tasks) //
			.hasSize(2) //
			.element(0)
			.extracting(Task::getDate)
			.isNotNull();
	}

	@Test
	@Transactional
	void shouldFailToInsertDuplicateShipmentNameForSameCustomer() {
		Optional<Customer> optionalCustomer = this.customers.findById(1);
		assertThat(optionalCustomer).isPresent();
		Customer customer = optionalCustomer.get();

		Shipment shipment1 = new Shipment();
		shipment1.setName("DuplicateShipmentName");
		Collection<ShipmentType> types = this.types.findShipmentTypes();
		shipment1.setType(EntityUtils.getById(types, ShipmentType.class, 1));
		shipment1.setShipDate(LocalDate.now());
		customer.addShipment(shipment1);
		this.customers.saveAndFlush(customer);

		Shipment shipment2 = new Shipment();
		shipment2.setName("duplicateshipmentname"); // Case-insensitive duplicate name
		shipment2.setType(EntityUtils.getById(types, ShipmentType.class, 1));
		shipment2.setShipDate(LocalDate.now());
		customer.addShipment(shipment2);

		assertThrows(DataIntegrityViolationException.class, () -> {
			this.customers.saveAndFlush(customer);
		});
	}

	@Test
	@Transactional
	void shouldAllowSameShipmentNameForDifferentCustomers() {
		Collection<ShipmentType> types = this.types.findShipmentTypes();
		ShipmentType outboundType = EntityUtils.getById(types, ShipmentType.class, 1);

		Optional<Customer> customer1Opt = this.customers.findById(1);
		assertThat(customer1Opt).isPresent();
		Customer customer1 = customer1Opt.get();

		Shipment shipment1 = new Shipment();
		shipment1.setName("SameShipmentName");
		shipment1.setType(outboundType);
		shipment1.setShipDate(LocalDate.now());
		customer1.addShipment(shipment1);
		this.customers.saveAndFlush(customer1);

		Optional<Customer> customer2Opt = this.customers.findById(2);
		assertThat(customer2Opt).isPresent();
		Customer customer2 = customer2Opt.get();

		Shipment shipment2 = new Shipment();
		shipment2.setName("sameshipmentname"); // Case-insensitive duplicate name, but for
												// a
		// different customer
		shipment2.setType(outboundType);
		shipment2.setShipDate(LocalDate.now());
		customer2.addShipment(shipment2);

		// Saving for different customer should succeed
		this.customers.saveAndFlush(customer2);

		// Verify both exist
		assertThat(customer1.getShipment("SameShipmentName")).isNotNull();
		assertThat(customer2.getShipment("sameshipmentname")).isNotNull();
	}

}
