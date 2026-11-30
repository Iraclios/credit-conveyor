package org.example.deal.client;

import org.example.deal.dto.CreditDto;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.dto.ScoringDataDto;
import org.example.deal.exception.CalculatorRejectedException;
import org.example.deal.exception.CalculatorUnavailableException;
import org.example.deal.properties.CalculatorProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CalculatorClientTest {

    private MockRestServiceServer server;
    private CalculatorClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new CalculatorClient(builder, new CalculatorProperties("http://calculator"));
    }

    private LoanStatementRequestDto request() {
        return new LoanStatementRequestDto(
                new BigDecimal("100000"),
                12,
                "Ivan",
                "Petrov",
                null,
                "ivan@mail.ru",
                LocalDate.of(1990, 5, 20),
                "1234",
                "567890");
    }

    private ScoringDataDto scoringData() {
        return new ScoringDataDto(new BigDecimal("100000"), 12,
                null, null, null, null, null, null, null, null);
    }

    @Test
    void getOffers_validResponse_returnsParsedOffersInOrder() {
        String json = """
                [
                  {"statementId":"3fa85f64-5717-4562-b3fc-2c963f66afa6","requestedAmount":100000,
                   "totalAmount":100000,"term":12,"monthlyPayment":9000,"rate":15,
                   "isInsuranceEnabled":false,"isSalaryClient":false},
                  {"statementId":"3fa85f64-5717-4562-b3fc-2c963f66afa6","requestedAmount":100000,
                   "totalAmount":110000,"term":12,"monthlyPayment":9500,"rate":11,
                   "isInsuranceEnabled":true,"isSalaryClient":true}
                ]
                """;
        server.expect(requestTo("http://calculator/calculator/offers"))
                .andExpect(method(POST))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        List<LoanOfferDto> offers = client.getOffers(request());

        assertThat(offers).hasSize(2);
        assertThat(offers.get(0).rate()).isEqualByComparingTo("15");
        assertThat(offers.get(0).isInsuranceEnabled()).isFalse();
        assertThat(offers.get(1).rate()).isEqualByComparingTo("11");
        assertThat(offers.get(1).isInsuranceEnabled()).isTrue();
        assertThat(offers.get(1).isSalaryClient()).isTrue();
        server.verify();
    }

    @Test
    void calculate_validResponse_returnsParsedCreditWithSchedule() {
        String json = """
                {"amount":110000,"term":12,"monthlyPayment":9800,"rate":11,"psk":12.5,
                 "isInsuranceEnabled":true,"isSalaryClient":true,
                 "paymentSchedule":[{"number":1,"date":"2026-12-25","totalPayment":9800,
                   "interestPayment":1000,"debtPayment":8800,"remainingDebt":101200}]}
                """;
        server.expect(requestTo("http://calculator/calculator/calc"))
                .andExpect(method(POST))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        CreditDto credit = client.calculate(scoringData());

        assertThat(credit.psk()).isEqualByComparingTo("12.5");
        assertThat(credit.isInsuranceEnabled()).isTrue();
        assertThat(credit.paymentSchedule()).hasSize(1);
        assertThat(credit.paymentSchedule().getFirst().date()).isEqualTo(LocalDate.of(2026, 12, 25));
        server.verify();
    }

    @Test
    void getOffers_calculatorRespondsWith400_throwsCalculatorRejectedExceptionWithDetail() {
        server.expect(requestTo("http://calculator/calculator/offers"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"detail\":\"Возраст 17 вне допустимого диапазона\"}"));

        assertThatThrownBy(() -> client.getOffers(request()))
                .isInstanceOf(CalculatorRejectedException.class)
                .hasMessageContaining("вне допустимого диапазона");
    }

    @Test
    void getOffers_calculatorRespondsWith422_throwsCalculatorRejectedExceptionWithFieldAndMessage() {
        server.expect(requestTo("http://calculator/calculator/offers"))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_ENTITY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"detail\":[{\"loc\":[\"body\",\"amount\"],"
                                + "\"msg\":\"Input should be greater than or equal to 30000\"}]}"));

        assertThatThrownBy(() -> client.getOffers(request()))
                .isInstanceOf(CalculatorRejectedException.class)
                .hasMessage("amount: Input should be greater than or equal to 30000");
    }

    @Test
    void getOffers_errorBodyIsNotJson_throwsCalculatorRejectedExceptionWithRawBody() {
        server.expect(requestTo("http://calculator/calculator/offers"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.TEXT_PLAIN)
                        .body("oops"));

        assertThatThrownBy(() -> client.getOffers(request()))
                .isInstanceOf(CalculatorRejectedException.class)
                .hasMessage("oops");
    }

    @Test
    void calculate_calculatorRespondsWith500_throwsCalculatorUnavailableException() {
        server.expect(requestTo("http://calculator/calculator/calc"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> client.calculate(scoringData()))
                .isInstanceOf(CalculatorUnavailableException.class);
    }

    @Test
    void getOffers_connectionFails_throwsCalculatorUnavailableException() {
        server.expect(requestTo("http://calculator/calculator/offers"))
                .andRespond(request -> {
                    throw new IOException("connection refused");
                });

        assertThatThrownBy(() -> client.getOffers(request()))
                .isInstanceOf(CalculatorUnavailableException.class);
    }
}

