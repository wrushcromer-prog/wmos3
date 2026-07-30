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

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.format.annotation.DateTimeFormat;
import com.manhattan.wmos.model.NamedEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Simple business object representing a shipment.
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Wick Dynex
 */
@Entity
@Table(name = "shipments")
public class Shipment extends NamedEntity {

	@Column
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate shipDate;

	@ManyToOne
	@JoinColumn(name = "type_id")
	private ShipmentType type;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "shipment_id")
	@OrderBy("date ASC")
	private final Set<Task> tasks = new LinkedHashSet<>();

	public void setShipDate(LocalDate shipDate) {
		this.shipDate = shipDate;
	}

	public LocalDate getShipDate() {
		return this.shipDate;
	}

	public ShipmentType getType() {
		return this.type;
	}

	public void setType(ShipmentType type) {
		this.type = type;
	}

	public Collection<Task> getTasks() {
		return this.tasks;
	}

	public void addTask(Task task) {
		getTasks().add(task);
	}

}
