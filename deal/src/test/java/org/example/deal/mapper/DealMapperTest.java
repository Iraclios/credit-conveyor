package org.example.deal.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.example.deal.dto.CreditDto;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.dto.PaymentScheduleElementDto;
import org.example.deal.dto.ScoringDataDto;
import org.example.deal.jpa.Client;
import org.example.deal.jpa.Credit;
import org.example.deal.model.Passport;
import org.junit.jupiter.api.Test;

class DealMapperTest {

    private final DealMapper mapper = new DealMapper();

    @Test
    void toClient_validRequest_mapsPersonalData() {
        LoanStatementRequestDto request = new LoanStatementRequestDto(
                new BigDecimal("100000"),
                12,
                "Ivan",
                "Petrov",
                "Sergeevich",
                "ivan@mail.ru",
                LocalDate.of(1990, 5, 20),
                "1234",
                "567890");

        Client client = mapper.toClient(request);

        assertThat(client.getFirstName()).isEqualTo("Ivan");
        assertThat(client.getLastName()).isEqualTo("Petrov");
        assertThat(client.getMiddleName()).isEqualTo("Sergeevich");
        assertThat(client.getEmail()).isEqualTo("ivan@mail.ru");
        assertThat(client.getBirthDate()).isEqualTo(LocalDate.of(1990, 5, 20));
        assertThat(client.getPassport()).isEqualTo(new Passport("1234", "567890"));
    }

    @Test
    void toScoringData_offerWithInsurance_usesRequestedAmountNotTotalAmount() {
        Client client = Client.builder()
                .firstName("Ivan")
                .lastName("Petrov")
                .middleName("Sergeevich")
                .birthDate(LocalDate.of(1990, 5, 20))
                .passport(new Passport("1234", "567890"))
                .build();
        LoanOfferDto offer = new LoanOfferDto(
                UUID.randomUUID(),
                new BigDecimal("100000"),
                new BigDecimal("110000"),
                12,
                new BigDecimal("9773.37"),
                new BigDecimal("12"),
                true,
                false);

        ScoringDataDto scoring = mapper.toScoringData(client, offer);

        assertThat(scoring.amount()).isEqualByComparingTo("100000");
        assertThat(scoring.term()).isEqualTo(12);
        assertThat(scoring.firstName()).isEqualTo("Ivan");
        assertThat(scoring.lastName()).isEqualTo("Petrov");
        assertThat(scoring.middleName()).isEqualTo("Sergeevich");
        assertThat(scoring.birthdate()).isEqualTo(LocalDate.of(1990, 5, 20));
        assertThat(scoring.passportSeries()).isEqualTo("1234");
        assertThat(scoring.passportNumber()).isEqualTo("567890");
        assertThat(scoring.isInsuranceEnabled()).isTrue();
        assertThat(scoring.isSalaryClient()).isFalse();
    }

    @Test
    void toCredit_validCreditDto_mapsAllFields() {
        List<PaymentScheduleElementDto> schedule = List.of(new PaymentScheduleElementDto(
                1,
                LocalDate.of(2026, 12, 29),
                new BigDecimal("9800"),
                new BigDecimal("1100"),
                new BigDecimal("8700"),
                new BigDecimal("101300")));
        CreditDto dto = new CreditDto(
                new BigDecimal("110000"),
                12,
                new BigDecimal("9800"),
                new BigDecimal("12"),
                new BigDecimal("13.5"),
                true,
                true,
                schedule);

        Credit credit = mapper.toCredit(dto);

        assertThat(credit.getAmount()).isEqualByComparingTo("110000");
        assertThat(credit.getTerm()).isEqualTo(12);
        assertThat(credit.getMonthlyPayment()).isEqualByComparingTo("9800");
        assertThat(credit.getRate()).isEqualByComparingTo("12");
        assertThat(credit.getPsk()).isEqualByComparingTo("13.5");
        assertThat(credit.isInsuranceEnabled()).isTrue();
        assertThat(credit.isSalaryClient()).isTrue();
        assertThat(credit.getPaymentSchedule()).isEqualTo(schedule);
    }
}
