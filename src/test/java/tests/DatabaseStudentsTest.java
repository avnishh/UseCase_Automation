package tests;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.Assert;
import utils.DbUtils;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseStudentsTest {
    private DbUtils db;

    @BeforeClass
    public void setup() {
        String url = System.getProperty("db.url");
        String user = System.getProperty("db.user", "");
        String pass = System.getProperty("db.password", "");
        if (url == null || url.isEmpty()) {
            // default to in-memory H2
            url = "jdbc:h2:mem:students;DB_CLOSE_DELAY=-1";
            user = "sa"; pass = "";
        }
        db = new DbUtils(url, user, pass);
    }

    @Test
    public void testCreateInsertAndValidate() throws SQLException {
        // Create table (if not exists)
        db.execute("CREATE TABLE IF NOT EXISTS Students (ID INT PRIMARY KEY, Name VARCHAR(255), Score INT, Address VARCHAR(255))");

        // Clear any existing rows to have a deterministic state
        db.execute("DELETE FROM Students");

        // Insert the rows specified by the user
        db.executeUpdate("INSERT INTO Students (ID, Name, Score, Address) VALUES(?, ?, ?, ?)", 1, "John Doe", 85, "New York");
        db.executeUpdate("INSERT INTO Students (ID, Name, Score, Address) VALUES(?, ?, ?, ?)", 2, "Jane Smith", 92, "Los Angeles");
        db.executeUpdate("INSERT INTO Students (ID, Name, Score, Address) VALUES(?, ?, ?, ?)", 3, "Mike Johnson", 78, "Chicago");

        // Step 4: Fetch rows and validate all columns
        List<String[]> rows = db.query("SELECT ID, Name, Score, Address FROM Students ORDER BY ID");

        // Prepare expected data
        List<String[]> expected = new ArrayList<>();
        expected.add(new String[]{"1", "John Doe", "85", "New York"});
        expected.add(new String[]{"2", "Jane Smith", "92", "Los Angeles"});
        expected.add(new String[]{"3", "Mike Johnson", "78", "Chicago"});

        // Validate row count
        Assert.assertEquals(rows.size(), expected.size(), "Number of rows returned does not match expected");

        // Validate each column for every row
        for (int i = 0; i < expected.size(); i++) {
            String[] exp = expected.get(i);
            String[] actual = rows.get(i);
            // Defensive: ensure actual has at least 4 columns
            Assert.assertTrue(actual.length >= 4, "Returned row does not have expected number of columns: rowIndex=" + i);
            Assert.assertEquals(actual[0].trim(), exp[0], "ID mismatch at row " + (i + 1));
            Assert.assertEquals(actual[1].trim(), exp[1], "Name mismatch at row " + (i + 1));
            Assert.assertEquals(actual[2].trim(), exp[2], "Score mismatch at row " + (i + 1));
            Assert.assertEquals(actual[3].trim(), exp[3], "Address mismatch at row " + (i + 1));
        }
    }

    @AfterClass
    public void teardown() throws SQLException {
        // drop table for cleanup
        db.execute("DROP TABLE IF EXISTS Students");
    }
}