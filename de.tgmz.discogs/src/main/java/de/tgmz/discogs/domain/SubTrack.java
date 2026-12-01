/*********************************************************************
* Copyright (c) 12.02.2025 Thomas Zierer
*
* This program and the accompanying materials are made
* available under the terms of the Eclipse Public License 2.0
* which is available at https://www.eclipse.org/legal/epl-2.0/
*
* SPDX-License-Identifier: EPL-2.0
**********************************************************************/
package de.tgmz.discogs.domain;

import java.io.Serializable;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;

import de.tgmz.discogs.domain.id.SubTrackKey;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * SubTrack entity
 */
@Entity
@Table(indexes = {
	@Index(columnList = "title", name = "SubTrack_title_idx"), 
})

public class SubTrack implements Serializable {
	@Transient
	private static final long serialVersionUID = 5772183040087284559L;
	@EmbeddedId
	private SubTrackKey id;
	@Column(length = 512, nullable = false)
	private String title;
	@Column(name = "_position")
	private String position;
	@ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
	@JoinTable(name = "SubTrack_ExtraArtist", indexes = {
		@Index(columnList = "SubTrack_release_id, SubTrack_sequence_id, SubTrack_subtracknumber_id, extraArtists_artist_id, extraArtists_credit_id, extraArtists_detail_id", name = "SubTrack_ExtraArtist_pkey", unique = true),
	})
	private Set<ExtraArtist> extraArtists;
	@Column(length = 10)
	private String duration;
	@ManyToOne
	@MapsId("trackId")
	@JoinColumn(name = "release_id", referencedColumnName = "release_id")
	@JoinColumn(name = "sequence_id", referencedColumnName = "sequence_id")
	private Track track;

	public SubTrack() {
		id = new SubTrackKey();
		
		extraArtists = new HashSet<>();
	}

	public SubTrack(Track track) {
		this();
		
		this.track = track;
		
		this.id.setReleaseId(track.getRelease().getId());
		this.id.setSequenceId(track.getSequence());
	}

	public SubTrackKey getId() {
		return id;
	}
	
	public short getSubTrackNumber() {
		return id.getSubTrackNumberId();
	}

	public String getTitle() {
		return title;
	}

	public String getPosition() {
		return position;
	}

	public Collection<ExtraArtist> getExtraArtists() {
		return extraArtists;
	}

	public String getDuration() {
		return duration;
	}
	
	public void setSubTrackNumber(short subTrackNumber) {
		this.id.setSubTrackNumberId(subTrackNumber);
	}

	public void setTitle(String name) {
		this.title = StringUtils.left(name, 512);
	}

	public void setPosition(String position) {
		this.position = position;
	}

	public void setExtraArtists(Collection<ExtraArtist> extraArtists) {
		this.extraArtists = new HashSet<>(extraArtists);
	}
	
	public void setDuration(String duration) {
		this.duration = duration;
	}

	/**
	 * Compute the amount of information this track carries
	 * @return A measure for the amount of information this track carries
	 */
	public int sizeOf() {
		return extraArtists.size();
	}

	@Override
	public String toString() {
		return "SubTrack [position=" + position + ", title=" + title + "]";
	}
}