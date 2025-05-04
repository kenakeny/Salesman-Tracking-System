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

    public SalesRecord() {}

    public SalesRecord(LocalDate date, double amount, int salesmanID) {
       commission = new Commission (amount);
        this.date = date;
        this.amount = amount;
        this.salesmanID = salesmanID;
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

 public double calculateComission() {
 return 200.0; }
    @Override
    public String toString() { // get record details
        return "SalesRecord{" + "ID=" + recordID + ", date=" + date + ", amount=" + amount +
                ", salesmanID=" + salesmanID + "}";
    }
}
