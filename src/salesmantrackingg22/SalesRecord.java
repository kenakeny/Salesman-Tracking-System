/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package salesmantrackingg22;
import java.time.LocalDate;

/**
 *
 * @author user
 */
import java.time.LocalDate;

public class SalesRecord {
    private int recordID;
    private LocalDate date;
    private double amount;
    private Commission commission;
    private int salesmanID;
    private int destinationID;

    public SalesRecord() {}

    public SalesRecord(LocalDate date, double amount, int salesmanID) {
        this.date = date;
        this.amount = amount;
        this.salesmanID = salesmanID;
        this.commission = new Commission(calculateComission());
    }

    public int getRecordID() {
        return recordID;
    }

    public void setRecordID(int recordID) {
        this.recordID = recordID;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setCommission(Commission commission) {
        this.commission = commission;
    }

    public Commission getCommission() {
        return commission;
    }
        
    public int getSalesmanID() {
        return salesmanID;
    }

    public void setSalesmanID(int salesmanID) {
        this.salesmanID = salesmanID;
    }

    public int getDestinationID() {
        return destinationID;
    }

    public void setDestinationID(int destinationID) {
        this.destinationID = destinationID;
    }

    public final double calculateComission() {
        return CommissionCalculator.DEFAULT.baseCommission(amount);
    }

    @Override
    public String toString() { // get record details
        return "SalesRecord{" + "ID=" + recordID + ", date=" + date + ", amount=" + amount +
                ", salesmanID=" + salesmanID + "}";
    }
}
