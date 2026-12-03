package org.example.deal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.example.deal.client.CalculatorClient;
import org.example.deal.dto.CreditDto;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.dto.ScoringDataDto;
import org.example.deal.exception.CalculatorRejectedException;
import org.example.deal.exception.CalculatorUnavailableException;
import org.example.deal.jpa.Client;
import org.example.deal.jpa.Statement;
import org.example.deal.mapper.DealMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DealServiceTest {

    @Mock
    private StatementCreator statementCreator;

    @Mock
    private StatementUpdater statementUpdater;

    @Mock
    private CalculatorClient calculatorClient;

    @Mock
    private DealMapper mapper;

    @InjectMocks
    private DealService dealService;

    private LoanOfferDto offerWithRate(String rate) {
        return new LoanOfferDto(UUID.randomUUID(), null, null, null, null, new BigDecimal(rate), null, null);
    }

    private LoanOfferDto offerWithId(UUID id) {
        return new LoanOfferDto(id, null, null, null, null, null, null, null);
    }

    private LoanStatementRequestDto emptyRequest() {
        return new LoanStatementRequestDto(null, null, null, null, null, null, null, null, null);
    }

    private ScoringDataDto emptyScoring() {
        return new ScoringDataDto(null, null, null, null, null, null, null, null, null, null);
    }

    private CreditDto emptyCredit() {
        return new CreditDto(null, null, null, null, null, null, null, null);
    }

    @Test
    void createStatement_calculatorReturnsOffers_replacesStatementId() {
        UUID statementId = UUID.randomUUID();
        LoanStatementRequestDto request =
                new LoanStatementRequestDto(new BigDecimal("100000"), 12, null, null, null, null, null, null, null);
        Statement statement = Statement.builder().id(statementId).build();
        when(statementCreator.create(request)).thenReturn(statement);
        when(calculatorClient.getOffers(request))
                .thenReturn(
                        List.of(offerWithRate("15"), offerWithRate("14"), offerWithRate("13"), offerWithRate("12")));

        List<LoanOfferDto> result = dealService.createStatement(request);

        assertThat(result).hasSize(4);
        assertThat(result).allSatisfy(o -> assertThat(o.statementId()).isEqualTo(statementId));
        assertThat(result).extracting(o -> o.rate().intValue()).containsExactly(15, 14, 13, 12);
    }

    @Test
    void createStatement_calculatorReturnsNoOffers_throwsCalculatorUnavailableException() {
        LoanStatementRequestDto request = emptyRequest();
        when(statementCreator.create(request))
                .thenReturn(Statement.builder().id(UUID.randomUUID()).build());
        when(calculatorClient.getOffers(request)).thenReturn(List.of());

        assertThatThrownBy(() -> dealService.createStatement(request))
                .isInstanceOf(CalculatorUnavailableException.class);
    }

    @Test
    void createStatement_calculatorReturnsNull_throwsCalculatorUnavailableException() {
        LoanStatementRequestDto request = emptyRequest();
        when(statementCreator.create(request))
                .thenReturn(Statement.builder().id(UUID.randomUUID()).build());
        when(calculatorClient.getOffers(request)).thenReturn(null);

        assertThatThrownBy(() -> dealService.createStatement(request))
                .isInstanceOf(CalculatorUnavailableException.class);
    }

    @Test
    void selectOffer_validOffer_savesCreditForStatement() {
        UUID id = UUID.randomUUID();
        LoanOfferDto offer = offerWithId(id);
        Client client = Client.builder().firstName("Ivan").build();
        Statement statement = Statement.builder().id(id).client(client).build();
        ScoringDataDto scoring = emptyScoring();
        CreditDto credit = emptyCredit();
        when(statementUpdater.approve(offer)).thenReturn(statement);
        when(mapper.toScoringData(client, offer)).thenReturn(scoring);
        when(calculatorClient.calculate(scoring)).thenReturn(credit);

        dealService.selectOffer(offer);

        verify(statementUpdater).completeWithCredit(id, credit);
    }

    @Test
    void selectOffer_calculatorRejects_throwsCalculatorRejectedException() {
        UUID id = UUID.randomUUID();
        LoanOfferDto offer = offerWithId(id);
        Client client = Client.builder().build();
        Statement statement = Statement.builder().id(id).client(client).build();
        ScoringDataDto scoring = emptyScoring();
        when(statementUpdater.approve(offer)).thenReturn(statement);
        when(mapper.toScoringData(client, offer)).thenReturn(scoring);
        when(calculatorClient.calculate(scoring)).thenThrow(new CalculatorRejectedException("отказ"));

        assertThatThrownBy(() -> dealService.selectOffer(offer)).isInstanceOf(CalculatorRejectedException.class);
        verify(statementUpdater, never()).completeWithCredit(any(UUID.class), any(CreditDto.class));
    }

    @Test
    void selectOffer_calculatorReturnsNull_throwsCalculatorUnavailableException() {
        UUID id = UUID.randomUUID();
        LoanOfferDto offer = offerWithId(id);
        Client client = Client.builder().build();
        Statement statement = Statement.builder().id(id).client(client).build();
        ScoringDataDto scoring = emptyScoring();
        when(statementUpdater.approve(offer)).thenReturn(statement);
        when(mapper.toScoringData(client, offer)).thenReturn(scoring);
        when(calculatorClient.calculate(scoring)).thenReturn(null);

        assertThatThrownBy(() -> dealService.selectOffer(offer)).isInstanceOf(CalculatorUnavailableException.class);
        verify(statementUpdater, never()).completeWithCredit(any(UUID.class), any(CreditDto.class));
    }
}
