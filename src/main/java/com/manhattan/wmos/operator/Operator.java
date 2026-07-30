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

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.manhattan.wmos.model.NamedEntity;
import com.manhattan.wmos.model.Person;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.xml.bind.annotation.XmlElement;

/**
 * Simple JavaBean domain object representing a warehouse operator.
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Arjen Poutsma
 */
@Entity
@Table(name = "operators")
public class Operator extends Person {

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "operator_skills", joinColumns = @JoinColumn(name = "operator_id"),
			inverseJoinColumns = @JoinColumn(name = "skill_id"))
	private Set<Skill> skills;

	protected Set<Skill> getSkillsInternal() {
		if (this.skills == null) {
			this.skills = new HashSet<>();
		}
		return this.skills;
	}

	@XmlElement
	public List<Skill> getSkills() {
		return getSkillsInternal().stream()
			.sorted(Comparator.comparing(NamedEntity::getName))
			.collect(Collectors.toList());
	}

	public int getNrOfSkills() {
		return getSkillsInternal().size();
	}

	public void addSkill(Skill skill) {
		getSkillsInternal().add(skill);
	}

}
