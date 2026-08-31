package com.intain.loanverify.controller;

import com.intain.loanverify.model.*;
import com.intain.loanverify.repository.*;
import com.intain.loanverify.service.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api")
public class LoanController {
    private final LoanRecordRepository loans;
    private final AuditLogRepository audits;
    private final LoanService service;
    private final AiExplanationService ai;

    public LoanController(LoanRecordRepository loans, AuditLogRepository audits, LoanService service, AiExplanationService ai){
        this.loans=loans;this.audits=audits;this.service=service;this.ai=ai;
    }

    @GetMapping("/health")
    public Map<String,String> health(){return Map.of("status","UP","service","LoanVerify AI");}

    @PostMapping("/loans/import")
    public Map<String,Object> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if(file.isEmpty()) throw new IllegalArgumentException("CSV file is empty");
        int count=service.importCsv(file);
        return Map.of("imported",count,"message","Loan data imported and validated");
    }

    @GetMapping("/loans")
    public List<LoanRecord> loans(){return loans.findAllByOrderByUpdatedAtDesc();}

    @GetMapping("/loans/{id}")
    public LoanRecord loan(@PathVariable Long id){return loans.findById(id).orElseThrow();}

    @PostMapping("/loans/{id}/resolve")
    public LoanRecord resolve(@PathVariable Long id,@RequestBody Map<String,Object> body){return service.resolve(id,body);}

    @PostMapping("/loans/{id}/ai-explanation")
    public Map<String,String> explain(@PathVariable Long id){
        LoanRecord l=loans.findById(id).orElseThrow();
        return Map.of("explanation",ai.explain(l));
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> auditLogs(){return audits.findAllByOrderByTimestampDesc();}

    @GetMapping("/dashboard")
    public Map<String,Object> dashboard(){
        List<LoanRecord> all=loans.findAll();
        long verified=all.stream().filter(l->"VERIFIED".equals(l.getStatus())).count();
        long exceptions=all.stream().filter(l->"EXCEPTION".equals(l.getStatus())).count();
        return Map.of("total",all.size(),"verified",verified,"exceptions",exceptions,
                "critical",all.stream().filter(l->l.getIssues()!=null && l.getIssues().contains("Missing")).count());
    }
}
