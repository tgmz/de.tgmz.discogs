/*********************************************************************
* Copyright (c) 21.04.2026 Thomas Zierer
*
* This program and the accompanying materials are made
* available under the terms of the Eclipse Public License 2.0
* which is available at https://www.eclipse.org/legal/epl-2.0/
*
* SPDX-License-Identifier: EPL-2.0
**********************************************************************/
package de.tgmz.discogs.load.persist.csv;

import java.util.function.Predicate;

import de.tgmz.discogs.domain.Artist;
import de.tgmz.discogs.domain.Master;

public class MasterCsvPersister extends AbstractCsvPersister<Master> {
	public MasterCsvPersister(Predicate<Master> filter, int threshold) {
		super(filter
			, threshold
			, Table.Master
			, Table.Master_Artist
			, Table.Master_genres, Table.Master_styles
			, Table.artist_master_all.useCache(500_000));
	}

	@Override
	public int save(Master m) {
		if (!getFilter().test(m)) {
			return 0;
		}
		
		pm.get(Table.Master).printRecord(
			m.getDataQuality().ordinal()
			, m.getId()
			, m.getPublished()
			, m.getAlbumArtist()
			, m.getTitle()
		);
		
		for (Artist a : m.getArtists()) {
			pm.get(Table.Master_Artist).printRecord(
				m.getId()
				, a.getId()
			);
			
			pm.get(Table.artist_master_all).printRecordUsingCache(
					a.getId()
					, a.getName()
			);
		}
		
		for (String g : m.getGenres()) {
			pm.get(Table.Master_genres).printRecord(
				m.getId()
				, g
			);
		}

		for (String s : m.getStyles()) {
			pm.get(Table.Master_styles).printRecord(
				m.getId()
				, s
			);
		}
		
		return 1;
	}
}
