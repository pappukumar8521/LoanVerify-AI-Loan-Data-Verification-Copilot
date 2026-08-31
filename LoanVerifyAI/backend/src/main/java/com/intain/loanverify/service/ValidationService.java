package com.intain.loanverify.service;

import com.intain.loanverify.model.LoanRecord;
import com.intain.loanverify.repository.LoanRecordRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ValidationService {
    private final LoanRecordRepository repo;

    public ValidationService(LoanRecordRepository repo){ this.repo = repo; }

    public List<String> validate(LoanRecord l, Set<String> seenIds) {
        List<String> issues = new ArrayList<>();
        if (blank(l.getLoanId())) issues.add("Missing loan ID");
        if (l.getLoanId()!=null && seenIds.contains(l.getLoanId())) issues.add("Duplicate loan ID in uploaded file");
        if (l.getLoanId()!=null && repo.findByLoanId(l.getLoanId()).isPresent()) issues.add("Loan ID already exists");
        if (blank(l.getBorrowerName())) issues.add("Missing borrower name");
        if (l.getLoanAmount()==null) issues.add("Missing loan amount");
        else if (l.getLoanAmount().compareTo(BigDecimal.ZERO)<=0) issues.add("Loan amount must be greater than zero");
        if (l.getAnnualIncome()==null) issues.add("Missing annual income");
        else if (l.getAnnualIncome().compareTo(BigDecimal.ZERO)<0) issues.add("Annual income cannot be negative");
        if (l.getInterestRate()==null) issues.add("Missing interest rate");
        else if (l.getInterestRate().compareTo(BigDecimal.ZERO)<0 || l.getInterestRate().compareTo(new BigDecimal("40"))>0)
            issues.add("Interest rate must be between 0 and 40 percent");
        if (l.getLoanTermMonths()==null) issues.add("Missing loan term");
        else if (l.getLoanTermMonths()<=0 || l.getLoanTermMonths()>480) issues.add("Loan term must be between 1 and 480 months");
        if (l.getOriginationDate()==null) issues.add("Missing origination date");
        return issues;
    }

    public String join(List<String> issues){ return issues.stream().collect(Collectors.joining(" | ")); }
    private boolean blank(String s){ return s==null || s.trim().isEmpty(); }
}
