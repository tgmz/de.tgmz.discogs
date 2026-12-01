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

import java.io.IOException;

import org.junit.AfterClass;
import org.junit.BeforeClass;

import de.tgmz.discogs.load.ArtistContentHandler;
import de.tgmz.discogs.load.DiscogsContentHandler;
import de.tgmz.discogs.load.LabelContentHandler;
import de.tgmz.discogs.load.MasterContentHandler;
import de.tgmz.discogs.load.ReleaseContentHandler;

public class DiscogsJakartaTest extends DiscogsTest {
	@BeforeClass
	public static void setupOnce() throws IOException {
		DiscogsTest.setupOnce();
		
		DiscogsContentHandler<?> dch;
		
		dch = new ArtistContentHandler();
		process("discogs_artists.xml", dch);
		
		dch = new LabelContentHandler();
		process("discogs_labels.xml", dch);
		
		dch = new MasterContentHandler();
		process("discogs_masters.xml", dch);
		
		dch = new ReleaseContentHandler();
		dch.setSaveThreshold(2);
		process("discogs_releases.xml", dch);

		// Force second load to check if updates work
		dch = new ReleaseContentHandler();
		process("discogs_releases.xml", dch);
	}
	
	@AfterClass
	public static void teardownOnce() throws IOException {
		DiscogsTest.teardownOnce();
	}
}
