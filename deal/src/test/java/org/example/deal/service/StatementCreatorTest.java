package org.example.deal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.UUID;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.jpa.Client;
import org.example.deal.jpa.ClientRepository;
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
class StatementCreatorTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private StatementRepository statementRepository;

    @Mock
    private DealMapper mapper;

    @InjectMocks
    private StatementCreator creator;

    @Test
    void create_validRequest_savesClientAndStatementWithPreapprovalHistory() {
        LoanStatementRequestDto request =
                new LoanStatementRequestDto(null, null, null, null, null, null, null, null, null);
        Client client = Client.builder().build();
        Client savedClient = Client.builder().id(UUID.randomUUID()).build();
        UUID statementId = UUID.randomUUID();

        when(mapper.toClient(request)).thenReturn(client);
        when(clientRepository.save(client)).thenReturn(savedClient);
        when(statementRepository.save(any(Statement.class))).thenAnswer(inv -> {
            Statement s = inv.getArgument(0);
            s.setId(statementId);
            return s;
        });

        Statement result = creator.create(request);

        assertThat(result.getId()).isEqualTo(statementId);
        assertThat(result.getClient()).isSameAs(savedClient);
        assertThat(result.getCredit()).isNull();
        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.PREAPPROVAL);
        assertThat(result.getCreationDate()).isNotNull();
        assertThat(result.getStatusHistory()).hasSize(1);
        assertThat(result.getStatusHistory().getFirst().status()).isEqualTo(ApplicationStatus.PREAPPROVAL);
        assertThat(result.getStatusHistory().getFirst().changeType()).isEqualTo(ChangeType.AUTOMATIC);
        assertThat(result.getStatusHistory().getFirst().time()).isNotNull();
    }
}
