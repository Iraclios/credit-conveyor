package org.example.deal.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.deal.client.CalculatorClient;
import org.example.deal.dto.CreditDto;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.dto.ScoringDataDto;
import org.example.deal.exception.CalculatorUnavailableException;
import org.example.deal.jpa.Statement;
import org.example.deal.mapper.DealMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DealService {

    private final StatementCreator statementCreator;
    private final StatementUpdater statementUpdater;
    private final CalculatorClient calculatorClient;
    private final DealMapper mapper;

    public List<LoanOfferDto> createStatement(LoanStatementRequestDto request) {
        log.info("Create statement: request={}", request);

        Statement statement = statementCreator.create(request);
        UUID statementId = statement.getId();

        List<LoanOfferDto> offers = calculatorClient.getOffers(request);
        if (offers == null || offers.isEmpty()) {
            throw new CalculatorUnavailableException("Калькулятор не вернул предложений", null);
        }

        List<LoanOfferDto> result = offers.stream()
                .map(offer -> offer.withStatementId(statementId))
                .toList();

        log.info("Statement {} created, {} offers returned", statementId, result.size());
        return result;
    }

    public void selectOffer(LoanOfferDto offer) {
        log.info("Select offer: offer={}", offer);

        Statement statement = statementUpdater.approve(offer);

        ScoringDataDto scoringData = mapper.toScoringData(statement.getClient(), offer);
        CreditDto creditDto = calculatorClient.calculate(scoringData);
        if (creditDto == null) {
            throw new CalculatorUnavailableException("Калькулятор не вернул расчёт кредита", null);
        }

        statementUpdater.completeWithCredit(statement.getId(), creditDto);
        log.info("Offer selected, statement {} is CC_APPROVED", statement.getId());
    }
}
