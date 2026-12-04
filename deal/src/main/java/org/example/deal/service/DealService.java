package org.example.deal.service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.deal.client.CalculatorClient;
import org.example.deal.dto.CreditDto;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.dto.ScoringDataDto;
import org.example.deal.exception.CalculatorRejectedException;
import org.example.deal.exception.CalculatorUnavailableException;
import org.example.deal.exception.OfferAlreadySelectedException;
import org.example.deal.exception.StatementNotFoundException;
import org.example.deal.jpa.Statement;
import org.example.deal.mapper.DealMapper;
import org.springframework.stereotype.Service;

/**
 * Основной сервис микросервиса deal: оркестрирует создание заявки на кредит и выбор клиентом
 * кредитного предложения, взаимодействуя с калькулятором
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DealService {

    private static final int EXPECTED_OFFERS_COUNT = 4;

    private final StatementCreator statementCreator;
    private final StatementUpdater statementUpdater;
    private final CalculatorClient calculatorClient;
    private final DealMapper mapper;

    /**
     * Для создания заявки на кредит с последующим возвращением предложений клиенту
     *
     * <p>Шаги: сохраняет клиента и заявку со статусом PREAPPROVAL, запрашивает предложения у
     * калькулятора, проверяет корректность ответа и
     * проставляет в каждое идентификатор созданной заявки.
     *
     * @param request данные клиента и параметры запрашиваемого кредита
     * @return четыре кредитных предложения от худшего к лучшему, каждое с id созданной заявки
     * @throws CalculatorUnavailableException если калькулятор недоступен или вернул некорректный ответ
     * @throws CalculatorRejectedException если калькулятор отклонил запрос
     */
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

    /**
     * Для фиксации выбора клиента
     *
     * <p>Шаги: переводит заявку из PREAPPROVAL в APPROVED и сохраняет выбранное предложение,
     * формирует данные для скоринга, запрашивает у калькулятора полный расчет кредита, сохраняет
     * его и переводит заявку в CC_APPROVED. Если же рассчитать кредит не удалось, то заявка отдельной
     * транзакцией возвращается в PREAPPROVAL, чтобы клиент мог повторить попытку.
     *
     * @param offer кредитное предложение, выбранное клиентом; должно содержать id заявки
     * @throws StatementNotFoundException если заявка не найдена
     * @throws OfferAlreadySelectedException если выбор по заявке уже
     *     сделан или выполняется
     * @throws CalculatorUnavailableException если калькулятор недоступен или не вернул расчёт
     * @throws CalculatorRejectedException если калькулятор отклонил запрос
     */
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

    /**
     * Для проверки корректности ответа калькулятора
     *
     * @param offers предложения, полученные от калькулятора
     * @throws CalculatorUnavailableException если список null, одна из ставок null или
     * число элементов списка не равно ожидаемому числу
     */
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

    /**
     * Для возвращения заявки в PREAPPROVAL в случае неудачи. Если и откат потерпел неудачу, то
     * ошибка логируется и добавляется к исходному исключению как подавленная
     *
     * @param statementId идентификатор заявки
     * @param cause первопричина отката
     */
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
