package com.poc.taskpoc.dto;

public class InvestmentRequest {
    private String investorName;
    private String investorEmail;
    private String companyName;
    private Double investmentAmount;
    private String nationalId;
    private String taxId;

    public String getInvestorName() {
        return investorName;
    }

    public void setInvestorName(String investorName) {
        this.investorName = investorName;
    }

    public String getInvestorEmail() {
        return investorEmail;
    }

    public void setInvestorEmail(String investorEmail) {
        this.investorEmail = investorEmail;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public Double getInvestmentAmount() {
        return investmentAmount;
    }

    public void setInvestmentAmount(Double investmentAmount) {
        this.investmentAmount = investmentAmount;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public String getTaxId() {
        return taxId;
    }

    public void setTaxId(String taxId) {
        this.taxId = taxId;
    }

    private String slaDuration;

    public String getSlaDuration() {
        return slaDuration;
    }

    public void setSlaDuration(String slaDuration) {
        this.slaDuration = slaDuration;
    }
}
