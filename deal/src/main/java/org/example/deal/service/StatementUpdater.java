package org.example.deal.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.deal.dto.CreditDto;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.StatementStatusHistoryDto;
import org.example.deal.exception.OfferAlreadySelectedException;
import org.example.deal.exception.StatementNotFoundException;
import org.example.deal.jpa.Credit;
import org.example.deal.jpa.CreditRepository;
import org.example.deal.jpa.Statement;
import org.example.deal.jpa.StatementRepository;
import org.example.deal.mapper.DealMapper;
import org.example.deal.model.ApplicationStatus;
import org.example.deal.model.ChangeType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Вспомогательный сервис для обновления существующей заявки на кредит:
 * меняет её статус, дополняет историю статусов и
 * сохраняет связанные данные (выбранное предложение, кредит).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StatementUpdater {

    private final StatementRepository statementRepository;
    private final CreditRepository creditRepository;
    private final DealMapper mapper;

    /**
     * Для фиксации выбранного клиентом кредитного предложения
     *
     * <p>Читает заявку под блокировкой и разрешает только переход из PREAPPROVAL в APPROVED. Сохраняет
     * предложение в заявке, переводит заявку в статус APPROVED и добавляет запись
     * в историю статусов.
     *
     * @param offer кредитное предложение, выбранное клиентом; должно содержать id заявки
     * @return заявка после обновления и сохранения
     * @throws StatementNotFoundException если заявка с указанным id не найдена
     * @throws OfferAlreadySelectedException если заявка не находится в статусе PREAPPROVAL
     */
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

    /**
     * Для завершения оформления заявки
     *
     * <p>Выполняет создание и сохранение сущности кредита на основе ответа калькулятора. Привязывает ее к
     * заявке, переводит заявку в статус CC_APPROVED и добавляет запись в историю статусов.
     * Создание кредита возможно только если заявка находится в статусе APPROVED.
     *
     * @param statementId идентификатор заявки
     * @param creditDto результат, полученный от калькулятора
     * @throws StatementNotFoundException если заявка с указанным id не найдена
     * @throws OfferAlreadySelectedException если заявка не находится в статусе APPROVED
     */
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

    /**
     * Для отката выбора предложения и возвращаения заявки из APPROVED в PREAPPROVAL.
     *
     * <p>Используется как резервный механизм, если после фиксации выбора не удалось получить ответ
     * от калькулятора. Очищает выбранное предложение и добавляет запись в историю статусов,
     * чтобы клиент мог выбрать предложение повторно. Если заявка уже не в
     * статусе APPROVED, ничего не меняется.
     *
     * @param statementId идентификатор заявки
     * @throws StatementNotFoundException если заявка с указанным id не найдена
     */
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

    /**
     * Для поиска заявки по идентификатору с последующей блокировкой строки до конца текущей транзакции
     *
     * @param id идентификатор заявки
     * @return найденная заявка
     * @throws StatementNotFoundException если заявка не найдена
     */
    private Statement findStatementForUpdate(UUID id) {
        return statementRepository.findWithLockingById(id).orElseThrow(() -> new StatementNotFoundException(id));
    }

    /**
     * Вспомогательный метод для смены статуса заявки и добавления соответствующей записи
     * (с текущим временем) в историю статусов
     *
     * @param statement заявка, которую нужно обновить
     * @param status новый статус заявки
     * @param changeType способ изменения статуса
     */
    private void changeStatus(Statement statement, ApplicationStatus status, ChangeType changeType) {
        statement.setStatus(status);
        List<StatementStatusHistoryDto> history = new ArrayList<>(statement.getStatusHistory());
        history.add(new StatementStatusHistoryDto(status, LocalDateTime.now(), changeType));
        statement.setStatusHistory(history);
    }
}
