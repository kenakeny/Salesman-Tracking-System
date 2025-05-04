        /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package salesmantrackingg22;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import salesmantrackingg22.DBConnection;
import java.sql.*;
import salesmantrackingg22.Salesman;
/**
 *
 * @author user
 */
public class Destination {
    private int destinationID;
    private String location;

    public Destination() {}

    public Destination(int destinationID, String location) {
        this.destinationID = destinationID;
        this.location = location;
    }

    public int getDestinationID() { return destinationID; }
    public void setDestinationID(int destinationID) { this.destinationID = destinationID; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    
    
    @Override
    public String toString() {
        return "Destination{" + "ID=" + destinationID + ", location='" + location + "'}";
    }
    
};
