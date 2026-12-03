package org.example.deal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.example.deal.dto.CreditDto;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.StatementStatusHistoryDto;
import org.example.deal.exception.StatementNotFoundException;
import org.example.deal.jpa.Credit;
import org.example.deal.jpa.CreditRepository;
import org.example.deal.jpa.Statement;
import org.example.deal.jpa.StatementRepository;
import org.example.deal.mapper.DealMapper;
import org.example.deal.model.ApplicationStatus;
import org.example.deal.model.ChangeType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatementUpdaterTest {

    @Mock
    private StatementRepository statementRepository;

    @Mock
    private CreditRepository creditRepository;

    @Mock
    private DealMapper mapper;

    @InjectMocks
    private StatementUpdater updater;

    private Statement newStatement(UUID id) {
        List<StatementStatusHistoryDto> history = new ArrayList<>();
        history.add(new StatementStatusHistoryDto(
                ApplicationStatus.PREAPPROVAL, LocalDateTime.now(), ChangeType.AUTOMATIC));
        return Statement.builder()
                .id(id)
                .status(ApplicationStatus.PREAPPROVAL)
                .statusHistory(history)
                .build();
    }

    private CreditDto emptyCredit() {
        return new CreditDto(null, null, null, null, null, null, null, null);
    }

    private LoanOfferDto offerWithId(UUID id) {
        return new LoanOfferDto(id, null, null, null, null, null, null, null);
    }

    @Test
    void approve_existingStatement_setsApprovedStatusManualHistoryAndAppliedOffer() {
        UUID id = UUID.randomUUID();
        Statement statement = newStatement(id);
        LoanOfferDto offer = offerWithId(id);
        when(statementRepository.findWithLockingById(id)).thenReturn(Optional.of(statement));
        when(statementRepository.save(any(Statement.class))).thenAnswer(returnsFirstArg());

        Statement result = updater.approve(offer);

        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(result.getAppliedOffer()).isSameAs(offer);
        assertThat(result.getStatusHistory()).hasSize(2);
        StatementStatusHistoryDto last = result.getStatusHistory().get(1);
        assertThat(last.status()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(last.changeType()).isEqualTo(ChangeType.MANUAL);
    }

    @Test
    void approve_statementNotFound_throwsStatementNotFoundException() {
        UUID id = UUID.randomUUID();
        LoanOfferDto offer = offerWithId(id);
        when(statementRepository.findWithLockingById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updater.approve(offer))
                .isInstanceOf(StatementNotFoundException.class)
                .hasMessageContaining(id.toString());
        verify(statementRepository, never()).save(any(Statement.class));
    }

    @Test
    void completeWithCredit_statementNotFound_throwsStatementNotFoundException() {
        UUID id = UUID.randomUUID();
        Statement statement = newStatement(id);
        statement.setStatus(ApplicationStatus.APPROVED);
        CreditDto dto = emptyCredit();
        Credit credit = Credit.builder().build();
        Credit savedCredit = Credit.builder().id(UUID.randomUUID()).build();
        when(statementRepository.findWithLockingById(id)).thenReturn(Optional.of(statement));
        when(mapper.toCredit(dto)).thenReturn(credit);
        when(creditRepository.save(credit)).thenReturn(savedCredit);
        when(statementRepository.save(any(Statement.class))).thenAnswer(returnsFirstArg());

        updater.completeWithCredit(id, dto);

        assertThat(statement.getCredit()).isSameAs(savedCredit);
        assertThat(statement.getStatus()).isEqualTo(ApplicationStatus.CC_APPROVED);
        assertThat(statement.getStatusHistory()).hasSize(2);
        StatementStatusHistoryDto last = statement.getStatusHistory().get(1);
        assertThat(last.status()).isEqualTo(ApplicationStatus.CC_APPROVED);
        assertThat(last.changeType()).isEqualTo(ChangeType.AUTOMATIC);
        verify(statementRepository).save(statement);
    }

    @Test
    void completeWithCredit_throwsWhenStatementNotFound() {
        UUID id = UUID.randomUUID();
        when(statementRepository.findWithLockingById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updater.completeWithCredit(id, emptyCredit()))
                .isInstanceOf(StatementNotFoundException.class);
        verify(creditRepository, never()).save(any(Credit.class));
    }
}
