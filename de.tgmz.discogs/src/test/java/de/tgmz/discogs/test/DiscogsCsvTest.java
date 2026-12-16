/*********************************************************************
* Copyright (c) 02.02.2025 Thomas Zierer
*
* This program and the accompanying materials are made
* available under the terms of the Eclipse Public License 2.0
* which is available at https://www.eclipse.org/legal/epl-2.0/
*
* SPDX-License-Identifier: EPL-2.0
**********************************************************************/
package de.tgmz.discogs.test;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.util.concurrent.ForkJoinTask;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import de.tgmz.discogs.domain.Artist;
import de.tgmz.discogs.domain.Release;
import de.tgmz.discogs.load.Action;
import de.tgmz.discogs.load.ActionFactory;
import de.tgmz.discogs.load.ArtistContentHandler;
import de.tgmz.discogs.load.DiscogsContentHandler;
import de.tgmz.discogs.load.LabelContentHandler;
import de.tgmz.discogs.load.MasterContentHandler;
import de.tgmz.discogs.load.Mode;
import de.tgmz.discogs.load.ReleaseContentHandler;
import de.tgmz.discogs.load.persist.PersisterFactoryImpl;
import de.tgmz.discogs.load.persist.csv.Table;

public class DiscogsCsvTest extends DiscogsTest {
	@BeforeClass
	public static void setupOnce() throws IOException {
		DiscogsTest.setupOnce();
		
		init();
		
		ActionFactory af = ActionFactory.getInstance().forRoot(dataDir.toString()).forTables(Table.values());

		ForkJoinTask.invokeAll(af.create(Action.LOAD, Mode.SEQUENTIAL));
		ForkJoinTask.invokeAll(af.create(Action.DROP, Mode.SEQUENTIAL));
		ForkJoinTask.invokeAll(af.create(Action.LOAD_NO_PK, Mode.PARALLEL));
		ForkJoinTask.invokeAll(af.create(Action.PRIMARY_KEY));
		ForkJoinTask.invokeAll(af.create(Action.RECONCILE, Mode.DEPENDING));
		ForkJoinTask.invokeAll(af.create(Action.CONSTRAINT));
		ForkJoinTask.invokeAll(af.create(Action.INDEX));
		ForkJoinTask.invokeAll(af.create(Action.INDEX));	// Ensure a mistankenly recreation don't break the whole process
	}
	
	@AfterClass
	public static void teardownOnce() throws IOException {
		System.clearProperty("DISCOGS_CSV_TARGET");
		
		PersisterFactoryImpl.reload();		
		
		DiscogsContentHandler<Release> dch = new ReleaseContentHandler();
		
		dch.setSaveThreshold(Integer.MAX_VALUE);
		process("discogs_releases.xml", dch);
		DiscogsTest.teardownOnce();
	}
	
	@Test
	public void testMissingArtists() {
		assertEquals("Unknown Artist", em.find(Artist.class, 355).getName());
		assertEquals("No Artist", em.find(Artist.class, 118760).getName());
	}

	protected static void init() throws IOException {
		System.setProperty("DISCOGS_CSV_TARGET", dataDir.toString());
		
		DiscogsContentHandler<?> dch;
		
		dch = new ArtistContentHandler();
		process("discogs_artists.xml", dch);
		
		dch = new LabelContentHandler();
		process("discogs_labels.xml", dch);
		
		dch = new MasterContentHandler();
		process("discogs_masters.xml", dch);
		
		dch = new ReleaseContentHandler();
		process("discogs_releases.xml", dch);
	}
}
