package org.example.deal.mapper;

import org.example.deal.dto.CreditDto;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.dto.ScoringDataDto;
import org.example.deal.jpa.Client;
import org.example.deal.jpa.Credit;
import org.example.deal.model.Passport;
import org.springframework.stereotype.Component;

@Component
public class DealMapper {

    public Client toClient(LoanStatementRequestDto request) {
        return Client.builder()
                .lastName(request.lastName())
                .firstName(request.firstName())
                .middleName(request.middleName())
                .birthDate(request.birthdate())
                .email(request.email())
                .passport(new Passport(request.passportSeries(), request.passportNumber()))
                .build();
    }

    public ScoringDataDto toScoringData(Client client, LoanOfferDto offer) {
        Passport passport = client.getPassport();
        return new ScoringDataDto(
                offer.requestedAmount(),
                offer.term(),
                client.getFirstName(),
                client.getLastName(),
                client.getMiddleName(),
                client.getBirthDate(),
                passport.series(),
                passport.number(),
                offer.isInsuranceEnabled(),
                offer.isSalaryClient());
    }

    public Credit toCredit(CreditDto dto) {
        return Credit.builder()
                .amount(dto.amount())
                .term(dto.term())
                .monthlyPayment(dto.monthlyPayment())
                .rate(dto.rate())
                .psk(dto.psk())
                .paymentSchedule(dto.paymentSchedule())
                .insuranceEnabled(dto.isInsuranceEnabled())
                .salaryClient(dto.isSalaryClient())
                .build();
    }
}
