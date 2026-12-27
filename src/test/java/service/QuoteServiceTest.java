package service;

import com.freight.rating_engine.dto.request.QuoteCalculateRequest;
import com.freight.rating_engine.dto.response.QuoteCalculateResponse;
import com.freight.rating_engine.entity.Carrier;
import com.freight.rating_engine.entity.QuoteHistory;
import com.freight.rating_engine.entity.RateRule;
import com.freight.rating_engine.enums.TransportMode;
import com.freight.rating_engine.exception.ResourceNotFoundException;
import com.freight.rating_engine.repository.QuoteHistoryRepository;
import com.freight.rating_engine.repository.RateRuleRepository;
import com.freight.rating_engine.service.QuoteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuoteServiceTest {

    @Mock
    private RateRuleRepository rateRuleRepository;

    @Mock
    private QuoteHistoryRepository quoteHistoryRepository;

    @InjectMocks
    private QuoteService quoteService;

    @Test
    void calculateQuote_selectsCheapestCarrierAndSavesHistory() {
        Carrier dhl = Carrier.builder().id(1L).name("DHL Express").code("DHL").active(true).build();
        Carrier fedex = Carrier.builder().id(2L).name("FedEx Freight").code("FDX").active(true).build();

        LocalDate today = LocalDate.of(2026, 12, 27);

        // DHL: 1000 + 20% = 1200.00
        RateRule dhlRule = RateRule.builder()
                .id(10L).carrier(dhl).origin("BLR").destination("DEL").mode(TransportMode.AIR)
                .minWeight(new BigDecimal("1.00")).maxWeight(new BigDecimal("500.00"))
                .baseRate(new BigDecimal("1000.00")).fuelSurchargePct(new BigDecimal("20.00"))
                .effectiveFrom(today.minusDays(10)).effectiveTo(today.plusDays(10))
                .build();

        // FedEx: 1050 + 10% = 1155.00 (cheaper)
        RateRule fedexRule = RateRule.builder()
                .id(11L).carrier(fedex).origin("BLR").destination("DEL").mode(TransportMode.AIR)
                .minWeight(new BigDecimal("1.00")).maxWeight(new BigDecimal("500.00"))
                .baseRate(new BigDecimal("1050.00")).fuelSurchargePct(new BigDecimal("10.00"))
                .effectiveFrom(today.minusDays(10)).effectiveTo(today.plusDays(10))
                .build();

        QuoteCalculateRequest request = new QuoteCalculateRequest(
                "blr", "del", TransportMode.AIR, new BigDecimal("100.00"), today
        );

        when(rateRuleRepository.findMatchingActiveRules(
                "BLR", "DEL", TransportMode.AIR, new BigDecimal("100.00"), today))
                .thenReturn(List.of(dhlRule, fedexRule));

        when(quoteHistoryRepository.save(any(QuoteHistory.class))).thenAnswer(inv -> {
            QuoteHistory saved = inv.getArgument(0);
            saved.setId(99L);
            saved.setCalculatedAt(Instant.now());
            return saved;
        });

        QuoteCalculateResponse response = quoteService.calculateQuote(request);

        assertThat(response.quoteId()).isEqualTo(99L);
        assertThat(response.selectedQuote().carrierCode()).isEqualTo("FDX");
        assertThat(response.selectedQuote().totalCost()).isEqualByComparingTo("1155.00");
        assertThat(response.allOptions()).hasSize(2);
        verify(quoteHistoryRepository, times(1)).save(any(QuoteHistory.class));
    }

    @Test
    void calculateQuote_throwsNotFoundWhenNoRulesMatch() {
        LocalDate today = LocalDate.of(2026, 12, 27);
        QuoteCalculateRequest request = new QuoteCalculateRequest(
                "BLR", "NYC", TransportMode.OCEAN, new BigDecimal("50.00"), today
        );

        when(rateRuleRepository.findMatchingActiveRules(
                "BLR", "NYC", TransportMode.OCEAN, new BigDecimal("50.00"), today))
                .thenReturn(List.of());

        assertThatThrownBy(() -> quoteService.calculateQuote(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("No active rate rules found");

        verify(quoteHistoryRepository, never()).save(any());
    }
}