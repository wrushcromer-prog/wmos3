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

import org.assertj.core.util.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for the {@link OperatorController}
 */

@WebMvcTest(OperatorController.class)
@DisabledInNativeImage
@DisabledInAotMode
class OperatorControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OperatorRepository operators;

	private Operator james() {
		Operator james = new Operator();
		james.setFirstName("James");
		james.setLastName("Carter");
		james.setId(1);
		return james;
	}

	private Operator helen() {
		Operator helen = new Operator();
		helen.setFirstName("Helen");
		helen.setLastName("Leary");
		helen.setId(2);
		Skill forklift = new Skill();
		forklift.setId(1);
		forklift.setName("forklift");
		helen.addSkill(forklift);
		return helen;
	}

	@BeforeEach
	void setup() {
		given(this.operators.findAll()).willReturn(Lists.newArrayList(james(), helen()));
		given(this.operators.findAll(any(Pageable.class)))
			.willReturn(new PageImpl<Operator>(Lists.newArrayList(james(), helen())));

	}

	@Test
	void showOperatorListHtml() throws Exception {

		mockMvc.perform(MockMvcRequestBuilders.get("/operators.html?page=1"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("listOperators"))
			.andExpect(view().name("operators/operatorList"));

	}

	@Test
	void showResourcesOperatorList() throws Exception {
		ResultActions actions = mockMvc.perform(get("/operators").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk());
		actions.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.operatorList[0].id").value(1));
	}

}
