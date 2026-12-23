package ua.edu.sumdu.personnel.dao;

/**
 * Address of the database.
 *
 * @param host     server name
 * @param port     server port
 * @param database database name
 */
public record ConnectionSettings(String host, int port, String database) {

    /**
     * @return address in the form expected by JDBC
     */
    public String toUrl() {
        return "jdbc:postgresql://" + host + ":" + port + "/" + database;
    }
}
