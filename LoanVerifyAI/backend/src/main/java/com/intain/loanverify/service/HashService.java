package com.intain.loanverify.service;

import com.intain.loanverify.model.LoanRecord;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.stereotype.Service;

@Service
public class HashService {
    public String hash(LoanRecord l) {
        String canonical = String.join("|",
                safe(l.getLoanId()), safe(l.getBorrowerName()), safe(l.getLoanAmount()),
                safe(l.getAnnualIncome()), safe(l.getInterestRate()),
                safe(l.getLoanTermMonths()), safe(l.getOriginationDate()), safe(l.getStatus()));
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] out = md.digest(canonical.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : out) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash record", e);
        }
    }
    private String safe(Object o){ return o == null ? "" : o.toString(); }
}
