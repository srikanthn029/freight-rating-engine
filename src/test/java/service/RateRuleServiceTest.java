package service;

import com.freight.rating_engine.dto.request.CreateRateRuleRequest;
import com.freight.rating_engine.enums.TransportMode;
import com.freight.rating_engine.exception.InvalidRequestException;
import com.freight.rating_engine.exception.ResourceNotFoundException;
import com.freight.rating_engine.repository.CarrierRepository;
import com.freight.rating_engine.repository.RateRuleRepository;
import com.freight.rating_engine.service.RateRuleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RateRuleServiceTest {

    @Mock
    private RateRuleRepository rateRuleRepository;

    @Mock
    private CarrierRepository carrierRepository;

    @InjectMocks
    private RateRuleService rateRuleService;

    @Test
    void createRateRule_throwsWhenMaxWeightLessThanMinWeight() {
        CreateRateRuleRequest request = new CreateRateRuleRequest(
                1L, "BLR", "DEL", TransportMode.AIR,
                new BigDecimal("100.00"), new BigDecimal("50.00"),
                new BigDecimal("1000.00"), new BigDecimal("10.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)
        );

        assertThatThrownBy(() -> rateRuleService.createRateRule(request))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("maxWeight");

        verifyNoInteractions(carrierRepository, rateRuleRepository);
    }

    @Test
    void createRateRule_throwsWhenEffectiveToBeforeEffectiveFrom() {
        CreateRateRuleRequest request = new CreateRateRuleRequest(
                1L, "BLR", "DEL", TransportMode.AIR,
                new BigDecimal("1.00"), new BigDecimal("100.00"),
                new BigDecimal("1000.00"), new BigDecimal("10.00"),
                LocalDate.of(2026, 12, 31), LocalDate.of(2026, 1, 1)
        );

        assertThatThrownBy(() -> rateRuleService.createRateRule(request))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("effectiveTo");

        verifyNoInteractions(carrierRepository, rateRuleRepository);
    }

    @Test
    void createRateRule_throwsWhenCarrierNotFound() {
        CreateRateRuleRequest request = new CreateRateRuleRequest(
                999L, "BLR", "DEL", TransportMode.AIR,
                new BigDecimal("1.00"), new BigDecimal("100.00"),
                new BigDecimal("1000.00"), new BigDecimal("10.00"),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)
        );

        when(carrierRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rateRuleService.createRateRule(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");

        verify(rateRuleRepository, never()).save(any());
    }
}