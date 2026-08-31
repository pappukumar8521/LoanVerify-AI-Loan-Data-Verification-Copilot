package com.intain.loanverify.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_records")
public class LoanRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String loanId;

    private String borrowerName;
    private BigDecimal loanAmount;
    private BigDecimal annualIncome;
    private BigDecimal interestRate;
    private Integer loanTermMonths;
    private LocalDate originationDate;
    private String status;
    @Column(length = 4000)
    private String issues;
    @Column(length = 4000)
    private String normalizedData;
    @Column(length = 100)
    private String recordHash;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId(){ return id; }
    public String getLoanId(){ return loanId; }
    public void setLoanId(String v){ loanId=v; }
    public String getBorrowerName(){ return borrowerName; }
    public void setBorrowerName(String v){ borrowerName=v; }
    public BigDecimal getLoanAmount(){ return loanAmount; }
    public void setLoanAmount(BigDecimal v){ loanAmount=v; }
    public BigDecimal getAnnualIncome(){ return annualIncome; }
    public void setAnnualIncome(BigDecimal v){ annualIncome=v; }
    public BigDecimal getInterestRate(){ return interestRate; }
    public void setInterestRate(BigDecimal v){ interestRate=v; }
    public Integer getLoanTermMonths(){ return loanTermMonths; }
    public void setLoanTermMonths(Integer v){ loanTermMonths=v; }
    public LocalDate getOriginationDate(){ return originationDate; }
    public void setOriginationDate(LocalDate v){ originationDate=v; }
    public String getStatus(){ return status; }
    public void setStatus(String v){ status=v; }
    public String getIssues(){ return issues; }
    public void setIssues(String v){ issues=v; }
    public String getNormalizedData(){ return normalizedData; }
    public void setNormalizedData(String v){ normalizedData=v; }
    public String getRecordHash(){ return recordHash; }
    public void setRecordHash(String v){ recordHash=v; }
    public LocalDateTime getCreatedAt(){ return createdAt; }
    public void setCreatedAt(LocalDateTime v){ createdAt=v; }
    public LocalDateTime getUpdatedAt(){ return updatedAt; }
    public void setUpdatedAt(LocalDateTime v){ updatedAt=v; }
}
