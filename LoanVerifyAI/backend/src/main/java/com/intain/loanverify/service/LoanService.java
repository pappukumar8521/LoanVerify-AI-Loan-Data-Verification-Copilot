package com.intain.loanverify.service;

import com.intain.loanverify.model.*;
import com.intain.loanverify.repository.*;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

@Service
public class LoanService {
    private final LoanRecordRepository loanRepo;
    private final AuditLogRepository auditRepo;
    private final ValidationService validation;
    private final HashService hashService;

    public LoanService(LoanRecordRepository loanRepo, AuditLogRepository auditRepo,
                       ValidationService validation, HashService hashService) {
        this.loanRepo=loanRepo; this.auditRepo=auditRepo; this.validation=validation; this.hashService=hashService;
    }

    public int importCsv(MultipartFile file) throws IOException {
        int count=0;
        Set<String> seen = new HashSet<>();
        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setTrim(true).build().parse(reader)) {
            for (CSVRecord row : parser) {
                LoanRecord l = new LoanRecord();
                l.setLoanId(value(row,"loan_id","loanid","id"));
                l.setBorrowerName(value(row,"borrower_name","borrower","name"));
                l.setLoanAmount(decimal(row,"loan_amount","amount"));
                l.setAnnualIncome(decimal(row,"annual_income","income"));
                l.setInterestRate(decimal(row,"interest_rate","rate"));
                l.setLoanTermMonths(integer(row,"loan_term_months","loan_term","term_months"));
                l.setOriginationDate(date(row,"origination_date","originationdate","date"));
                List<String> issues = validation.validate(l, seen);
                seen.add(l.getLoanId());
                l.setIssues(validation.join(issues));
                l.setStatus(issues.isEmpty() ? "VERIFIED" : "EXCEPTION");
                l.setNormalizedData(toNormalizedJson(l));
                l.setCreatedAt(LocalDateTime.now());
                l.setUpdatedAt(LocalDateTime.now());
                l.setRecordHash(hashService.hash(l));
                loanRepo.save(l);
                if (!issues.isEmpty()) audit(l.getLoanId(),"INGEST_EXCEPTION","validation",null,l.getIssues(),"SYSTEM");
                else audit(l.getLoanId(),"INGEST_VERIFIED","record",null,"Record passed validation","SYSTEM");
                count++;
            }
        }
        return count;
    }

    public LoanRecord resolve(Long id, Map<String,Object> body) {
        LoanRecord l = loanRepo.findById(id).orElseThrow();
        String oldIssues = l.getIssues();
        Map<String,String> fields = Map.of(
                "borrowerName","borrowerName","loanAmount","loanAmount","annualIncome","annualIncome",
                "interestRate","interestRate","loanTermMonths","loanTermMonths","originationDate","originationDate"
        );
        for (String key: fields.keySet()) {
            if (body.containsKey(key)) updateField(l,key,body.get(key));
        }
        String newStatus = "VERIFIED";
        l.setIssues("");
        l.setStatus(newStatus);
        l.setUpdatedAt(LocalDateTime.now());
        l.setNormalizedData(toNormalizedJson(l));
        l.setRecordHash(hashService.hash(l));
        loanRepo.save(l);
        audit(l.getLoanId(),"RESOLVED","record",oldIssues,"Resolved by reviewer","REVIEWER");
        return l;
    }

    private void updateField(LoanRecord l,String key,Object v) {
        if(v==null) return;
        switch(key) {
            case "borrowerName" -> { audit(l.getLoanId(),"FIELD_UPDATE",key,l.getBorrowerName(),v.toString(),"REVIEWER"); l.setBorrowerName(v.toString()); }
            case "loanAmount" -> { audit(l.getLoanId(),"FIELD_UPDATE",key,str(l.getLoanAmount()),v.toString(),"REVIEWER"); l.setLoanAmount(new BigDecimal(v.toString())); }
            case "annualIncome" -> { audit(l.getLoanId(),"FIELD_UPDATE",key,str(l.getAnnualIncome()),v.toString(),"REVIEWER"); l.setAnnualIncome(new BigDecimal(v.toString())); }
            case "interestRate" -> { audit(l.getLoanId(),"FIELD_UPDATE",key,str(l.getInterestRate()),v.toString(),"REVIEWER"); l.setInterestRate(new BigDecimal(v.toString())); }
            case "loanTermMonths" -> { audit(l.getLoanId(),"FIELD_UPDATE",key,str(l.getLoanTermMonths()),v.toString(),"REVIEWER"); l.setLoanTermMonths(Integer.valueOf(v.toString())); }
            case "originationDate" -> { audit(l.getLoanId(),"FIELD_UPDATE",key,str(l.getOriginationDate()),v.toString(),"REVIEWER"); l.setOriginationDate(LocalDate.parse(v.toString())); }
        }
    }

    private void audit(String loanId,String action,String field,String oldV,String newV,String actor) {
        AuditLog a=new AuditLog(); a.setLoanId(loanId); a.setAction(action); a.setFieldName(field);
        a.setOldValue(oldV); a.setNewValue(newV); a.setActor(actor); a.setTimestamp(LocalDateTime.now()); auditRepo.save(a);
    }

    private String toNormalizedJson(LoanRecord l) {
        return "{\"loanId\":\""+esc(l.getLoanId())+"\",\"borrowerName\":\""+esc(l.getBorrowerName())
                +"\",\"loanAmount\":\""+str(l.getLoanAmount())+"\",\"annualIncome\":\""+str(l.getAnnualIncome())
                +"\",\"interestRate\":\""+str(l.getInterestRate())+"\",\"loanTermMonths\":\""+str(l.getLoanTermMonths())
                +"\",\"originationDate\":\""+str(l.getOriginationDate())+"\"}";
    }
    private String value(CSVRecord r,String... keys){ for(String k:keys) if(r.isMapped(k)) {String v=r.get(k); return v==null||v.isBlank()?null:v.trim();} return null; }
    private BigDecimal decimal(CSVRecord r,String... keys){String v=value(r,keys); try{return v==null?null:new BigDecimal(v.replace(",",""));}catch(Exception e){return null;}}
    private Integer integer(CSVRecord r,String... keys){String v=value(r,keys); try{return v==null?null:Integer.valueOf(v);}catch(Exception e){return null;}}
    private LocalDate date(CSVRecord r,String... keys){String v=value(r,keys); try{return v==null?null:LocalDate.parse(v);}catch(Exception e){return null;}}
    private String str(Object o){return o==null?null:o.toString();}
    private String esc(String s){return s==null?"":s.replace("\"","\\\"");}
}
