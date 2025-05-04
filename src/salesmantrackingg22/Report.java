/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package salesmantrackingg22;

/**
 *
 * @author user
 */
import java.time.LocalDate;

public class Report {
    private int reportID;
    private LocalDate date;
    private double totalSales;
    private double totalCommission;
    private String reportType;


    public Report(int reportID, LocalDate date, double totalSales, double totalCommission, String reportType ) {
        this.reportID = reportID;
        this.date = LocalDate.now();
        this.totalSales = totalSales;
        this.totalCommission = totalCommission;
        this.reportType = reportType;
    }

    // Getters & Setters
    public int getReportID() { return reportID; }
    public void setReportID(int reportID) { this.reportID = reportID; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public double getTotalSales() { return totalSales; }
    public void setTotalSales(double totalSales) { this.totalSales = totalSales; }

    public double getTotalCommission() { return totalCommission; }
    public void setTotalCommission(double totalCommission) { this.totalCommission = totalCommission; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    @Override
    public String toString() {
        return "Report{" + "ID=" + reportID + ", date=" + date + ", totalSales=" + totalSales +
               ", totalCommission=" + totalCommission + ", type='" + reportType ;
    }
}
