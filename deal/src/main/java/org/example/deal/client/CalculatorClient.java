package org.example.deal.client;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.example.deal.dto.CreditDto;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.dto.ScoringDataDto;
import org.example.deal.exception.CalculatorRejectedException;
import org.example.deal.exception.CalculatorUnavailableException;
import org.example.deal.properties.CalculatorProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class CalculatorClient {

    private final RestClient calculatorRestClient;

    public CalculatorClient(RestClient.Builder builder, CalculatorProperties properties) {
        this.calculatorRestClient = builder.baseUrl(properties.baseUrl()).build();
    }

    public List<LoanOfferDto> getOffers(LoanStatementRequestDto request) {
        log.info("Calculator /offers: amount={}, term={}", request.amount(), request.term());
        List<LoanOfferDto> offers = execute(() -> calculatorRestClient
                .post()
                .uri("/calculator/offers")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(new ParameterizedTypeReference<List<LoanOfferDto>>() {}));
        log.info("Calculator /offers: received {} offers", offers == null ? 0 : offers.size());
        return offers;
    }

    public CreditDto calculate(ScoringDataDto data) {
        log.info("Calculator /calc: amount={}, term={}", data.amount(), data.term());
        CreditDto credit = execute(() -> calculatorRestClient
                .post()
                .uri("/calculator/calc")
                .contentType(MediaType.APPLICATION_JSON)
                .body(data)
                .retrieve()
                .body(CreditDto.class));
        log.info(
                "Calculator /calc: credit calculated, rate={}, psk={}",
                credit == null ? null : credit.rate(),
                credit == null ? null : credit.psk());
        return credit;
    }

    private <T> T execute(Supplier<T> call) {
        try {
            return call.get();
        } catch (HttpClientErrorException e) {
            String message = extractDetail(e);
            log.warn("Calculator rejected request: status={}, detail={}", e.getStatusCode(), message);
            throw new CalculatorRejectedException(message);
        } catch (HttpServerErrorException | ResourceAccessException e) {
            log.error("Calculator unavailable: {}", e.getMessage());
            throw new CalculatorUnavailableException("Сервис расчёта недоступен", e);
        }
    }

    private String extractDetail(HttpClientErrorException e) {
        try {
            ErrorBody body = e.getResponseBodyAs(ErrorBody.class);
            if (body != null) {
                if (body.detail() instanceof String s) {
                    return s;
                }
                if (body.detail() instanceof List<?> items) {
                    return items.stream()
                            .filter(Map.class::isInstance)
                            .map(item -> formatItem((Map<?, ?>) item))
                            .collect(Collectors.joining("; "));
                }
            }
        } catch (RuntimeException ex) {
            log.debug("Cannot parse calculator error body", ex);
        }
        return e.getResponseBodyAsString();
    }

    private String formatItem(Map<?, ?> item) {
        Object loc = item.get("loc");
        String field = loc instanceof List<?> l && !l.isEmpty() ? String.valueOf(l.getLast()) : "?";
        return field + ": " + item.get("msg");
    }

    private record ErrorBody(Object detail) {}
}
