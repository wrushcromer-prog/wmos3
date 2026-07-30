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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.core.style.ToStringCreator;
import com.manhattan.wmos.model.Person;
import org.springframework.util.Assert;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;

/**
 * Simple JavaBean domain object representing an customer.
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 * @author Oliver Drotbohm
 * @author Wick Dynex
 */
@Entity
@Table(name = "customers")
public class Customer extends Person {

	@Column
	@NotBlank
	private String address;

	@Column
	@NotBlank
	private String city;

	@Column
	@NotBlank
	@Pattern(regexp = "\\d{10}", message = "{telephone.invalid}")
	private String telephone;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "customer_id")
	@OrderBy("name")
	private final List<Shipment> shipments = new ArrayList<>();

	public String getAddress() {
		return this.address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getCity() {
		return this.city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getTelephone() {
		return this.telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}

	public List<Shipment> getShipments() {
		return this.shipments;
	}

	public void addShipment(Shipment shipment) {
		if (shipment.isNew()) {
			getShipments().add(shipment);
		}
	}

	/**
	 * Return the Shipment with the given name, or null if none found for this Customer.
	 * @param name to test
	 * @return the Shipment with the given name, or null if no such Shipment exists for
	 * this Customer
	 */
	public Shipment getShipment(String name) {
		return getShipment(name, false);
	}

	/**
	 * Return the Shipment with the given id, or null if none found for this Customer.
	 * @param id to test
	 * @return the Shipment with the given id, or null if no such Shipment exists for this
	 * Customer
	 */
	public Shipment getShipment(Integer id) {
		for (Shipment shipment : getShipments()) {
			if (!shipment.isNew()) {
				Integer compId = shipment.getId();
				if (Objects.equals(compId, id)) {
					return shipment;
				}
			}
		}
		return null;
	}

	/**
	 * Return the Shipment with the given name, or null if none found for this Customer.
	 * @param name to test
	 * @param ignoreNew whether to ignore new shipments (shipments that are not saved yet)
	 * @return the Shipment with the given name, or null if no such Shipment exists for
	 * this Customer
	 */
	public Shipment getShipment(String name, boolean ignoreNew) {
		for (Shipment shipment : getShipments()) {
			String compName = shipment.getName();
			if (compName != null && compName.equalsIgnoreCase(name)) {
				if (!ignoreNew || !shipment.isNew()) {
					return shipment;
				}
			}
		}
		return null;
	}

	@Override
	public String toString() {
		return new ToStringCreator(this).append("id", this.getId())
			.append("new", this.isNew())
			.append("lastName", this.getLastName())
			.append("firstName", this.getFirstName())
			.append("address", this.address)
			.append("city", this.city)
			.append("telephone", this.telephone)
			.toString();
	}

	/**
	 * Adds the given {@link Task} to the {@link Shipment} with the given identifier.
	 * @param shipmentId the identifier of the {@link Shipment}, must not be
	 * {@literal null}.
	 * @param task the task to add, must not be {@literal null}.
	 */
	public void addTask(Integer shipmentId, Task task) {

		Assert.notNull(shipmentId, "Shipment identifier must not be null!");
		Assert.notNull(task, "Task must not be null!");

		Shipment shipment = getShipment(shipmentId);

		Assert.notNull(shipment, "Invalid Shipment identifier!");

		shipment.addTask(task);
	}

}
