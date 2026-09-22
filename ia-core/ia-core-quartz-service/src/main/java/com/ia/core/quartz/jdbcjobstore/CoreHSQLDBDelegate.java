package com.ia.core.quartz.jdbcjobstore;

import org.quartz.impl.jdbcjobstore.HSQLDBDelegate;
import org.quartz.impl.jdbcjobstore.StdJDBCDelegate;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.lang.reflect.Method;
import java.sql.Blob;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * Custom HSQLDBDelegate to fix BLOB_DATA column not found issue.
 * <p>
 * This addresses the issue where HSQLDBDelegate.getObjectFromBlob() fails
 * to find the BLOB_DATA column when reading triggers from QRTZ_BLOB_TRIGGERS table.
 * The fix uses getBlob() with case-insensitive column name matching which is more robust for HSQLDB.
 *
 * @see <a href="https://github.com/quartz-scheduler/quartz/pull/1435">Quartz PR #1435</a>
 * @author Israel Araújo
 * @since 1.0.0
 */
public class CoreHSQLDBDelegate extends HSQLDBDelegate {

    /**
     * Creates a new CoreHSQLDBDelegate.
     */
    public CoreHSQLDBDelegate() {
        super();
    }

    /**
     * Override getObjectFromBlob to handle HSQLDB BLOB column properly.
     * <p>
     * The standard HSQLDBDelegate uses rs.getBinaryStream(colName) which fails
     * when the column name in the ResultSet doesn't match "BLOB_DATA" exactly.
     * This override uses getBlob() with case-insensitive column name matching.
     *
     * @param rs ResultSet
     * @param colName column name
     * @return deserialized object
     * @throws SQLException if database access error occurs
     */
    @Override
    protected Object getObjectFromBlob(ResultSet rs, String colName) throws SQLException, ClassNotFoundException, IOException {
        // Try to find the blob column case-insensitively
        Blob blob = findBlobColumn(rs, colName);
        if (blob != null) {
            try (InputStream is = blob.getBinaryStream()) {
                // Check if stream has data
                if (is != null && is.available() > 0) {
                    return deserializeBlob(is);
                }
            }
        }
        // If blob not found or empty, return null
        return null;
    }

    /**
     * Find blob column in ResultSet case-insensitively.
     * HSQLDB may return column names with different casing.
     */
    private Blob findBlobColumn(ResultSet rs, String colName) throws SQLException {
        // First try exact match
        try {
            Blob blob = rs.getBlob(colName);
            if (blob != null && blob.length() > 0) {
                return blob;
            }
        } catch (SQLException ignored) {
            // Column not found with exact name, try case-insensitive
        }

        // Try case-insensitive match using ResultSetMetaData
        try {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                String columnName = metaData.getColumnName(i);
                if (columnName.equalsIgnoreCase(colName)) {
                    Blob blob = rs.getBlob(i);
                    if (blob != null && blob.length() > 0) {
                        return blob;
                    }
                }
            }
        } catch (SQLException ignored) {
            // Metadata not available, try common variations
        }

        // Try common variations for HSQLDB
        String[] variations = {
            colName.toUpperCase(),
            colName.toLowerCase(),
            "blob_data",
            "BLOB_DATA",
            "Blob_Data",
            "blobdata",
            "BLOBDATA"
        };

        for (String variation : variations) {
            try {
                Blob blob = rs.getBlob(variation);
                if (blob != null && blob.length() > 0) {
                    return blob;
                }
            } catch (SQLException ignored) {
                // Try next variation
            }
        }

        return null;
    }

    /**
     * Deserialize object from InputStream.
     * Uses the same logic as StdJDBCDelegate.deserialize().
     */
    private Object deserializeBlob(InputStream is) throws IOException, ClassNotFoundException, SQLException {
        try (ObjectInputStream ois = new ObjectInputStream(is)) {
            return ois.readObject();
        } catch (Exception e) {
            throw new SQLException("Failed to deserialize blob", e);
        }
    }
}