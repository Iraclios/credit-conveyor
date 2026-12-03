package org.example.deal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.example.deal.dto.LoanOfferDto;
import org.example.deal.dto.LoanStatementRequestDto;
import org.example.deal.service.DealService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DealControllerTest {

    @Mock
    private DealService dealService;

    @InjectMocks
    private DealController controller;

    @Test
    void createStatement_validRequest_returnsOffersFromService() {
        LoanStatementRequestDto request =
                new LoanStatementRequestDto(null, null, null, null, null, null, null, null, null);
        List<LoanOfferDto> offers = List.of(new LoanOfferDto(null, null, null, null, null, null, null, null));
        when(dealService.createStatement(request)).thenReturn(offers);

        assertThat(controller.createStatement(request)).isSameAs(offers);
    }

    @Test
    void selectOffer_validOffer_delegatesToService() {
        LoanOfferDto offer = new LoanOfferDto(null, null, null, null, null, null, null, null);

        controller.selectOffer(offer);

        verify(dealService).selectOffer(offer);
    }
}
