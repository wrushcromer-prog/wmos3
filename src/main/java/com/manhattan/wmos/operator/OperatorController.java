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
package com.manhattan.wmos.operator;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @author Juergen Hoeller
 * @author Mark Fisher
 * @author Ken Krebs
 * @author Arjen Poutsma
 */
@Controller
class OperatorController {

	private final OperatorRepository operatorRepository;

	public OperatorController(OperatorRepository operatorRepository) {
		this.operatorRepository = operatorRepository;
	}

	@GetMapping("/operators.html")
	public String showOperatorList(@RequestParam(defaultValue = "1") int page, Model model) {
		Page<Operator> paginated = findPaginated(page);
		return addPaginationModel(page, paginated, model);
	}

	private String addPaginationModel(int page, Page<Operator> paginated, Model model) {
		List<Operator> listOperators = paginated.getContent();
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", paginated.getTotalPages());
		model.addAttribute("totalItems", paginated.getTotalElements());
		model.addAttribute("listOperators", listOperators);
		return "operators/operatorList";
	}

	private Page<Operator> findPaginated(int page) {
		int pageSize = 5;
		Pageable pageable = PageRequest.of(page - 1, pageSize);
		return operatorRepository.findAll(pageable);
	}

	@GetMapping({ "/operators" })
	public @ResponseBody Operators showResourcesOperatorList() {
		// Here we are returning an object of type 'Operators' rather than a collection of
		// Operator
		// objects so it is simpler for JSon/Object mapping
		Operators operators = new Operators();
		operators.getOperatorList().addAll(this.operatorRepository.findAll());
		return operators;
	}

}
