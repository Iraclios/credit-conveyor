package org.example.deal.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.deal.dto.CreditDto;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.StatementStatusHistoryDto;
import org.example.deal.exception.OfferAlreadySelectedException;
import org.example.deal.exception.StatementNotFoundException;
import org.example.deal.jpa.Credit;
import org.example.deal.jpa.Statement;
import org.example.deal.mapper.DealMapper;
import org.example.deal.model.ApplicationStatus;
import org.example.deal.model.ChangeType;
import org.example.deal.jpa.StatementRepository;
import org.example.deal.jpa.CreditRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class StatementUpdater {

    private final StatementRepository statementRepository;
    private final CreditRepository creditRepository;
    private final DealMapper mapper;

    @Transactional
    public Statement approve(LoanOfferDto offer) {
        Statement statement = findStatementForUpdate(offer.statementId());
        if (statement.getStatus() != ApplicationStatus.PREAPPROVAL) {
            throw new OfferAlreadySelectedException(statement.getId(), statement.getStatus());
        }
        statement.setAppliedOffer(offer);
        changeStatus(statement, ApplicationStatus.APPROVED, ChangeType.MANUAL);
        Statement saved = statementRepository.save(statement);
        log.info("Statement {} approved, offer applied", saved.getId());
        return saved;
    }

    @Transactional
    public void completeWithCredit(UUID statementId, CreditDto creditDto) {
        Statement statement = findStatementForUpdate(statementId);
        if (statement.getStatus() != ApplicationStatus.APPROVED) {
            throw new OfferAlreadySelectedException(statement.getId(), statement.getStatus());
        }
        Credit credit = creditRepository.save(mapper.toCredit(creditDto));
        log.info("Credit saved: id={}", credit.getId());

        statement.setCredit(credit);
        changeStatus(statement, ApplicationStatus.CC_APPROVED, ChangeType.AUTOMATIC);
        Statement saved = statementRepository.save(statement);
        log.info("Statement {} moved to CC_APPROVED", saved.getId());
    }

    private Statement findStatement(UUID id) {
        return statementRepository.findById(id)
                .orElseThrow(() -> new StatementNotFoundException(id));
    @Transactional
    public void revertToPreapproval(UUID statementId) {
        Statement statement = findStatementForUpdate(statementId);
        if (statement.getStatus() != ApplicationStatus.APPROVED) {
            log.warn("Statement {} is {}, revert skipped", statementId, statement.getStatus());
            return;
        }
        statement.setAppliedOffer(null);
        changeStatus(statement, ApplicationStatus.PREAPPROVAL, ChangeType.AUTOMATIC);
        statementRepository.save(statement);
        log.info("Statement {} reverted to PREAPPROVAL", statementId);
    }

    private Statement findStatementForUpdate(UUID id) {
        return statementRepository.findWithLockingById(id).orElseThrow(() -> new StatementNotFoundException(id));
    }

    private void changeStatus(Statement statement, ApplicationStatus status, ChangeType changeType) {
        statement.setStatus(status);
        List<StatementStatusHistoryDto> history = new ArrayList<>(statement.getStatusHistory());
        history.add(new StatementStatusHistoryDto(
                status,
                LocalDateTime.now(),
                changeType));
        statement.setStatusHistory(history);
    }
}

