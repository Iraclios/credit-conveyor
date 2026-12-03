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

    private static final int EXPECTED_OFFERS_COUNT = 4;

    private final StatementCreator statementCreator;
    private final StatementUpdater statementUpdater;
    private final CalculatorClient calculatorClient;
    private final DealMapper mapper;

    public List<LoanOfferDto> createStatement(LoanStatementRequestDto request) {
        log.info("Create statement: request={}", request);

        Statement statement = statementCreator.create(request);
        UUID statementId = statement.getId();

        List<LoanOfferDto> offers = calculatorClient.getOffers(request);
        validateOffers(offers);

        List<LoanOfferDto> result = offers.stream()
                .map(offer -> offer.withStatementId(statementId))
                .sorted(Comparator.comparing(LoanOfferDto::rate).reversed())
                .toList();

        log.info("Statement {} created, {} offers returned", statementId, result.size());
        return result;
    }

    public void selectOffer(LoanOfferDto offer) {
        log.info("Select offer: offer={}", offer);

        Statement statement = statementUpdater.approve(offer);
        UUID statementId = statement.getId();

        CreditDto creditDto;
        try {
            ScoringDataDto scoringData = mapper.toScoringData(statement.getClient(), offer);
            creditDto = calculatorClient.calculate(scoringData);
            if (creditDto == null) {
                throw new CalculatorUnavailableException("Калькулятор не вернул расчёт кредита", null);
            }
        } catch (RuntimeException e) {
            revertSelection(statementId, e);
            throw e;
        }

        statementUpdater.completeWithCredit(statementId, creditDto);
        log.info("Offer selected, statement {} is CC_APPROVED", statementId);
    }

        statementUpdater.completeWithCredit(statement.getId(), creditDto);
        log.info("Offer selected, statement {} is CC_APPROVED", statement.getId());
    }
}
    private void validateOffers(List<LoanOfferDto> offers) {
        int received = offers == null ? 0 : offers.size();
        if (received != EXPECTED_OFFERS_COUNT) {
            throw new CalculatorUnavailableException(
                    "Калькулятор вернул предложений: %d, ожидалось: %d".formatted(received, EXPECTED_OFFERS_COUNT),
                    null);
        }
        if (offers.stream().anyMatch(offer -> offer.rate() == null)) {
            throw new CalculatorUnavailableException("Калькулятор вернул предложение без ставки", null);
        }
    }

    private void revertSelection(UUID statementId, RuntimeException cause) {
        log.warn("Credit calculation failed for statement {}, reverting to PREAPPROVAL", statementId);
        try {
            statementUpdater.revertToPreapproval(statementId);
        } catch (RuntimeException revertError) {
            log.error("Failed to revert statement {} to PREAPPROVAL", statementId, revertError);
            cause.addSuppressed(revertError);
        }
    }
}