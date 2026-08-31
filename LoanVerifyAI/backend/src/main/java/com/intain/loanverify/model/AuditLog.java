package com.intain.loanverify.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String loanId;
    private String action;
    private String fieldName;
    @Column(length = 2000)
    private String oldValue;
    @Column(length = 2000)
    private String newValue;
    private String actor;
    private LocalDateTime timestamp;

    public Long getId(){return id;}
    public String getLoanId(){return loanId;}
    public void setLoanId(String v){loanId=v;}
    public String getAction(){return action;}
    public void setAction(String v){action=v;}
    public String getFieldName(){return fieldName;}
    public void setFieldName(String v){fieldName=v;}
    public String getOldValue(){return oldValue;}
    public void setOldValue(String v){oldValue=v;}
    public String getNewValue(){return newValue;}
    public void setNewValue(String v){newValue=v;}
    public String getActor(){return actor;}
    public void setActor(String v){actor=v;}
    public LocalDateTime getTimestamp(){return timestamp;}
    public void setTimestamp(LocalDateTime v){timestamp=v;}
}
