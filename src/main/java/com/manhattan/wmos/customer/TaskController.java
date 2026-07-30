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
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @author Dave Syer
 * @author Wick Dynex
 */
@Controller
class TaskController {

	private final CustomerRepository customers;

	public TaskController(CustomerRepository customers) {
		this.customers = customers;
	}

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id", "*.id");
	}

	/**
	 * Called before each and every @RequestMapping annotated method. 2 goals: - Make sure
	 * we always have fresh data - Since we do not use the session scope, make sure that
	 * Shipment object always has an id (Even though id is not part of the form fields)
	 * @param shipmentId
	 * @return Shipment
	 */
	@ModelAttribute("task")
	public Task loadShipmentWithTask(@PathVariable("customerId") int customerId,
			@PathVariable("shipmentId") int shipmentId, Map<String, Object> model) {
		Optional<Customer> optionalCustomer = customers.findById(customerId);
		Customer customer = optionalCustomer.orElseThrow(() -> new IllegalArgumentException(
				"Customer not found with id: " + customerId + ". Please ensure the ID is correct "));

		Shipment shipment = customer.getShipment(shipmentId);
		if (shipment == null) {
			throw new IllegalArgumentException(
					"Shipment with id " + shipmentId + " not found for customer with id " + customerId + ".");
		}
		model.put("shipment", shipment);
		model.put("customer", customer);

		Task task = new Task();
		shipment.addTask(task);
		return task;
	}

	@ModelAttribute("minTaskDate")
	public LocalDate minTaskDate() {
		return LocalDate.now().plusDays(1);
	}

	// Spring MVC calls method loadShipmentWithTask(...) before initNewTaskForm is
	// called
	@GetMapping("/customers/{customerId}/shipments/{shipmentId}/tasks/new")
	public String initNewTaskForm() {
		return "shipments/createOrUpdateTaskForm";
	}

	// Spring MVC calls method loadShipmentWithTask(...) before processNewTaskForm is
	// called
	@PostMapping("/customers/{customerId}/shipments/{shipmentId}/tasks/new")
	public String processNewTaskForm(@ModelAttribute Customer customer, @PathVariable int shipmentId, @Valid Task task,
			BindingResult result, RedirectAttributes redirectAttributes) {
		if (task.getDate() != null && !task.getDate().isAfter(LocalDate.now())) {
			result.rejectValue("date", "typeMismatch.taskDate");
		}

		if (result.hasErrors()) {
			return "shipments/createOrUpdateTaskForm";
		}

		customer.addTask(shipmentId, task);
		this.customers.save(customer);
		redirectAttributes.addFlashAttribute("message", "Your task has been booked");
		return "redirect:/customers/{customerId}";
	}

}
