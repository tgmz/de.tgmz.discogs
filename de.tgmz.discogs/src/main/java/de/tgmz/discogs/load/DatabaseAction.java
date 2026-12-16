/*********************************************************************
* Copyright (c) 24.05.2026 Thomas Zierer
*
* This program and the accompanying materials are made
* available under the terms of the Eclipse Public License 2.0
* which is available at https://www.eclipse.org/legal/epl-2.0/
*
* SPDX-License-Identifier: EPL-2.0
**********************************************************************/
package de.tgmz.discogs.load;

import java.sql.BatchUpdateException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RecursiveAction;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.tgmz.discogs.load.persist.csv.ITable;
import de.tgmz.discogs.logging.LogUtil;

public class DatabaseAction extends RecursiveAction {
	private static final long serialVersionUID = -3804048897401974703L;
	private static final Logger LOG = LoggerFactory.getLogger(DatabaseAction.class);
	private transient ITable table;
	private transient String tableLog;
	private List<String> sqls;
	private List<RecursiveAction> predecessors;

	public DatabaseAction(ITable table, List<String> sqls) {
		super();
		
		this.table = table;
		this.sqls = sqls;
		
		tableLog = table != null ? table.toString() : "unspecified"; 
		
		predecessors = new LinkedList<>();
	}
	public List<String> getSqls() {
		return sqls;
	}
	
	@Override
	public void compute() {
		await();
		
		long start = System.currentTimeMillis();
		int affected = 0;
		
		try (Connection conn = DriverManager
				.getConnection(System.getProperty("jakarta.persistence.jdbc.url")
						, System.getProperty("jakarta.persistence.jdbc.user")
						, System.getProperty("jakarta.persistence.jdbc.password"));
				Statement stmt = conn.createStatement()) {
			LOG.info("Processing <{}>", tableLog);

			affected = executeBatch(conn);
		} catch (SQLException e) {
			LOG.error("{}: Execution failed: {}", tableLog, e.getMessage());
		}
		
		if (LOG.isInfoEnabled()) {
			LOG.info("<{}> processed{} in {}"
					, tableLog
					, affected > 0 ? String.format(" (%,d rows affected)", affected) : ""
					, LogUtil.formatDuration(start));
		}
	}
	
	protected void await() {
		// Wait for predecessors to finish
		try {
			for (RecursiveAction ra : predecessors) {
				LOG.debug("{}: Await {} ({})", tableLog, ra, ra.state());
			
				ra.get();
			}
		} catch (InterruptedException | ExecutionException e) {
			LOG.error("Predecessor failed", e);
			
			Thread.currentThread().interrupt();
		}
	}

	public List<RecursiveAction> getPredecessors() {
		return predecessors;
	}

	public ITable getTable() {
		return table;
	}
	
	private int executeBatch(Connection conn) throws SQLException {
		List<String> sql0 = new LinkedList<>(sqls);
		int succeeded = sql0.size();

		int affected = 0;
		
		while (!sql0.isEmpty()) {
			try (Statement stmt = conn.createStatement()) {
				for (String sql : sqls) {
					LOG.info("+-> {}", sql);

					stmt.addBatch(sql);
				}
		
				affected += IntStream.of(stmt.executeBatch()).sum();
			} catch (BatchUpdateException e) {
				LOG.warn("Batch failed with message {}", e.getMessage());
				
				succeeded = e.getUpdateCounts().length;
				
				for (int i = 0; i < succeeded; ++i) {
					LOG.warn("Batch {} entry resulted in {}", i, e.getUpdateCounts()[i]);
				}
			}
			
			sql0 = sql0.subList(succeeded, sql0.size());
		}
			
		return affected;
	}
	
	@Override
	public String toString() {
		return "DatabaseAction [table=" + table + "]";
	}
}
