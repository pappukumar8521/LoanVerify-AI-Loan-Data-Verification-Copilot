package com.intain.loanverify.repository;

import com.intain.loanverify.model.LoanRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface LoanRecordRepository extends JpaRepository<LoanRecord, Long> {
    Optional<LoanRecord> findByLoanId(String loanId);
    List<LoanRecord> findAllByOrderByUpdatedAtDesc();
}
