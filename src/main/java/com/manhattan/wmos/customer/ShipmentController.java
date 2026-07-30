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
import java.util.Objects;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.validation.Valid;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Wick Dynex
 */
@Controller
@RequestMapping("/customers/{customerId}")
class ShipmentController {

	private static final String VIEWS_SHIPMENTS_CREATE_OR_UPDATE_FORM = "shipments/createOrUpdateShipmentForm";

	private final CustomerRepository customers;

	private final ShipmentTypeRepository types;

	public ShipmentController(CustomerRepository customers, ShipmentTypeRepository types) {
		this.customers = customers;
		this.types = types;
	}

	@ModelAttribute("types")
	public Collection<ShipmentType> populateShipmentTypes() {
		return this.types.findShipmentTypes();
	}

	@ModelAttribute("customer")
	public Customer findCustomer(@PathVariable("customerId") int customerId) {
		Optional<Customer> optionalCustomer = this.customers.findById(customerId);
		Customer customer = optionalCustomer.orElseThrow(() -> new IllegalArgumentException(
				"Customer not found with id: " + customerId + ". Please ensure the ID is correct "));
		return customer;
	}

	@ModelAttribute("shipment")
	public Shipment findShipment(@PathVariable("customerId") int customerId,
			@PathVariable(name = "shipmentId", required = false) Integer shipmentId) {

		if (shipmentId == null) {
			return new Shipment();
		}

		Optional<Customer> optionalCustomer = this.customers.findById(customerId);
		Customer customer = optionalCustomer.orElseThrow(() -> new IllegalArgumentException(
				"Customer not found with id: " + customerId + ". Please ensure the ID is correct "));
		return customer.getShipment(shipmentId);
	}

	@InitBinder("customer")
	public void initCustomerBinder(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id", "*.id");
	}

	@InitBinder("shipment")
	public void initShipmentBinder(WebDataBinder dataBinder) {
		dataBinder.setValidator(new ShipmentValidator());
		dataBinder.setDisallowedFields("id", "*.id");
	}

	@GetMapping("/shipments/new")
	public String initCreationForm(Customer customer, ModelMap model) {
		Shipment shipment = new Shipment();
		customer.addShipment(shipment);
		return VIEWS_SHIPMENTS_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/shipments/new")
	public String processCreationForm(Customer customer, @Valid Shipment shipment, BindingResult result,
			RedirectAttributes redirectAttributes) {

		if (StringUtils.hasText(shipment.getName()) && shipment.isNew()
				&& customer.getShipment(shipment.getName(), true) != null) {
			result.rejectValue("name", "duplicate", "already exists");
		}

		LocalDate currentDate = LocalDate.now();
		if (shipment.getShipDate() != null && shipment.getShipDate().isAfter(currentDate)) {
			result.rejectValue("shipDate", "typeMismatch.shipDate");
		}

		if (result.hasErrors()) {
			return VIEWS_SHIPMENTS_CREATE_OR_UPDATE_FORM;
		}

		try {
			customer.addShipment(shipment);
			this.customers.saveAndFlush(customer);
		}
		catch (DataIntegrityViolationException ex) {
			if (!isDuplicateShipmentNameViolation(ex)) {
				throw ex;
			}
			result.rejectValue("name", "duplicate", "already exists");
			return VIEWS_SHIPMENTS_CREATE_OR_UPDATE_FORM;
		}
		redirectAttributes.addFlashAttribute("message", "New Shipment has been Added");
		return "redirect:/customers/{customerId}";
	}

	@GetMapping("/shipments/{shipmentId}/edit")
	public String initUpdateForm() {
		return VIEWS_SHIPMENTS_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/shipments/{shipmentId}/edit")
	public String processUpdateForm(Customer customer, @Valid Shipment shipment, BindingResult result,
			RedirectAttributes redirectAttributes) {

		String shipmentName = shipment.getName();

		// checking if the shipment name already exists for the customer
		if (StringUtils.hasText(shipmentName)) {
			Shipment existingShipment = customer.getShipment(shipmentName, false);
			if (existingShipment != null && !Objects.equals(existingShipment.getId(), shipment.getId())) {
				result.rejectValue("name", "duplicate", "already exists");
			}
		}

		LocalDate currentDate = LocalDate.now();
		if (shipment.getShipDate() != null && shipment.getShipDate().isAfter(currentDate)) {
			result.rejectValue("shipDate", "typeMismatch.shipDate");
		}

		if (result.hasErrors()) {
			return VIEWS_SHIPMENTS_CREATE_OR_UPDATE_FORM;
		}

		try {
			updateShipmentDetails(customer, shipment);
		}
		catch (DataIntegrityViolationException ex) {
			if (!isDuplicateShipmentNameViolation(ex)) {
				throw ex;
			}
			result.rejectValue("name", "duplicate", "already exists");
			return VIEWS_SHIPMENTS_CREATE_OR_UPDATE_FORM;
		}
		redirectAttributes.addFlashAttribute("message", "Shipment details has been edited");
		return "redirect:/customers/{customerId}";
	}

	/**
	 * Updates the shipment details if it exists or adds a new shipment to the customer.
	 * @param customer The customer of the shipment
	 * @param shipment The shipment with updated details
	 */
	private void updateShipmentDetails(Customer customer, Shipment shipment) {
		Integer id = shipment.getId();
		Assert.state(id != null, "'shipment.getId()' must not be null");
		Shipment existingShipment = customer.getShipment(id);
		if (existingShipment != null) {
			// Update existing shipment's properties
			existingShipment.setName(shipment.getName());
			existingShipment.setShipDate(shipment.getShipDate());
			existingShipment.setType(shipment.getType());
		}
		else {
			customer.addShipment(shipment);
		}
		this.customers.saveAndFlush(customer);
	}

	private boolean isDuplicateShipmentNameViolation(DataIntegrityViolationException ex) {
		String message = ex.getMessage();
		return message != null && message.toLowerCase().contains("unique_customer_shipment_name");
	}

}
