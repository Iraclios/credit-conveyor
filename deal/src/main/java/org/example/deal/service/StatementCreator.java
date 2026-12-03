package org.example.deal.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.dto.StatementStatusHistoryDto;
import org.example.deal.jpa.Client;
import org.example.deal.jpa.Statement;
import org.example.deal.mapper.DealMapper;
import org.example.deal.model.ApplicationStatus;
import org.example.deal.model.ChangeType;
import org.example.deal.jpa.StatementRepository;
import org.example.deal.jpa.ClientRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Вспомогательный сервис для создания и сохранения
 * в базе клиента и новой заявки на кредит
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StatementCreator {

    private final ClientRepository clientRepository;
    private final StatementRepository statementRepository;
    private final DealMapper mapper;

    /**
     * Для создания как клиента, так и заявки на основе данных первичного запроса
     * <p>
     * Заявка изначально при создании получает статус PREAPPROVAL, а в историю статусов
     * добавляется запись об этом. Клиент и заявка
     * сохраняются в одной транзакции.
     *
     * @param request данные клиента и параметры запрашиваемого кредита
     * @return созданная заявка, связанная с только что созданным клиентом
     */
    @Transactional
    public Statement create(LoanStatementRequestDto request) {
        Client client = clientRepository.save(mapper.toClient(request));
        log.info("Client saved: id={}", client.getId());

        LocalDateTime now = LocalDateTime.now();
        List<StatementStatusHistoryDto> history = new ArrayList<>();
        history.add(new StatementStatusHistoryDto(
                ApplicationStatus.PREAPPROVAL,
                now,
                ChangeType.AUTOMATIC));

        Statement statement = Statement.builder()
                .client(client)
                .status(ApplicationStatus.PREAPPROVAL)
                .creationDate(now)
                .statusHistory(history)
                .build();

        statement = statementRepository.save(statement);
        log.info("Statement saved: id={}, status={}", statement.getId(), statement.getStatus());
        return statement;
    }
}

