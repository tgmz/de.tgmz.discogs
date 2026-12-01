/*********************************************************************
* Copyright (c) 08.12.2025 Thomas Zierer
*
* This program and the accompanying materials are made
* available under the terms of the Eclipse Public License 2.0
* which is available at https://www.eclipse.org/legal/epl-2.0/
*
* SPDX-License-Identifier: EPL-2.0
**********************************************************************/
package de.tgmz.discogs.domain;

import java.io.Serializable;
import java.util.Set;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;
import jakarta.persistence.Transient;

@Entity
@Table(indexes = {
	@Index(columnList = "_name", name = "Format_name_idx"),
})
//No need to reference IIdentifiable: An entitiy with a generated id cannot be used with a BasicEntityFactory 
public class Format implements Serializable {
	@Transient
	private static final long serialVersionUID = 1820280634515019733L;
	@Id
	@GeneratedValue(strategy = GenerationType.TABLE, generator = "format_gen")
	@TableGenerator(name = "format_gen", allocationSize = 1, initialValue = 1)
	private int id;
	@Column(name = "_name",length = 32, nullable = false)
	private String name;
	@Column(nullable = false)
	private Float qty;
	@Column(name = "_text")
	private String text;
	@ElementCollection(fetch = FetchType.LAZY)
	@Column(length = 32, nullable = false)
	private Set<String> descriptions;
	
	public Format() {
		super();
		
		descriptions = new TreeSet<>();
	}

	public Format(String name, Float qty, String text) {
		this();
		
		this.name = name;
		this.qty = qty;
		this.text = StringUtils.left(text, 255);
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Float getQty() {
		return qty;
	}

	public String getText() {
		return text;
	}

	public Set<String> getDescriptions() {
		return descriptions;
	}

	@Override
	public String toString() {
		return "Format [id=" + id + ", name=" + name + ", qty=" + qty + ", text=" + text + ", descriptions="
				+ descriptions + "]";
	}
}
