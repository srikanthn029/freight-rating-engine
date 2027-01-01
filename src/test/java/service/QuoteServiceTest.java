package service;

import com.freight.rating_engine.dto.cache.CachedRateRule;
import com.freight.rating_engine.dto.event.QuoteCalculatedEvent;
import com.freight.rating_engine.dto.request.QuoteCalculateRequest;
import com.freight.rating_engine.dto.response.QuoteCalculateResponse;
import com.freight.rating_engine.entity.Carrier;
import com.freight.rating_engine.entity.QuoteHistory;
import com.freight.rating_engine.enums.TransportMode;
import com.freight.rating_engine.exception.ResourceNotFoundException;
import com.freight.rating_engine.kafka.QuoteEventProducer;
import com.freight.rating_engine.repository.CarrierRepository;
import com.freight.rating_engine.repository.QuoteHistoryRepository;
import com.freight.rating_engine.service.QuoteService;
import com.freight.rating_engine.service.RateRuleService;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuoteServiceTest {

    @Mock
    private RateRuleService rateRuleService;

    @Mock
    private CarrierRepository carrierRepository;

    @Mock
    private QuoteHistoryRepository quoteHistoryRepository;

    @Mock
    private QuoteEventProducer quoteEventProducer;

    @InjectMocks
    private QuoteService quoteService;

    @Test
    void calculateQuote_selectsCheapestCarrierAndSavesHistory() {
        LocalDate shipmentDate = LocalDate.of(2027, 1, 1);
        QuoteCalculateRequest request = new QuoteCalculateRequest(
                "blr", "dxb", TransportMode.AIR, new BigDecimal("50.00"), shipmentDate
        );

        CachedRateRule expensiveRule = CachedRateRule.builder()
                .carrierId(1L)
                .carrierName("DHL Express")
                .carrierCode("DHL")
                .baseRate(new BigDecimal("1000.00"))
                .fuelSurchargePct(new BigDecimal("10.00")) // total = 1100.00
                .build();

        CachedRateRule cheapRule = CachedRateRule.builder()
                .carrierId(2L)
                .carrierName("Matson")
                .carrierCode("MAT")
                .baseRate(new BigDecimal("800.00"))
                .fuelSurchargePct(new BigDecimal("15.00")) // total = 920.00
                .build();

        Carrier cheapCarrier = Carrier.builder()
                .id(2L)
                .name("Matson")
                .code("MAT")
                .build();

        QuoteHistory savedHistory = QuoteHistory.builder()
                .id(10L)
                .origin("BLR")
                .destination("DXB")
                .weight(new BigDecimal("50.00"))
                .selectedCarrier(cheapCarrier)
                .totalCost(new BigDecimal("920.00"))
                .calculatedAt(Instant.now())
                .build();

        when(rateRuleService.getMatchingActiveRules(
                "BLR", "DXB", TransportMode.AIR, new BigDecimal("50.00"), shipmentDate
        )).thenReturn(List.of(expensiveRule, cheapRule));
        when(carrierRepository.getReferenceById(2L)).thenReturn(cheapCarrier);
        when(quoteHistoryRepository.save(any(QuoteHistory.class))).thenReturn(savedHistory);

        QuoteCalculateResponse response = quoteService.calculateQuote(request);

        assertThat(response.quoteId()).isEqualTo(10L);
        assertThat(response.selectedQuote().carrierCode()).isEqualTo("MAT");
        assertThat(response.selectedQuote().totalCost()).isEqualByComparingTo("920.00");
        assertThat(response.allOptions()).hasSize(2);
        verify(quoteHistoryRepository).save(any(QuoteHistory.class));
        verify(quoteEventProducer).publishQuoteCalculated(any(QuoteCalculatedEvent.class));
    }

    @Test
    void calculateQuote_throwsNotFoundWhenNoRulesMatch() {
        LocalDate shipmentDate = LocalDate.of(2027, 1, 1);
        QuoteCalculateRequest request = new QuoteCalculateRequest(
                "BLR", "DXB", TransportMode.AIR, new BigDecimal("50.00"), shipmentDate
        );

        when(rateRuleService.getMatchingActiveRules(
                "BLR", "DXB", TransportMode.AIR, new BigDecimal("50.00"), shipmentDate
        )).thenReturn(List.of());

        assertThatThrownBy(() -> quoteService.calculateQuote(request))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(carrierRepository, quoteHistoryRepository, quoteEventProducer);
    }
}