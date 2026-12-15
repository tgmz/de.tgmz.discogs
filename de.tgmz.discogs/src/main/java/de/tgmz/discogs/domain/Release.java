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

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.persistence.AssociationOverride;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * Release entity.
 */

@Entity
@Table(indexes = {
		@Index(columnList = "albumArtist", name = "Release_albumArtist_idx"), 
		@Index(columnList = "title", name = "Release_title_idx"), 
	})
@AttributeOverride(name = "data_quality", column = @Column(columnDefinition = "smallint", nullable = false))
@AssociationOverride(name = "genres", joinTable = @JoinTable(name = "Release_genres", indexes = @Index(name = "Release_genres_pkey", columnList = "Release_id,genres", unique = true)))
@AssociationOverride(name = "styles", joinTable = @JoinTable(name = "Release_styles", indexes = @Index(name = "Release_styles_pkey", columnList = "Release_id,styles", unique = true)))
public class Release extends Discogs {
	@Transient
	private static final long serialVersionUID = -8124211768010344837L;
	@OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@OrderBy(value = "sequence_id")
	@JoinTable(indexes = {
		@Index(name = "Release_Track_pkey", columnList = "tracklist_release_id,tracklist_sequence_id", unique = true)	
	})
	private List<Track> tracklist;
	private boolean _main;
	@ManyToOne
	private Master master;
	@Column(length = 64)
	private String country;
	@Column(length = 10)
	private String released;
	@OneToMany(mappedBy = "release", cascade = CascadeType.ALL)
	private Set<ReleaseExtraArtist> releaseExtraArtists;
	@ElementCollection(fetch = FetchType.LAZY)
	@Column(name = "catno", length = 128)
	private Map<Label, String> labels;
	@OneToMany(mappedBy = "release", cascade = CascadeType.ALL)
	private Set<ReleaseCompany> releaseCompanies;
	@OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Format> formats;
	@OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Identifier> identifiers;
	@ElementCollection(fetch = FetchType.LAZY)
	@Column(name = "catno")
	private Map<Series, String> serieses;

	public Release() {
		super();
		
		tracklist = new LinkedList<>();
		releaseExtraArtists = new HashSet<>();
		labels = new HashMap<>();
		serieses = new HashMap<>();
		releaseCompanies = new HashSet<>();
		formats = new LinkedList<>();
		identifiers = new LinkedList<>();
	}
	
	/**
	 * The tracks.
	 * @return the tracks
	 */
	public List<Track> getUnfilteredTracklist() {
		return tracklist;
	}

	public List<Track> getTracklist() {
		return tracklist.stream().filter(t -> !((t.getPosition() == null && t.getDuration() == null) && t.getSubTracklist().isEmpty())).toList();
	}

	public boolean isMain() {
		return _main;
	}

	public String getCountry() {
		return country;
	}

	public String getReleased() {
		return released;
	}

	public Map<Label, String> getLabels() {
		return labels;
	}

	public List<Format> getFormats() {
		return formats;
	}

	public List<Identifier> getIdentifiers() {
		return identifiers;
	}

	public Master getMaster() {
		return master;
	}

	public Collection<ReleaseCompany> getReleaseCompanies() {
		return releaseCompanies;
	}

	public Map<Series, String> getSerieses() {
		return serieses;
	}

	public void setMain(boolean newMain) {
		this._main = newMain;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public void setReleased(String released) {
		this.released = released;
	}

	public void setMaster(Master master) {
		this.master = master;
	}

	public Collection<ReleaseExtraArtist> getReleaseExtraArtists() {
		return releaseExtraArtists;
	}

	/**
	 * Setter for labels. We need a setter here because the SAX handler manipulates the keyset.
	 */
	public void setLabels(Map<Label, String> labels) {
		this.labels = labels;
	}

	public void setReleaseExtraArtists(Collection<ReleaseExtraArtist> releaseExtraArtists) {
		this.releaseExtraArtists = new HashSet<>(releaseExtraArtists);
	}
	
	public void setSerieses(Map<Series, String> serieses) {
		this.serieses = serieses;
	}

	public void setReleaseCompanies(Collection<ReleaseCompany> releaseCompanies) {
		this.releaseCompanies = new HashSet<>(releaseCompanies);
	}
	
	public void setFormats(Collection<Format> formats) {
		this.formats = new LinkedList<>(formats);
	}
	
	/**
	 * Compute the amount of information of this release
	 * @return A measure for the amount of information this release carries
	 */
	public int sizeOf() {
		int i = 0;
		
		for (Track t : tracklist) {
			for (ReleaseExtraArtist rea : releaseExtraArtists) {
				i += rea.isApplicable(t.getPosition()) ? 1 : 0;
			}
			
			i += t.sizeOf();
		}
		
		return i;
	}
	
	@Override
	public String toString() {
		return "Release [id=" + String.format("%,d", getId()) + ", Discogs=" + super.toString() + "]";
	}
}