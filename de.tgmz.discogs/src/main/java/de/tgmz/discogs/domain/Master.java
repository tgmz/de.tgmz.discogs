/*********************************************************************
* Copyright (c) 02.02.2025 Thomas Zierer
*
* This program and the accompanying materials are made
* available under the terms of the Eclipse Public License 2.0
* which is available at https://www.eclipse.org/legal/epl-2.0/
*
* SPDX-License-Identifier: EPL-2.0
**********************************************************************/
package de.tgmz.discogs.domain;

import jakarta.persistence.AssociationOverride;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * Master entity.
 */
@Entity
@Table(indexes = {
		@Index(columnList = "title", name = "Master_title_idx"), 
		@Index(columnList = "albumArtist", name = "Master_albumArtist_idx"),
	})
@AttributeOverride(name = "data_quality", column = @Column(columnDefinition = "smallint", nullable = false))
@AssociationOverride(name = "genres", joinTable = @JoinTable(name = "Master_genres", indexes = @Index(name = "Master_genres_pkey", columnList = "Master_id,genres", unique = true)))
@AssociationOverride(name = "styles", joinTable = @JoinTable(name = "Master_styles", indexes = @Index(name = "Master_styles_pkey", columnList = "Master_id,styles", unique = true)))
public class Master extends Discogs {
	@Transient
	private static final long serialVersionUID = -5230886354906404806L;
	@Column(name = "_year", nullable = false)
	private Integer year;

	public Integer getYear() {
		return year;
	}

	public void setYear(Integer published) {
		this.year = published;
	}

	@Override
	public String toString() {
		return "Master [id=" + String.format("%,d", getId()) + ", Discogs=" + super.toString() + "]";
	}
}