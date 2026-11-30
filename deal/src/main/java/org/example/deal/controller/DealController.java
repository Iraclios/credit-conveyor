package org.example.deal.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.service.DealService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/deal")
@RequiredArgsConstructor
@Tag(name = "Deal", description = "Заявки на кредит")
public class DealController {

    private final DealService dealService;

    @Operation(summary = "Создать заявку и получить кредитные предложения")
    @PostMapping("/statement")
    public List<LoanOfferDto> createStatement(@RequestBody @Valid LoanStatementRequestDto request) {
        log.info("POST /deal/statement");
        return dealService.createStatement(request);
    }

    @Operation(summary = "Выбрать кредитное предложение")
    @PostMapping("/offer/select")
    public void selectOffer(@RequestBody @Valid LoanOfferDto offer) {
        log.info("POST /deal/offer/select");
        dealService.selectOffer(offer);
    }
}
