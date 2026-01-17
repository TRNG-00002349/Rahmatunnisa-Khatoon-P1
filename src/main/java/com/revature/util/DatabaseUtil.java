package com.revature.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

public class DatabaseUtil {
    public static Connection getConnection() throws SQLException, Exception {

        Properties props = new Properties();
        props.load(DatabaseUtil.class.getClassLoader().getResourceAsStream("application.properties"));
        Connection conn = DriverManager.getConnection(
                props.getProperty("url"),
                props.getProperty("username"),
                props.getProperty("password"));

        if (props.getProperty("mode") == "create") {
            initializeData();
        }

        return conn;
    }

    public static void initializeData() throws SQLException, Exception {
        BufferedReader scriptReader = new BufferedReader(
                new InputStreamReader(
                        DatabaseUtil.class.getClassLoader().getResourceAsStream("schema.sql")));
        String script = scriptReader.lines().collect(Collectors.joining("\n"));

        String[] statements = script.split(";");

        for (String sqlString : statements) {
            sqlString.trim();

            Statement stmt = getConnection().createStatement();
            stmt.execute(sqlString);
        }
    }

}
