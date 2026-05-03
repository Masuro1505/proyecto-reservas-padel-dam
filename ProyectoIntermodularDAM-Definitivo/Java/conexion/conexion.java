package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.util.Properties;

public class conexion {

    public static Connection getConnection() throws SQLException {

        try {
            Properties props = new Properties();
            props.load(new FileInputStream("./db.properties"));
                    
            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String password = props.getProperty("db.password");
                    
            return DriverManager.getConnection(url, user, password);

        } catch (Exception e) {
            throw new SQLException("Error cargando configuración de BD", e);
        }
    }
}