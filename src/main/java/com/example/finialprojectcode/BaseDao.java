package com.example.finialprojectcode;

import java.sql.Connection;

// Parent of all DAO classes.
// DAO = Data Access Object: a class that talks to ONE table of the database.
// Only the DAO classes write SQL. No other class writes SQL.
public abstract class BaseDao {

    // protected: only the child DAO classes can use it
    protected Connection getConnection() throws DatabaseException {
        return DatabaseManager.getConnection();
    }
}